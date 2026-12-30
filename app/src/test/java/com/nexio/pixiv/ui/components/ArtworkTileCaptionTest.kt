package com.nexio.pixiv.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ArtworkTileCaptionTest {
    @Test fun metadataKeepsCountTitleAuthorAndPageAsDistinctFields() {
        val caption = artworkTileCaption(301L, "秋葉原", "Batta", 122, "12P")
        assertEquals("122", caption.count)
        assertEquals("秋葉原", caption.title)
        assertEquals("Batta", caption.author)
        assertEquals("12P", caption.pageLabel)
    }

    @Test fun absentFieldsUseExplicitMarkerWithoutInventedCountsOrPages() {
        val caption = artworkTileCaption(301L, "", "", 0, null)
        assertEquals("—", caption.count)
        assertEquals("PID 301", caption.title)
        assertEquals("—", caption.author)
        assertNull(caption.pageLabel)
        assertEquals("—", artworkTileCaption(301L, "", "", -1, "").count)
        assertNull(artworkTileCaption(301L, "", "", -1, "").pageLabel)
    }

    @Test fun longTitleAndAuthorStayCompleteInTheModelForVisualEllipsis() {
        val name = "a".repeat(100)
        val title = "字".repeat(70)
        val caption = artworkTileCaption(301L, title, name, 3, "18P")
        assertEquals(title, caption.title)
        assertEquals(name, caption.author)
        assertEquals("18P", caption.pageLabel)
    }
}
