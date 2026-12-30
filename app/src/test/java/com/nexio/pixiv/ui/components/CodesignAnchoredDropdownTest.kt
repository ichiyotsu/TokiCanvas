package com.nexio.pixiv.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class CodesignAnchoredDropdownTest {
    @Test fun choicesPreserveOrderAndOneCheckedItem() {
        val selected = mutableListOf<Int>()
        val labels = listOf("插画", "小说", "用户")
        val entry = codesignChoiceEntry(labels, 1) { selected.add(it) }
        assertEquals(labels, entry.items.map { it.text })
        assertEquals(listOf(false, true, false), entry.items.map { it.selected })
        entry.items[2].onClick?.invoke()
        assertEquals(listOf(2), selected)
    }

    @Test fun invalidSelectionDoesNotInventACheckedItem() {
        assertFalse(codesignChoiceEntry(listOf("A", "B"), -1) {}.items.any { it.selected })
    }

    @Test fun popupHeightRespectsImeAndSmallWindows() {
        assertEquals(776, codesignDropdownHeightCapPx(1000, 24, 176, 24))
        assertEquals(452, codesignDropdownHeightCapPx(1000, 24, 500, 24))
        assertEquals(1, codesignDropdownHeightCapPx(100, 24, 100, 24))
    }
}
