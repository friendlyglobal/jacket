package io.github.friendlyglobal.jacket.voice

import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.URL
import java.util.Base64
import java.util.Locale
import javax.net.ssl.HttpsURLConnection

/**
 * With [VoiceDownload], the only code in Jacket that uses the internet: a test (NetworkUseTest)
 * fails the build if any other source file opens a connection.
 *
 * It speaks with Google's cloud voices (Cloud Text-to-Speech, "Chirp 3: HD"), for a listener who
 * has turned that on and given a key of their own; nobody else's phone ever runs it. To one
 * place, over HTTPS, it sends:
 * - to know which voices there are, the key ([voices]);
 * - to have a sentence read, the key, the sentence, and which voice is to read it ([speak]).
 *
 * Nothing says who is asking, or which book it is: no title, no account of Jacket's, no
 * identifier, and a plain "Jacket" in place of the user agent Android would send, which names the
 * phone's model. Google does know whose key it is, and sees the phone's IP address.
 */
internal object CloudSpeech {
    const val HOST = "texttospeech.googleapis.com"

    /** The rate the voices are made at. */
    const val SAMPLE_RATE = 24_000

    /** Google takes 5,000 bytes of text at a time: a piece of a sentence is far from that (see [SpeechPieces]). */
    const val MOST_BYTES = 5_000

    private const val CONNECT_MS = 10_000
    private const val READ_MS = 25_000

    /** An answer is a few seconds of sound, or a list of voices: nothing like this long. */
    private const val MOST_ANSWER_BYTES = 24 * 1024 * 1024

    /** The voices [key] can speak with. Throws [CloudProblem] if Google won't say. */
    fun voices(key: String): List<CloudVoiceName> = readVoices(ask("GET", "/v1/voices", key, body = null))

    /** [text] read by [voice]: 16-bit samples at [SAMPLE_RATE]. Throws [CloudProblem] if it can't be had. */
    fun speak(key: String, voice: CloudVoiceName, text: String): ShortArray = readSpeech(ask("POST", "/v1/text:synthesize", key, speechRequest(voice, text)))

    private fun ask(method: String, path: String, key: String, body: String?): String {
        val connection = try {
            URL("https", HOST, path).openConnection() as HttpsURLConnection
        } catch (e: IOException) {
            throw CloudProblem(CloudProblem.Kind.UNREACHABLE, e.message)
        }
        try {
            // The key goes to this address and to no other: a redirect isn't followed.
            connection.instanceFollowRedirects = false
            connection.requestMethod = method
            connection.useCaches = false
            connection.connectTimeout = CONNECT_MS
            connection.readTimeout = READ_MS
            connection.setRequestProperty("User-Agent", "Jacket")
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("X-Goog-Api-Key", key)
            if (body != null) {
                val bytes = body.toByteArray(Charsets.UTF_8)
                connection.doOutput = true
                connection.setFixedLengthStreamingMode(bytes.size)
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                connection.outputStream.use { it.write(bytes) }
            }
            val code = connection.responseCode
            if (code == 200) return text(connection.inputStream)
            throw problemOf(code, runCatching { connection.errorStream?.let(::text) }.getOrNull())
        } catch (e: IOException) {
            throw e as? CloudProblem ?: CloudProblem(CloudProblem.Kind.UNREACHABLE, e.message)
        } finally {
            connection.disconnect()
        }
    }

    private fun text(stream: InputStream): String = stream.use { input ->
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(1 shl 14)
        while (true) {
            val n = input.read(buffer)
            if (n < 0) break
            if (out.size() + n > MOST_ANSWER_BYTES) throw IOException("The answer is too long")
            out.write(buffer, 0, n)
        }
        out.toString("UTF-8")
    }

    internal fun speechRequest(voice: CloudVoiceName, text: String): String = JSONObject()
        .put("input", JSONObject().put("text", text))
        .put("voice", JSONObject().put("languageCode", voice.tag).put("name", voice.whole))
        .put("audioConfig", JSONObject().put("audioEncoding", "LINEAR16").put("sampleRateHertz", SAMPLE_RATE))
        .toString()

    /** The samples in Google's answer: a WAV file, in base 64. */
    internal fun readSpeech(answer: String): ShortArray {
        val audio = runCatching { Base64.getDecoder().decode(JSONObject(answer).getString("audioContent")) }.getOrNull()
        return audio?.let(::samplesOf) ?: throw CloudProblem(CloudProblem.Kind.REFUSED, "The answer isn't speech")
    }

