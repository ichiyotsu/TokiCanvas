package com.nexio.pixiv.ui.components

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CodesignModalHostTest {
    @Test fun allAppDialogsOutrankTheNavigationAndMorphDock() {
        assertTrue(codesignDialogAtRoot(appHost = true, requestedRoot = false))
        assertTrue(codesignDialogAtRoot(appHost = true, requestedRoot = true))
    }

    @Test fun independentOnboardingAndPreviewHostsPreserveLocalFallback() {
        assertFalse(codesignDialogAtRoot(appHost = false, requestedRoot = false))
        assertTrue(codesignDialogAtRoot(appHost = false, requestedRoot = true))
    }
}
