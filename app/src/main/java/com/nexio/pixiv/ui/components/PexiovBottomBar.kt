package com.nexio.pixiv.ui.components

import androidx.compose.foundation.background
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.haooz.nexioui.bottombar.BottomBarItem
import com.haooz.nexioui.text.NexioText
import com.haooz.nexioui.theme.NexioTheme
import com.haooz.softglass.backdrop.GlassBackdrop
import com.nexio.pixiv.ui.morph.BottomDockBounds

/** 编辑底栏按钮高度。主导航胶囊为 56dp（48dp 内容+双侧4dp）。 */
val BottomBarHeight: Dp = CanvasDesign.NavigationHeight

/** 底栏与屏幕底边的间隙。 */
val BottomBarBottomGap: Dp = 8.dp

/** 五项共享按钮宽度与手势坐标。 */
internal const val PillWidthFraction = 1f

/** 当前主界面是否有底栏（平板走侧栏时为 false）；列表底部留白按它算。 */
val LocalHasBottomBar = staticCompositionLocalOf { true }

/**
 * 主界面列表底部留白依实际导航胶囊高度、系统安全区和内容间距计算。
 * 各页 contentPadding.bottom 与个人页内边距统一用它。
 */
@Composable
fun bottomBarContentPadding(): Dp {
    return CanvasDesign.NavigationHeight + bottomFloatingPadding() + 16.dp
}

@Composable
internal fun bottomFloatingPadding(): Dp =
    maxOf(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 2.dp, 22.dp)

