package com.nexio.pixiv.ui.components

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdjacentDockWidthTest {
    @Test fun fourItemDockKeepsAdjacentSearchInOneCenteredCluster() {
        val full = dockCapsuleWidth(380.dp, 4)
        assertEquals(272.dp, full)
        assertEquals(336.dp, full + CanvasDesign.NavigationAction + CanvasDesign.NavigationActionGap)
        // Narrow devices consume only the available width after reserving the independent action.
        val narrow = dockCapsuleWidth(288.dp, 4)
        assertEquals(224.dp, narrow)
        assertTrue(narrow + CanvasDesign.NavigationAction + CanvasDesign.NavigationActionGap <= 288.dp)
    }
}
