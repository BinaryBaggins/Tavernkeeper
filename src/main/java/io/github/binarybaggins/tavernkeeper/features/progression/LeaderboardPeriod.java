package io.github.binarybaggins.tavernkeeper.features.progression;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.TemporalAdjusters;
import java.util.Objects;

/**
 * Represents a bounded leaderboard period using UTC calendar dates.
 *
 * The start date is inclusive and the end date is exclusive.
 */
public record LeaderboardPeriod(LocalDate startInclusive, LocalDate endExclusive) {
    /**
     * Constructs a leaderboard period with the specified start and end dates.
     *
     * @param startInclusive the start date (inclusive)
     * @param endExclusive the end date (exclusive)
     * @throws NullPointerException if either date is null
     * @throws IllegalArgumentException if the start date is not before the end date
     */
    public LeaderboardPeriod {
        Objects.requireNonNull(startInclusive, "Start date must not be null.");

        Objects.requireNonNull(endExclusive, "End date must not be null.");

        if (!startInclusive.isBefore(endExclusive)) {
            throw new IllegalArgumentException("Start date must be before end date.");
        }
    }

    /**
     * Returns the UTC calendar date corresponding to an instant.
     *
     * @param instant the instant to convert to a UTC calendar date
     * @return the UTC calendar date corresponding to the instant
     * @throws NullPointerException if the instant is null
     */
    public static LocalDate utcDate(Instant instant) {
        Objects.requireNonNull(instant, "Instant must not be null.");

        return instant.atOffset(ZoneOffset.UTC).toLocalDate();
    }

    /**
     * Returns the ISO calendar week containing the supplied instant.
     *
     * @param instant the instant to determine the week for
     * @return the leaderboard period covering the ISO calendar week of the instant
     * @throws NullPointerException if the instant is null
     */
    public static LeaderboardPeriod weekly(Instant instant) {
        LocalDate start = utcDate(instant).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        return new LeaderboardPeriod(start, start.plusWeeks(1));
    }

    /**
     * Returns the calendar month containing the supplied instant.
     *
     * @param instant the instant to determine the month for
     * @return the leaderboard period covering the calendar month of the instant
     * @throws NullPointerException if the instant is null
     */
    public static LeaderboardPeriod monthly(Instant instant) {
        LocalDate start = utcDate(instant).withDayOfMonth(1);

        return new LeaderboardPeriod(start, start.plusMonths(1));
    }

    /**
     * Returns the calendar year containing the supplied instant.
     *
     * @param instant the instant to determine the year for
     * @return the leaderboard period covering the calendar year of the instant
     * @throws NullPointerException if the instant is null
     */
    public static LeaderboardPeriod yearly(Instant instant) {
        LocalDate start = utcDate(instant).withDayOfYear(1);

        return new LeaderboardPeriod(start, start.plusYears(1));
    }

    /**
     * Determines whether the supplied UTC calendar date belongs
     * to this period.
     *
     * @param date the UTC calendar date to check
     * @return whether the date falls within this period
     * @throws NullPointerException if the date is null
     */
    public boolean contains(LocalDate date) {
        Objects.requireNonNull(date, "Date must not be null.");

        return !date.isBefore(startInclusive) && date.isBefore(endExclusive);
    }
}
