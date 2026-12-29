package com.nexio.pixiv.ui.components

import com.nexio.pixiv.data.RankingMode
import com.nexio.pixiv.ui.rankingModeShortLabel
import com.nexio.pixiv.ui.rankingDateLabel
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CanvasReflectionTest {
    @Test fun sourceCropAndBadgeLabels() {
        assertEquals(120, CanvasReflectionMath.sourceTop(160, 200))
        assertEquals(0, CanvasReflectionMath.sourceTop(160, 60))
        assertEquals("01", CanvasReflectionMath.rankLabel(1))
        assertEquals("02", CanvasReflectionMath.rankLabel(2))
        assertEquals("10", CanvasReflectionMath.rankLabel(10))
    }

    @Test fun mirroredGaussianPreservesSourceHueAndSoftensSharpEdge() {
        val w = 160
        val h = 64
        // Synthetic artwork only. Last source rows are bright blue and flip to the top.
        val pixels = IntArray(w * h) { i ->
            if (i / w < h / 2) 0xFFFF5030.toInt() else 0xFF2070F0.toInt()
        }
        val blurred = CanvasReflectionMath.mirrorAndBlur(pixels, w, h)
        assertEquals(0xFF2070F0.toInt(), blurred[0])
        assertEquals(0xFFFF5030.toInt(), blurred.last())
        val middle = blurred[(h / 2) * w]
        assertTrue((middle ushr 16 and 255) in 33..254)
        assertTrue((middle and 255) in 49..239)
    }

    @Test fun rankingCompactModeLabelsAndDateRemainReadable() {
        assertEquals("日榜", rankingModeShortLabel(RankingMode.DAILY))
        assertEquals("周榜", rankingModeShortLabel(RankingMode.WEEKLY))
        assertEquals("月榜", rankingModeShortLabel(RankingMode.MONTHLY))
        assertEquals("原创", rankingModeShortLabel(RankingMode.ORIGINAL))
        assertEquals("12月27日", rankingDateLabel("20261227"))
    }

    /** Actual production pixel algorithm on synthetic material, exported for visual QA.
     * This is not a Compose/device screenshot or a GPU performance benchmark.
     */
    @Test fun exportReflectionFixture() {
        val w = CanvasReflectionMath.Width
        val h = CanvasReflectionMath.Height
        val source = IntArray(w * h) { i ->
            val x = i % w
            val y = i / w
            val red = (35 + x * 190 / w)
            val green = (30 + y * 180 / h)
            val blue = if (x < w / 2) 220 else 80
            (0xFF shl 24) or (red shl 16) or (green shl 8) or blue
        }
        val blurred = CanvasReflectionMath.mirrorAndBlur(source, w, h)
        val fixture = BufferedImage(w, h * 2, BufferedImage.TYPE_INT_ARGB)
        fixture.setRGB(0, 0, w, h, source, 0, w)
        // Actual reflected texture, without UI decoration; seam is visible for review.
        fixture.setRGB(0, h, w, h, blurred, 0, w)
        val out = File("build/reports/canvas-fixtures/reflection-pixels.png")
        out.parentFile.mkdirs()
        assertTrue(ImageIO.write(fixture, "png", out))
        assertTrue(out.length() > 0)
    }
}
