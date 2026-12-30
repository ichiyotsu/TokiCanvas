package com.nexio.pixiv.ui.screens

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeRefreshInsetTest {
    @Test fun oneRowStartsBelowItsBottomPlusContentGap() {
        assertEquals(160.dp, homeRefreshIndicatorTop(88.dp, false, true, 48.dp))
    }

    @Test fun twoRowsAndLargerMeasuredFontHeightStayClear() {
        assertEquals(220.dp, homeRefreshIndicatorTop(92.dp, false, true, 104.dp))
        assertEquals(244.dp, homeRefreshIndicatorTop(92.dp, false, true, 128.dp))
    }

    @Test fun hiddenRowsDoNotReserveSpaceAndEditingUsesLocalCoordinates() {
        assertEquals(88.dp, homeRefreshIndicatorTop(88.dp, false, false, 104.dp))
        assertEquals(10.dp, homeRefreshIndicatorTop(88.dp, true, true, 104.dp))
    }

    @Test fun initialUnmeasuredOrTinyHeaderUsesExistingDesignMinimum() {
        assertEquals(72.dp, floatingFilterContentInset(true, 0.dp))
        assertEquals(0.dp, floatingFilterContentInset(false, 0.dp))
    }

    @Test fun changingStatusInsetOrWindowOrientationKeepsRelativeAnchor() {
        assertEquals(136.dp, homeRefreshIndicatorTop(64.dp, false, true, 48.dp))
        assertEquals(176.dp, homeRefreshIndicatorTop(104.dp, false, true, 48.dp))
    }
}
