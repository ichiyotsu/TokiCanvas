package com.nexio.pixiv.ui.screens

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchDockInsetsTest {
    @Test fun navigationAndImeUseUnionNotSum() {
        assertEquals(24.dp, searchDockSafeBottom(24.dp, 0.dp))
        assertEquals(280.dp, searchDockSafeBottom(24.dp, 280.dp))
        assertEquals(24.dp, searchDockSafeBottom(24.dp, 10.dp))
    }

    @Test fun contentReservesMeasuredDockAndBothGaps() {
        assertEquals(100.dp, searchDockContentInset(24.dp, 56.dp))
        assertEquals(356.dp, searchDockContentInset(280.dp, 56.dp))
        assertEquals(386.dp, searchDockContentInset(280.dp, 86.dp))
    }

    @Test fun unmeasuredHeightKeepsMinimumAndKeyboardClosureRestoresOriginalInset() {
        val restored = searchDockContentInset(searchDockSafeBottom(16.dp, 0.dp), 0.dp)
        assertEquals(92.dp, restored)
        assertEquals(396.dp, searchDockContentInset(searchDockSafeBottom(16.dp, 320.dp), 0.dp))
        assertEquals(restored, searchDockContentInset(searchDockSafeBottom(16.dp, 0.dp), 0.dp))
    }

    @Test fun onlyMovingInsetsRequestAnExtraBackdropFrame() {
        val tracker = SearchDockRecordTracker()
        assertTrue(tracker.recordIfMoved(0, 24))
        assertFalse(tracker.recordIfMoved(0, 24))
        assertTrue(tracker.recordIfMoved(220, 24))
        assertFalse(tracker.recordIfMoved(220, 24))
        assertTrue(tracker.recordIfMoved(0, 0))
    }
}
