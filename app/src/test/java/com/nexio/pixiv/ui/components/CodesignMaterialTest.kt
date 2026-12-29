package com.nexio.pixiv.ui.components

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class CodesignMaterialTest {
    @Test fun visualizationTiersMatchContract() {
        assertEquals(CodesignMaterial(16, 0.2125f), codesignMaterial("liquid"))
        assertEquals(CodesignMaterial(32, 0.425f), codesignMaterial("best"))
        assertEquals(CodesignMaterial(48, 0.6375f), codesignMaterial("balanced"))
        assertEquals(CodesignMaterial(0, 1f), codesignMaterial("none"))
    }
    @Test fun musicHeaderAllCapsulesShareHeightAndSpace() {
        assertEquals(56.dp, CanvasDesign.HeaderHeight)
        assertEquals(CanvasDesign.HeaderControl, CanvasDesign.HeaderHeight)
        assertEquals(64.dp, CanvasDesign.HeaderExtent)
        assertEquals(24.dp, CanvasDesign.HeaderEdge)
        assertEquals(12.dp, CanvasDesign.HeaderGap)
        assertEquals(16.dp, CanvasDesign.HeaderTitleInset)
    }

    @Test fun musicNavigationUsesInsetAroundFixedHeightItem() {
        assertEquals(56.dp, CanvasDesign.NavigationItem)
        assertEquals(8.dp, CanvasDesign.NavigationInset)
        assertEquals(72.dp, CanvasDesign.NavigationHeight)
        assertEquals(64.dp, CanvasDesign.NavigationItemWidth)
    }

    @Test fun invalidTierDefaultsToFiftyPercent() {
        assertEquals(codesignMaterial("best"), codesignMaterial("invalid"))
    }
}
