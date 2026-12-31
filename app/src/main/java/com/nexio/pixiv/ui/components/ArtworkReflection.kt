package com.nexio.pixiv.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.util.LruCache
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Bottom reflection follows the source artwork; inspired by Pexiov WorkCover (AGPL-3.0).
 * One small CPU Gaussian strip, taken from the already loaded Coil drawable.
 */
internal object CanvasReflectionMath {
    const val Width = 160
    const val Height = 64
    private val kernel = intArrayOf(1, 4, 6, 4, 1)

    fun rankLabel(rank: Int): String = rank.toString().padStart(2, '0')

    fun sourceTop(width: Int, height: Int): Int = (height - width / 2).coerceAtLeast(0)

    fun mirrorAndBlur(input: IntArray, width: Int, height: Int): IntArray {
        require(width > 0 && height > 0 && input.size == width * height)
        val pixels = IntArray(input.size)
        val scratch = IntArray(input.size)
        for (y in 0 until height) {
            System.arraycopy(input, (height - 1 - y) * width, pixels, y * width, width)
        }
        // All four separable passes reuse the same two allocations (previously five).
        // The five weights sum to 16, so integer division with +8 exactly preserves
        // the old floating-point round-to-nearest behavior for every color channel.
        repeat(2) {
            pass(pixels, scratch, width, height, horizontal = true)
            pass(scratch, pixels, width, height, horizontal = false)
        }
        return pixels
    }

    private fun pass(input: IntArray, output: IntArray, width: Int, height: Int, horizontal: Boolean) {
        for (y in 0 until height) {
            for (x in 0 until width) {
                var a = 0; var r = 0; var g = 0; var b = 0
                for (i in kernel.indices) {
                    val delta = i - 2
                    val sx = if (horizontal) (x + delta).coerceIn(0, width - 1) else x
                    val sy = if (horizontal) y else (y + delta).coerceIn(0, height - 1)
                    val color = input[sy * width + sx]
                    val w = kernel[i]
                    a += ((color ushr 24) and 255) * w
                    r += ((color ushr 16) and 255) * w
                    g += ((color ushr 8) and 255) * w
                    b += (color and 255) * w
                }
                output[y * width + x] = (((a + 8) ushr 4) shl 24) or
                    (((r + 8) ushr 4) shl 16) or (((g + 8) ushr 4) shl 8) or ((b + 8) ushr 4)
            }
        }
    }
}

private val strips = LruCache<String, ImageBitmap>(128)
private val stripMutex = Mutex()

internal class ArtworkReflectionState(private val url: String) {
    var strip by mutableStateOf(strips.get(url))
        private set

    suspend fun prepare(bitmap: Bitmap) {
        if (strip != null || url.isBlank() || bitmap.isRecycled || bitmap.config == Bitmap.Config.HARDWARE) return
        strip = withContext(Dispatchers.Default) {
            stripMutex.withLock {
                strips.get(url) ?: run {
                    val width = CanvasReflectionMath.Width
                    val height = CanvasReflectionMath.Height
                    val sample = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                    Canvas(sample).drawBitmap(bitmap,
                        Rect(0, CanvasReflectionMath.sourceTop(bitmap.width, bitmap.height), bitmap.width, bitmap.height),
                        Rect(0, 0, width, height), Paint(Paint.FILTER_BITMAP_FLAG))
                    val pixels = IntArray(width * height)
                    sample.getPixels(pixels, 0, width, 0, 0, width, height)
                    sample.setPixels(CanvasReflectionMath.mirrorAndBlur(pixels, width, height), 0, width, 0, 0, width, height)
                    sample.asImageBitmap().also { strips.put(url, it) }
                }
            }
        }
    }
}

/** Text is a separate sibling, never blurred. Only the reflected texture and scrim overlap the image. */
@Composable
internal fun ArtworkReflectionLayer(strip: ImageBitmap?, modifier: Modifier = Modifier) {
    ComposeCanvas(
        modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                val edge = (16.dp.toPx() / size.height.coerceAtLeast(1f)).coerceIn(0.01f, 0.95f)
                drawRect(Brush.verticalGradient(0f to Color.Transparent, edge to Color.Black, 1f to Color.Black),
                    blendMode = BlendMode.DstIn)
            },
    ) {
        if (strip != null) {
            drawImage(strip, dstSize = IntSize(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1)),
                filterQuality = FilterQuality.Low)
        } else {
            drawRect(Color(0xFF3D424D))
        }
        drawRect(Brush.verticalGradient(
            0f to Color.Transparent, 0.24f to Color(0x40131822), 0.62f to Color(0xA8141822),
            1f to Color(0xDD151820),
        ))
    }
}
