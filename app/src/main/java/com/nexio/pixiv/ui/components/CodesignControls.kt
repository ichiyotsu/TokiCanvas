package com.nexio.pixiv.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.haooz.nexioui.interaction.InteractiveHighlight
import com.haooz.nexioui.motion.morphSourceExclusion
import com.haooz.softglass.glass.CustomizeFill
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Indication
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.draw.shadow
import com.haooz.softglass.shape.ContinuousRoundedRectangle
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.haooz.nexioui.button.ButtonDefaults
import com.haooz.nexioui.button.ButtonColors
import com.haooz.nexioui.overlaydialog.DialogDefaults
import com.haooz.nexioui.overlaydialog.OverlayDialog as RenderDialog
import com.haooz.nexioui.overlaydialog.LocalOverlayDialogBackdrop
import com.haooz.nexioui.navigationback.LocalNexioPredictiveBackEnabled
import com.haooz.nexioui.dropdown.OptionDropdownMenu as RenderDropdown
import com.haooz.nexioui.dropdown.DropdownColors
import com.haooz.nexioui.dropdown.DropdownDefaults
import com.haooz.nexioui.dropdown.DropdownEntry
import com.haooz.nexioui.basiccomponent.BasicComponentColors
import com.haooz.nexioui.basiccomponent.BasicComponentDefaults
import com.haooz.nexioui.button.TextButtonColors
import com.haooz.nexioui.card.Card as NativeCard
import com.haooz.nexioui.card.CardColors
import com.haooz.nexioui.card.CardDefaults
import com.haooz.nexioui.card.PressFeedbackType
import com.haooz.nexioui.text.NexioText
import com.haooz.nexioui.theme.NexioTheme
import com.haooz.softglass.backdrop.GlassBackdrop
import com.haooz.softglass.glass.GlassFill
import com.haooz.softglass.glass.GlassTone
import com.haooz.softglass.glass.ThemeFill
import com.haooz.softglass.glass.BrightTone

/** Shared product-level tokens, independent of the upstream rendering machinery. */
internal object CanvasDesign {
    val PageEdge = 16.dp
    // TokiMusic 0.2.2 OverlayTitleHeader: 64dp row including vertical breathing
    // room, 56dp capsules, 24dp edges, 12dp between controls.
    val HeaderControl = 56.dp
    val HeaderHeight = HeaderControl
    val HeaderExtent = 64.dp
    val HeaderEdge = 24.dp
    val HeaderGap = 12.dp
    val HeaderTitleInset = 16.dp
    val SubtitleControl = 48.dp
    val SubtitleExtent = 56.dp
    fun headerExtent(subtitle: String?): Dp = HeaderExtent + if (subtitle.isNullOrBlank()) 0.dp else SubtitleExtent
    // Compact icon-only dock: 48dp selection + 4dp inset, 56dp outer extent.
    val NavigationItem = 56.dp
    val NavigationInset = 8.dp
    val NavigationHeight = NavigationItem + NavigationInset * 2
    val NavigationItemWidth = 64.dp
    val NavigationIcon = 24.dp
    val NavigationAction = 56.dp
    val NavigationActionGap = 8.dp
    fun navItemWidth(available: Dp, count: Int): Dp = if (count <= 0) 0.dp else minOf(NavigationItemWidth, ((available - NavigationInset * 2) / count).coerceAtLeast(1.dp))
    fun actionDockWidth(count: Int): Dp = NavigationItemWidth * count.coerceAtLeast(0).toFloat() + NavigationInset * 2
    fun viewerControlSize(available: Dp, count: Int): Dp =
        if (count <= 0) HeaderControl else ((available - 8.dp * count) / count.toFloat()).coerceIn(40.dp, HeaderControl)

