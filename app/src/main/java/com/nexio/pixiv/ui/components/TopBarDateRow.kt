package com.nexio.pixiv.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nexio.pixiv.ui.components.CodesignFlatIconButton as FlatIconButton
import com.haooz.nexioui.icon.NexioIcons
import com.haooz.nexioui.icon.extended.ChevronBackward
import com.haooz.nexioui.icon.extended.ChevronForward
import com.haooz.nexioui.overlaydialog.overlayDialogBackdrop
import com.haooz.nexioui.text.NexioText
import com.haooz.nexioui.theme.NexioTheme
import com.haooz.softglass.backdrop.GlassBackdrop
import com.nexio.pixiv.data.I18n.t
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

private val rankingDateFormat = DateTimeFormatter.BASIC_ISO_DATE
private val rankingTokyoZone = ZoneId.of("Asia/Tokyo")
internal val rankingCalendarEarliest = LocalDate.of(2007, 9, 13)

/**
 * Date publication timing and issue-key policy adapted from Rinrroy/Pexiov
 * v1.7.0.1 TopBarDateRow.kt (AGPL-3.0), retaining the upstream attribution.
 * Pixiv latest issue is the prior day after noon in Tokyo, otherwise two days prior.
 * The current repository endpoint returns only work rows, so this is a UI fallback.
 */
internal fun latestRankingCalendarDay(now: ZonedDateTime = ZonedDateTime.now(rankingTokyoZone)): LocalDate {
    val tokyo = now.withZoneSameInstant(rankingTokyoZone)
    return tokyo.toLocalDate().minusDays(if (tokyo.toLocalTime().isBefore(LocalTime.NOON)) 2 else 1)
}

internal fun parseRankingCalendarDay(date: String?): LocalDate? =
    date?.let { runCatching { LocalDate.parse(it, rankingDateFormat) }.getOrNull() }

internal fun isRankingCalendarDayAvailable(day: LocalDate, latest: LocalDate): Boolean =
    day >= rankingCalendarEarliest && day <= latest

internal fun rankingCalendarIssueKey(day: LocalDate, latest: LocalDate): String? {
    require(isRankingCalendarDayAvailable(day, latest))
    return if (day == latest) null else day.format(rankingDateFormat)
}

/** Monday-first Gregorian month rows. Blank leading/trailing cells never select. */
internal fun rankingMonthCells(month: YearMonth): List<List<LocalDate?>> {
    val leading = month.atDay(1).dayOfWeek.value - 1
    val count = month.lengthOfMonth()
    val size = ((leading + count + 6) / 7) * 7
    return List(size) { index ->
        val day = index - leading + 1
        if (day in 1..count) month.atDay(day) else null
    }.chunked(7)
}

/**
 * Direct ranking calendar. Reuse the Codesign dialog's genuine backdrop, phone
 * BottomCenter floating panel, safe outer margin, back/outside-tap handling and
 * start-aligned title. The grid follows Pexiov v1.7.0.1's single-date calendar
 * layout and adds today's secondary mark on NexioUI 0.2.2 (whose generic
 * DateRangeCalendar does not yet expose the today parameter).
 */
