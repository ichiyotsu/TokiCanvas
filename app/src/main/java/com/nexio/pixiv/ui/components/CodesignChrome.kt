package com.nexio.pixiv.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.foundation.border
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.haooz.nexioui.text.NexioText
import com.haooz.nexioui.topappbar.SharedScrollBehavior
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import com.haooz.nexioui.theme.NexioTheme
import com.haooz.softglass.backdrop.GlassBackdrop
import com.haooz.softglass.backdrop.GlassEffectScope
import androidx.compose.ui.graphics.drawscope.DrawScope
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
    "liquid" -> CodesignMaterial(16, 0.2125f)
    "balanced" -> CodesignMaterial(48, 0.6375f)
    "none" -> CodesignMaterial(0, 1f)
    else -> CodesignMaterial(32, 0.425f)
}

/**
 * One Gaussian-backed capsule, retaining the detail page's directional edge
 * light without an optical-refraction shader or a second recorded backdrop.
 * Levels remain 25/50/75/100%, with an explicit no-sampling solid fallback.
 */
@Composable
internal fun Modifier.codesignSurface(
    backdrop: GlassBackdrop,
    shape: Shape = RoundedCornerShape(50),
    veilOverride: Color? = null,
    backdropAlpha: Float = 1f,
    shadowAlpha: Float = 1f,
    sampleBackdrop: Boolean = true,
): Modifier {
    val dark = NexioTheme.isDark
    val material = codesignMaterial(AppMaterialSettings.level)
    val tint = veilOverride ?: if (dark) Color(0xFF242428) else Color(0xFFF7F7F8)
    val solid = material.blurDp == 0 || !AppMaterialSettings.isFrostedCapable()
    val alpha = backdropAlpha.coerceIn(0f, 1f)
    val rim = NexioTheme.colorScheme.onSurface.copy(alpha = CanvasDesign.glassEdgeAlpha(dark) * alpha)
    val base = if (shadowAlpha > 0f) shadow(CanvasDesign.glassElevation(dark) * shadowAlpha.coerceIn(0f, 1f), shape, clip = false) else this
    if (solid) return base.clip(shape).background(tint.copy(alpha = alpha))
        .border(CanvasDesign.GlassEdge, rim, shape)
    if (!sampleBackdrop) return base.clip(shape).background(tint.copy(alpha = material.tintAlpha * alpha))
        .border(CanvasDesign.GlassEdge, rim, shape)
    val shapeBlock: () -> Shape = remember(shape) { { shape } }
    val effects: GlassEffectScope.() -> Unit = remember(material.blurDp) {
        { blur(material.blurDp.dp.toPx()) }
    }
    val surface: DrawScope.() -> Unit = remember(tint, material.tintAlpha) {
        { drawRect(tint.copy(alpha = material.tintAlpha)) }
    }
    return base.drawBackdrop(
        backdrop = backdrop,
        shape = shapeBlock,
        effects = effects,
        shadow = null,
        onDrawSurface = surface,
        layerBlock = { this.alpha = alpha },
        melt = false,
        pressLight = null,
    ).clip(shape).border(CanvasDesign.GlassEdge, rim, shape)
}

@Composable
internal fun CodesignIconButton(
    icon: ImageVector,
    label: String,
    backdrop: GlassBackdrop,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    controlSize: Dp = 56.dp,
) = CodesignToolbarIcon(
    onClick = onClick, backdrop = backdrop, icon = icon,
    contentDescription = label, modifier = modifier, buttonHeight = controlSize,
)

/** Actions inside an already sampled single capsule. No second blur or glass
 * layer on each icon; accessibility and touch feedback stay independent. */
