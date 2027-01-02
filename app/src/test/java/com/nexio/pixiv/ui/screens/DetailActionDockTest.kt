package com.nexio.pixiv.ui.screens

import androidx.compose.ui.unit.dp
import com.nexio.pixiv.ui.components.CanvasDesign
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DetailActionDockTest {
    @Test fun exactlyFourPersistentArtworkActionsInRequestedOrder() {
        assertEquals(listOf("Like", "Download", "Share", "Link"), ArtworkDetailAction.entries.map { it.name })
        assertEquals(272.dp, CanvasDesign.actionDockWidth(ArtworkDetailAction.entries.size))
        assertEquals(80.dp, CanvasDesign.actionDockWidth(1))
        assertEquals(72.dp, CanvasDesign.NavigationHeight)
    }
    @Test fun imageViewerUsesHomeHeaderUnlessSpaceIsLimited() {
        assertEquals(CanvasDesign.HeaderControl, CanvasDesign.viewerControlSize(345.dp, 5))
        val small = CanvasDesign.viewerControlSize(272.dp, 5)
        assertTrue(small in 40.dp..56.dp)
        assertTrue(small * 5 + 8.dp * 5 <= 272.dp)
    }
}
