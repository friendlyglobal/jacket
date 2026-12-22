package io.github.friendlyglobal.jacket.voice

import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * How long the voice stays quiet after a piece of text before it goes on.
 *
 * A voice that waits the same moment after every sentence sounds like a machine, however good its
 * sound is. Someone reading a book aloud doesn't: they trail off after "…", let a question hang,
 * move on quickly from "Yes.", take a proper breath after a long sentence, and a longer one after
 * a chapter's title. The model makes the pauses inside a sentence; the ones between them are made
 * here, from how the text itself is written.
 */
internal object Breath {
    /** Where a long sentence was cut in two for the voice: hardly a breath at all. */
    private const val COMMA_MS = 130f
    private const val HALF_STOP_MS = 220f

    private const val SENTENCE_MS = 400f
    private const val QUESTION_MS = 470f
    private const val TRAILING_MS = 580f
    private const val COLON_MS = 330f

    /** What the end of a paragraph adds to the breath its last sentence takes. */
    private const val PARAGRAPH_MS = 300f

    /** One line of talk after another: people answer each other faster than paragraphs follow. */
    private const val REPLY_MS = 110f

    /** After a title, which ends in no mark at all. */
    private const val TITLE_MS = 950f

    /** A title is no longer than this: anything longer that ends in nothing is a paragraph someone forgot to close. */
    private const val LONGEST_TITLE = 90

    /** "Yes." needs less of a breath after it, and half a page without a full stop needs more. */
    private const val SHORT = 24
    private const val LONG = 180
    private const val SHORT_SHARE = 0.8f
    private const val LONG_SHARE = 1.2f

    /** What may come after the mark that ends a sentence and still belong to it. */
    private const val CLOSERS = "\"'”’»›)]}*_ \u00A0\u202F\n\t」』）"

    /** How a line of talk begins: a dash or a quotation mark. */
    private const val SPEECH = "—–―-\"“„«‹「『"

    /** After [piece], a part of a sentence that goes on: at normal pace, in milliseconds. */
    fun within(piece: String): Int = when (markOf(piece)) {
        ';', ':', '—', '–', '；', '：' -> HALF_STOP_MS
        else -> COMMA_MS
    }.roundToInt()

    /**
     * After [sentence], at normal pace, in milliseconds. [endsParagraph] if it is the last of its
     * paragraph; [next] is the sentence that follows, if that is known.
     */
    fun after(sentence: String, endsParagraph: Boolean, next: String? = null): Int {
        val said = sentence.trim()
        val mark = markOf(said)
        if (endsParagraph && mark == null && said.length <= LONGEST_TITLE) return TITLE_MS.roundToInt()
        val breath = when (mark) {
            '?', '!', '？', '！' -> QUESTION_MS
            '…' -> TRAILING_MS
            ':', '：' -> COLON_MS
            else -> SENTENCE_MS
        } * when {
            said.length < SHORT -> SHORT_SHARE
            said.length > LONG -> LONG_SHARE
            else -> 1f
        }
        val more = when {
            !endsParagraph -> 0f
            // What was announced follows at once: 'She said:' and then what she said.
            mark == ':' || mark == '：' -> REPLY_MS
            isTalk(said) && next != null && isTalk(next) -> REPLY_MS
            else -> PARAGRAPH_MS
        }
        return (breath + more).roundToInt()
    }

    /** [ms] at the voice's normal pace, for a voice reading at [speed]: a brisker one breathes shorter, though not in full proportion. */
    fun at(ms: Int, speed: Float): Float = ms / speed.pow(0.6f)

    /** The mark [text] ends in, whatever quotation marks close after it; null if it ends in a letter or a number. "..." is "…". */
    private fun markOf(text: String): Char? {
        val end = text.indexOfLast { it !in CLOSERS }
        if (end < 0) return null
        val last = text[end]
        if (last.isLetterOrDigit()) return null
        if (last == '.' && end >= 2 && text[end - 1] == '.' && text[end - 2] == '.') return '…'
        return last
    }

    private fun isTalk(text: String): Boolean = text.firstOrNull { !it.isWhitespace() }?.let { it in SPEECH } == true
}
