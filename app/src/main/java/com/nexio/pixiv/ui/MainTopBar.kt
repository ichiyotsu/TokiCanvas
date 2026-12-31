package com.nexio.pixiv.ui

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
import com.haooz.nexioui.icon.NexioIcons
import com.haooz.nexioui.icon.basic.Search
import com.haooz.nexioui.icon.extended.ChevronBackward
import com.nexio.pixiv.ui.components.CodesignProgressiveBlurTopBar as ProgressiveBlurTopBar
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
    onTitleClick: (() -> Unit)? = null,
    extraAction: (@Composable () -> Unit)? = null,
    onBack: (() -> Unit)? = null,
) {
    val windowForm = rememberPexiovWindowForm()
    val leading: (@Composable () -> Unit)? = if (onBack != null) {
        { CodesignIconButton(NexioIcons.ChevronBackward, t("返回"), contentBackdrop, onBack) }
    } else null
    val trailing: (@Composable () -> Unit)? = if (showActions || extraAction != null) {
        { Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            extraAction?.invoke()
            if (showActions) CodesignIconButton(NexioIcons.Basic.Search, t("搜索"), contentBackdrop, onSearch)
        } }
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
            startAction = leading,
            endAction = trailing,
            onTitleClick = onTitleClick,
        )
    }
}
