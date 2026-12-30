package com.nexio.pixiv.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class DetailStatisticsTest {
    @Test fun referenceUsesFourGroupsInOrder() {
        val result = artworkStatValues(5204, 1193, 755, 1135, 1193, "插画", "2026-12-27")
        assertEquals(listOf("5204", "1193", "755", "1135×1193"), result.map { it.value })
        assertEquals(listOf("浏览", "收藏", "点赞", "插画 2026.12.27"), result.map { it.label })
    }

    @Test fun unknownLikesAndDimensionsAreNotFabricated() {
        val result = artworkStatValues(18, 1, 0, 0, 0, "漫画", "")
        assertEquals("—", result[2].value)
        assertEquals("—", result[3].value)
        assertEquals("漫画", result[3].label)
    }
}
