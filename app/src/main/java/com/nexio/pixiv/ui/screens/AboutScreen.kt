package com.nexio.pixiv.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.nexio.pixiv.ui.components.CodesignPreference as ArrowPreference
import com.nexio.pixiv.ui.components.CodesignCard as Card
import com.haooz.nexioui.cardexpand.CardExpand
import com.haooz.nexioui.icon.NexioIcons
import com.haooz.nexioui.icon.extended.ChevronForward
import com.haooz.nexioui.text.NexioText
import com.haooz.nexioui.theme.NexioTheme
import com.haooz.softglass.shape.continuousClip
import com.nexio.pixiv.data.I18n.t
import com.nexio.pixiv.ui.UpdateViewModel
import com.nexio.pixiv.ui.components.SettingsGroup
import com.nexio.pixiv.ui.components.CanvasDesign
import com.nexio.pixiv.ui.components.NexioSubPage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** 关于页：复用设置骨架、资料卡及分组控件。 */
@Composable
internal fun AboutScreen(
    updates: UpdateViewModel,
    onBack: () -> Unit,
    onOpenSecret: () -> Unit = {},
    onOpenUpdate: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    var thanksOpen by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    NexioSubPage(title = t("关于"), onBack = onBack, modifier = modifier,
        recordKey = listOf(thanksOpen, updates.summary)) { behavior, _, _ ->
        PreferenceBody(behavior, hasSmallTitle = false) {
            Card(modifier = Modifier.fillMaxWidth(), cornerRadius = CanvasDesign.GroupRadius) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    com.nexio.pixiv.ui.components.AppIcon(
                        size = 64.dp,
                        modifier = Modifier.continuousClip(16.dp)
                            // Preserve hidden entry and its original five-second hold.
                            .pointerInput(Unit) {
                                detectTapGestures(onPress = {
                                    val job = scope.launch { delay(5_000); onOpenSecret() }
                                    tryAwaitRelease()
                                    job.cancel()
                                })
                            },
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        NexioText("TokiCanvas", style = NexioTheme.textStyles.headline2,
                            color = NexioTheme.colorScheme.onSurface)
                        NexioText("v${com.nexio.pixiv.BuildConfig.VERSION_NAME}",
                            style = NexioTheme.textStyles.footnote1,
                            color = NexioTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            SettingsGroup(title = t("项目信息")) {
                    ArrowPreference(
                        title = t("检查更新"),
                        startAction = { SettingsLeadingIcon(SettingsGlyph.Update) },
                        modifier = Modifier.preferenceClip(RowPosition.First),
                        summary = updates.summary,
                        onClick = onOpenUpdate,
                    )
                    ArrowPreference(
                        title = "上游项目作者",
                        startAction = { SettingsLeadingIcon(SettingsGlyph.ContactsCircle) },
                        modifier = Modifier.preferenceClip(RowPosition.Middle),
                        summary = "Rinrroy / Pexiov",
                        onClick = { uriHandler.openUri("https://github.com/Rinrroy") },
                    )
                    ArrowPreference(
                        title = "上游源码仓库",
                        startAction = { SettingsLeadingIcon(SettingsGlyph.Link) },
                        modifier = Modifier.preferenceClip(RowPosition.Middle),
                        onClick = { uriHandler.openUri("https://github.com/Rinrroy/Pexiov") },
                    )
                    ArrowPreference(
                        title = "开源协议",
                        startAction = { SettingsLeadingIcon(SettingsGlyph.Notes) },
                        modifier = Modifier.preferenceClip(RowPosition.Middle),
                        summary = "AGPL-3.0",
                        onClick = { uriHandler.openUri("https://www.gnu.org/licenses/agpl-3.0.html") },
                    )
                    ArrowPreference(
                        title = "数据来源",
                        startAction = { SettingsLeadingIcon(SettingsGlyph.ListView) },
                        modifier = Modifier.preferenceClip(RowPosition.Last),
                        summary = "pixiv.net",
                        onClick = { uriHandler.openUri("https://www.pixiv.net") },
                    )
            }

            SettingsGroup(title = t("特别致谢")) {
                    val arrowRotation by animateFloatAsState(
                        targetValue = if (thanksOpen) -90f else 90f,
                        animationSpec = tween(durationMillis = 200),
                        label = "thanksArrow",
                    )
                    com.haooz.nexioui.basiccomponent.BasicComponent(
                        title = t("致谢名单"),
                        startAction = { SettingsLeadingIcon(SettingsGlyph.Favorites) },
                        modifier = Modifier.preferenceClip(RowPosition.Single),
                        onClick = { thanksOpen = !thanksOpen },
                        endActions = {
                            Icon(
                                imageVector = NexioIcons.ChevronForward,
                                contentDescription = if (thanksOpen) "收起" else "展开",
                                tint = NexioTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(18.dp)
                                    .rotate(arrowRotation),
                            )
                        },
                    )
                    CardExpand(visible = thanksOpen) {
                        Column(verticalArrangement = Arrangement.spacedBy(CanvasDesign.GroupGap)) {
                            ThanksRow("Pexiov 原图标设计", "Alittlejelly") {
                                uriHandler.openUri("https://github.com/Alittlejelly")
                            }
                            ThanksRow("功能与数据层参考", "Hikari-Pixiv") {
                                uriHandler.openUri("https://github.com/silorny/Hikari-Pixiv")
                            }
                            ThanksRow("UI 修改与横屏适配", "Sennagi") {
                                uriHandler.openUri("https://github.com/Sennagi")
                            }
                            ThanksRow("首次引导设计参考", "NexioSchedule") {
                                uriHandler.openUri("https://github.com/HaoZai000/NexioSchedule")
                            }
                            ThanksRow("NexioUI", "HaoZai000") {
                                uriHandler.openUri("https://github.com/HaoZai000/NexioUI")
                            }
                            ThanksRow("SoftGlass", "HaoZai000") {
                                uriHandler.openUri("https://github.com/HaoZai000/SoftGlass")
                            }
                            ThanksRow("Miuix", "Yukonga") {
                                uriHandler.openUri("https://github.com/compose-miuix-ui/miuix")
                            }
                            ThanksRow("OkHttp", "Square") {
                                uriHandler.openUri("https://github.com/square/okhttp")
                            }
                            ThanksRow("Coil", "Coil-kt") {
                                uriHandler.openUri("https://github.com/coil-kt/coil")
                            }
                            ThanksRow("技术支持", "SoxiaLiSA") {
                                uriHandler.openUri("https://github.com/SoxiaLiSA")
                            }
                            ThanksRow("Gson", "Google") {
                                uriHandler.openUri("https://github.com/google/gson")
                            }
                            ThanksRow("kotlinx-datetime", "JetBrains") {
                                uriHandler.openUri("https://github.com/Kotlin/kotlinx-datetime")
                            }
                            ThanksRow("AndroidX / Jetpack Compose", "Google") {
                                uriHandler.openUri("https://developer.android.com/jetpack/androidx")
                            }
                        }
                    }
            }
        }
    }
}

@Composable
private fun ThanksRow(name: String, author: String, onClick: () -> Unit) {
    ArrowPreference(
        title = name,
        startAction = { SettingsLeadingIcon(SettingsGlyph.ContactsCircle) },
        summary = author,
        modifier = Modifier.preferenceClip(RowPosition.Single),
        onClick = onClick,
    )
}