    fun stretchScaleX(progress: Float): Float = 1f + 0.10f * progress.coerceIn(0f, 1f)
    fun stretchScaleY(progress: Float): Float = 1f + 0.08f * progress.coerceIn(0f, 1f)
    val GlassEdge = 0.5.dp
    fun glassEdgeAlpha(dark: Boolean): Float = if (dark) 0.10f else 0.06f
    fun glassElevation(dark: Boolean): Dp = if (dark) 1.dp else 1.5.dp
    val GroupGap = 8.dp
    val GroupRadius = 20.dp
    val InnerRadius = 8.dp
    val Pill = RoundedCornerShape(50)
    val Motion = CubicBezierEasing(0.20f, 0f, 0.80f, 1f)
    const val Quick = 120
    const val Standard = 200
    const val Shared = 300
}

/** Preserve the renderer's press/long-press handling and image clipping while owning the card geometry. */
@Composable
fun CodesignCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = CanvasDesign.GroupRadius,
    insideMargin: PaddingValues = PaddingValues(0.dp),
    colors: CardColors = CardDefaults.defaultColors(),
    content: @Composable ColumnScope.() -> Unit,
) = NativeCard(modifier, cornerRadius, insideMargin, colors, content)

@Composable
fun CodesignCard(
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = CanvasDesign.GroupRadius,
    insideMargin: PaddingValues = PaddingValues(0.dp),
    colors: CardColors = CardDefaults.defaultColors(),
    pressFeedbackType: PressFeedbackType = PressFeedbackType.None,
    showIndication: Boolean = true,
    holdDownState: Boolean = false,
    onLongPress: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) = NativeCard(onClick, modifier, cornerRadius, insideMargin, colors, pressFeedbackType,
    showIndication, holdDownState, onLongPress, content)

/** Native accessibility and press feedback; all text actions share the same neutral capsule. */
@Composable
fun CodesignTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cornerRadius: Dp = 100.dp,
    minWidth: Dp = ButtonDefaults.MinWidth,
    minHeight: Dp = 48.dp,
    colors: TextButtonColors = ButtonDefaults.textButtonColors(
        color = NexioTheme.colorScheme.surfaceContainerHighest,
        textColor = NexioTheme.colorScheme.onSurface,
        alpha = 1f,
    ),
    insideMargin: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    textStyle: TextStyle? = null,
    textColor: Color? = null,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val bg = if (enabled) colors.color.copy(alpha = colors.alpha) else colors.disabledColor
    val ink = if (enabled) textColor ?: colors.textColor else colors.disabledTextColor
    val source = interactionSource ?: remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .defaultMinSize(minWidth = minWidth, minHeight = minHeight)
            .clip(shape)
            .background(bg)
            .clickable(interactionSource = source, indication = indication, enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(insideMargin),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NexioText(text = text, style = (textStyle ?: NexioTheme.textStyles.button).copy(fontWeight = FontWeight.Medium),
            color = ink)
    }
}

/** Compact readable group labels. */
@Composable
fun CodesignSectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    textColor: Color = NexioTheme.colorScheme.onSurfaceVariant,
    insideMargin: PaddingValues = PaddingValues(start = 4.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
    hasWallpaper: Boolean = false,
) {
    NexioText(text = text, style = NexioTheme.textStyles.subtitle.copy(fontWeight = FontWeight.SemiBold),
        color = textColor, modifier = modifier.padding(insideMargin))
}

/** One filter component for all feeds, search, favorites and profile. It stays outside the
 * recorded page layer when appropriate. No recursive backdrop sampling: transparent existing
 * parent chrome retains its original real blur. Press/drag/cancel use one selected state. */
