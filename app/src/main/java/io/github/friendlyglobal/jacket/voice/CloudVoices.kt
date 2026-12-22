package io.github.friendlyglobal.jacket.voice

import android.content.Context
import android.util.Log
import androidx.core.content.edit
import io.github.friendlyglobal.jacket.data.KeystoreSeal
import io.github.friendlyglobal.jacket.data.PasswordSeal
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.time.YearMonth
import java.util.Locale
import java.util.concurrent.Executors

/** The cloud voices' place among the packs of voices, and in the settings ("google/Aoede"). */
const val CLOUD_PACK = "google"

/**
 * Google's cloud voices, spoken with a key the listener gives.
 *
 * Off until they do, and only ever used for a voice they have picked by name: Jacket never
 * chooses one itself, whatever the book's language, since each sentence is sent to Google and
 * may be paid for. When one can't speak (no connection, a key Google no longer takes, the free
 * characters used up), it is put aside for a while and a voice on the phone reads on.
 *
 * The key is kept on this phone alone, sealed as a PDF's password is (see PdfPasswords.kt): not
 * in the library, so in no backup and on no other device. What has been spoken is counted here,
 * a month at a time, since Google doesn't tell a key how much it has used.
 */
internal class CloudVoices(
    context: Context,
    private val seal: PasswordSeal = KeystoreSeal,
    private val scope: CoroutineScope = MainScope(),
    /** Told when the voices come within reach, or out of it. */
    private val changed: () -> Unit,
) {
    data class State(
        /** The voices, once a key has been given. */
        val pack: VoicePack? = null,
        /** The key's last few characters, to know it by. */
        val keyEnd: String = "",
        /** Characters sent this month, from this phone. */
        val used: Long = 0L,
        /** Stop when the month's free characters are used up, and read on with a voice on the phone. */
        val stopAtFree: Boolean = true,
        /** Why it can't speak just now; null while it can. */
        val problem: CloudProblem.Kind? = null,
    ) {
        val hasKey: Boolean get() = pack != null

        /** It can speak now, as far as anyone knows. */
        val up: Boolean get() = pack != null && problem == null

        val overFree: Boolean get() = used >= FREE_CHARACTERS
    }

    // (In preferences of their own, which neither Android's backup nor a move to another phone carries: see data_extraction_rules.xml.)
    private val prefs = context.getSharedPreferences("cloud_voice", Context.MODE_PRIVATE)
    private var names: List<CloudVoiceName> = readNames()
    private val _state = MutableStateFlow(readState())
    val state: StateFlow<State> = _state.asStateFlow()

    private var back: Job? = null

    /** One question to Google at a time, in order. */
    private val executor by lazy { Executors.newSingleThreadExecutor { Thread(it, "jacket-cloud-voice").apply { isDaemon = true } } }

    private fun readState(): State {
        val key = if (names.isEmpty()) null else key()
        // A key that can't be opened any more (a restored phone) is no key: it is asked for again.
        if (key == null) return State(stopAtFree = prefs.getBoolean(STOP, true))
        val used = usedNow()
        val stop = prefs.getBoolean(STOP, true)
        return State(packOf(names), key.takeLast(KEY_END), used, stop, CloudProblem.Kind.LIMIT.takeIf { stop && used >= FREE_CHARACTERS })
    }

    private fun key(): String? = prefs.getString(KEY, null)?.let(seal::open)

    private fun readNames(): List<CloudVoiceName> = runCatching {
        val all = JSONArray(prefs.getString(NAMES, null) ?: return emptyList())
        (0 until all.length()).mapNotNull { i -> all.getJSONObject(i).let { CloudVoiceName.parse(it.getString("name"), it.optString("gender")) } }
    }.getOrDefault(emptyList())

    /**
     * Takes [key]: asks Google which voices it can speak with, and keeps it if there are any. That
     * asks nothing that is paid for. Null when it worked; otherwise what was wrong.
     */
    internal suspend fun use(key: String): CloudProblem.Kind? {
        val said = key.trim()
        if (said.isEmpty() || said.any { it.code !in 33..126 }) return CloudProblem.Kind.KEY
        val found = try {
            withContext(Dispatchers.IO) { CloudSpeech.voices(said) }
        } catch (e: CloudProblem) {
            Log.w(TAG, "Google wouldn't take the key: ${e.kind}")
            return e.kind
        }
        if (found.isEmpty()) return CloudProblem.Kind.NOT_ALLOWED
        // (A phone whose keystore fails can't keep it safe, so it isn't kept at all.)
        val sealed = withContext(Dispatchers.IO) { seal.seal(said) } ?: return CloudProblem.Kind.REFUSED
        prefs.edit {
            putString(KEY, sealed)
            putString(NAMES, JSONArray(found.map { JSONObject().put("name", it.whole).put("gender", it.gender?.name.orEmpty()) }).toString())
        }
        names = found
        back?.cancel()
        _state.value = readState()
        changed()
        return null
    }

    /** Forgets the key, and with it the voices. */
    fun forget() {
        back?.cancel()
        prefs.edit { remove(KEY); remove(NAMES) }
        names = emptyList()
        _state.value = readState()
        changed()
    }

    fun stopAtFree(stop: Boolean) {
        prefs.edit { putBoolean(STOP, stop) }
        _state.value = readState()
        changed()
    }

    /** What speaks as [voice]; null if it can't just now. */
    internal fun source(voice: PackVoice): ClipSource? {
        val key = key() ?: return null
        val pack = _state.value.takeIf { it.up }?.pack ?: return null
        return CloudSource(this, key, pack, voice)
    }

    /** The voice called [name] as Google has it in [language] (a tag, or only a language): the region asked for if it has it, else where most who speak it are. */
    internal fun nameFor(name: String, language: String): CloudVoiceName? = pickCloudVoice(names, name, language)

    internal fun run(work: () -> Unit) = executor.execute(work)

    /** Whether [characters] more may be sent. */
    internal fun allows(characters: Int): Boolean = !prefs.getBoolean(STOP, true) || usedNow() + characters <= FREE_CHARACTERS

    /** [characters] have been sent. */
    @Synchronized
    internal fun sent(characters: Int) {
        val used = usedNow() + characters
        prefs.edit { putString(MONTH, month()); putLong(USED, used) }
        scope.launch { _state.value = _state.value.copy(used = used) }
    }

    /**
     * It couldn't speak, because of [problem]: a voice on the phone takes over (see ReadAloud).
     * What may pass by itself is tried again a while later; the rest waits for the listener.
     */
    fun failed(problem: CloudProblem) {
        Log.w(TAG, "The cloud voice stopped: ${problem.kind} (${problem.message})")
        scope.launch {
            _state.value = _state.value.copy(problem = problem.kind)
            changed()
            back?.cancel()
            if (!problem.kind.mayPass) return@launch
            back = launch {
                delay(TRY_AGAIN_MS)
                tryAgain()
            }
        }
    }

    /** Lets it speak again: some time has gone by, or the listener has asked. */
    fun tryAgain() {
        back?.cancel()
        _state.value = readState()
        changed()
    }

    private fun month(): String = YearMonth.now().toString()

    private fun usedNow(): Long = if (prefs.getString(MONTH, null) == month()) prefs.getLong(USED, 0L) else 0L

    companion object {
        private const val TAG = "JacketVoice"

        /** What Google gives away of these voices each month, in characters (seen in December 2026). */
        const val FREE_CHARACTERS = 1_000_000L

        /** After a lost connection, this long before the cloud voice is tried again. */
        private const val TRY_AGAIN_MS = 5 * 60_000L
        private const val KEY_END = 4

        private const val KEY = "key"
        private const val NAMES = "voices"
        private const val STOP = "stop_at_free"
        private const val MONTH = "month"
        private const val USED = "used"

        /** The voices as a pack: each name once, whatever the languages it speaks. */
        internal fun packOf(names: List<CloudVoiceName>): VoicePack = VoicePack(
            id = CLOUD_PACK,
            name = "Google Chirp 3: HD",
            files = emptyMap(),
            languages = names.map { languageKey(it.tag) }.distinct().sorted(),
            voices = names.distinctBy { it.name }.sortedWith(compareBy({ it.gender ?: VoiceGender.MALE }, { it.name }))
                .map { PackVoice(id = it.name, name = it.name, speaker = 0, gender = it.gender) },
            license = PackLicense("Google Cloud"),
            engine = ENGINE_CLOUD,
        )

        internal fun pickCloudVoice(names: List<CloudVoiceName>, name: String, language: String, phone: Locale = Locale.getDefault()): CloudVoiceName? {
            val key = languageKey(language)
            val speaking = names.filter { it.name == name && languageKey(it.tag) == key }
            val region = regionOf(accentFor(language, phone)).ifEmpty { COMMON_REGION[key].orEmpty() }
            return speaking.firstOrNull { regionOf(it.tag).equals(region, ignoreCase = true) }
                ?: speaking.firstOrNull { regionOf(it.tag) == COMMON_REGION[key] }
                ?: speaking.firstOrNull()
        }

        /** Where most who speak a language Google has several accents of are. */
        private val COMMON_REGION = mapOf("en" to "US", "es" to "US", "fr" to "FR", "pt" to "BR", "nl" to "NL", "de" to "DE")
    }
}

