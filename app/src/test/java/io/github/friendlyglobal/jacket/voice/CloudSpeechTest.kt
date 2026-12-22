package io.github.friendlyglobal.jacket.voice

import io.github.friendlyglobal.jacket.voice.CloudVoices.Companion.packOf
import io.github.friendlyglobal.jacket.voice.CloudVoices.Companion.pickCloudVoice
import org.json.JSONObject
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.util.Base64
import java.util.Locale

class CloudSpeechTest {
    private val brazil = Locale.forLanguageTag("pt-BR")

    private fun bytes(value: Int, count: Int) = ByteArray(count) { (value shr (8 * it)).toByte() }

    /** A WAV file as Google sends one. */
    private fun wav(samples: ShortArray, rate: Int = CloudSpeech.SAMPLE_RATE, channels: Int = 1, extra: Boolean = false, length: Int? = null): ByteArray {
        val out = ByteArrayOutputStream()
        out.write("RIFF".toByteArray()); out.write(bytes(36 + samples.size * 2, 4)); out.write("WAVE".toByteArray())
        out.write("fmt ".toByteArray()); out.write(bytes(16, 4)); out.write(bytes(1, 2)); out.write(bytes(channels, 2))
        out.write(bytes(rate, 4)); out.write(bytes(rate * 2, 4)); out.write(bytes(2, 2)); out.write(bytes(16, 2))
        if (extra) { out.write("LIST".toByteArray()); out.write(bytes(3, 4)); out.write(byteArrayOf(1, 2, 3, 0)) }
        out.write("data".toByteArray()); out.write(bytes(length ?: (samples.size * 2), 4))
        samples.forEach { out.write(bytes(it.toInt(), 2)) }
        return out.toByteArray()
    }

    @Test
    fun aSentenceIsAskedForByItsVoiceAndNothingElse() {
        val asked = JSONObject(CloudSpeech.speechRequest(CloudVoiceName("pt-BR", "Aoede", VoiceGender.FEMALE), "\"Olá\", disse ela."))
        assertEquals("\"Olá\", disse ela.", asked.getJSONObject("input").getString("text"))
        assertEquals("pt-BR", asked.getJSONObject("voice").getString("languageCode"))
        assertEquals("pt-BR-Chirp3-HD-Aoede", asked.getJSONObject("voice").getString("name"))
        assertEquals("LINEAR16", asked.getJSONObject("audioConfig").getString("audioEncoding"))
        assertEquals(24_000, asked.getJSONObject("audioConfig").getInt("sampleRateHertz"))
        assertEquals(setOf("input", "voice", "audioConfig"), asked.keys().asSequence().toSet())
    }

    @Test
    fun theSpeechIsReadFromTheAnswer() {
        val samples = shortArrayOf(0, 1, -1, 32767, -32768, 1234)
        assertArrayEquals(samples, CloudSpeech.samplesOf(wav(samples)))
        assertArrayEquals(samples, CloudSpeech.samplesOf(wav(samples, extra = true)))
        // Its length left unsaid, as when it is sent while it is made.
        assertArrayEquals(samples, CloudSpeech.samplesOf(wav(samples, length = -1)))
        assertNull(CloudSpeech.samplesOf(wav(samples, rate = 8_000)))
        assertNull(CloudSpeech.samplesOf(wav(samples, channels = 2)))
        assertNull(CloudSpeech.samplesOf("ID3 not a wave file at all".toByteArray()))
        assertNull(CloudSpeech.samplesOf(ByteArray(3)))
        val answer = JSONObject().put("audioContent", Base64.getEncoder().encodeToString(wav(samples))).toString()
        assertArrayEquals(samples, CloudSpeech.readSpeech(answer))
        assertThrows(CloudProblem::class.java) { CloudSpeech.readSpeech("{}") }
        assertThrows(CloudProblem::class.java) { CloudSpeech.readSpeech("<html>") }
    }

    @Test
    fun whatGoogleSaysNoWithIsUnderstood() {
        // As the service answered a made-up key, in December 2026.
        val unknown = """{"error": {"code": 400, "message": "API key not valid. Please pass a valid API key.", "status": "INVALID_ARGUMENT",
            "details": [{"@type": "type.googleapis.com/google.rpc.ErrorInfo", "reason": "API_KEY_INVALID", "domain": "googleapis.com"}]}}"""
        assertEquals(CloudProblem.Kind.KEY, CloudSpeech.problemOf(400, unknown).kind)
        assertEquals("API key not valid. Please pass a valid API key.", CloudSpeech.problemOf(400, unknown).message)
        assertEquals(CloudProblem.Kind.REFUSED, CloudSpeech.problemOf(400, """{"error": {"message": "Too long"}}""").kind)
        assertEquals(CloudProblem.Kind.NOT_ALLOWED, CloudSpeech.problemOf(403, null).kind)
        assertEquals(CloudProblem.Kind.QUOTA, CloudSpeech.problemOf(429, "").kind)
        assertEquals(CloudProblem.Kind.UNREACHABLE, CloudSpeech.problemOf(503, "<html>").kind)
        assertTrue(CloudProblem.Kind.UNREACHABLE.mayPass)
        assertTrue(!CloudProblem.Kind.KEY.mayPass && !CloudProblem.Kind.LIMIT.mayPass && !CloudProblem.Kind.NOT_ALLOWED.mayPass)
    }

