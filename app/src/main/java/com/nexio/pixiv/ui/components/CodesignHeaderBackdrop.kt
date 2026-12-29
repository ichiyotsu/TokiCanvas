package com.nexio.pixiv.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.haooz.nexioui.theme.NexioTheme
import com.haooz.softglass.backdrop.GlassBackdrop
import com.haooz.softglass.backdrop.GlassEffectScope
import com.haooz.softglass.backdrop.drawBackdrop
import com.haooz.softglass.backdrop.effects.blur
import com.nexio.pixiv.ui.glass.AppMaterialSettings

internal val LocalWholeHeaderBackdrop = staticCompositionLocalOf { false }

/**
 * One sampled Gaussian layer at constant strength through the actual last chrome row;
 * only the final 24dp fades to clear. A solid material uses the identical mask.
 * No filter, title or action is recorded into its own backdrop.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
internal fun CodesignHeaderBackdrop(
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    height: Dp = documentTopBarBlurHeight(),
    tintIntensity: Float = 0.12f,
    resampleKey: Int = 0,
    sampleTrack: () -> Float = { 0f },
    useFakeProgressiveBlur: Boolean = true,
    edgeFadeStart: Float = 0f,
    drawLayer: Boolean = true,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val totalHeight = height.coerceAtLeast(CanvasDesign.HeaderFadeExtent)
    val solid = AppMaterialSettings.isNoneTier() || !AppMaterialSettings.isFrostedCapable()
    val tint = NexioTheme.colorScheme.surface
    val radius = AppMaterialSettings.glassBlurDp()
    val shape: () -> Shape = remember { { RectangleShape } }
    val effects: GlassEffectScope.() -> Unit = remember(radius) { { blur(radius.dp.toPx()) } }
    Box(modifier) {
        if (drawLayer) key(resampleKey, solid) {
            Box(
                Modifier.fillMaxWidth().height(totalHeight)
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        sampleTrack()
                        drawContent()
                        val start = (size.height - CanvasDesign.HeaderFadeExtent.toPx()).coerceAtLeast(0f)
                        drawRect(brush = Brush.verticalGradient(
                            colors = listOf(Color.Black, Color.Transparent),
                            startY = start, endY = size.height.coerceAtLeast(start + 1f),
                        ), blendMode = BlendMode.DstIn)
                    }
                    .then(if (solid) Modifier.background(tint) else Modifier.drawBackdrop(
                        backdrop = backdrop, shape = shape, effects = effects,
                        shadow = null, melt = false, pressLight = null,
                        onDrawSurface = { drawRect(tint.copy(alpha = tintIntensity)) },
                    )),
            )
        }
        CompositionLocalProvider(LocalWholeHeaderBackdrop provides true) { content() }
    }
}
