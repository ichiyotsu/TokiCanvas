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

    @Test fun compactIconOnlyNavigationUsesInsetAroundFixedHeightItem() {
        assertEquals(56.dp, CanvasDesign.NavigationItem)
        assertEquals(8.dp, CanvasDesign.NavigationInset)
        assertEquals(72.dp, CanvasDesign.NavigationHeight)
        assertEquals(64.dp, CanvasDesign.NavigationItemWidth)
        assertEquals(24.dp, CanvasDesign.NavigationIcon)
        assertEquals(0.5.dp, CanvasDesign.GlassEdge)
        assertEquals(0.06f, CanvasDesign.glassEdgeAlpha(false), 0.0001f)
        assertEquals(0.10f, CanvasDesign.glassEdgeAlpha(true), 0.0001f)
        assertEquals(1.5.dp, CanvasDesign.glassElevation(false))
        assertEquals(1.dp, CanvasDesign.glassElevation(true))
    }

    @Test fun navWidthAndBlurTailAreIndependentOfDeviceWidth() {
        assertEquals(64.dp, CanvasDesign.navItemWidth(400.dp, 5))
        assertEquals(60.8.dp, CanvasDesign.navItemWidth(320.dp, 5))
        assertEquals(144.dp, CanvasDesign.headerBlurHeight(120.dp))
        assertEquals(248.dp, CanvasDesign.headerBlurHeight(224.dp))
        assertEquals(1.10f, CanvasDesign.stretchScaleX(1f), 0.001f)
        assertEquals(1.08f, CanvasDesign.stretchScaleY(2f), 0.001f)
    }

    @Test fun detailSubtitleAddsExactlyOneIndependentRow() {
        assertEquals(48.dp, CanvasDesign.SubtitleControl)
        assertEquals(56.dp, CanvasDesign.SubtitleExtent)
        assertEquals(64.dp, CanvasDesign.headerExtent(null))
        assertEquals(64.dp, CanvasDesign.headerExtent("   "))
        assertEquals(120.dp, CanvasDesign.headerExtent("作品名称"))
        assertEquals(120.dp, CanvasDesign.headerExtent("长标题".repeat(100)))
    }

    @Test fun nearCriticalDockEasingIsFiniteAndMonotonic() {
        val samples = (0..100).map { DockMotionEasing.transform(it / 100f) }
        assertEquals(0f, samples.first(), 0.0001f)
        assertEquals(1f, samples.last(), 0.0001f)
        org.junit.Assert.assertTrue(samples.all { it.isFinite() && it in 0f..1f })
        org.junit.Assert.assertTrue(samples.zipWithNext().all { (a, b) -> a <= b })
    }

    @Test fun invalidTierDefaultsToFiftyPercent() {
        assertEquals(codesignMaterial("best"), codesignMaterial("invalid"))
    }
}
