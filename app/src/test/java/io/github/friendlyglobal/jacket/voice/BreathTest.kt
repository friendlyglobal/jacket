package io.github.friendlyglobal.jacket.voice

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BreathTest {
    private val plain = "Ela abriu a janela e olhou para a rua."

    private fun after(sentence: String, ends: Boolean = false, next: String? = null) = Breath.after(sentence, ends, next)

    @Test
    fun theMarkASentenceEndsInSaysHowLongTheBreathIs() {
        assertTrue(after("E agora, o que vamos fazer com isso?") > after(plain))
        assertTrue(after("Ele ficou olhando, sem dizer nada…") > after("E agora, o que vamos fazer com isso?"))
        assertTrue(after("Havia três coisas em cima da mesa:") < after(plain))
        // Three full stops are the same mark, and quotation marks after it change nothing.
        assertEquals(after("Ele ficou olhando, sem dizer nada…"), after("Ele ficou olhando, sem dizer nada..."))
        assertEquals(after("\"E agora, o que vamos fazer com isso?\""), after("E agora, o que vamos fazer com isso?"))
    }

    @Test
    fun aWordTakesLessThanAPage() {
        assertTrue(after("Sim.") < after(plain))
        assertTrue(after("$plain ".repeat(6)) > after(plain))
    }

    @Test
    fun aParagraphTakesMoreThanASentenceAndATitleTheMost() {
        assertTrue(after(plain, ends = true) > after(plain))
        assertTrue(after("Capítulo primeiro", ends = true) > after(plain, ends = true))
        // A long paragraph that ends in no mark is no title.
        assertTrue(after("palavra ".repeat(30), ends = true) < after("Capítulo primeiro", ends = true))
    }

    @Test
    fun peopleAnswerEachOtherFaster() {
        val asked = "— Você viu a minha chave por aí?"
        assertTrue(after(asked, ends = true, next = "— Está na mesa.") < after(asked, ends = true, next = plain))
        // What someone is said to say follows at once.
        assertTrue(after("Então ela se virou e disse:", ends = true, next = "— Vamos.") < after(plain, ends = true))
    }

    @Test
    fun aBriskVoiceTakesShorterBreathsButNotInProportion() {
        val breath = after(plain)
        assertEquals(breath.toFloat(), Breath.at(breath, 1f), 0.01f)
        assertTrue(Breath.at(breath, 2f) < breath)
        assertTrue(Breath.at(breath, 2f) > breath / 2f)
    }

    @Test
    fun aSentenceCutInTwoHardlyStops() {
        assertTrue(Breath.within("Quando ele chegou em casa, ") < after(plain))
        assertTrue(Breath.within("Não havia ninguém; ") > Breath.within("Quando ele chegou em casa, "))
    }
}
