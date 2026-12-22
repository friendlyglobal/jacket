package io.github.friendlyglobal.jacket.voice

import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import java.util.Locale
import kotlin.math.roundToInt

/*
 * Speech kept on the phone: sentences made before anyone asked for them (while the phone was
 * charging: see PrepareSpeech.kt), and those a cloud voice was paid for (see CloudSpeech.kt).
 *
 * A book's are in a folder of their own, a file for each piece of text, under a name made from
 * everything that shapes its sound: the voice, the language, the pace and the words. So a voice
 * finds what was made for it by asking for the very thing it is about to say, and anything that
 * changes (another voice, a word said another way) simply isn't there and is made afresh.
 *
 * It is all under the app's "no backup" storage, and goes when its book does. It is limited in
 * size: past that, what was heard already goes first, then the oldest.
 */

/** What makes a piece of speech what it is. */
internal data class SpeechKey(val voice: VoiceRef, val language: String, val speed: Float, val text: String) {
    /** The name it is kept under. */
    val name: String by lazy {
        val pace = (speed * 100).roundToInt()
        val whole = "$voice\u0000$language\u0000$pace\u0000$text"
        MessageDigest.getInstance("SHA-256").digest(whole.toByteArray(Charsets.UTF_8))
            .take(16).joinToString("") { String.format(Locale.ROOT, "%02x", it.toInt() and 0xFF) }
    }
}

/** All the speech kept in [root], [most] bytes of it at the most. Safe to use from any thread. */
internal class SpeechShelves(private val root: File, private val most: Long) {
    /** The speech of the book [bookId]. Looks at what there is: not for the main thread. */
    fun of(bookId: String): SpeechShelf = SpeechShelf(File(root, folderOf(bookId))) { tidy() }

    /** Lets go of the speech of every book but [bookIds]. */
    fun keepOnly(bookIds: Collection<String>) {
        val kept = bookIds.mapTo(HashSet(), ::folderOf)
        root.listFiles()?.filter { it.name !in kept }?.forEach { it.deleteRecursively() }
    }

    fun clear() {
        root.deleteRecursively()
    }

    fun bytes(): Long = files().sumOf { it.length() }

    /** Brings it back under its size: what has been heard first, then the oldest. */
    @Synchronized
    private fun tidy() {
        val files = files()
        var bytes = files.sumOf { it.length() }
        if (bytes <= most) return
        // (Heard, a file is dated to the beginning of time: see [SpeechShelf.heard].)
        for (file in files.sortedBy { it.lastModified() }) {
            // A little under, so that it isn't done again for every sentence.
            if (bytes <= most - most / 20) break
            val length = file.length()
            if (file.delete()) bytes -= length
        }
    }

    private fun files(): List<File> = root.listFiles()?.flatMap { it.listFiles()?.toList().orEmpty() }?.filter { it.isFile }.orEmpty()

    /** A book's id is Jacket's own, but it is not for the file system to trust. */
    private fun folderOf(bookId: String): String = bookId.map { if (it.isLetterOrDigit() || it == '-') it else '_' }.joinToString("").take(80).ifEmpty { "_" }
}

/** One book's speech. What there is of it is known by name from the start, so asking costs nothing. */
internal class SpeechShelf(private val folder: File, private val added: () -> Unit = {}) {
    private val names: MutableSet<String> = folder.list()?.filterTo(HashSet()) { !it.endsWith(PART) } ?: HashSet()

    operator fun contains(key: SpeechKey): Boolean = synchronized(names) { key.name in names }

    /** The speech kept as [key]; null if there is none, or it can't be read (it is then forgotten). */
    fun get(key: SpeechKey): Clip? {
        if (key !in this) return null
        val file = File(folder, key.name)
        return runCatching { file.inputStream().use { SpeechFile.read(it, key.text) } }.getOrElse {
            file.delete()
            synchronized(names) { names -= key.name }
            null
        }
    }

    /** Keeps [clip] as [key]; does nothing if there is no room for it on the phone. */
    fun put(key: SpeechKey, clip: Clip): Boolean = runCatching {
        folder.mkdirs()
        // Whole or not at all.
        val part = File(folder, key.name + PART)
        try {
            part.outputStream().use { SpeechFile.write(it, clip) }
            if (!part.renameTo(File(folder, key.name))) throw IOException("Couldn't keep it")
        } finally {
            part.delete()
        }
        synchronized(names) { names += key.name }
        added()
    }.isSuccess

    /** [key] has been heard: it is the first to go when room is needed. */
    fun heard(key: SpeechKey) {
        if (key in this) File(folder, key.name).setLastModified(HEARD)
    }

    /** Lets go of all that has been heard. */
    fun dropHeard() {
        folder.listFiles()?.filter { it.lastModified() <= HEARD }?.forEach { file -> if (file.delete()) synchronized(names) { names -= file.name } }
    }

    private companion object {
        const val PART = ".part"

        /** A second past the beginning of time: a date of zero is one some file systems won't take. */
        const val HEARD = 1_000L
    }
}

