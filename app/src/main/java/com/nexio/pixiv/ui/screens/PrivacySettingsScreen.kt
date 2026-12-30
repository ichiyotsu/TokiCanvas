package com.nexio.pixiv.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexio.pixiv.ui.components.CodesignPreference as ArrowPreference
import com.haooz.nexioui.button.ButtonDefaults
import com.nexio.pixiv.ui.components.CodesignTextButton as FlatTextButton
import com.nexio.pixiv.ui.components.CodesignCard as Card
import com.haooz.nexioui.overlaydialog.NexioPopupHost
import com.nexio.pixiv.ui.components.CodesignDialog as OverlayDialog
import com.haooz.nexioui.scaffold.Scaffold
import com.haooz.nexioui.text.NexioText
import com.haooz.nexioui.theme.NexioTheme
import com.haooz.softglass.shape.continuousClip
import com.nexio.pixiv.BuildConfig
import com.nexio.pixiv.data.AppSettings
import com.nexio.pixiv.data.I18n.t
import com.nexio.pixiv.data.PrivacyConsent
import com.nexio.pixiv.ui.components.AppIcon
import com.nexio.pixiv.ui.components.CanvasDesign
import com.nexio.pixiv.ui.components.NexioSubPage
import com.nexio.pixiv.ui.components.SettingsGroup
import com.nexio.pixiv.ui.components.switches.SwitchPreference

/**
 * 设置 · 隐私与统计（复用设置骨架与分组）：
 * 紧凑应用资料卡及偏好组：匿名使用统计开关、隐私政策（撤回同意）、开源协议、项目仓库。
 * 撤回同意后 PrivacyConsent.consented 变 false，顶层会立刻回到隐私政策同意页。
 */
@Composable
internal fun PrivacySettingsScreen(onBack: () -> Unit, onOpenPolicy: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    var showRevoke by remember { mutableStateOf(false) }
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        popupHost = { NexioPopupHost() },
    ) { _ ->
        NexioSubPage(title = t("隐私与统计"), onBack = onBack,
            recordKey = AppSettings.analyticsEnabled) { behavior, _, _ ->
            PreferenceBody(behavior, hasSmallTitle = false) {
                Card(modifier = Modifier.fillMaxWidth(), cornerRadius = CanvasDesign.GroupRadius) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        AppIcon(size = 64.dp, modifier = Modifier.continuousClip(16.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            NexioText("TokiCanvas", style = NexioTheme.textStyles.headline2,
                                color = NexioTheme.colorScheme.onSurface)
                            NexioText("v${BuildConfig.VERSION_NAME}", style = NexioTheme.textStyles.footnote1,
                                color = NexioTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                SettingsGroup(title = t("隐私与统计")) {
                        SwitchPreference(
                            checked = AppSettings.analyticsEnabled,
                            onCheckedChange = { AppSettings.updateAnalyticsEnabled(it) },
                            title = t("匿名使用统计"),
                            startAction = { SettingsLeadingIcon(SettingsGlyph.ListView) },
                            modifier = Modifier.preferenceClip(RowPosition.First),
                            summary = t("只记录打开应用、搜索、看详情、星标、下载等事件和分类属性；不记搜索词、账号与具体作品，也不含广告标识。关掉后立刻停止并清空待发送队列"),
                        )
                        ArrowPreference(
                            title = t("隐私政策"),
                            startAction = { SettingsLeadingIcon(SettingsGlyph.Lock) },
                            modifier = Modifier.preferenceClip(RowPosition.Middle),
                            summary = t("查看完整隐私政策"),
                            endActions = {
                                NexioText(
                                    text = t("撤回同意"),
                                    color = Color(0xFFF44336),
                                    fontSize = 14.sp,
                                    modifier = Modifier.clickable { showRevoke = true },
                                )
                            },
                            onClick = onOpenPolicy,
                        )
                        ArrowPreference(
                            title = t("开源协议"),
                            startAction = { SettingsLeadingIcon(SettingsGlyph.Notes) },
                            modifier = Modifier.preferenceClip(RowPosition.Middle),
                            summary = "AGPL-3.0",
                            onClick = { uriHandler.openUri("https://www.gnu.org/licenses/agpl-3.0.html") },
                        )
                        ArrowPreference(
                            title = t("项目仓库"),
                            startAction = { SettingsLeadingIcon(SettingsGlyph.Link) },
                            modifier = Modifier.preferenceClip(RowPosition.Last),
                            summary = "github.com/Rinrroy/Pexiov",
                            onClick = { uriHandler.openUri("https://github.com/Rinrroy/Pexiov") },
                        )

                }
            }
        }

        OverlayDialog(
            show = showRevoke,
            title = t("撤回隐私政策同意"),
            summary = t("撤回后将停止匿名使用统计并清空待发送数据，需要重新同意隐私政策才能继续使用"),
            liquidGlassBackdrop = null,
            renderInRootScaffold = false,
            onDismissRequest = { showRevoke = false },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FlatTextButton(
                    text = t("取消"),
                    onClick = { showRevoke = false },
                    modifier = Modifier.weight(1f),
                )
                FlatTextButton(
                    text = t("撤回同意"),
                    onClick = {
                        showRevoke = false
                        PrivacyConsent.revoke()
                    },
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
