package io.github.friendlyglobal.jacket.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Where a window is divided in two, on open foldables, tablets and phones on their side. */
class SplitTest {
    private val near = 0.001f

    // A Galaxy Z Fold, open: 690 dp wide, and its crease in the middle.
    private val fold = 690f
    private val crease = Split.crease(fold, 345f, 345f)

    @Test fun theCreaseIsTheMiddleOfTheFold() {
        assertEquals(345f, crease!!, near)
        // A hinge with a width of its own (a Surface Duo) is parted down its middle.
        assertEquals(360f, Split.crease(720f, 343f, 377f)!!, near)
    }

    @Test fun aFoldThatIsNotDownTheMiddleDividesNothing() {
        assertNull(Split.crease(fold, null, null))
        // Beside another app in split screen, the window may reach only a little past the fold.
        assertNull(Split.crease(400f, 345f, 345f))
        assertNull(Split.crease(0f, 0f, 0f))
    }

    @Test fun inArabicTheCreaseIsReckonedFromTheRight() {
        assertEquals(330f, Split.crease(690f, 360f, 360f, leftToRight = false)!!, near)
    }

    @Test fun anOpenFoldableHasRoomForTwoPanesWhereAPlainWindowThatWideHasNot() {
        assertTrue(Split.roomForTwo(fold, crease))
        assertFalse(Split.roomForTwo(fold, null))
        assertTrue(Split.roomForTwo(915f, null))
        // A phone upright, and a foldable's outer screen.
        assertFalse(Split.roomForTwo(412f, null))
        assertFalse(Split.roomForTwo(344f, null))
    }

    @Test fun byThemselvesThePanesPartAtTheCreaseElseWhereTheyUsuallyDo() {
        assertEquals(345f, Split.at(fold, crease, halfOpen = false, chosen = 0f, usual = 300f), near)
        assertEquals(300f, Split.at(915f, null, halfOpen = false, chosen = 0f, usual = 300f), near)
    }

    @Test fun theChosenPlaceIsKeptWhilePhoneIsFlatAndGivesWayToTheCreaseHalfOpen() {
        assertEquals(fold * 0.45f, Split.at(fold, crease, halfOpen = false, chosen = 0.45f, usual = 300f), near)
        assertEquals(345f, Split.at(fold, crease, halfOpen = true, chosen = 0.45f, usual = 300f), near)
    }

    @Test fun neitherPaneIsEverTooNarrow() {
        assertEquals(Split.LEAST, Split.at(fold, crease, halfOpen = false, chosen = 0.1f, usual = 300f), near)
        assertEquals(fold - Split.LEAST, Split.at(fold, crease, halfOpen = false, chosen = 0.9f, usual = 300f), near)
        // A window too narrow for both still gets an answer.
        assertEquals(Split.LEAST, Split.within(500f, 400f), near)
    }

    @Test fun letGoNearTheCreaseItSettlesOnIt() {
        assertEquals(0f, Split.letGo(fold, 345f + Split.SNAP, crease, usual = 300f), near)
        assertEquals(0f, Split.letGo(fold, 345f - Split.SNAP, crease, usual = 300f), near)
        assertEquals(390f / fold, Split.letGo(fold, 390f, crease, usual = 300f), near)
        // Without a crease, on the usual place.
        assertEquals(0f, Split.letGo(915f, 310f, null, usual = 300f), near)
    }

    @Test fun anArrowKeysStepLeavesTheCrease() {
        // On a narrow open foldable a step is no longer than the snap: it must get away all the same.
        val width = 640f
        val step = width / 2f + 0.05f * width
        assertEquals(step / width, Split.letGo(width, step, width / 2f, usual = 280f, snap = 4f), near)
        assertEquals(0f, Split.letGo(width, width / 2f, width / 2f, usual = 280f, snap = 4f), near)
    }
}
