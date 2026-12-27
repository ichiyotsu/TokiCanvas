package com.nexio.pixiv.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import com.haooz.nexioui.theme.NexioTheme
import com.haooz.softglass.backdrop.GlassBackdrop
import com.haooz.softglass.backdrop.drawBackdrop
import com.haooz.softglass.backdrop.effects.blur
import com.nexio.pixiv.ui.glass.AppMaterialSettings

/*
 * Independent Compose implementation of the Codesign Beta chrome contract.
 * The existing SoftGlass renderer supplies actual backdrop sampling. No private
 * Toki source, font, account data, or key is copied into this AGPL derivative.
 */
internal data class CodesignMaterial(val blurDp: Int, val tintAlpha: Float)

internal fun codesignMaterial(level: String): CodesignMaterial = when (level) {
    "liquid" -> CodesignMaterial(8, 0.2125f)
    "balanced" -> CodesignMaterial(24, 0.6375f)
    "none" -> CodesignMaterial(0, 1f)
    else -> CodesignMaterial(16, 0.425f)
}

@Composable
internal fun Modifier.codesignSurface(
    backdrop: GlassBackdrop,
    shape: Shape = RoundedCornerShape(50),
): Modifier {
    val dark = NexioTheme.isDark
    val material = codesignMaterial(AppMaterialSettings.level)
    val tint = if (dark) Color(0xFF141417) else Color(0xFFF7F7F8)
    if (material.blurDp == 0 || !AppMaterialSettings.isFrostedCapable()) {
        return shadow(if (dark) 2.25.dp else 3.dp, shape, clip = false)
            .clip(shape)
            .background(tint)
    }
    return drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = { blur(material.blurDp.dp.toPx()) },
        shadow = null,
        onDrawSurface = { drawRect(tint.copy(alpha = material.tintAlpha)) },
        melt = false,
        pressLight = null,
    ).clip(shape)
}

@Composable
internal fun CodesignIconButton(
    icon: ImageVector,
    label: String,
    backdrop: GlassBackdrop,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    controlSize: Dp = 56.dp,
) {
    Box(
        modifier = modifier
            .size(controlSize)
            .codesignSurface(backdrop, CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = label, modifier = Modifier.size(24.dp), tint = NexioTheme.colorScheme.onSurface)
    }
}
