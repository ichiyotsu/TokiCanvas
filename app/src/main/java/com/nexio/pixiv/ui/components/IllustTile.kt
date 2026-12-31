package com.nexio.pixiv.ui.components

import com.nexio.pixiv.data.VisibleImageAuxiliaryWork
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import android.graphics.drawable.BitmapDrawable
import androidx.compose.foundation.layout.Spacer
import coil.request.ImageRequest
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import androidx.core.graphics.drawable.toBitmap
import coil.imageLoader
import com.nexio.pixiv.ui.components.CodesignCard as Card
import com.haooz.nexioui.card.CardDefaults
import com.haooz.nexioui.icon.NexioIcons
import com.haooz.nexioui.icon.basic.Check
import com.haooz.nexioui.icon.extended.Favorites
import com.haooz.nexioui.icon.extended.FavoritesFill
import com.haooz.nexioui.text.NexioText
import com.haooz.nexioui.theme.NexioTheme
import com.nexio.pixiv.data.AppSettings
import com.nexio.pixiv.data.Illust
import com.nexio.pixiv.ui.morph.hiddenWhileMorphSource
import com.nexio.pixiv.ui.morph.morphSourceBounds
import com.nexio.pixiv.ui.morph.rememberMorphSourceBounds
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Shared compact illustration/manga card caption. Count 0 is ambiguous in the stored model: APIs
 * and history both use it when the field is absent, so show an explicit unknown marker rather than
 * claim a zero. Keep single-page works free of a redundant page suffix. */
internal data class ArtworkTileCaption(
    val count: String,
    val title: String,
    val author: String,
    val pageLabel: String?,
)

internal fun artworkTileCaption(
    id: Long,
    title: String,
    author: String,
    bookmarkCount: Int,
    pageLabel: String?,
): ArtworkTileCaption = ArtworkTileCaption(
    count = if (bookmarkCount > 0) formatCount(bookmarkCount) else "—",
    title = title.ifBlank { "PID $id" },
    author = author.ifBlank { "—" },
    pageLabel = pageLabel?.takeIf { it.isNotBlank() },
)

/** Shared waterfall tile: complete artwork and its reflected Gaussian metadata band.
 * Metadata is always three left-aligned lines, never blurred with the artwork itself. */
