package com.nexio.pixiv.ui.screens

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.haooz.nexioui.topappbar.CollapsibleTopAppBarDefaults
import com.haooz.nexioui.topappbar.SharedScrollBehavior
import com.haooz.nexioui.window.isTabletWidth
import com.nexio.pixiv.ui.components.CanvasDesign
import com.nexio.pixiv.ui.components.LocalDocumentHeaderExtent

/** Fixed Codesign title shell: 64dp + two 8dp safe spacings. */
@Composable
internal fun homePadding(
    behavior: SharedScrollBehavior,
    horizontal: Dp = 0.dp,
    bottom: Dp = 0.dp,
    /** 标题栏下方固定头部（主界面分段控件区等）占掉的高度；顶距基准为 16dp（原 8dp + 额外 8dp）。 */
    extraTop: Dp = 0.dp,
): PaddingValues {
    val bars = WindowInsets.systemBars.asPaddingValues()
    return remember(behavior, bars, horizontal, bottom, extraTop) {
        object : PaddingValues {
            override fun calculateLeftPadding(layoutDirection: LayoutDirection) = horizontal
            override fun calculateRightPadding(layoutDirection: LayoutDirection) = horizontal
            override fun calculateBottomPadding() = bottom
            override fun calculateTopPadding() =
                bars.calculateTopPadding() + CanvasDesign.HeaderExtent + extraTop
        }
    }
}

/**
 * 二级页顶栏下方到第一块内容的额外留白，口径同 Nexio 文档页 `pageTopExtra`：
 * 有 `SmallTitle` 分组标题：平板 12 / 手机 0；无小标题：平板 24 / 手机 12。
 */
@Composable
internal fun pageTopExtra(hasSmallTitle: Boolean): Dp =
    pageTopExtra(isTabletWidth(), hasSmallTitle)

internal fun pageTopExtra(isTablet: Boolean, hasSmallTitle: Boolean): Dp =
    if (hasSmallTitle) {
        if (isTablet) 12.dp else 0.dp
    } else {
        if (isTablet) 24.dp else 12.dp
    }

/**
 * 二级页内容顶部内边距：`状态栏 + 折叠顶栏 + pageTopExtra + 固定头部高度`。
 *
 * 折叠大标题展开多出的高度由内容容器上的 `Modifier.collapsibleTopInset(scrollBehavior)`
 * 在布局期补齐；不要改用 `topBarContentTopPadding` 叠加，它已含当前顶栏全高，会重复计算。
 */
@Composable
internal fun subPageTopPadding(hasSmallTitle: Boolean, extra: Dp = 0.dp): Dp {
    val statusBar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    return statusBar + LocalDocumentHeaderExtent.current + pageTopExtra(hasSmallTitle) + extra
}

/**
 * The refresh header is drawn by Miuix with offset(y = contentPadding.top).
 * Its layout already shifts the list by the animated refresh height; anchoring
 * it at the same chrome-safe top as the list keeps the ring and caption in
 * the revealed space, not underneath sibling floating filter rows.
 *
 * The edit header is outside the PullToRefresh box, so its local top needs
 * only the same small content margin as the edit list.
 */
internal fun floatingFilterContentInset(visible: Boolean, measuredHeight: Dp): Dp =
    if (visible) 8.dp + measuredHeight.coerceAtLeast(48.dp) + 16.dp else 0.dp

internal fun homeRefreshIndicatorTop(
    titleTop: Dp,
    editing: Boolean,
    filtersVisible: Boolean,
    filterHeight: Dp,
): Dp = if (editing) 10.dp else titleTop + floatingFilterContentInset(filtersVisible, filterHeight)