/** Speech from Google, a piece at a time. */
internal class CloudSource(private val cloud: CloudVoices, private val key: String, private val pack: VoicePack, private val spoken: PackVoice) : ClipSource {
    override val voice = VoiceRef(pack.id, spoken.id)
    override val sampleRate = CloudSpeech.SAMPLE_RATE
    override val onPhone get() = false

    // Paid for once: kept, and at the voice's own pace, so that a change of pace doesn't pay for it again.
    override val keeps get() = true
    override fun madeAt(speed: Float): Float = 1f

    // A sentence that didn't arrive isn't passed over: a voice on the phone reads it.
    override val patience get() = 1

    override fun run(work: () -> Unit) = cloud.run(work)

    override fun make(text: String, language: String, speed: Float, steps: Int, cancelled: () -> Boolean): Clip? {
        val said = forTheVoice(text)
        // Nothing to say (a row of asterisks): a moment of quiet, and nothing sent.
        if (said.none { it.isLetterOrDigit() }) return Clip(text, ShortArray(sampleRate / 10), sampleRate, 1f, emptyList(), synthMillis = 1L)
        val started = System.nanoTime()
        val pcm = fetch(said, language, cancelled) ?: return null
        val trimmed = SpeechTiming.trim(FloatArray(pcm.size) { pcm[it] / 32768f }, sampleRate)
        val timed = SpeechTiming.time(text, SpeechTiming.words(text, localeOf(language)), trimmed, sampleRate, 1f)
        return Clip(text, trimmed, sampleRate, 1f, timed, ((System.nanoTime() - started) / 1_000_000).coerceAtLeast(1L))
    }

    private fun fetch(text: String, language: String, cancelled: () -> Boolean): ShortArray? {
        try {
            val name = cloud.nameFor(spoken.id, language) ?: throw CloudProblem(CloudProblem.Kind.REFUSED, "${spoken.id} doesn't speak $language")
            if (text.toByteArray(Charsets.UTF_8).size > CloudSpeech.MOST_BYTES) throw CloudProblem(CloudProblem.Kind.REFUSED, "Too long a piece")
            var tries = 0
            while (true) {
                if (cancelled()) return null
                if (!cloud.allows(text.length)) throw CloudProblem(CloudProblem.Kind.LIMIT, "This month's free characters are used up")
                try {
                    return CloudSpeech.speak(key, name, text).also { cloud.sent(text.length) }
                } catch (e: CloudProblem) {
                    // A dropped connection on the way is mostly back a moment later, and there is speech in hand meanwhile.
                    if (!e.passing || ++tries >= MOST_TRIES) throw e
                    Thread.sleep(PAUSE_MS * tries)
                }
            }
        } catch (e: CloudProblem) {
            if (!cancelled()) cloud.failed(e)
            return null
        }
    }

    private companion object {
        const val MOST_TRIES = 3
        const val PAUSE_MS = 1_200L
    }
}
