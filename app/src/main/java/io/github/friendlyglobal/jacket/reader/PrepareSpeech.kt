package io.github.friendlyglobal.jacket.reader

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.os.SystemClock
import android.util.Log
import androidx.core.content.edit
import io.github.friendlyglobal.jacket.library
import io.github.friendlyglobal.jacket.listening
import io.github.friendlyglobal.jacket.voice.ClipSource
import io.github.friendlyglobal.jacket.voice.Cushion
import io.github.friendlyglobal.jacket.voice.QualityGuard
import io.github.friendlyglobal.jacket.voice.SentenceLookahead
import io.github.friendlyglobal.jacket.voice.SpeechEdits
import io.github.friendlyglobal.jacket.voice.SpeechKey
import io.github.friendlyglobal.jacket.voice.SpeechPieces
import io.github.friendlyglobal.jacket.voice.spokenLanguage
import io.github.friendlyglobal.jacket.voices
import io.github.friendlyglobal.jacket.widget.canListen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.readium.r2.shared.publication.services.isRestricted
import org.readium.r2.shared.util.mediatype.MediaType
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

/*
 * The next hours of the book being listened to, made into speech while the phone is charging.
 *
 * Making speech is most of what listening costs a battery. Done at the charger it costs it
 * nothing, and with nobody waiting for the next sentence the voice can be made as finely as the
 * model can (see QualityGuard.FINEST_STEPS). Heard later, it only has to be read from the phone's
 * storage.
 *
 * Android runs it (see PrepareService) when the phone is plugged in and has battery and room to
 * spare; it leaves off when the phone is unplugged, when it warms up, and when someone starts
 * listening, and goes on from there the next time. It only ever works on the last book listened
 * to, for a few days after, and the speech goes once it has been heard (see SpeechShelf).
 */
internal object PrepareSpeech {
    private const val TAG = "JacketVoice"
    private const val JOB = 0x4A6B7401

    /** How much speech is kept ready past the listener's place. */
    const val AHEAD_SECONDS = 3 * 60 * 60f

    /** Someone who hasn't listened for this long isn't in the middle of a book. */
    private val RECENT_MS = TimeUnit.DAYS.toMillis(4)

    /** Android lets a job run for ten minutes at a time: it leaves off before that, and asks for another. */
    private const val TURN_MS = 8 * 60_000L

    private const val BOOK = "book"
    private const val AT = "at"

    private fun prefs(context: Context) = context.getSharedPreferences("prepare_speech", Context.MODE_PRIVATE)

    /** [bookId] has just been listened to: its next chapters are the ones to prepare. */
    fun heard(context: Context, bookId: String) {
        prefs(context).edit { putString(BOOK, bookId); putLong(AT, System.currentTimeMillis()) }
        plan(context)
    }

    /** Asks Android for a turn, the next time the phone is charging: no sooner than in [after] milliseconds. */
    fun plan(context: Context, after: Long = 2 * 60_000L) {
        val scheduler = context.getSystemService(JobScheduler::class.java) ?: return
        if (!context.library.state.value.settings.prepareSpeech || !recent(context)) return scheduler.cancel(JOB)
        val job = JobInfo.Builder(JOB, ComponentName(context, PrepareService::class.java))
            .setRequiresCharging(true)
            .setRequiresBatteryNotLow(true)
            .setRequiresStorageNotLow(true)
            .setMinimumLatency(after)
            .setBackoffCriteria(5 * 60_000L, JobInfo.BACKOFF_POLICY_LINEAR)
            .build()
        runCatching { scheduler.schedule(job) }.onFailure { Log.w(TAG, "Couldn't plan to prepare speech", it) }
    }

    /** The listener doesn't want it (any more): nothing is made, and what there is goes. */
    suspend fun forget(context: Context) {
        context.getSystemService(JobScheduler::class.java)?.cancel(JOB)
        withContext(Dispatchers.IO) { context.voices.prepared.clear() }
    }

    private fun recent(context: Context): Boolean =
        prefs(context).let { it.getString(BOOK, null) != null && System.currentTimeMillis() - it.getLong(AT, 0L) in 0..RECENT_MS }

    /** What came of a turn: all there was to do is done, there is more to do, or the phone should be let rest first. */
    enum class Turn { DONE, MORE, REST }

