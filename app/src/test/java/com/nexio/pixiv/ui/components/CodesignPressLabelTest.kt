package com.nexio.pixiv.ui.components

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CodesignPressLabelTest {
    @Test fun onlyAnActiveGestureCanShowAndReleaseHides() {
        val state = CodesignPressLabelState()
        state.show()
        assertFalse(state.visible)
        state.begin()
        assertFalse(state.visible)
        state.show()
        assertTrue(state.visible)
        state.end()
        assertFalse(state.visible)
        state.show()
        assertFalse(state.visible)
    }

    @Test fun aNewGestureDoesNotInheritVisibleLabel() {
        val state = CodesignPressLabelState()
        state.begin()
        state.show()
        state.begin()
        assertFalse(state.visible)
    }

    @Test fun positionPrefersAboveFallsBelowAndClampsEdges() {
        val window = IntSize(320, 640)
        val popup = IntSize(110, 36)
        assertEquals(IntOffset(102, 456), codesignPressLabelPosition(IntRect(128, 500, 186, 556), window, popup, 8, 16))
        assertEquals(IntOffset(16, 74), codesignPressLabelPosition(IntRect(0, 10, 52, 66), window, popup, 8, 16))
        assertEquals(IntOffset(194, 456), codesignPressLabelPosition(IntRect(290, 500, 320, 556), window, popup, 8, 16))
    }
}