@Composable
internal fun CodesignDockAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    busy: Boolean = false,
    iconTint: Color = NexioTheme.colorScheme.onSurface,
) {
    val pressLabel = rememberCodesignPressLabel()
    val labelEnabled = enabled && onLongClick == null && label.isNotBlank()
    Box(modifier.size(48.dp).clip(CircleShape)
        .trackCodesignPressLabel(pressLabel, labelEnabled)
        .combinedClickable(enabled = enabled, role = Role.Button, onClick = onClick, onLongClick = onLongClick ?: if (labelEnabled) pressLabel::show else null),
        contentAlignment = Alignment.Center) {
        if (busy) {
            androidx.compose.material3.CircularProgressIndicator(
                modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = iconTint,
            )
        } else {
            Icon(icon, contentDescription = label, modifier = Modifier.size(CanvasDesign.NavigationIcon),
                tint = if (enabled) iconTint else iconTint.copy(alpha = .45f))
        }
        CodesignPressLabel(label, pressLabel, labelEnabled)
    }
}

/** Shared icon-only action capsule. It is sized to its actions, not a second full-width navigation bar. */
@Composable
internal fun CodesignActionDock(
    backdrop: GlassBackdrop,
    actionCount: Int,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    if (actionCount <= 0) return
    Row(
        modifier = modifier
            .padding(start = CanvasDesign.HeaderEdge, end = CanvasDesign.HeaderEdge, bottom = bottomFloatingPadding())
            .widthIn(max = CanvasDesign.actionDockWidth(actionCount))
            .fillMaxWidth().height(CanvasDesign.NavigationHeight)
            .codesignSurface(backdrop).padding(CanvasDesign.NavigationInset),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/** Native Codesign title capsule adapted from TokiMusic 0.2.2 OverlayTitleHeader.
 * Keep the fixed 56dp surface and 64dp row separate so all controls align even
 * with long titles or font scaling. Nexio/SoftGlass remains the sample renderer.
 */
@Composable
internal fun CodesignPageHeader(
    title: String,
    backdrop: GlassBackdrop,
    scrollBehavior: SharedScrollBehavior,
    startAction: (@Composable () -> Unit)? = null,
    endAction: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onTitleClick: (() -> Unit)? = null,
    animateSubtitle: Boolean = false,
) {
    val detailSubtitle = subtitle?.trim()?.takeIf { it.isNotEmpty() }
    val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    val compactScale = (1.45f / fontScale).coerceAtMost(1f)
    LaunchedEffect(scrollBehavior) {
        scrollBehavior.state.heightOffsetLimit = -1f
    }
    // Both rows are independent surfaces, with one status bar inset for the whole header.
    Column(
        modifier = modifier.fillMaxWidth().statusBarsPadding()
            .padding(horizontal = CanvasDesign.HeaderEdge),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(CanvasDesign.HeaderExtent),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                Modifier.weight(1f, fill = false),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(CanvasDesign.HeaderGap),
            ) {
                startAction?.invoke()
                Box(Modifier.weight(1f, fill = false)
                    .height(CanvasDesign.HeaderControl)
                    .codesignSurface(backdrop)
                    .then(if (onTitleClick != null) Modifier.clickable(role = Role.Button, onClick = onTitleClick) else Modifier)
                    .padding(horizontal = CanvasDesign.HeaderTitleInset),
                    contentAlignment = Alignment.CenterStart) {
                    AnimatedContent(
                        targetState = title,
                        transitionSpec = {
                            (fadeIn(tween(180)) + slideInVertically(tween(300)) { it / 4 }) togetherWith
                                (fadeOut(tween(180)) + slideOutVertically(tween(300)) { -it / 4 })
                        },
                        label = "headerTitle",
                    ) { primary ->
                        NexioText(primary, fontSize = (22f * compactScale).sp,
                            lineHeight = (26f * compactScale).sp,
                            fontWeight = FontWeight.SemiBold, color = NexioTheme.colorScheme.onSurface,
                            maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            if (endAction != null) Box(Modifier.padding(start = CanvasDesign.HeaderGap)) { endAction() }
        }
        if (detailSubtitle != null) {
            Row(Modifier.fillMaxWidth().height(CanvasDesign.SubtitleExtent), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f, fill = false)
                    .height(CanvasDesign.SubtitleControl).codesignSurface(backdrop)
                    .padding(horizontal = CanvasDesign.HeaderTitleInset),
                    contentAlignment = Alignment.CenterStart) {
                    // Text retains its full string in accessibility semantics even when visually ellipsized.
                    if (animateSubtitle && android.animation.ValueAnimator.areAnimatorsEnabled()) {
                        AnimatedContent(
                            targetState = detailSubtitle,
                            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                            label = "detailSubtitle",
                        ) { displayed ->
                            CodesignSubtitleText(displayed, compactScale)
                        }
                    } else {
                        CodesignSubtitleText(detailSubtitle, compactScale)
                    }
                }
            }
        }
    }
}


/** Only an overflowing subtitle moves. Preserve full text semantics; respect system motion scale. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CodesignSubtitleText(title: String, scale: Float) {
    val textStyle = NexioTheme.textStyles.body2.copy(
        fontSize = (16f * scale).sp, lineHeight = (20f * scale).sp, fontWeight = FontWeight.Medium,
    )
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val motionEnabled = android.animation.ValueAnimator.areAnimatorsEnabled()
    BoxWithConstraints {
        val bound = with(density) { maxWidth.toPx() }
        val measured = remember(title, textStyle, density) {
            measurer.measure(AnnotatedString(title), style = textStyle, maxLines = 1, softWrap = false).size.width
        }
        val overflowed = measured > bound && bound > 0f
        val motion = if (overflowed && motionEnabled) Modifier.fillMaxWidth()
            .clipToBounds()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                val fade = minOf(12.dp.toPx() / size.width.coerceAtLeast(1f), 0.2f)
                drawRect(Brush.horizontalGradient(0f to Color.Transparent, fade to Color.Black,
                    1f - fade to Color.Black, 1f to Color.Transparent), blendMode = BlendMode.DstIn)
            }
            .basicMarquee(iterations = Int.MAX_VALUE, initialDelayMillis = 1300, velocity = 22.dp)
        else Modifier
        NexioText(title, modifier = motion, style = textStyle,
            color = NexioTheme.colorScheme.onSurface, maxLines = 1, softWrap = false,
            overflow = if (overflowed && motionEnabled) TextOverflow.Clip else TextOverflow.Ellipsis)
    }
}



/** TokiMusic Explore's separate 48dp glass filter chip geometry and roles,
 * not the old segmented control on an empty backdrop. Each chip samples the
 * sibling scrolling content and uses the shared surface presets.
 */
@Composable
internal fun CodesignFloatingFilterRow(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
) {
    val dark = NexioTheme.isDark
    val material = codesignMaterial(AppMaterialSettings.level)
    val shadowRadius = with(LocalDensity.current) { 1.5.dp.toPx() }
    Row(
        modifier.codesignFilterFade(visible).fillMaxWidth().padding(horizontal = CanvasDesign.HeaderEdge)
            .horizontalScroll(rememberScrollState(), enabled = visible)
            .then(if (visible) Modifier.selectableGroup() else Modifier),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val thinGlass = material.tintAlpha <= 0.425f && AppMaterialSettings.isFrostedCapable()
            val veil = when {
                !selected -> if (dark) Color(0xFF54545A) else Color(0xFFF7F7F8)
                dark && thinGlass -> Color(0xFFB0B0B6)
                dark -> Color(0xFFCDCDD3)
                else -> Color(0xFFB5B1C4)
            }
            val ink = when {
                dark && selected && !thinGlass -> Color(0xFF24242A)
                dark -> Color(0xFFF7F7F9)
                else -> Color(0xFF24242A)
            }
            Box(
                Modifier.heightIn(min = 48.dp)
                    .codesignSurface(backdrop, CircleShape, veil)
                    .then(if (visible) Modifier.selectable(selected, role = Role.Tab, onClick = { onSelect(index) }) else Modifier)
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                NexioText(label, color = ink, fontSize = 14.sp,
                    style = NexioTheme.textStyles.body2.copy(shadow = if (dark && thinGlass) Shadow(Color.Black.copy(alpha = 0.85f), blurRadius = shadowRadius) else null),
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1)
            }
        }
    }
}