    /** The samples of a WAV file of one 16-bit channel at [SAMPLE_RATE]; null if it is anything else. */
    internal fun samplesOf(wav: ByteArray): ShortArray? {
        fun int(at: Int) = (0..3).fold(0) { sum, i -> sum or ((wav[at + i].toInt() and 0xFF) shl (8 * i)) }
        fun short(at: Int) = ((wav[at].toInt() and 0xFF) or (wav[at + 1].toInt() shl 8)).toShort()
        fun tag(at: Int) = String(wav, at, 4, Charsets.US_ASCII)
        if (wav.size < 12 || tag(0) != "RIFF" || tag(8) != "WAVE") return null
        var at = 12
        var known = false
        while (at + 8 <= wav.size) {
            val name = tag(at)
            val length = int(at + 4)
            val from = at + 8
            when (name) {
                "fmt " -> {
                    if (length < 16 || from + 16 > wav.size) return null
                    // Plain samples (1), one channel, 16 bits each.
                    if (short(from).toInt() != 1 || short(from + 2).toInt() != 1 || int(from + 4) != SAMPLE_RATE || short(from + 14).toInt() != 16) return null
                    known = true
                }
                "data" -> {
                    if (!known) return null
                    // (Sent as it is made, its length can be left unsaid: then it is all that follows.)
                    val bytes = if (length < 0 || length > wav.size - from) wav.size - from else length
                    return ShortArray(bytes / 2) { short(from + 2 * it) }
                }
            }
            if (length < 0) return null
            at = from + length + (length and 1)
        }
        return null
    }

    internal fun readVoices(answer: String): List<CloudVoiceName> {
        val all = runCatching { JSONObject(answer).optJSONArray("voices") ?: JSONArray() }.getOrNull()
            ?: throw CloudProblem(CloudProblem.Kind.REFUSED, "The answer isn't a list of voices")
        return (0 until all.length()).mapNotNull { i ->
            val voice = all.optJSONObject(i) ?: return@mapNotNull null
            CloudVoiceName.parse(voice.optString("name"), voice.optString("ssmlGender"))
        }
    }

    /** What an answer that isn't 200 means for the listener. */
    internal fun problemOf(code: Int, answer: String?): CloudProblem {
        val error = runCatching { JSONObject(answer.orEmpty()).optJSONObject("error") }.getOrNull()
        val details = error?.optJSONArray("details")
        val reasons = details?.let { (0 until it.length()).mapNotNull { i -> it.optJSONObject(i)?.optString("reason")?.takeIf(String::isNotEmpty) } }.orEmpty()
        val kind = when {
            "API_KEY_INVALID" in reasons || code == 401 -> CloudProblem.Kind.KEY
            // The key is real, but its project hasn't turned this on, has no billing, or the key isn't allowed it.
            code == 403 -> CloudProblem.Kind.NOT_ALLOWED
            code == 429 -> CloudProblem.Kind.QUOTA
            code >= 500 -> CloudProblem.Kind.UNREACHABLE
            else -> CloudProblem.Kind.REFUSED
        }
        return CloudProblem(kind, error?.optString("message")?.takeIf { it.isNotBlank() } ?: "Google answered $code")
    }
}

/** Why a cloud voice can't speak just now. [message] is Google's own, in English, for the log. */
internal class CloudProblem(val kind: Kind, message: String?) : IOException(message) {
    enum class Kind {
        /** No connection, or Google out of reach. */
        UNREACHABLE,

        /** Google doesn't know the key. */
        KEY,

        /** Google knows the key, and it may not be used for this. */
        NOT_ALLOWED,

        /** The account has used up what it may for now. */
        QUOTA,

        /** Google wouldn't read this text. */
        REFUSED,

        /** This month's free characters are used up, and the listener asked for it to stop there. */
        LIMIT;

        /** It may well be over in a few minutes, with nobody doing anything about it. */
        val mayPass: Boolean get() = this == UNREACHABLE || this == QUOTA || this == REFUSED
    }

    /** Asking again in a moment may well do. */
    val passing: Boolean get() = kind == Kind.UNREACHABLE || kind == Kind.QUOTA
}

/** One of Google's voices: "pt-BR-Chirp3-HD-Aoede" is [name] "Aoede" speaking [tag] "pt-BR". */
internal data class CloudVoiceName(val tag: String, val name: String, val gender: VoiceGender?) {
    val whole: String get() = "$tag$FAMILY$name"

    companion object {
        /** The family of voices Jacket speaks with. Google has older ones, and others that cost a good deal more. */
        const val FAMILY = "-Chirp3-HD-"
        private val FORM = Regex("([a-z]{2,3}-[A-Za-z0-9]{2,8})$FAMILY([A-Za-z]{2,40})")

        /** Null for a voice of another family. */
        fun parse(whole: String, gender: String): CloudVoiceName? {
            val (tag, name) = FORM.matchEntire(whole)?.destructured ?: return null
            return CloudVoiceName(
                tag, name,
                when (gender.uppercase(Locale.ROOT)) {
                    "FEMALE" -> VoiceGender.FEMALE
                    "MALE" -> VoiceGender.MALE
                    else -> null
                },
            )
        }
    }
}