/** Codesign floating navigation; all five original destinations and page callbacks are retained. */
@Composable
fun PexiovBottomBar(
    items: List<BottomBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    height: Dp = CanvasDesign.NavigationHeight,
    /** 胶囊占可用宽度的比例；手机横屏底栏外层已限定宽度，传 1f 让胶囊铺满那一段。 */
    pillWidthFraction: Float = PillWidthFraction,
    /** 页签内容改为「图标在左、文字在右」横排（参考 MGAide 横屏导航胶囊）。 */
    horizontal: Boolean = false,
    iconSize: Dp = 24.dp,
    labelFontSize: TextUnit = 11.sp,
    /** 非空时把胶囊实际占位登记到 [BottomDockBounds]（主界面底栏用，供一镜到底判断卡片是否与底栏重叠）。 */
    dockBoundsKey: String? = null,
) {
    if (items.isEmpty()) return
    val dark = NexioTheme.isDark
    val ink = NexioTheme.colorScheme.onSurface
    val active = NexioTheme.colorScheme.onSurface.copy(alpha = if (dark) 0.16f else 0.12f)
    DisposableEffect(dockBoundsKey) {
        onDispose { if (dockBoundsKey != null) BottomDockBounds.clear(dockBoundsKey) }
    }
    val selectLatest by rememberUpdatedState(onSelect)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    var dragSlot by remember(items.size) { mutableStateOf<Float?>(null) }
    var pendingReleaseSlot by remember(items.size) { mutableStateOf<Float?>(null) }
    val centerAnim = remember(items.size) { Animatable(selectedIndex.coerceIn(0, items.lastIndex) + 0.5f) }
    LaunchedEffect(selectedIndex, dragSlot == null) {
        if (dragSlot == null) {
            // The release coordinate remains the rendered bridge until snapTo is complete.
            // A new drag/selection cancels this effect without clearing the visible position.
            pendingReleaseSlot?.let { release ->
                centerAnim.snapTo(release)
                if (pendingReleaseSlot == release) pendingReleaseSlot = null
            }
            // Cirro 300ms / 0.15 bounce, exactly TokiMotion.lensLeadingEdge.
            if (selectedIndex in items.indices) centerAnim.animateTo(selectedIndex + 0.5f, spring(dampingRatio = 0.85f, stiffness = 438.64908f))
        }
    }
    BoxWithConstraints(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        // Same sizing rule as FloatingNavBar: 64dp nominal widths, shrink only
        // for narrow devices. Canvas owns five entries rather than Music's three.
        val available = (maxWidth * pillWidthFraction).coerceAtMost(maxWidth).coerceAtLeast(1.dp)
        val inset = CanvasDesign.NavigationInset
        val itemWidth = CanvasDesign.navItemWidth(available, items.size)
        val itemHeight = (height - inset * 2).coerceAtLeast(1.dp)
        val itemWidthPx = with(LocalDensity.current) { itemWidth.toPx() }
        val width = itemWidth * items.size + inset * 2
        Box(
            Modifier.width(width).height(height).dockBoundsObserver(dockBoundsKey, fraction = 1f),
            contentAlignment = Alignment.Center,
        ) {
            // Music uses a separate backdrop sibling, allowing the selected
            // indicator to slide without re-recording the entire backdrop.
            Box(Modifier.matchParentSize().codesignSurface(backdrop, veilOverride = if (dark) Color(0xFF19191D) else Color(0xFFF7F7F8), sampleBackdrop = true))
            Box(
                Modifier.padding(inset).pointerInput(items.size, rtl, itemWidthPx) {
                    fun slotAt(position: Offset): Float {
                        val slot = (position.x / itemWidthPx.coerceAtLeast(1f))
                            .coerceIn(0.5f, items.size - 0.5f)
                        return if (rtl) items.size - slot else slot
                    }
                    detectHorizontalDragGestures(
                        onDragStart = { pendingReleaseSlot = null; dragSlot = slotAt(it) },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            dragSlot = slotAt(change.position)
                        },
                        onDragEnd = {
                            dragSlot?.let {
                                pendingReleaseSlot = it
                                selectLatest(it.toInt().coerceIn(0, items.lastIndex))
                            }
                            dragSlot = null
                        },
                        onDragCancel = { pendingReleaseSlot = dragSlot; dragSlot = null },
                    )
                },
            ) {
                if (selectedIndex in items.indices || dragSlot != null || pendingReleaseSlot != null) Box(
                    Modifier.size(itemWidth, itemHeight)
                        .align(Alignment.CenterStart)
                        .graphicsLayer {
                            val direction = if (rtl) -1 else 1
                            translationX = (dragSlot ?: pendingReleaseSlot ?: centerAnim.value).minus(0.5f) * itemWidthPx * direction
                        }
                        .background(active, RoundedCornerShape(50)),
                )
                Row(Modifier.selectableGroup(), verticalAlignment = Alignment.CenterVertically) {
                    items.forEachIndexed { index, item ->
                        val pressLabel = rememberCodesignPressLabel()
                        val label = item.contentDescription ?: item.label
                        Box(
                            modifier = Modifier.size(itemWidth, itemHeight)
                                .clip(RoundedCornerShape(50))
                                .trackCodesignPressLabel(pressLabel)
                                .combinedClickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    // A ripple on the preceding item competes visually with the one moving lens.
                                    indication = null,
                                    role = Role.Tab,
                                    onClick = { selectLatest(index) },
                                    onLongClick = pressLabel::show,
                                )
                                .semantics { contentDescription = label; selected = index == selectedIndex },
                            contentAlignment = Alignment.Center,
                        ) {
                            val itemInk = if (index == selectedIndex) ink else ink.copy(alpha = 0.72f)
                            Icon(item.icon, contentDescription = null,
                                modifier = Modifier.size(CanvasDesign.NavigationIcon), tint = itemInk)
                            CodesignPressLabel(label, pressLabel, dragSlot == null)
                        }
                    }
                }
            }
        }
    }
}

/**
 * 把本节点的根坐标矩形（或按 [fraction] 居中收窄后的子矩形）登记给 [BottomDockBounds]。
 * [fraction] = 1 表示节点本身就是可见胶囊（液态档 / 横屏胶囊 / 搜索圆钮）。
 */
internal fun Modifier.dockBoundsObserver(key: String?, fraction: Float): Modifier {
    if (key == null) return this
    return this.onGloballyPositioned { coords ->
        val bounds = coords.boundsInRoot()
        val width = bounds.width * fraction
        val left = bounds.left + (bounds.width - width) / 2f
        BottomDockBounds.put(key, Rect(left, bounds.top, left + width, bounds.bottom))
    }
}
