package com.nexio.pixiv.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.nexio.pixiv.data.I18n.t
import com.nexio.pixiv.data.Illust

internal data class DetailStatValue(val value: String, val label: String)

/** The app API does not expose likes (zero is also its missing-value sentinel).
 * Do not turn that sentinel into a confirmed zero; the label remains present. */
internal fun artworkStatValues(
    views: Int, bookmarks: Int, likes: Int, width: Int, height: Int,
    type: String, date: String,
): List<DetailStatValue> = listOf(
    DetailStatValue(views.toString(), "浏览"),
    DetailStatValue(bookmarks.toString(), "收藏"),
    DetailStatValue(if (likes > 0) likes.toString() else "—", "点赞"),
    DetailStatValue(
        if (width > 0 && height > 0) "${width}×${height}" else "—",
        listOf(type, date.replace('-', '.')).filter { it.isNotBlank() }.joinToString(" "),
    ),
)

/** Reference: bold value on the first line, smaller left-aligned label underneath.
 * No Card, color fill, border or extra layer. Wide metadata cell; adapt narrow
 * windows/large type by using two rows instead of truncating accessible values. */
@Composable
internal fun ArtworkDetailStatistics(detail: Illust, modifier: Modifier = Modifier) {
    val stats = artworkStatValues(
        detail.viewCount, detail.bookmarkCount, detail.likeCount, detail.width,
        detail.height, t(detail.typeLabel), detail.createDateLabel,
    )
    val qualifiers = listOfNotNull(detail.ratingLabel, if (detail.aiType == 2) t("AI 生成") else null)
    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints(modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp)) {
        val singleRow = maxWidth >= 320.dp && fontScale <= 1.20f &&
            stats.take(3).all { it.value.length <= 6 } && stats.last().value.length <= 11
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (singleRow) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    stats.forEachIndexed { index, stat ->
                        StatPill(stat.value, if (index < 3) t(stat.label) else stat.label, Modifier.weight(if (index == 3) 1.85f else 1f))
                    }
                }
            } else {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    stats.take(3).forEach { StatPill(it.value, t(it.label), Modifier.weight(1f)) }
                }
                StatPill(stats.last().value, stats.last().label, Modifier.fillMaxWidth())
            }
            if (qualifiers.isNotEmpty()) {
                com.haooz.nexioui.text.NexioText(
                    qualifiers.joinToString(" · "),
                    style = com.haooz.nexioui.theme.NexioTheme.textStyles.footnote2,
                    color = com.haooz.nexioui.theme.NexioTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
