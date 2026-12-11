package io.github.binarybaggins.tavernkeeper.features.progression;

import java.util.OptionalLong;

/**
 * Defines the universal progression curve used by Tavernkeeper.
 *
 * Cumulative XP required for level L:
 * XP(L) = L³ + 99L
 */
public final class LevelCurve {

    private static final long LINEAR_COEFFICIENT = 99L;

    private LevelCurve() {}

    /**
     * Returns the cumulative XP required to reach the given level.
     *
     * @throws IllegalArgumentException if the level is negative
     * @throws ArithmeticException if the required XP exceeds long capacity
     */
    public static long experienceForLevel(long level) {
        if (level < 0) {
            throw new IllegalArgumentException("Level must not be negative.");
        }

        long squared = Math.multiplyExact(level, level);
        long cubed = Math.multiplyExact(squared, level);
        long linear = Math.multiplyExact(LINEAR_COEFFICIENT, level);

        return Math.addExact(cubed, linear);
    }

    /**
     * Returns the highest level whose XP threshold does not exceed
     * the supplied cumulative XP.
     *
     * @throws IllegalArgumentException if total XP is negative
     */
    public static long levelForExperience(long totalXp) {
        if (totalXp < 0) {
            throw new IllegalArgumentException("Total XP must not be negative.");
        }

        long low = 0;
        long high = 1;

        while (isReachable(high, totalXp)) {
            low = high;
            high *= 2;
        }

        while (high - low > 1) {
            long middle = low + (high - low) / 2;

            if (isReachable(middle, totalXp)) {
                low = middle;
            } else {
                high = middle;
            }
        }

        return low;
    }

    /**
     * Returns the remaining experience required to reach the next level.
     *
     * @param totalXp the accumulated experience
     * @return the remaining experience, or an empty OptionalLong if the
     *         next level exceeds the representable experience capacity
     * @throws IllegalArgumentException if total XP is negative
     */
    public static OptionalLong experienceToNextLevel(long totalXp) {
        long level = levelForExperience(totalXp);

        try {
            long nextThreshold = experienceForLevel(level + 1);

            return OptionalLong.of(nextThreshold - totalXp);
        } catch (ArithmeticException e) {
            return OptionalLong.empty();
        }
    }

    private static boolean isReachable(long level, long totalXp) {
        try {
            return experienceForLevel(level) <= totalXp;
        } catch (ArithmeticException e) {
            return false;
        }
    }
}
