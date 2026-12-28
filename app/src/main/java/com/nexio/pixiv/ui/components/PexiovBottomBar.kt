package com.nexio.pixiv.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import com.haooz.nexioui.bottombar.BottomBarItem
import com.haooz.nexioui.text.NexioText
import com.haooz.nexioui.theme.NexioTheme
import com.haooz.softglass.backdrop.GlassBackdrop
import com.nexio.pixiv.ui.morph.BottomDockBounds

/** 底栏高度。 */
val BottomBarHeight: Dp = 56.dp

/** 底栏与屏幕底边的间隙。 */
val BottomBarBottomGap: Dp = 8.dp

/** 五项共享同一视觉宽度与手势坐标，手机竖屏保留两侧 8dp。 */
internal const val PillWidthFraction = 1f

/** 当前主界面是否有底栏（平板走侧栏时为 false）；列表底部留白按它算。 */
val LocalHasBottomBar = staticCompositionLocalOf { true }

/**
 * 主界面五个页面列表的底部留白，统一 120dp（覆盖底栏、导航条与卡片间隙；横竖屏/平板同值）。
 * 各页 contentPadding.bottom 与个人页内边距统一用它。
 */
@Composable
fun bottomBarContentPadding(): Dp = 120.dp

/** Codesign floating navigation; all five original destinations and page callbacks are retained. */
@Composable
fun PexiovBottomBar(
    items: List<BottomBarItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    height: Dp = BottomBarHeight,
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
    val normal = if (dark) androidx.compose.ui.graphics.Color(0xFFF1F1F4) else androidx.compose.ui.graphics.Color(0xFF202024)
    val active = if (dark) androidx.compose.ui.graphics.Color(0xFFCDCDD3) else androidx.compose.ui.graphics.Color(0xFF29292D)
    val onActive = if (dark) androidx.compose.ui.graphics.Color(0xFF24242A) else androidx.compose.ui.graphics.Color.White
    DisposableEffect(dockBoundsKey) {
        onDispose { if (dockBoundsKey != null) BottomDockBounds.clear(dockBoundsKey) }
    }
    val selectLatest by rememberUpdatedState(onSelect)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    var dragTarget by remember(items.size) { mutableStateOf<Int?>(null) }
    BoxWithConstraints(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val pillWidth = if (horizontal) maxWidth * pillWidthFraction else
            (maxWidth - CanvasDesign.GroupGap * 2).coerceAtLeast(0.dp) * pillWidthFraction
        Row(
            modifier = Modifier
                .width(pillWidth)
                .height(height)
                .dockBoundsObserver(dockBoundsKey, fraction = 1f)
                .codesignSurface(backdrop)
                .padding(4.dp)
                .pointerInput(items.size, rtl) {
                    fun indexAt(position: Offset): Int {
                        val fraction = (position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 0.99999f)
                        val index = (fraction * items.size).toInt()
                        return if (rtl) items.lastIndex - index else index
                    }
                    detectHorizontalDragGestures(
                        onDragStart = { dragTarget = indexAt(it) },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            dragTarget = indexAt(change.position)
                        },
                        onDragEnd = {
                            dragTarget?.let(selectLatest)
                            dragTarget = null
                        },
                        onDragCancel = { dragTarget = null },
                    )
                }
                .selectableGroup(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                val highlighted = index == (dragTarget ?: selectedIndex)
                val ink = if (highlighted) onActive else normal
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(if (highlighted) active else androidx.compose.ui.graphics.Color.Transparent)
                        .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(index) })
                        .semantics { contentDescription = item.contentDescription ?: item.label },
                    contentAlignment = Alignment.Center,
                ) {
                    if (horizontal) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(item.icon, contentDescription = null, modifier = Modifier.size(iconSize), tint = ink)
                            NexioText(item.label, fontSize = labelFontSize, color = ink, maxLines = 1)
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Icon(item.icon, contentDescription = null, modifier = Modifier.size(iconSize), tint = ink)
                            if (highlighted) NexioText(item.label, fontSize = labelFontSize, color = ink, maxLines = 1)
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