@Suppress("UNUSED_PARAMETER")
@Composable
fun CodesignFilterBar(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    containerHeight: Dp = 42.dp,
    surfaceAlpha: Float = 1f,
    selectOnPress: Boolean = false,
    freezeKey: Int = 0,
    alignKey: Int = 0,
    visible: Boolean = true,
) {
    if (options.isEmpty()) return
    val dark = NexioTheme.isDark
    val active = if (dark) Color(0xFFCDCDD3) else NexioTheme.colorScheme.primary
    val onActive = if (dark) Color(0xFF24242A) else NexioTheme.colorScheme.onPrimary
    val idle = Color.Transparent
    val idleInk = if (dark) Color(0xFFE2E2E6) else Color(0xFF313139)
    val latest by rememberUpdatedState(onSelect)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    var dragged by remember(options, freezeKey, alignKey) { mutableStateOf<Int?>(null) }
    Row(
        modifier = modifier.codesignFilterFade(visible)
            .heightIn(min = containerHeight)
            .codesignSurface(backdrop, CanvasDesign.Pill)
            .padding(3.dp)
            .then(if (visible) Modifier.pointerInput(options, rtl, freezeKey, alignKey) {
                fun indexAt(position: Offset): Int {
                    val index = ((position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 0.9999f) * options.size).toInt()
                    return if (rtl) options.lastIndex - index else index
                }
                detectHorizontalDragGestures(
                    onDragStart = { dragged = indexAt(it) },
                    onHorizontalDrag = { change, _ -> change.consume(); dragged = indexAt(change.position) },
                    onDragEnd = { dragged?.let(latest); dragged = null },
                    onDragCancel = { dragged = null },
                )
            } else Modifier)
            .then(if (visible) Modifier.selectableGroup() else Modifier),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEachIndexed { i, label ->
            val chosen = i == (dragged ?: selectedIndex)
            val bg by animateColorAsState(if (chosen) active else idle,
                tween(CanvasDesign.Quick, easing = CanvasDesign.Motion), label = "filterSurface")
            val ink by animateColorAsState(if (chosen) onActive else idleInk,
                tween(CanvasDesign.Quick, easing = CanvasDesign.Motion), label = "filterInk")
            Box(Modifier.weight(1f).heightIn(min = (containerHeight - 6.dp).coerceAtLeast(36.dp))
                .clip(CanvasDesign.Pill).background(bg)
                .then(if (visible) Modifier.selectable(selected = i == selectedIndex, role = Role.Tab) { latest(i) } else Modifier)
                .padding(horizontal = 6.dp, vertical = 4.dp), contentAlignment = Alignment.Center) {
                NexioText(label, style = NexioTheme.textStyles.footnote1, color = ink,
                    fontWeight = if (chosen) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun CodesignFlatIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    backgroundColor: Color = NexioTheme.colorScheme.surfaceContainerHighest,
    cornerRadius: Dp = 100.dp,
    minHeight: Dp = 48.dp,
    minWidth: Dp = 48.dp,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(modifier = modifier.defaultMinSize(minWidth = minWidth, minHeight = minHeight)
        .clip(shape).background(if (enabled) backgroundColor else NexioTheme.colorScheme.disabledSecondaryVariant)
        .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center) { content() }
}

@Composable
fun CodesignFilledButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cornerRadius: Dp = 100.dp,
    minWidth: Dp = ButtonDefaults.MinWidth,
    minHeight: Dp = 48.dp,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    insideMargin: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
    content: @Composable RowScope.() -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.material3.LocalContentColor provides
            (if (enabled) colors.contentColor else colors.disabledContentColor),
    ) {
        Row(modifier.defaultMinSize(minWidth = minWidth, minHeight = minHeight)
            .clip(RoundedCornerShape(cornerRadius))
            .background(if (enabled) colors.color else colors.disabledColor)
            .clickable(source, indication, enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(insideMargin),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

@Composable
fun CodesignGlassTextButton(
    text: String,
    onClick: () -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    minHeight: Dp = 48.dp,
    primary: Boolean = true,
    fillColor: Color? = null,
    textColor: Color? = null,
) = com.haooz.nexioui.textbutton.TextButton(
    text, onClick, backdrop, modifier, enabled, minHeight, primary, fillColor,
    textColor ?: if (primary && fillColor == null) NexioTheme.colorScheme.onPrimary else NexioTheme.colorScheme.onSurface,
)

/** Theme and safe-area policy for the existing back-aware modal renderer. */
@Composable
fun CodesignDialog(
    show: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    titleColor: Color = NexioTheme.colorScheme.onSurface,
    summary: String? = null,
    summaryColor: Color = NexioTheme.colorScheme.onSurfaceVariant,
    backgroundColor: Color = NexioTheme.colorScheme.surfaceContainer,
    liquidGlassBackdrop: GlassBackdrop? = LocalOverlayDialogBackdrop.current,
    enableWindowDim: Boolean = true,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    enablePredictiveBackGesture: Boolean = LocalNexioPredictiveBackEnabled.current,
    outsideMargin: DpSize = DpSize(12.dp, 12.dp),
    insideMargin: DpSize = DpSize(16.dp, 16.dp),
    defaultWindowInsetsPadding: Boolean = true,
    renderInRootScaffold: Boolean = true,
    content: @Composable () -> Unit,
) {
    val modalPresence = LocalCodesignModalPresence.current
    // Deliberately leave Nexio's built-in centered title/summary empty.
    // One start-aligned content column supplies all Codesign dialog text.
    RenderDialog(
        show = show,
        modifier = modifier
            .shadow(CanvasDesign.glassElevation(NexioTheme.isDark), ContinuousRoundedRectangle(DialogDefaults.CornerRadius), clip = false)
            .border(CanvasDesign.GlassEdge, NexioTheme.colorScheme.onSurface.copy(alpha = CanvasDesign.glassEdgeAlpha(NexioTheme.isDark)), ContinuousRoundedRectangle(DialogDefaults.CornerRadius)),
        title = null,
        titleColor = titleColor,
        summary = null,
        summaryColor = summaryColor,
        backgroundColor = backgroundColor,
        liquidGlassBackdrop = liquidGlassBackdrop,
        enableWindowDim = enableWindowDim,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        enablePredictiveBackGesture = enablePredictiveBackGesture,
        outsideMargin = outsideMargin,
        insideMargin = insideMargin,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        renderInRootScaffold = codesignDialogAtRoot(LocalCodesignAppModalHost.current, renderInRootScaffold),
        content = {
            TrackCodesignModalPresence(modalPresence)
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
                title?.takeIf { it.isNotBlank() }?.let {
                    NexioText(
                        text = it,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        color = titleColor,
                        fontSize = NexioTheme.textStyles.title4.fontSize,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Start,
                    )
                }
                summary?.takeIf { it.isNotBlank() }?.let {
                    NexioText(
                        text = it,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        color = summaryColor,
                        fontSize = NexioTheme.textStyles.body1.fontSize,
                        textAlign = TextAlign.Start,
                    )
                }
                content()
            }
        },
    )
}

/** Pexiov-style selection is a trailing accent check, not a filled row.
 * The Nexio renderer retains nested menus, focus, back, and drag selection. */
@Composable
fun codesignDropdownColors(): DropdownColors {
    val c = NexioTheme.colorScheme
    return DropdownDefaults.dropdownColors(
        contentColor = c.onSurface, summaryColor = c.onSurfaceVariant,
        selectedContentColor = c.onSurface, selectedSummaryColor = c.onSurfaceVariant,
        containerColor = Color.Transparent,
        selectedContainerColor = Color.Transparent,
        selectedIndicatorColor = c.primary,
    )
}

@Composable
fun CodesignDropdown(
    entries: List<DropdownEntry>,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    dropdownColors: DropdownColors = codesignDropdownColors(),
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    liquidGlassBackdrop: GlassBackdrop? = null,
    collapseExtra: DpSize = DpSize(14.dp, 10.dp),
) = RenderDropdown(
    entries, title, modifier, titleColor, summary, summaryColor, dropdownColors,
    startAction, bottomAction, insideMargin, maxHeight, enabled, renderInRootScaffold,
    collapseOnSelection, onExpandedChange, liquidGlassBackdrop, collapseExtra,
)

@Composable
fun CodesignDropdown(
    entry: DropdownEntry,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    dropdownColors: DropdownColors = codesignDropdownColors(),
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    renderInRootScaffold: Boolean = true,
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    liquidGlassBackdrop: GlassBackdrop? = null,
    collapseExtra: DpSize = DpSize(14.dp, 10.dp),
) = RenderDropdown(
    entry, title, modifier, titleColor, summary, summaryColor, dropdownColors,
    startAction, bottomAction, insideMargin, maxHeight, enabled, renderInRootScaffold,
    collapseOnSelection, onExpandedChange, liquidGlassBackdrop, collapseExtra,
)

// One Gaussian capsule for all detail/viewer and main toolbar actions. Preserve
// morph source tracking, press highlight, custom icon slots and click haptics.
@Composable
fun CodesignToolbarIcon(
    onClick: () -> Unit,
    backdrop: GlassBackdrop,
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    iconSize: Dp = 24.dp,
    iconOffset: DpOffset = DpOffset.Zero,
    buttonHeight: Dp = CanvasDesign.HeaderControl,
    highlightRadiusScale: Float = 1f,
    backdropAlpha: Float = 1f,
    shadowAlpha: Float = 1f,
    contentAlpha: Float = 1f,
    pressFrozen: () -> Boolean = { false },
    iconTint: Color = NexioTheme.colorScheme.onSurface,
    containerColor: Color = Color.Unspecified,
    performHapticFeedback: Boolean = true,
    enabled: Boolean = true,
    fill: GlassFill = ThemeFill,
    tone: GlassTone = BrightTone,
    morphSourceExclusionId: Any? = null,
    onLongClick: (() -> Unit)? = null,
) = CodesignToolbarIcon(
    onClick = onClick, backdrop = backdrop, contentDescription = contentDescription,
    modifier = modifier, buttonHeight = buttonHeight, highlightRadiusScale = highlightRadiusScale,
    backdropAlpha = backdropAlpha, shadowAlpha = shadowAlpha, contentAlpha = contentAlpha,
    pressFrozen = pressFrozen, containerColor = containerColor,
    performHapticFeedback = performHapticFeedback, enabled = enabled,
    fill = fill, tone = tone, morphSourceExclusionId = morphSourceExclusionId, onLongClick = onLongClick,
) {
    Icon(icon, contentDescription = null,
        modifier = Modifier.size(iconSize).offset(iconOffset.x, iconOffset.y),
        tint = if (iconTint == Color.Unspecified) NexioTheme.colorScheme.onSurface else iconTint)
}

@Composable
fun CodesignToolbarIcon(
    onClick: () -> Unit,
    backdrop: GlassBackdrop,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    buttonHeight: Dp = CanvasDesign.HeaderControl,
    highlightRadiusScale: Float = 1f,
    backdropAlpha: Float = 1f,
    shadowAlpha: Float = 1f,
    contentAlpha: Float = 1f,
    pressFrozen: () -> Boolean = { false },
    containerColor: Color = Color.Unspecified,
    performHapticFeedback: Boolean = true,
    enabled: Boolean = true,
    fill: GlassFill = ThemeFill,
    tone: GlassTone = BrightTone,
    morphSourceExclusionId: Any? = null,
    onLongClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val dark = NexioTheme.isDark
    val latestFrozen by rememberUpdatedState(pressFrozen)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressLabel = rememberCodesignPressLabel()
    val labelEnabled = enabled && onLongClick == null && !contentDescription.isNullOrBlank() && !pressFrozen()
    LaunchedEffect(labelEnabled) { if (!labelEnabled) pressLabel.end() }
    val stretch by animateFloatAsState(if (enabled && pressed && !pressFrozen() && android.animation.ValueAnimator.areAnimatorsEnabled()) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.98f, stiffness = 500f), label = "codesignPressStretch")
    val highlight = remember(scope, dark, highlightRadiusScale) {
        InteractiveHighlight(animationScope = scope, isDark = { dark },
            radiusScale = { highlightRadiusScale }, pressFrozen = { latestFrozen() },
            useGlassLight = { false })
    }
    val exclusion = morphSourceExclusionId?.let { Modifier.morphSourceExclusion(it) } ?: Modifier
    val customColor = if (containerColor != Color.Unspecified) containerColor
        else (fill as? CustomizeFill)?.color
    Box(modifier.then(exclusion).wrapContentSize().size(buttonHeight)
        .graphicsLayer {
            val press = if (latestFrozen()) 0f else stretch
            scaleX = CanvasDesign.stretchScaleX(press)
            scaleY = CanvasDesign.stretchScaleY(press)
            alpha = contentAlpha.coerceIn(0f, 1f)
        }, contentAlignment = Alignment.Center) {
        // Clip the actual backdrop draw as well as the foreground. The sibling shadow
        // stays outside the clip so the circular action has no sampled polygonal fringe.
        Box(Modifier.matchParentSize()
            .then(if (shadowAlpha > 0f) Modifier.shadow(CanvasDesign.glassElevation(dark) * shadowAlpha.coerceIn(0f, 1f), CircleShape, clip = false) else Modifier)
            .clip(CircleShape)
            .codesignSurface(backdrop, CircleShape, customColor, backdropAlpha = backdropAlpha, shadowAlpha = 0f))
        Box(Modifier.matchParentSize().clip(CircleShape)
            .then(highlight.modifier)
            .then(if (enabled) highlight.gestureModifier else Modifier)
            .trackCodesignPressLabel(pressLabel, labelEnabled)
            .combinedClickable(enabled = enabled, role = Role.Button,
                interactionSource = interactionSource, indication = null,
                onLongClick = if (enabled) (onLongClick ?: if (labelEnabled) pressLabel::show else null) else null,
                onClick = {
                    if (performHapticFeedback) haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                    onClick()
                })
            .then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier))
        Box(contentAlignment = Alignment.Center) { content() }
        CodesignPressLabel(contentDescription, pressLabel, labelEnabled)
    }
}

@Composable
fun CodesignPreference(
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    startAction: @Composable (() -> Unit)? = null,
    endActions: @Composable RowScope.() -> Unit = {},
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
    onClick: (() -> Unit)? = null,
    holdDownState: Boolean = false,
    enabled: Boolean = true,
) = com.haooz.nexioui.arrowpreference.ArrowPreference(
    title, modifier.fillMaxWidth().heightIn(min = 56.dp)
        .background(NexioTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.8f)), titleColor, summary, summaryColor,
    startAction, endActions, bottomAction, insideMargin, onClick, holdDownState, enabled
)

@Composable
fun CodesignInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    insideMargin: DpSize = DpSize(16.dp, 12.dp),
    cornerRadius: Dp = 20.dp,
    label: String = "",
    useLabelAsPlaceholder: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = NexioTheme.textStyles.main,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    maxLength: Int = Int.MAX_VALUE,
    requestFocus: Boolean = false,
) = com.haooz.nexioui.textfield.TextField(
    value, onValueChange, modifier, insideMargin, cornerRadius, label, useLabelAsPlaceholder,
    enabled, readOnly, textStyle, leadingIcon, trailingIcon, singleLine, maxLines, minLines,
    maxLength, requestFocus,
)
@Composable
fun CodesignInput(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    insideMargin: DpSize = DpSize(16.dp, 12.dp),
    cornerRadius: Dp = 20.dp,
    label: String = "",
    useLabelAsPlaceholder: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = NexioTheme.textStyles.main,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    requestFocus: Boolean = false,
) = com.haooz.nexioui.textfield.TextField(
    value, onValueChange, modifier, insideMargin, cornerRadius, label, useLabelAsPlaceholder,
    enabled, readOnly, textStyle, leadingIcon, trailingIcon, singleLine, maxLines, minLines,
    requestFocus,
)
