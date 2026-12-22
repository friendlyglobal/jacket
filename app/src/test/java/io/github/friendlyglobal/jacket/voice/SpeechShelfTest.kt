package io.github.friendlyglobal.jacket.voice

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.sin

class SpeechShelfTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val sofia = VoiceRef("supertonic3", "F2")
    private fun key(text: String, speed: Float = 1f, language: String = "pt", voice: VoiceRef = sofia) = SpeechKey(voice, language, speed, text)

    /** Something like speech: a few tones that come and go. */
    private fun sound(samples: Int = 44_100): ShortArray = ShortArray(samples) { i ->
        val t = i / 44_100.0
        val loud = 0.5 + 0.5 * sin(2 * PI * 3 * t)
        (loud * 9_000 * (sin(2 * PI * 180 * t) + 0.5 * sin(2 * PI * 950 * t) + 0.2 * sin(2 * PI * 2_600 * t))).toInt().coerceIn(-32768, 32767).toShort()
    }

    private fun clip(text: String, samples: Int = 44_100) = Clip(text, sound(samples), 44_100, 1f, listOf(SpokenWord(0, 2, 0), SpokenWord(3, 6, 20_000)), synthMillis = 900)

    @Test
    fun whatIsKeptComesBackAsItWas() {
        val shelf = SpeechShelves(folder.root, most = 10_000_000).of("book-1")
        assertNull(shelf.get(key("Olá, tudo bem?")))
        assertTrue(shelf.put(key("Olá, tudo bem?"), clip("Olá, tudo bem?")))
        val back = shelf.get(key("Olá, tudo bem?"))!!
        assertEquals(44_100, back.sampleRate)
        assertEquals(1f, back.speed)
        assertEquals(44_100, back.pcm.size)
        assertEquals(listOf(0 to 0, 3 to 20_000), back.words.map { it.start to it.frame })
        // Nobody waited for it: it says nothing of how fast the phone is.
        assertEquals(0L, back.synthMillis)
    }

    @Test
    fun itIsFoundOnlyByTheVeryThingItSays() {
        val shelf = SpeechShelves(folder.root, most = 10_000_000).of("book-1")
        shelf.put(key("Sim."), clip("Sim."))
        assertTrue(key("Sim.") in shelf)
        assertFalse(key("Não.") in shelf)
        assertFalse(key("Sim.", speed = 1.25f) in shelf)
        assertFalse(key("Sim.", language = "es") in shelf)
        assertFalse(key("Sim.", voice = VoiceRef("cadu", "M1")) in shelf)
        // Another book has its own, and it is all there when Jacket starts again.
        assertFalse(key("Sim.") in SpeechShelves(folder.root, most = 10_000_000).of("book-2"))
        assertTrue(key("Sim.") in SpeechShelves(folder.root, most = 10_000_000).of("book-1"))
    }

    @Test
    fun aDamagedFileIsForgotten() {
        val shelves = SpeechShelves(folder.root, most = 10_000_000)
        shelves.of("b").put(key("Sim."), clip("Sim."))
        val file = folder.root.walk().first { it.isFile }
        file.writeBytes(file.readBytes().copyOf(200))
        val shelf = shelves.of("b")
        assertNull(shelf.get(key("Sim.")))
        assertFalse(key("Sim.") in shelf)
        assertFalse(file.exists())
        // One that isn't Jacket's at all.
        File(file.parentFile, key("Oi.").name).writeText("not speech")
        assertNull(shelves.of("b").get(key("Oi.")))
    }

    @Test
    fun whatWasHeardGoesFirstWhenThereIsNoMoreRoom() {
        // Room for some three of these.
        val shelves = SpeechShelves(folder.root, most = 80_000)
        val shelf = shelves.of("b")
        shelf.put(key("Um."), clip("Um."))
        shelf.put(key("Dois."), clip("Dois."))
        shelf.put(key("Três."), clip("Três."))
        shelf.heard(key("Dois."))
        shelf.put(key("Quatro."), clip("Quatro."))
        assertTrue(shelves.bytes() <= 80_000)
        val left = shelves.of("b")
        assertFalse(key("Dois.") in left)
        assertTrue(key("Quatro.") in left)
    }

    @Test
    fun whatWasHeardCanBeLetGo() {
        val shelves = SpeechShelves(folder.root, most = 10_000_000)
        val shelf = shelves.of("b")
        shelf.put(key("Um."), clip("Um."))
        shelf.put(key("Dois."), clip("Dois."))
        shelf.heard(key("Um."))
        shelf.dropHeard()
        assertFalse(key("Um.") in shelf)
        assertTrue(key("Dois.") in shelf)
    }

    @Test
    fun aBooksSpeechGoesWithIt() {
        val shelves = SpeechShelves(folder.root, most = 10_000_000)
        shelves.of("one").put(key("Um."), clip("Um."))
        shelves.of("two").put(key("Um."), clip("Um."))
        shelves.keepOnly(listOf("two"))
        assertFalse(key("Um.") in shelves.of("one"))
        assertTrue(key("Um.") in shelves.of("two"))
        // A name that would lead out of the folder doesn't.
        shelves.of("../../etc").put(key("Um."), clip("Um."))
        assertTrue(folder.root.parentFile!!.resolve("etc").exists().not())
        shelves.clear()
        assertEquals(0L, shelves.bytes())
    }

    @Test
    fun theSoundIsAQuarterOfTheSizeAndHardlyChanged() {
        val pcm = sound()
        val packed = Adpcm.pack(pcm)
        assertEquals(pcm.size / 2, packed.size)
        val back = Adpcm.unpack(packed, pcm.size)
        var signal = 0.0
        var noise = 0.0
        for (i in pcm.indices) {
            signal += pcm[i].toDouble() * pcm[i]
            noise += (pcm[i] - back[i]).toDouble() * (pcm[i] - back[i])
        }
        assertTrue("signal to noise: ${10 * log10(signal / noise)} dB", 10 * log10(signal / noise) > 35)
        // An odd number of samples, none at all, and the loudest there are.
        assertEquals(3, Adpcm.unpack(Adpcm.pack(shortArrayOf(1, 2, 3)), 3).size)
        assertArrayEquals(ShortArray(0), Adpcm.unpack(Adpcm.pack(ShortArray(0)), 0))
        val loud = ShortArray(200) { if (it / 20 % 2 == 0) Short.MAX_VALUE else Short.MIN_VALUE }
        assertTrue(Adpcm.unpack(Adpcm.pack(loud), 200).last() < 0)
        assertTrue(abs(Adpcm.unpack(Adpcm.pack(ShortArray(100)), 100).last().toInt()) < 16)
    }

    @Test
    fun namesTellEverythingApart() {
        // (What separates the parts can't be in any of them, so no two run together the same way.)
        assertNotEquals(SpeechKey(sofia, "pt", 1f, "1 a").name, SpeechKey(sofia, "pt", 11f, " a").name)
        assertEquals(32, key("Sim.").name.length)
    }
}
