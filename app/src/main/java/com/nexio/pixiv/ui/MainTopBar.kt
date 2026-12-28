package com.nexio.pixiv.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haooz.nexioui.icon.NexioIcons
import com.haooz.nexioui.icon.basic.Search
import com.haooz.nexioui.text.NexioText
import com.haooz.nexioui.theme.NexioTheme
import com.haooz.nexioui.topappbar.SharedScrollBehavior
import com.haooz.nexioui.topbarmaterial.TopBarMaterialState
import com.haooz.softglass.backdrop.GlassBackdrop
import com.nexio.pixiv.ui.components.CanvasDesign
import com.nexio.pixiv.ui.components.CodesignIconButton
import com.nexio.pixiv.ui.components.codesignSurface
import com.nexio.pixiv.ui.components.rememberPexiovWindowForm
import com.nexio.pixiv.ui.components.tabletNavRailStartPadding
import com.nexio.pixiv.data.I18n.t

/** Fixed floating title capsule. Scrolling contents render underneath without changing chrome size. */
@Suppress("UNUSED_PARAMETER")
@Composable
internal fun MainTopBar(
    title: String,
    isTablet: Boolean,
    scrollBehavior: SharedScrollBehavior,
    topBarMaterial: TopBarMaterialState,
    contentBackdrop: GlassBackdrop,
    resampleEpoch: Int,
    /** 采样轨道（侧栏展开 / 形变进度）：morph 过程中糊层逐帧重绘，跟手重采样。 */
    sampleTrack: () -> Float,
    onSearch: () -> Unit,
    showActions: Boolean,
    /** 手机横屏：右上角不再放搜索按钮（搜索改由底栏右下角圆钮承担，参考 MGAide 口径）。 */
    hideSearchAction: Boolean = false,
) {
    val statusBar = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val windowForm = rememberPexiovWindowForm()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isTablet && windowForm.isWideUi) Modifier.then(tabletNavRailStartPadding()) else Modifier)
            .padding(start = CanvasDesign.PageEdge, end = CanvasDesign.PageEdge, top = statusBar + CanvasDesign.GroupGap, bottom = CanvasDesign.GroupGap),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(
            modifier = Modifier
                .height(CanvasDesign.HeaderHeight)
                .codesignSurface(contentBackdrop)
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            NexioText(
                text = title,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = NexioTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
        if (showActions && !hideSearchAction) {
            CodesignIconButton(NexioIcons.Basic.Search, t("搜索"), contentBackdrop, onSearch)
        }
    }
}