    /** Prepares speech for one turn. Stops when its coroutine is cancelled; what is made by then is kept. */
    suspend fun turn(context: Context): Turn {
        val library = context.library
        val voices = context.voices
        val state = library.state.value
        withContext(Dispatchers.IO) {
            val books = state.books.map { it.id }
            voices.prepared.keepOnly(books)
            voices.bought.keepOnly(books)
        }
        val settings = state.settings
        if (!settings.prepareSpeech || !recent(context)) return Turn.DONE
        val book = state.find(prefs(context).getString(BOOK, null) ?: return Turn.DONE) ?: return Turn.DONE
        if (!book.canListen || book.id in library.unreadable) return Turn.DONE
        // The voice is reading: it has the model, and needs it more.
        if (context.listening.busy) return Turn.REST
        val until = SystemClock.elapsedRealtime() + TURN_MS
        val open = context.listening.books.acquire(book)
        try {
            val publication = open.publication
            if (publication.isRestricted) return Turn.DONE
            // Set up as the voice will be when it reads the book (see ReadAloud.tune): what is made is found by the very words.
            val said = publication.metadata.language?.code
            val phone = context.resources.configuration.locales[0]?.toLanguageTag()
            val voicing = voicing(book.language, said, phone, text = open.text != null || open.pdf != null)
            val ref = voices.choose(voicing.readIn, settings) ?: return Turn.DONE
            val pack = voices.pack(ref.pack)?.takeUnless { it.inCloud } ?: return Turn.DONE
            val notes = SpokenNotes(publication).takeIf { settings.skipNoteNumbers }
            val edits = SpeechEdits().apply {
                respellings = state.respellingsFor(book.id)
                noteMarks = notes?.let { it::marksIn }
            }
            val lookahead = SentenceLookahead(edits)
            val shelf = withContext(Dispatchers.IO) { voices.prepared.of(book.id).also { it.dropHeard() } }
            // From the paragraph the book was left in, or its beginning.
            val left = open.leftAt(book)
            val order = publication.readingOrder
            val first = left?.let { place -> order.indexOfFirst { it.url().removeFragment().isEquivalent(place.href.removeFragment()) } }?.coerceAtLeast(0) ?: 0
            var ready = 0f
            var maker: ClipSource? = null
            try {
                for (at in first until order.size) {
                    val url = order[at].url()
                    val type = order[at].mediaType ?: MediaType.XHTML
                    notes?.prepare(url)
                    val from = if (at == first && left != null) open.spoken.run { of(url, type).blockOf(readAloudStart(null, left)) ?: 0 } else 0
                    for (passage in open.spoken.passages(url, type, voicing.chosen, said, from)) {
                        val language = spokenLanguage(pack, passage.own.takeIf { voicing.chosen == null }, voicing.chosen ?: said)
                        for (sentence in lookahead.sentencesOf(passage)) for (range in SpeechPieces.of(sentence, quickStart = false)) {
                            if (ready >= AHEAD_SECONDS) return Turn.DONE
                            val piece = sentence.substring(range)
                            val key = SpeechKey(ref, language, settings.listenRate, piece)
                            if (key in shelf) {
                                ready += Cushion.estimate(piece, settings.listenRate)
                                continue
                            }
                            if (context.listening.busy || voices.needsRest) return Turn.REST
                            if (SystemClock.elapsedRealtime() > until) return Turn.MORE
                            val source = maker ?: voices.maker(ref)?.also { maker = it } ?: return Turn.DONE
                            // One that can't be made (a line of symbols) is passed over, as the voice will pass over it.
                            val made = source.makeAhead(key) ?: continue
                            // No room on the phone: this isn't the time.
                            if (!withContext(Dispatchers.IO) { shelf.put(key, made) }) return Turn.DONE
                            ready += made.millis / 1000f
                        }
                    }
                }
            } finally {
                maker?.close()
                Log.i(TAG, "Prepared: ${(ready / 60).toInt()} min of speech ready ahead")
            }
            return Turn.DONE
        } finally {
            context.listening.books.release(open)
        }
    }

    /** Makes the speech for [key] as finely as it can be; null if it can't be made. */
    private suspend fun ClipSource.makeAhead(key: SpeechKey) = suspendCancellableCoroutine { waiting ->
        run {
            val clip = runCatching { make(key.text, key.language, key.speed, QualityGuard.FINEST_STEPS) { waiting.isCancelled } }.getOrNull()
            waiting.resume(clip)
        }
    }
}

/** Where Android gives [PrepareSpeech] its turns. */
class PrepareService : JobService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var turn: Job? = null

    override fun onStartJob(params: JobParameters): Boolean {
        turn = scope.launch {
            val came = try {
                PrepareSpeech.turn(applicationContext)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // A book that can't be opened, say. It is tried again when it has been listened to again.
                Log.w("JacketVoice", "Couldn't prepare speech", e)
                PrepareSpeech.Turn.DONE
            }
            jobFinished(params, false)
            when (came) {
                PrepareSpeech.Turn.MORE -> PrepareSpeech.plan(applicationContext, after = 5_000L)
                PrepareSpeech.Turn.REST -> PrepareSpeech.plan(applicationContext, after = 10 * 60_000L)
                PrepareSpeech.Turn.DONE -> {}
            }
        }
        return true
    }

    /** Unplugged, or out of time: it goes on the next time the phone is charging. */
    override fun onStopJob(params: JobParameters): Boolean {
        turn?.cancel()
        return true
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
