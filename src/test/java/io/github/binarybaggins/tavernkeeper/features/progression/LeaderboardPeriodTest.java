package io.github.binarybaggins.tavernkeeper.features.progression;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class LeaderboardPeriodTest {

    @Test
    void shouldConvertInstantToUtcDate() {
        assertEquals(LocalDate.of(2026, 12, 11), LeaderboardPeriod.utcDate(Instant.parse("2026-12-11T23:59:59.999Z")));

        assertEquals(LocalDate.of(2026, 12, 12), LeaderboardPeriod.utcDate(Instant.parse("2026-12-12T00:00:00Z")));
    }

    @Test
    void shouldUseUtcRatherThanOriginalOffset() {
        assertEquals(LocalDate.of(2026, 12, 10), LeaderboardPeriod.utcDate(Instant.parse("2026-12-11T00:30:00+01:00")));
    }

    @Test
    void shouldResolveCurrentIsoWeek() {
        var period = LeaderboardPeriod.weekly(Instant.parse("2026-12-11T12:00:00Z"));

        assertPeriod(period, "2026-12-07", "2026-12-14");
    }

    @Test
    void shouldIncludeSundayInCurrentWeek() {
        var period = LeaderboardPeriod.weekly(Instant.parse("2026-12-13T23:59:59.999Z"));

        assertPeriod(period, "2026-12-07", "2026-12-14");
    }

    @Test
    void shouldStartNewWeekAtMondayMidnight() {
        var period = LeaderboardPeriod.weekly(Instant.parse("2026-12-14T00:00:00Z"));

        assertPeriod(period, "2026-12-14", "2026-12-21");
    }

    @Test
    void shouldResolveWeekAcrossCalendarYears() {
        var period = LeaderboardPeriod.weekly(Instant.parse("2027-01-01T12:00:00Z"));

        assertPeriod(period, "2026-12-28", "2027-01-04");
    }

    @Test
    void shouldResolveCurrentCalendarMonth() {
        var period = LeaderboardPeriod.monthly(Instant.parse("2026-06-15T12:00:00Z"));

        assertPeriod(period, "2026-06-01", "2026-07-01");
    }

    @Test
    void shouldResolveDecemberAcrossCalendarYears() {
        var period = LeaderboardPeriod.monthly(Instant.parse("2026-12-31T23:59:59.999Z"));

        assertPeriod(period, "2026-12-01", "2027-01-01");
    }

    @Test
    void shouldResolveFebruaryInLeapYear() {
        var period = LeaderboardPeriod.monthly(Instant.parse("2028-02-29T12:00:00Z"));

        assertPeriod(period, "2028-02-01", "2028-03-01");

        assertTrue(period.contains(LocalDate.of(2028, 2, 29)));
    }

    @Test
    void shouldStartNewMonthAtMidnight() {
        var period = LeaderboardPeriod.monthly(Instant.parse("2028-03-01T00:00:00Z"));

        assertPeriod(period, "2028-03-01", "2028-04-01");
    }

    @Test
    void shouldResolveCurrentCalendarYear() {
        var period = LeaderboardPeriod.yearly(Instant.parse("2026-12-31T23:59:59.999Z"));

        assertPeriod(period, "2026-01-01", "2027-01-01");
    }

    @Test
    void shouldStartNewYearAtMidnight() {
        var period = LeaderboardPeriod.yearly(Instant.parse("2027-01-01T00:00:00Z"));

        assertPeriod(period, "2027-01-01", "2028-01-01");
    }

    @Test
    void shouldSupportCustomDateRange() {
        var period = new LeaderboardPeriod(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 25));

        assertPeriod(period, "2026-12-01", "2026-12-25");
    }

    @Test
    void shouldRespectInclusiveStartAndExclusiveEnd() {
        var period = new LeaderboardPeriod(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 25));

        assertFalse(period.contains(LocalDate.of(2026, 11, 30)));
        assertTrue(period.contains(LocalDate.of(2026, 12, 1)));
        assertTrue(period.contains(LocalDate.of(2026, 12, 15)));
        assertTrue(period.contains(LocalDate.of(2026, 12, 24)));
        assertFalse(period.contains(LocalDate.of(2026, 12, 25)));
        assertFalse(period.contains(LocalDate.of(2026, 12, 26)));
    }

    @Test
    void shouldAcceptSingleDayCustomPeriod() {
        var date = LocalDate.of(2026, 12, 11);
        var period = new LeaderboardPeriod(date, date.plusDays(1));

        assertTrue(period.contains(date));
        assertFalse(period.contains(date.minusDays(1)));
        assertFalse(period.contains(date.plusDays(1)));
    }

    @Test
    void shouldRejectEmptyDateRange() {
        var date = LocalDate.of(2026, 12, 11);

        assertThrows(IllegalArgumentException.class, () -> new LeaderboardPeriod(date, date));
    }

    @Test
    void shouldRejectInvertedDateRange() {
        var date = LocalDate.of(2026, 12, 11);

        assertThrows(IllegalArgumentException.class, () -> new LeaderboardPeriod(date, date.minusDays(1)));
    }

    @Test
    void shouldRejectNullPeriodBoundaries() {
        var date = LocalDate.of(2026, 12, 11);

        assertThrows(NullPointerException.class, () -> new LeaderboardPeriod(null, date));

        assertThrows(NullPointerException.class, () -> new LeaderboardPeriod(date, null));
    }

    @Test
    void shouldRejectNullInstants() {
        assertThrows(NullPointerException.class, () -> LeaderboardPeriod.utcDate(null));

        assertThrows(NullPointerException.class, () -> LeaderboardPeriod.weekly(null));

        assertThrows(NullPointerException.class, () -> LeaderboardPeriod.monthly(null));

        assertThrows(NullPointerException.class, () -> LeaderboardPeriod.yearly(null));
    }

    @Test
    void shouldRejectNullContainmentDate() {
        var date = LocalDate.of(2026, 12, 11);
        var period = new LeaderboardPeriod(date, date.plusDays(1));

        assertThrows(NullPointerException.class, () -> period.contains(null));
    }

    private static void assertPeriod(LeaderboardPeriod period, String expectedStart, String expectedEnd) {
        assertEquals(LocalDate.parse(expectedStart), period.startInclusive());

        assertEquals(LocalDate.parse(expectedEnd), period.endExclusive());
    }
}
