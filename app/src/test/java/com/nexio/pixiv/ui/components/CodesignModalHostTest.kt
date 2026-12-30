package com.nexio.pixiv.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CodesignModalHostTest {
    @Test fun modalPresenceSurvivesNestedDismissalAndDuplicateDisposal() {
        val presence = CodesignModalPresence()
        val first = Any()
        val second = Any()
        assertFalse(presence.hasVisibleModal)
        presence.enter(first)
        presence.enter(second)
        presence.enter(first)
        presence.leave(second)
        presence.leave(second)
        assertTrue(presence.hasVisibleModal)
        presence.leave(first)
        assertFalse(presence.hasVisibleModal)
    }

    @Test fun rankingAndAnyModalYieldWithoutResettingEditState() {
        assertFalse(homeDockShouldYield(false, false, false))
        assertTrue(homeDockShouldYield(false, true, false))
        assertTrue(homeDockShouldYield(false, false, true))
        assertTrue(homeDockShouldYield(true, false, true))
        assertTrue(homeDockShouldYield(true, false, false))
    }

    @Test fun upstreamDockTimingAndInvisibleLayerThresholdAreStable() {
        assertEquals(560, DockHomeHideMillis)
        assertEquals(260, DockHomeShowMillis)
        assertEquals(240, DockHomeBlurHideMillis)
        assertTrue(dockShouldDrawLayer(0f))
        assertTrue(dockShouldDrawLayer(0.949f))
        assertFalse(dockShouldDrawLayer(0.951f))
        assertFalse(dockShouldDrawLayer(1f))
    }

    @Test fun allAppDialogsOutrankTheNavigationAndMorphDock() {
        assertTrue(codesignDialogAtRoot(appHost = true, requestedRoot = false))
        assertTrue(codesignDialogAtRoot(appHost = true, requestedRoot = true))
    }

    @Test fun independentOnboardingAndPreviewHostsPreserveLocalFallback() {
        assertFalse(codesignDialogAtRoot(appHost = false, requestedRoot = false))
        assertTrue(codesignDialogAtRoot(appHost = false, requestedRoot = true))
    }
}
