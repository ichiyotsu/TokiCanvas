package com.nexio.pixiv.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.haooz.nexioui.icon.NexioIcons
import com.haooz.nexioui.icon.basic.Search
import com.haooz.nexioui.progressiveblurtopbar.ProgressiveBlurTopBar
import com.haooz.nexioui.topappbar.SharedScrollBehavior
import com.haooz.nexioui.topbarmaterial.TopBarMaterialState
import com.haooz.softglass.backdrop.GlassBackdrop
import com.nexio.pixiv.ui.components.CodesignIconButton
import com.nexio.pixiv.ui.components.CodesignPageHeader
import com.nexio.pixiv.ui.components.documentTopBarBlurHeight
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
    val windowForm = rememberPexiovWindowForm()
    val trailing: (@Composable () -> Unit)? = if (showActions && !hideSearchAction) {
        { CodesignIconButton(NexioIcons.Basic.Search, t("搜索"), contentBackdrop, onSearch) }
    } else null
    ProgressiveBlurTopBar(
        backdrop = contentBackdrop,
        height = documentTopBarBlurHeight(),
        tintIntensity = 0.12f,
        resampleKey = resampleEpoch,
        sampleTrack = {
            scrollBehavior.state.heightOffset + scrollBehavior.edge.scrolledPx +
                scrollBehavior.edge.overScrollPx + sampleTrack()
        },
        useFakeProgressiveBlur = true,
    ) {
        CodesignPageHeader(
            title = title,
            backdrop = contentBackdrop,
            scrollBehavior = scrollBehavior,
            modifier = if (isTablet && windowForm.isWideUi) Modifier.then(tabletNavRailStartPadding()) else Modifier,
            endAction = trailing,
        )
    }
}
