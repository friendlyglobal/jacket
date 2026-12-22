package io.github.friendlyglobal.jacket.voice

import android.os.SystemClock

/**
 * Where a natural voice's sound comes from: a model on the phone ([ModelSource]), or a cloud
 * voice the listener pays for with a key of their own ([CloudSource]). [NaturalSpeech] speaks
 * with either, and does the rest the same: working ahead, playing without gaps, telling the words.
 */
internal interface ClipSource {
    val voice: VoiceRef
    val sampleRate: Int

    /** It is made on this phone, whose pace and warmth then matter (see [QualityGuard]). */
    val onPhone: Boolean

    /** The processor cores it runs on, for the log. */
    val threads: Int get() = 0

    /** What it makes is kept for the next time (it was paid for), rather than thrown away once heard. */
    val keeps: Boolean get() = false

    /** How many pieces in a row may fail before it is given up on. Those before that are passed over. */
    val patience: Int get() = 3

    /** The pace speech is made at for a listener who reads at [speed]: the same, or its own, to be stretched as it plays. */
    fun madeAt(speed: Float): Float = speed

    /** Runs [work] on the thread sound is made on. */
    fun run(work: () -> Unit)

    /** Makes [text] into sound; null if it can't, or if it was [cancelled] on the way. On its own thread (see [run]). */
    fun make(text: String, language: String, speed: Float, steps: Int, cancelled: () -> Boolean): Clip?

    /** It couldn't keep up on the calm few cores (see [ModelHost]). */
    val behind: Boolean get() = false

    fun wouldEase(warm: Boolean, behind: Boolean): Boolean = false

    fun ease(warm: Boolean, behind: Boolean) {}

    /** The last one using it has gone. */
    fun close() {}
}

/** Line breaks and runs of spaces mean nothing to a voice. */
internal fun forTheVoice(text: String): String = text.replace(WHITESPACE, " ").trim()

private val WHITESPACE = Regex("\\s+")

/** A voice made on the phone. */
internal class ModelSource(private val host: ModelHost, private val model: NaturalModel, override val voice: VoiceRef, private val speaker: Int) : ClipSource {
    override val sampleRate: Int get() = model.sampleRate
    override val onPhone get() = true
    override val threads: Int get() = model.threads
    override val behind: Boolean get() = host.isBehind(model)

    override fun run(work: () -> Unit) = host.run(work)

    override fun make(text: String, language: String, speed: Float, steps: Int, cancelled: () -> Boolean): Clip? {
        val started = SystemClock.elapsedRealtime()
        val samples = model.synthesize(forTheVoice(text), speaker, language, speed, steps, cancelled = cancelled) ?: return null
        val pcm = SpeechTiming.trim(samples, sampleRate)
        val words = SpeechTiming.words(text, localeOf(language))
        val timed = SpeechTiming.time(text, words, pcm, sampleRate, speed)
        // (Never 0, which is what speech that was made beforehand says.)
        return Clip(text, pcm, sampleRate, speed, timed, (SystemClock.elapsedRealtime() - started).coerceAtLeast(1L))
    }

    override fun wouldEase(warm: Boolean, behind: Boolean): Boolean = host.wouldEase(model, warm, behind)

    override fun ease(warm: Boolean, behind: Boolean) = host.ease(model, warm, behind)

    override fun close() = host.release(model)
}
