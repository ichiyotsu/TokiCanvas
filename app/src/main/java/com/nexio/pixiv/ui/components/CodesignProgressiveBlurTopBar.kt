package com.nexio.pixiv.ui.components

import android.os.Build
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.haooz.nexioui.progressiveblurtopbar.ProgressiveBlurTopBar
import com.haooz.softglass.backdrop.GlassBackdrop
import com.nexio.pixiv.ui.glass.AppMaterialSettings

/** Nexio's COUI implementation returns an unmodified modifier below API 33.
 * Use its readable fading scrim there; floating capsules still sample with
 * API 31 RenderEffect, and newer devices retain the real progressive Gaussian. */
@Composable
internal fun CodesignProgressiveBlurTopBar(
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    height: Dp = Dp.Unspecified,
    tintIntensity: Float = 0.2f,
    resampleKey: Int = 0,
    sampleTrack: () -> Float = { 0f },
    edgeFadeStart: Float = 0.88f,
    useFakeProgressiveBlur: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    ProgressiveBlurTopBar(
        backdrop = backdrop,
        modifier = modifier,
        height = height,
        tintIntensity = tintIntensity,
        resampleKey = resampleKey,
        sampleTrack = sampleTrack,
        edgeFadeStart = edgeFadeStart,
        useFakeProgressiveBlur = useFakeProgressiveBlur,
        useGradientMask = Build.VERSION.SDK_INT < 33 || AppMaterialSettings.isNoneTier(),
        content = content,
    )
}
