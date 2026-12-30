package com.nexio.pixiv.ui.components

import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RankingCalendarTest {
    @Test fun latestIssueUsesTokyoNoonRatherThanDeviceTimezone() {
        val tokyo = ZoneId.of("Asia/Tokyo")
        val before = ZonedDateTime.of(2026, 12, 30, 11, 59, 59, 0, tokyo)
        val noon = before.plusSeconds(1)
        assertEquals(LocalDate.of(2026, 12, 28), latestRankingCalendarDay(before))
        assertEquals(LocalDate.of(2026, 12, 29), latestRankingCalendarDay(noon))
        assertEquals(latestRankingCalendarDay(noon),
            latestRankingCalendarDay(noon.withZoneSameInstant(ZoneId.of("UTC"))))
    }

    @Test fun monthGridStartsMondayAndKeepsSevenColumns() {
        val weeks = rankingMonthCells(YearMonth.of(2026, 12))
        assertTrue(weeks.all { it.size == 7 })
        assertEquals(5, weeks.size)
        assertNull(weeks.first()[0])
        assertEquals(LocalDate.of(2026, 12, 1), weeks.first()[1])
        assertEquals(LocalDate.of(2026, 12, 31), weeks.last()[3])
        assertNull(weeks.last()[4])
        assertEquals(31, weeks.flatten().filterNotNull().size)
    }

    @Test fun leapDayAndYearBoundaryStaySelectableOnlyWhenPublished() {
        val leap = rankingMonthCells(YearMonth.of(2024, 2)).flatten().filterNotNull()
        assertEquals(29, leap.size)
        assertEquals(LocalDate.of(2024, 2, 29), leap.last())
        val latest = LocalDate.of(2026, 12, 31)
        val today = LocalDate.of(2027, 1, 1)
        assertTrue(today in rankingMonthCells(YearMonth.from(today)).flatten())
        assertFalse(isRankingCalendarDayAvailable(today, latest))
        assertTrue(isRankingCalendarDayAvailable(latest, latest))
        assertNull(rankingCalendarIssueKey(latest, latest))
    }

    @Test fun issueKeyKeepsLatestNullAndPastDateInServerFormat() {
        val latest = LocalDate.of(2026, 12, 29)
        val previous = latest.minusDays(1)
        assertEquals("20261228", rankingCalendarIssueKey(previous, latest))
        assertEquals(previous, parseRankingCalendarDay("20261228"))
        assertNull(parseRankingCalendarDay("invalid"))
        assertNull(rankingCalendarIssueKey(latest, latest))
        assertFalse(isRankingCalendarDayAvailable(latest.plusDays(1), latest))
        assertTrue(isRankingCalendarDayAvailable(rankingCalendarEarliest, latest))
        assertFalse(isRankingCalendarDayAvailable(rankingCalendarEarliest.minusDays(1), latest))
    }

    @Test(expected = IllegalArgumentException::class)
    fun futureIssueCannotProduceAnApiDate() {
        val latest = LocalDate.of(2026, 12, 29)
        rankingCalendarIssueKey(latest.plusDays(1), latest)
    }
}