/**
 * How speech is written to a file: its pace and rate, where its words are, and its sound as IMA
 * ADPCM, which holds each sample in four bits instead of sixteen. That is a quarter of the size
 * (some 80 MB an hour) for speech that can't be told from the original by ear, and costs next to
 * nothing to unpack: this is for sparing the battery, after all.
 */
internal object SpeechFile {
    private const val MAGIC = 0x4A53504B // "JSPK"
    private const val VERSION = 1

    /** A sentence is seconds long. Longer than ten minutes, the file is damaged. */
    private const val MOST_SAMPLES = 48_000 * 600
    private const val MOST_WORDS = 20_000

    fun write(stream: java.io.OutputStream, clip: Clip) {
        val out = DataOutputStream(BufferedOutputStream(stream))
        out.writeInt(MAGIC)
        out.writeByte(VERSION)
        out.writeInt(clip.sampleRate)
        out.writeFloat(clip.speed)
        out.writeInt(clip.text.hashCode())
        out.writeInt(clip.words.size)
        for (word in clip.words) {
            out.writeInt(word.start)
            out.writeInt(word.end)
            out.writeInt(word.frame)
        }
        out.writeInt(clip.pcm.size)
        out.write(Adpcm.pack(clip.pcm))
        out.flush()
    }

    fun read(stream: java.io.InputStream, text: String): Clip {
        val input = DataInputStream(BufferedInputStream(stream))
        if (input.readInt() != MAGIC || input.readByte().toInt() != VERSION) throw IOException("Not speech of Jacket's")
        val rate = input.readInt()
        val speed = input.readFloat()
        if (input.readInt() != text.hashCode()) throw IOException("Speech of another text")
        val words = input.readInt()
        if (rate !in 8_000..96_000 || speed <= 0f || words !in 0..MOST_WORDS) throw IOException("Damaged")
        val timed = List(words) { SpokenWord(input.readInt(), input.readInt(), input.readInt()) }
        val samples = input.readInt()
        if (samples !in 0..MOST_SAMPLES) throw IOException("Damaged")
        val packed = ByteArray(Adpcm.sizeOf(samples))
        input.readFully(packed)
        return Clip(text, Adpcm.unpack(packed, samples), rate, speed, timed, synthMillis = 0L)
    }
}

/** IMA ADPCM: each sample is told as how far it is from the one before, in steps that grow and shrink with the sound. */
internal object Adpcm {
    private val steps = intArrayOf(
        7, 8, 9, 10, 11, 12, 13, 14, 16, 17, 19, 21, 23, 25, 28, 31, 34, 37, 41, 45, 50, 55, 60, 66, 73, 80, 88, 97, 107, 118, 130, 143, 157, 173,
        190, 209, 230, 253, 279, 307, 337, 371, 408, 449, 494, 544, 598, 658, 724, 796, 876, 963, 1060, 1166, 1282, 1411, 1552, 1707, 1878, 2066,
        2272, 2499, 2749, 3024, 3327, 3660, 4026, 4428, 4871, 5358, 5894, 6484, 7132, 7845, 8630, 9493, 10442, 11487, 12635, 13899, 15289, 16818,
        18500, 20350, 22385, 24623, 27086, 29794, 32767,
    )
    private val moves = intArrayOf(-1, -1, -1, -1, 2, 4, 6, 8)

    fun sizeOf(samples: Int): Int = (samples + 1) / 2

    fun pack(pcm: ShortArray): ByteArray {
        val out = ByteArray(sizeOf(pcm.size))
        var at = 0
        var index = 0
        for (i in pcm.indices) {
            val step = steps[index]
            var off = pcm[i] - at
            var code = 0
            if (off < 0) { code = 8; off = -off }
            if (off >= step) { code = code or 4; off -= step }
            if (off >= step shr 1) { code = code or 2; off -= step shr 1 }
            if (off >= step shr 2) code = code or 1
            at = next(at, code, step)
            index = (index + moves[code and 7]).coerceIn(0, steps.lastIndex)
            out[i shr 1] = if (i and 1 == 0) code.toByte() else (out[i shr 1].toInt() or (code shl 4)).toByte()
        }
        return out
    }

    fun unpack(packed: ByteArray, samples: Int): ShortArray {
        val out = ShortArray(samples)
        var at = 0
        var index = 0
        for (i in 0 until samples) {
            val pair = packed[i shr 1].toInt()
            val code = (if (i and 1 == 0) pair else pair shr 4) and 0xF
            at = next(at, code, steps[index])
            index = (index + moves[code and 7]).coerceIn(0, steps.lastIndex)
            out[i] = at.toShort()
        }
        return out
    }

    private fun next(at: Int, code: Int, step: Int): Int {
        var by = step shr 3
        if (code and 4 != 0) by += step
        if (code and 2 != 0) by += step shr 1
        if (code and 1 != 0) by += step shr 2
        return (if (code and 8 != 0) at - by else at + by).coerceIn(-32768, 32767)
    }
}
