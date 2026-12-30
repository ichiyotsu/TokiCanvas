package com.nexio.pixiv.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.haooz.nexioui.icon.NexioIcons
import com.haooz.nexioui.icon.extended.*
import com.nexio.pixiv.ui.components.CodesignPreference as ArrowPreference
import com.haooz.nexioui.button.ButtonDefaults
import com.nexio.pixiv.ui.components.CodesignTextButton as FlatTextButton
import com.nexio.pixiv.ui.components.CodesignCard as Card
import com.nexio.pixiv.ui.components.CodesignDialog as OverlayDialog
import com.haooz.nexioui.overlaydialog.overlayDialogBackdrop
import com.haooz.nexioui.scrolledge.scrollEdge
import com.haooz.nexioui.text.NexioText
import com.haooz.nexioui.theme.NexioTheme
import com.haooz.nexioui.topappbar.SharedScrollBehavior
import com.haooz.softglass.backdrop.GlassBackdrop
import com.nexio.pixiv.data.AuthManager
import com.nexio.pixiv.data.I18n.t
import com.nexio.pixiv.ui.components.CanvasDesign
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import com.nexio.pixiv.ui.components.SettingsGroup

/**
 * 我的：账号信息与登录入口；设备偏好都挪到二级页 [SettingsPage]。
 */