    private val names = CloudSpeech.readVoices(
        """{"voices": [
        {"languageCodes": ["pt-BR"], "name": "pt-BR-Chirp3-HD-Aoede", "ssmlGender": "FEMALE", "naturalSampleRateHertz": 24000},
        {"languageCodes": ["pt-BR"], "name": "pt-BR-Chirp3-HD-Charon", "ssmlGender": "MALE", "naturalSampleRateHertz": 24000},
        {"languageCodes": ["pt-PT"], "name": "pt-PT-Chirp3-HD-Aoede", "ssmlGender": "FEMALE", "naturalSampleRateHertz": 24000},
        {"languageCodes": ["en-GB"], "name": "en-GB-Chirp3-HD-Aoede", "ssmlGender": "FEMALE", "naturalSampleRateHertz": 24000},
        {"languageCodes": ["en-US"], "name": "en-US-Chirp3-HD-Aoede", "ssmlGender": "FEMALE", "naturalSampleRateHertz": 24000},
        {"languageCodes": ["cmn-CN"], "name": "cmn-CN-Chirp3-HD-Aoede", "ssmlGender": "FEMALE", "naturalSampleRateHertz": 24000},
        {"languageCodes": ["pt-BR"], "name": "pt-BR-Studio-B", "ssmlGender": "MALE", "naturalSampleRateHertz": 24000},
        {"languageCodes": ["pt-BR"], "name": "pt-BR-Standard-A", "ssmlGender": "FEMALE", "naturalSampleRateHertz": 24000}]}""",
    )

    @Test
    fun onlyTheVoicesJacketSpeaksWithAreTaken() {
        assertEquals(6, names.size)
        assertEquals(CloudVoiceName("pt-BR", "Aoede", VoiceGender.FEMALE), names.first())
        val pack = packOf(names)
        assertEquals(CLOUD_PACK, pack.id)
        assertTrue(pack.inCloud)
        assertEquals(listOf("Aoede", "Charon"), pack.voices.map { it.id })
        assertTrue(pack.speaks("pt-BR") && pack.speaks("en"))
        assertThrows(CloudProblem::class.java) { CloudSpeech.readVoices("nothing") }
    }

    @Test
    fun aVoiceSpeaksWithTheReadersAccent() {
        assertEquals("pt-BR", pickCloudVoice(names, "Aoede", "pt", brazil)?.tag)
        assertEquals("pt-PT", pickCloudVoice(names, "Aoede", "pt", Locale.forLanguageTag("pt-PT"))?.tag)
        assertEquals("en-US", pickCloudVoice(names, "Aoede", "en", brazil)?.tag)
        assertEquals("en-GB", pickCloudVoice(names, "Aoede", "en", Locale.UK)?.tag)
        assertNull(pickCloudVoice(names, "Charon", "en", brazil))
        assertNull(pickCloudVoice(names, "Nobody", "pt", brazil))
    }

    // ---- When it reads, and when it doesn't ----

    private fun onPhone(id: String, vararg languages: String, accents: Map<String, String> = emptyMap()) = VoicePack(
        id = id, name = id, files = emptyMap(), languages = languages.toList(),
        voices = listOf(PackVoice("F2", "Sofia", 1, VoiceGender.FEMALE, 2)), license = PackLicense("Test"), accents = accents,
    )

    private val here = onPhone("natural", "pt", "en", accents = mapOf("pt" to "BR"))
    private val sofia = VoiceRef("natural", "F2")
    private val aoede = VoiceRef(CLOUD_PACK, "Aoede")

    @Test
    fun theCloudReadsOnlyWhenItWasChosen() {
        val both = listOf(here, packOf(names))
        assertEquals(sofia, chooseVoice("pt", null, emptyMap(), both, sofia, brazil))
        // Not even for a language no voice on the phone speaks: its words aren't sent away unasked.
        assertNull(chooseVoice("cmn", null, emptyMap(), both, sofia, brazil))
        assertEquals(aoede, chooseVoice("pt", aoede.toString(), emptyMap(), both, sofia, brazil))
        assertEquals(aoede, chooseVoice("pt", null, mapOf("pt" to aoede.toString()), both, sofia, brazil))
        assertEquals(sofia, chooseVoice("en", null, mapOf("pt" to aoede.toString()), both, sofia, brazil))
    }

    @Test
    fun outOfReachItIsAsIfItHadNotBeenChosen() {
        val alone = listOf(here)
        assertEquals(sofia, chooseVoice("pt", aoede.toString(), emptyMap(), alone, sofia, brazil))
        assertEquals(sofia, chooseVoice("pt", null, mapOf("pt" to aoede.toString()), alone, sofia, brazil))
        // The phone's own voice, chosen for everything, still is.
        assertNull(chooseVoice("pt", VoiceRef.SYSTEM, mapOf("pt" to aoede.toString()), alone, sofia, brazil))
        // And a voice on the phone that has been removed leaves the reading to the phone's, as ever.
        assertNull(chooseVoice("pt", "gone/F1", emptyMap(), alone, sofia, brazil))
    }
}
