package com.nexio.pixiv.ui.components

import org.junit.Assert.*
import org.junit.Test

class CodesignFilterScrollFadeTest {
    @Test fun edgePullWithoutMovementDoesNotHideFilter() {
        val idle = FilterScrollSample(false, 0, 0)
        assertFalse(FilterScrollSample(true, 0, 0).movedFrom(idle))
    }

    @Test fun scrollAndFlingWithActualPositionChangeHideFilter() {
        val initial = FilterScrollSample(true, 1, 50)
        assertTrue(FilterScrollSample(true, 1, 51).movedFrom(initial))
        assertTrue(FilterScrollSample(true, 2, 0).movedFrom(initial))
        assertTrue(FilterScrollSample(true, 0, 90).movedFrom(initial))
    }

    @Test fun idleJumpDoesNotHideFilterAndIdleWaitIsShort() {
        assertFalse(FilterScrollSample(false, 0, 0).movedFrom(FilterScrollSample(false, 10, 80)))
        assertTrue(FilterRevealDelayMillis in 100L..250L)
    }
}
