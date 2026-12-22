package io.github.friendlyglobal.jacket.voice

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SentenceLookaheadTest {
    @Test
    fun whatFollowsASentenceIsKnownAsSoonAsItsParagraphHasBeenCut() {
        val lookahead = SentenceLookahead()
        lookahead.note(listOf("One.", "Two.", "Three."))
        assertEquals(listOf("Two.", "Three."), lookahead.after("One."))
        assertEquals(emptyList<String>(), lookahead.after("Three."))
        // Readium cuts the next paragraph while the last sentence of this one is spoken.
        lookahead.note(listOf("Four.", "Five."))
        assertEquals(listOf("Three.", "Four."), lookahead.after("Two."))
        assertEquals(listOf("Four.", "Five."), lookahead.after("Three."))
        assertEquals(emptyList<String>(), lookahead.after("Never seen."))
    }

    /** Sentences end at full stops here. */
    private fun cutting(edits: SpeechEdits = SpeechEdits()) = SentenceLookahead(edits) { _ -> { text -> Regex("[^.]+\\.?").findAll(text).map { it.range }.toList() } }

    private fun SentenceLookahead.read(text: String) {
        tokenizer(null).tokenize(text)
    }

    @Test
    fun aPageOfTalkIsKnownWellAhead() {
        val lookahead = cutting()
        lookahead.follow(listOf("One. Two.", "Yes.", "No.", "* * *", "Three.", "Yes.", "Four.").map { Passage(it) })
        lookahead.read("One. Two.")
        assertEquals(listOf(" Two.", "Yes.", "No.", "Three.", "Yes.", "Four."), lookahead.after("One.", 10))
        assertEquals(listOf(" Two.", "Yes."), lookahead.after("One.", 2))
        // The same word again further on is that one, not the first.
        lookahead.read("Yes.")
        assertEquals(listOf("No.", "Three.", "Yes.", "Four."), lookahead.after("Yes.", 10))
        lookahead.read("No.")
        lookahead.read("Three.")
        lookahead.read("Yes.")
        assertEquals(listOf("Four."), lookahead.after("Yes.", 10))
        // And back again, with what came before it to know it by.
        lookahead.read("One. Two.")
        lookahead.read("Yes.")
        assertEquals("No.", lookahead.after("Yes.", 10).first())
    }

    @Test
    fun theChapterAfterIsAddedWithoutLosingThePlace() {
        val lookahead = cutting()
        val chapter = listOf("Yes.", "One.", "Yes.", "Two.").map { Passage(it) }
        lookahead.follow(chapter)
        lookahead.read("One.")
        assertEquals(listOf("Yes.", "Two."), lookahead.after("One.", 9))
        lookahead.read("Yes.")
        assertEquals(listOf("Two."), lookahead.after("Yes.", 9))
        lookahead.follow(chapter + Passage("Three."))
        assertEquals(listOf("Two.", "Three."), lookahead.after("Yes.", 9))
    }

    @Test
    fun anotherLanguageIsWhereItStops() {
        val lookahead = cutting()
        lookahead.follow(listOf(Passage("Um.", "pt"), Passage("Dois.", "pt-BR"), Passage("Three.", "en")))
        lookahead.read("Um.")
        assertEquals(listOf("Dois."), lookahead.after("Um.", 9))
    }

    @Test
    fun whatComesNextIsKnownAsItWillBeSaid() {
        val edits = SpeechEdits().apply { respellings = listOf(Respelling("Hermione", "Her-my-oh-nee")) }
        val lookahead = cutting(edits)
        lookahead.follow(listOf(Passage("One."), Passage("Hermione came.")))
        lookahead.read("One.")
        assertEquals(listOf("Her-my-oh-nee came."), lookahead.after("One."))
        assertEquals(listOf("Her-my-oh-nee came."), lookahead.sentencesOf(Passage("Hermione came.")))
    }

    @Test
    fun theLastSentenceOfAParagraphIsKnown() {
        val lookahead = SentenceLookahead()
        lookahead.note(listOf("One.", "Two."))
        assertFalse(lookahead.endsParagraph("One."))
        assertTrue(lookahead.endsParagraph("Two."))
        assertFalse(lookahead.endsParagraph("Elsewhere."))
    }
}