@Composable
internal fun RankingDatePickerSheet(
    show: Boolean,
    date: String?,
    backdrop: GlassBackdrop,
    onSelectDate: (String?) -> Unit,
    onDismiss: () -> Unit,
    extraFilters: @Composable () -> Unit = {},
) {
    // Re-evaluate on each opening instead of locking "latest" at app startup.
    val now = remember(show) { ZonedDateTime.now(rankingTokyoZone) }
    val latest = latestRankingCalendarDay(now)
    val today = now.toLocalDate()
    val current = (parseRankingCalendarDay(date) ?: latest).coerceIn(rankingCalendarEarliest, latest)
    var month by remember(show, current) { mutableStateOf(YearMonth.from(current)) }
    val earliestMonth = YearMonth.from(rankingCalendarEarliest)
    val lastMonth = YearMonth.from(today)
    val colors = NexioTheme.colorScheme
    CodesignDialog(
        show = show,
        title = t("选择日期"),
        liquidGlassBackdrop = overlayDialogBackdrop(backdrop),
        enableWindowDim = true,
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .heightIn(max = LocalConfiguration.current.screenHeightDp.dp * 0.72f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(CanvasDesign.GroupGap),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                RankingMonthAction(icon = NexioIcons.ChevronBackward,
                    label = t("上个月"), enabled = month > earliestMonth) {
                    month = month.minusMonths(1)
                }
                NexioText(
                    text = "${month.year}-${month.monthValue.toString().padStart(2, '0')}",
                    modifier = Modifier.weight(1f),
                    style = NexioTheme.textStyles.title4,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                )
                RankingMonthAction(icon = NexioIcons.ChevronForward,
                    label = t("下个月"), enabled = month < lastMonth) {
                    month = month.plusMonths(1)
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日").forEach { weekday ->
                    NexioText(t(weekday), modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center, style = NexioTheme.textStyles.footnote2,
                        color = colors.onSurfaceVariant)
                }
            }
            Column(Modifier.fillMaxWidth().selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(2.dp)) {
                remember(month) { rankingMonthCells(month) }.forEach { week ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        week.forEach { day ->
                            if (day == null) {
                                Spacer(Modifier.weight(1f).height(48.dp))
                            } else {
                                val selected = day == current
                                val isToday = day == today
                                val enabled = isRankingCalendarDayAvailable(day, latest)
                                Box(
                                    Modifier.weight(1f).height(48.dp)
                                        .semantics {
                                            contentDescription = buildString {
                                                append(day.toString())
                                                if (isToday) append(" " + t("今天"))
                                            }
                                        }
                                        .selectable(selected = selected, enabled = enabled, role = Role.RadioButton) {
                                            onSelectDate(rankingCalendarIssueKey(day, latest))
                                            onDismiss()
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    val fill = when {
                                        selected -> colors.primary
                                        isToday -> colors.primary.copy(alpha = 0.16f)
                                        else -> Color.Transparent
                                    }
                                    val ink = when {
                                        selected -> colors.onPrimary
                                        isToday -> colors.primary
                                        enabled -> colors.onSurface
                                        else -> colors.onSurfaceVariant.copy(alpha = 0.4f)
                                    }
                                    Box(Modifier.size(34.dp).clip(CircleShape).background(fill),
                                        contentAlignment = Alignment.Center) {
                                        NexioText(day.dayOfMonth.toString(), color = ink,
                                            style = NexioTheme.textStyles.body1,
                                            fontWeight = if (selected || isToday) FontWeight.SemiBold else FontWeight.Medium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            extraFilters()
        }
    }
}

@Composable
private fun RankingMonthAction(icon: ImageVector, label: String, enabled: Boolean, onClick: () -> Unit) {
    FlatIconButton(onClick = onClick, enabled = enabled, backgroundColor = Color.Transparent) {
        Icon(icon, contentDescription = label, modifier = Modifier.size(24.dp),
            tint = NexioTheme.colorScheme.onSurfaceVariant.copy(alpha = if (enabled) 1f else 0.35f))
    }
}

/** Legacy inline date controls, now backed by the same picker and date policy. */
@Composable
fun TopBarDateRow(
    date: String?,
    backdrop: GlassBackdrop,
    onSelectDate: (String?) -> Unit,
    modifier: Modifier = Modifier,
    onSheetVisibilityChange: (Boolean) -> Unit = {},
) {
    var showCalendar by remember { mutableStateOf(false) }
    val latest = latestRankingCalendarDay()
    val current = (parseRankingCalendarDay(date) ?: latest).coerceIn(rankingCalendarEarliest, latest)
    LaunchedEffect(showCalendar) { onSheetVisibilityChange(showCalendar) }
    DisposableEffect(Unit) { onDispose { onSheetVisibilityChange(false) } }
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        RankingMonthAction(NexioIcons.ChevronBackward, t("前一天"), current > rankingCalendarEarliest) {
            onSelectDate(rankingCalendarIssueKey(current.minusDays(1), latest))
        }
        NexioText(
            text = if (date == null) t("最新一期") else current.format(DateTimeFormatter.ofPattern("M月d日")),
            style = NexioTheme.textStyles.body2,
            modifier = Modifier.padding(horizontal = 12.dp).clickable { showCalendar = true },
        )
        RankingMonthAction(NexioIcons.ChevronForward, t("后一天"), current < latest) {
            onSelectDate(rankingCalendarIssueKey(current.plusDays(1), latest))
        }
    }
    RankingDatePickerSheet(showCalendar, date, backdrop, onSelectDate, { showCalendar = false })
}