@Composable
fun SettingsScreen(
    backdrop: GlassBackdrop,
    scrollBehavior: SharedScrollBehavior,
    favorites: com.nexio.pixiv.data.FavoritesStore,
    visible: Boolean,
    onOpenFavorites: () -> Unit,
    onOpenProfile: (Long) -> Unit,
    onLogin: () -> Unit,
    onTokenLogin: () -> Unit,
    onAccount: () -> Unit,
    onOpenFollowing: () -> Unit,
    onLogout: () -> Unit,
    syncing: Boolean,
    onOpenSeriesShelf: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenMutes: () -> Unit,
    onSyncFavorites: () -> Unit,
    onOpenFeedback: () -> Unit = {},
    onOpenDonate: () -> Unit = {},
    onOpenAbout: () -> Unit = {},
    onOpenCollections: () -> Unit = {},
    onOpenHistory: () -> Unit = {},
    onOpenFanbox: () -> Unit = {},
    onOpenDetail: (com.nexio.pixiv.data.Illust) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var confirmLogout by remember { mutableStateOf(false) }
    // 自己的主页内容：资料卡 + 最近作品
    val repository = remember { com.nexio.pixiv.data.PixivRepository() }
    val owner = AuthManager.userId.takeIf { AuthManager.isLoggedIn }
    var profile by remember(owner) { mutableStateOf<com.nexio.pixiv.data.MyProfile?>(null) }
    var loadedWorks by remember(owner) { mutableStateOf<List<com.nexio.pixiv.data.Illust>>(emptyList()) }
    var requested by remember(owner) { mutableStateOf(false) }
    val myWorks = com.nexio.pixiv.data.ContentFilter.visible(loadedWorks)
    LaunchedEffect(owner, visible) {
        if (owner == null || !visible || requested) return@LaunchedEffect
        profile = loadMinePart { repository.myProfile() }?.takeIf { it.userId == owner }
        loadedWorks = loadMinePart { repository.userWorks(owner, limit = 8) }.orEmpty()
        requested = true
    }
    // 资料请求失败时退回登录时存下的头像，别让卡片空着
    val avatarUrl = profile?.avatarUrl?.takeIf { it.isNotEmpty() } ?: AuthManager.userAvatar
    val scrollState = rememberScrollState()
    val bottomPadding = com.nexio.pixiv.ui.components.bottomBarContentPadding()

    Column(
        modifier = modifier
            .fillMaxSize()
            .scrollEdge(scrollState, scrollBehavior)

            .verticalScroll(scrollState)
            .padding(horizontal = CanvasDesign.PageEdge)
            .padding(homePadding(scrollBehavior, bottom = bottomPadding)),
        // Same content grouping and neutral rows as the nested settings screens.
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(Modifier.widthIn(max = 720.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(CanvasDesign.GroupGap)) {
        val signedIn = AuthManager.isLoggedIn
        // Always show the account card; a missing avatar is not an empty layout.
        Card(modifier = Modifier.fillMaxWidth(), cornerRadius = CanvasDesign.GroupRadius) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = if (signedIn) onAccount else onLogin).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    modifier = Modifier.size(64.dp).clip(CircleShape)
                        .background(NexioTheme.colorScheme.surfaceContainerHighest),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(NexioIcons.ContactsCircle, contentDescription = null,
                        modifier = Modifier.size(32.dp), tint = NexioTheme.colorScheme.onSurfaceVariant)
                    if (signedIn && avatarUrl.isNotBlank()) {
                        coil.compose.AsyncImage(
                            model = avatarUrl,
                            contentDescription = null,
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    NexioText(
                        text = if (signedIn) AuthManager.userName.ifBlank { profile?.name ?: t("已登录") } else t("未登录"),
                        style = NexioTheme.textStyles.headline2,
                        maxLines = 1,
                    )
                    NexioText(
                        text = if (signedIn) "UID ${AuthManager.userId}" else t("登录 pixiv"),
                        style = NexioTheme.textStyles.footnote1,
                        color = NexioTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(NexioIcons.ChevronForward, contentDescription = null,
                    tint = NexioTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(24.dp))
            }
            MineShortcuts(listOf(
                MineEntry(t("珍藏册"), NexioIcons.Favorites, onOpenCollections),
                MineEntry(t("浏览历史"), NexioIcons.ListView, onOpenHistory),
                MineEntry(t("系列追更"), NexioIcons.Notes, onOpenSeriesShelf),
                MineEntry(t("下载队列"), NexioIcons.Download, onOpenDownloads),
            ))
        }
        // Like the upstream Mine gallery, preview only safe local works, never private bookmarks.
        val previewLikes = remember(favorites.items, com.nexio.pixiv.data.MuteStore.version, com.nexio.pixiv.data.AppSettings.showAi) {
            favorites.items.asSequence()
                .filter { com.nexio.pixiv.data.ContentFilter.ratingOf(it) == 0 && com.nexio.pixiv.data.ContentFilter.visible(it) }
                .take(8).toList()
        }
        MineGallery(t("喜欢"), NexioIcons.Favorites, previewLikes, onOpenFavorites, onOpenDetail)
        if (signedIn) {
            if (!profile?.comment.isNullOrBlank() || myWorks.isNotEmpty()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        val total = profile?.totalIllusts ?: 0
                        Row(Modifier.fillMaxWidth().clickable(role = Role.Button) { onOpenProfile(AuthManager.userId) }, verticalAlignment = Alignment.CenterVertically) {
                            NexioText(text = t("作品") + if (total > 0) " · $total" else "", style = NexioTheme.textStyles.body1, modifier = Modifier.weight(1f))
                            Icon(NexioIcons.ChevronForward, null, Modifier.size(20.dp))
                        }
                        if (!profile?.comment.isNullOrBlank()) {
                            com.nexio.pixiv.ui.components.BioText(text = profile?.comment.orEmpty(), maxLines = 4)
                        }
                        if (myWorks.isNotEmpty()) {
                            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(myWorks.size) { index ->
                                    val work = myWorks[index]
                                    com.nexio.pixiv.ui.components.IllustTile(
                                        illust = work,
                                        modifier = Modifier.width(112.dp),
                                        onClick = { onOpenDetail(work) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
            val count = profile?.takeIf { it.userId == AuthManager.userId }?.followingCount
            MineEntries(t("账号"), listOf(
                MineEntry(t("关注的作者") + (count?.let { " · $it" } ?: ""), NexioIcons.ContactsCircle, onOpenFollowing),
                MineEntry(t("登录凭证"), NexioIcons.Lock, onAccount, t("换设备时可导出 Refresh Token，记得保密喵")),
                MineEntry(if (syncing) t("正在同步公开收藏…") else t("同步公开收藏"), NexioIcons.Refresh, onSyncFavorites,
                    t("这里只取回公开收藏，不会批量上传本地星标喵")),
                MineEntry(t("退出登录"), NexioIcons.Lock, { confirmLogout = true }),
            ))
        } else {
            MineEntries(t("账号"), listOf(
                MineEntry(t("登录 pixiv"), NexioIcons.ContactsCircle, onLogin, t("同步收藏、解锁 R18 排行喵")),
                MineEntry(t("使用 Refresh Token 登录"), NexioIcons.Lock, onTokenLogin, t("手里有令牌就直接进，不用开网页喵")),
            ))
        }
        // Match the actual settings subgroup shell and row geometry.
        MineEntries(t("功能与设置"), listOf(
            MineEntry(t("屏蔽管理"), NexioIcons.Hide, onOpenMutes),
            MineEntry(t("打开 FANBOX"), NexioIcons.Community, onOpenFanbox),
            MineEntry(t("问题反馈"), NexioIcons.Notes, onOpenFeedback),
            MineEntry(t("捐赠支持"), NexioIcons.Favorites, onOpenDonate),
            MineEntry("关于 TokiCanvas", NexioIcons.ContactsCircle, onOpenAbout, "v${com.nexio.pixiv.BuildConfig.VERSION_NAME}"),
        ))
        }
    }

    OverlayDialog(
        show = confirmLogout,
        title = com.nexio.pixiv.data.I18n.t("退出登录？"),
        summary = com.nexio.pixiv.data.I18n.t("本地喜欢会保留，账号同步与 R18 排行将不可用"),
        liquidGlassBackdrop = overlayDialogBackdrop(backdrop),
        onDismissRequest = { confirmLogout = false },
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FlatTextButton(
                text = com.nexio.pixiv.data.I18n.t("取消"),
                onClick = { confirmLogout = false },
                modifier = Modifier.weight(1f),
            )
            FlatTextButton(
                text = com.nexio.pixiv.data.I18n.t("退出"),
                onClick = {
                    confirmLogout = false
                    onLogout()
                },
                colors = ButtonDefaults.textButtonColorsPrimary(),
                modifier = Modifier.weight(1f),
            )
        }
    }
}


/** Account and navigation rows reuse the same group shell as the settings pages. */
private suspend fun <T> loadMinePart(load: suspend () -> T): T? = try {
    load()
} catch (cancelled: kotlinx.coroutines.CancellationException) {
    throw cancelled
} catch (_: Exception) {
    null
}

@Composable
private fun MineShortcuts(entries: List<MineEntry>) {
    BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp)) {
        val columns = if (maxWidth < 300.dp * LocalDensity.current.fontScale) 2 else 4
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            entries.chunked(columns).forEach { row ->
                Row(Modifier.fillMaxWidth()) {
                    row.forEach { item ->
                        Column(Modifier.weight(1f).preferenceClip(RowPosition.Single)
                            .clickable(role = Role.Button, onClick = item.onClick).padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(item.icon, null, Modifier.size(24.dp), tint = NexioTheme.colorScheme.primary)
                            NexioText(item.title, style = NexioTheme.textStyles.footnote1, textAlign = TextAlign.Center, maxLines = 2)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MineGallery(
    title: String,
    icon: ImageVector,
    works: List<com.nexio.pixiv.data.Illust>,
    onViewAll: () -> Unit,
    onOpenDetail: (com.nexio.pixiv.data.Illust) -> Unit,
) {
    Card(Modifier.fillMaxWidth(), cornerRadius = CanvasDesign.GroupRadius) {
        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable(role = Role.Button, onClick = onViewAll)
            .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(icon, null, Modifier.size(24.dp), tint = NexioTheme.colorScheme.primary)
            NexioText(title, style = NexioTheme.textStyles.body1, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            if (works.isNotEmpty()) NexioText(t("查看全部"), style = NexioTheme.textStyles.footnote1, color = NexioTheme.colorScheme.onSurfaceVariant)
            Icon(NexioIcons.ChevronForward, null, Modifier.size(20.dp), tint = NexioTheme.colorScheme.onSurfaceVariant)
        }
        if (works.isNotEmpty()) {
            androidx.compose.foundation.lazy.LazyRow(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(works.size) { index ->
                    val work = works[index]
                    com.nexio.pixiv.ui.components.IllustTile(
                        illust = work, modifier = Modifier.width(112.dp), onClick = { onOpenDetail(work) },
                    )
                }
            }
        }
    }
}

private data class MineEntry(
    val title: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val summary: String? = null,
)

@Composable
private fun MineEntries(title: String, entries: List<MineEntry>) {
    SettingsGroup(title = title) {
        entries.forEachIndexed { index, entry ->
            val position = when {
                entries.size == 1 -> RowPosition.Single
                index == 0 -> RowPosition.First
                index == entries.lastIndex -> RowPosition.Last
                else -> RowPosition.Middle
            }
            ArrowPreference(
                title = entry.title,
                summary = entry.summary,
                modifier = Modifier.preferenceClip(position),
                startAction = { Icon(entry.icon, contentDescription = null, modifier = Modifier.size(24.dp),
                    tint = NexioTheme.colorScheme.onSurface) },
                onClick = entry.onClick,
            )
        }
    }
}