@Composable
fun IllustTile(
    illust: Illust,
    modifier: Modifier = Modifier,
    /** 传了才显示右上角收藏按钮（详情页已有星标，列表页要能就地收藏）。 */
    favorites: com.nexio.pixiv.data.FavoritesStore? = null,
    showRank: Boolean = true,
    /** 传了才让一镜到底从封面图片起手（详情页相关推荐用），否则从整张卡片起手。 */
    morphFromImage: Boolean = false,
    /** 多选编辑态：点击切换选中而不进入详情，左上角换成勾选圈，不显示收藏星标。 */
    selectionMode: Boolean = false,
    /** 多选编辑态下本卡是否已选中（画压暗 + 主色描边）。 */
    selected: Boolean = false,
    /** 长按回调（收藏页长按进入编辑态）。 */
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit = {},
) {
    // 封面比例：严格用作品原始宽高比。
    // 以前收窄到 0.5~1.6，长图/宽图会被 ContentScale.Crop 裁掉两头；现在只在极端值时兜底，
    // 卡片本身跟着图片比例走（瀑布流本来就是非对称的），画面完整不裁切。
    val targetRatio = remember(illust.id, illust.width, illust.height) {
        if (illust.width > 0 && illust.height > 0) {
            (illust.width.toFloat() / illust.height.toFloat()).coerceIn(0.2f, 5f)
        } else {
            0.75f
        }
    }
    // 行高系数：紧凑 0.85 / 标准 1.0 / 宽松 1.2（作用在倒影带高度上）
    val scale = when (AppSettings.gridRowScale) {
        0 -> 0.85f
        1 -> 1.0f
        2 -> 1.2f
        else -> 1.0f
    }
    val dense = AppSettings.gridColumns >= 4
    // Text has its own minimum measured line heights. Compact density scales spacing, not the
    // three text lines; large system font sizes grow the band rather than clipping metadata.
    val smallFont = if (dense) 10.sp else 12.sp
    val smallLine = if (dense) 14.sp else 16.sp
    val titleFont = if (dense) 15.sp else 18.sp
    val titleLine = if (dense) 20.sp else 24.sp
    val rowGap = (if (dense) 1.dp else 2.dp) * scale
    val verticalInset = (if (dense) 4.dp else 6.dp) * scale
    val bandHeight = with(LocalDensity.current) { smallLine.toDp() * 2 + titleLine.toDp() } +
        verticalInset * 2 + rowGap * 2 + 2.dp
    val caption = remember(illust.id, illust.title, illust.userName, illust.bookmarkCount, illust.pageLabel) {
        artworkTileCaption(illust.id, illust.title, illust.userName, illust.bookmarkCount, illust.pageLabel)
    }

    val context = LocalContext.current
    // 全局单例由 PexiovApplication 提供（带 Referer），直接取即可；图片交给 Coil AsyncImage 管线
    // （硬件位图 + 统一内存/磁盘缓存），不再自走 CardCache 64px 预览 → 512px 软位图两段流程，
    // 避免列表/详情相关推荐卡在 64px 模糊预览上、或因共享图层双录而花屏。
    val master = AppSettings.masterImage
    val url = if (master) illust.masterUrl else illust.coverUrl

    // 信息栏主色：从同一封面取一次（96px 后台解码），按 URL 缓存；信息栏始终显示，底色平滑过渡。
    // 先满足用户可见的封面。成功后再取色，利用同 URL 的 Coil 磁盘缓存，
    // 不让 96px 辅助请求与冷启动封面的下载争夺带宽。
    val art = remember(url) { ArtworkReflectionState(url) }
    val scope = androidx.compose.runtime.key(url) { androidx.compose.runtime.rememberCoroutineScope() }
    val request = remember(context, url) { ImageRequest.Builder(context).data(url).allowHardware(art.strip != null).build() }
    val ratio = targetRatio
    val isDark = NexioTheme.colorScheme.surface.luminance() < 0.5f
    val placeholderColor = if (isDark) Color(0xFF2B2B30) else Color(0xFFE7E7EC)
    val accent = NexioTheme.colorScheme.primary
    // 一镜到底源只挂一个稳定节点：图片槽外层 Box 或整张卡片，不再同时挂在预览图和正式图两层上。
    val morphBounds = rememberMorphSourceBounds(if (morphFromImage) 14f else 20f)
    val imageMorphModifier = if (morphFromImage) {
        Modifier.hiddenWhileMorphSource(illust.id).morphSourceBounds(morphBounds)
    } else {
        Modifier
    }
    val cardMorphModifier = if (morphFromImage) {
        Modifier
    } else {
        Modifier.hiddenWhileMorphSource(illust.id).morphSourceBounds(morphBounds)
    }
    Card(
        onClick = {
            if (!selectionMode) morphBounds.register(illust.id)
            onClick()
        },
        onLongPress = onLongClick,
        modifier = modifier.fillMaxWidth().then(cardMorphModifier),
        insideMargin = PaddingValues(0.dp),
        colors = CardDefaults.defaultColors(color = placeholderColor, contentColor = Color.White),
    ) {
        Box(modifier = Modifier.fillMaxWidth().clipToBounds()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(ratio)
                        .then(imageMorphModifier)
                        .background(placeholderColor),
                ) {
                    AsyncImage(
                        model = request,
                        contentDescription = illust.title,
                        contentScale = ContentScale.Fit,
                        onSuccess = { state ->
                            val bitmap = (state.result.drawable as? BitmapDrawable)?.bitmap
                            if (bitmap != null && art.strip == null) scope.launch {
                                try { art.prepare(bitmap) }
                                catch (cancel: kotlinx.coroutines.CancellationException) { throw cancel }
                                catch (_: Exception) { /* Displayed artwork and readable fallback remain. */ }
                            }
                        },
                        filterQuality = FilterQuality.Medium,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Spacer(Modifier.height(bandHeight))
            }
            Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(bandHeight + 16.dp)) {
                ArtworkReflectionLayer(art.strip, Modifier.matchParentSize())
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(bandHeight)
                        .align(Alignment.BottomCenter)
                        .padding(
                            horizontal = if (dense) 8.dp else 12.dp,
                            vertical = verticalInset,
                        ),
                    verticalArrangement = Arrangement.spacedBy(rowGap),
                    horizontalAlignment = Alignment.Start,
                ) {
                    // Row 1: numeric bookmark statistic, not the independently clickable
                    // top-right favorite button. The source only provides zero as an ambiguous
                    // default, so the caption remains structurally stable with an unknown marker.
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            imageVector = NexioIcons.FavoritesFill,
                            contentDescription = com.nexio.pixiv.data.I18n.t("收藏数"),
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(if (dense) 10.dp else 12.dp),
                        )
                        NexioText(
                            text = caption.count,
                            fontSize = smallFont,
                            lineHeight = smallLine,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }
                    // Row 2: artwork title is the primary hierarchy; ellipsis only if needed.
                    NexioText(
                        text = caption.title,
                        fontSize = titleFont,
                        lineHeight = titleLine,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    // Row 3: author and page count stay neighboring, reserving room for pages
                    // before truncating a long author name. Single-page works omit the suffix.
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        NexioText(
                            text = caption.author,
                            fontSize = smallFont,
                            lineHeight = smallLine,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        caption.pageLabel?.let { label ->
                            NexioText(
                                text = label,
                                fontSize = smallFont,
                                lineHeight = smallLine,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // 右上角收藏：就地加星，不用进详情页。没有按压高亮，点一下只切状态。
            // 多选编辑态让位给勾选圈（否则点星标会误触收藏），不渲染收藏钮。
            favorites?.takeIf { !selectionMode }?.let { store ->
                val starred = store.contains(illust.id)
                val retry = store.needsRetry(illust.id)
                val syncing = store.syncing(illust.id)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(if (dense) 26.dp else 30.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(Color.Black.copy(alpha = if (starred) 0.55f else 0.34f))
                        .bookmarkGesture(store, illust),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (starred) NexioIcons.FavoritesFill else NexioIcons.Favorites,
                        contentDescription = com.nexio.pixiv.data.I18n.t(
                            when {
                                retry -> "同步未确认，长按爱心可重试"
                                syncing -> "同步中…"
                                starred -> "取消星标"
                                else -> "加星标"
                            },
                        ),
                        tint = if (starred) Color.White else Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(if (dense) 14.dp else 16.dp),
                    )
                    if (retry || syncing) {
                        Box(
                            Modifier.align(Alignment.TopEnd).padding(3.dp).size(7.dp)
                                .background(if (retry) Color(0xFFFFB64A) else Color.White, androidx.compose.foundation.shape.CircleShape),
                        )
                    }
                }
            }

            if (showRank && illust.rank > 0 && !selectionMode) {
                val rankTone = when (illust.rank) {
                    1 -> Color(0xFFF0D585)
                    2 -> Color(0xFFD8E0EA)
                    3 -> Color(0xFFF2B998)
                    else -> Color.Black.copy(alpha = 0.46f)
                }
                Box(Modifier.align(Alignment.TopStart).padding(8.dp).clip(RoundedCornerShape(42))
                    .background(rankTone).padding(horizontal = 8.dp, vertical = 5.dp), contentAlignment = Alignment.Center) {
                    NexioText(CanvasReflectionMath.rankLabel(illust.rank),
                        style = NexioTheme.textStyles.body2, fontWeight = FontWeight.SemiBold,
                        color = if (illust.rank <= 3) Color(0xFF26272A) else Color.White,
                        maxLines = 1)
                }
            }

            // 多选编辑态：选中压暗 + 主色描边 + 左上角勾选圈（与收藏星标同位，进编辑态即替换）
            if (selectionMode) {
                IllustSelectedScrim(selected = selected)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .size(if (dense) 22.dp else 24.dp)
                        .clip(CircleShape)
                        .background(if (selected) accent else Color.Black.copy(alpha = 0.34f))
                        .then(if (selected) Modifier else Modifier.border(1.5.dp, Color.White.copy(alpha = 0.9f), CircleShape)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Icon(
                            imageVector = NexioIcons.Basic.Check,
                            contentDescription = com.nexio.pixiv.data.I18n.t("已选"),
                            tint = NexioTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(if (dense) 13.dp else 14.dp),
                        )
                    }
                }
            }
        }
    }
}

/** 推荐标签卡片：缩略图当底，标签名压在上面；长按收藏/取消收藏。 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun TagTile(
    tag: String,
    thumbUrl: String,
    bookmarkCount: Int,
    modifier: Modifier = Modifier,
    /** 传 null 时用父容器给的高度，便于做纵向不对称排布。 */
    aspectRatio: Float? = 1.1f,
    /** 已收藏时右上角显示一颗实心星。 */
    favorite: Boolean = false,
    onClick: () -> Unit = {},
    onLongClick: (() -> Unit)? = null,
) {
    // 封面偶发被限流/超时拉空：失败后换个 key 再拉两次，别让格子留白。
    var retry by remember(tag, thumbUrl) { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    Card(
        modifier = modifier.combinedClickable(
            onClick = onClick,
            onLongClick = onLongClick,
        ),
        insideMargin = PaddingValues(0.dp),
    ) {
        Box(
            modifier = if (aspectRatio != null) {
                Modifier.fillMaxWidth().aspectRatio(aspectRatio)
            } else {
                Modifier.fillMaxSize()
            },
        ) {
            // 渐变底一直垫在图片下面：加载中、加载失败都能看到颜色与标签名，不会是一块空白
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                NexioTheme.colorScheme.primary.copy(alpha = 0.85f),
                                NexioTheme.colorScheme.primary.copy(alpha = 0.45f),
                            ),
                        ),
                    ),
            )
            if (thumbUrl.isNotEmpty()) {
                key(retry) {
                    AsyncImage(
                        model = thumbUrl,
                        contentDescription = tag,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        onState = { state ->
                            if (state is AsyncImagePainter.State.Error && retry < 2) {
                                scope.launch {
                                    delay(900)
                                    retry += 1
                                }
                            }
                        },
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f)),
                        ),
                    ),
            )
            if (favorite) {
                Icon(
                    imageVector = NexioIcons.FavoritesFill,
                    contentDescription = "已收藏",
                    tint = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(14.dp),
                )
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            ) {
                NexioText(
                    text = tag,
                    fontSize = 10.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (bookmarkCount > 0) {
                    NexioText(
                        text = "${formatCount(bookmarkCount)} 收藏",
                        fontSize = 9.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/** 1.2万 这类紧凑数字。 */
fun formatCount(value: Int): String = when {
    value >= 10000 -> "%.1f万".format(value / 10000f)
    value >= 1000 -> "%.1fk".format(value / 1000f)
    else -> value.toString()
}


/** 卡片信息栏主色缓存：从同一 URL 解码 96px 小图取主色，按 URL 记忆，滚动回来不重算。 */
private object TileColors {
    private val cache = android.util.LruCache<String, Color>(200)
    private val work = VisibleImageAuxiliaryWork<String, Color>(2, cache::get) { key, value -> cache.put(key, value) }

    fun peek(url: String): Color? = cache.get(url)

    suspend fun load(context: android.content.Context, imageLoader: coil.ImageLoader, url: String, coverReady: Boolean): Color? {
        if (url.isBlank()) return null
        return work.get(coverReady, url) {
             kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                try {
                    val request = coil.request.ImageRequest.Builder(context)
                        .data(url)
                        .size(96)
                        .allowHardware(false)
                        .build()
                    val drawable = (imageLoader.execute(request) as? coil.request.SuccessResult)?.drawable
                        ?: return@withContext null
                    dominantCardColor(drawable.toBitmap())
                } catch (cancel: kotlinx.coroutines.CancellationException) {
                    throw cancel
                } catch (_: Exception) {
                    null
                }
            }
        }
    }
}
