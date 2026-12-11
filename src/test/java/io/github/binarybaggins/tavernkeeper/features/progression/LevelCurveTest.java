package io.github.binarybaggins.tavernkeeper.features.progression;

import static org.junit.jupiter.api.Assertions.*;

import java.util.OptionalLong;
import org.junit.jupiter.api.Test;

class LevelCurveTest {

    @Test
    void shouldCalculateKnownLevelThresholds() {
        assertEquals(0L, LevelCurve.experienceForLevel(0));
        assertEquals(100L, LevelCurve.experienceForLevel(1));
        assertEquals(620L, LevelCurve.experienceForLevel(5));
        assertEquals(1_990L, LevelCurve.experienceForLevel(10));
        assertEquals(18_100L, LevelCurve.experienceForLevel(25));
        assertEquals(129_950L, LevelCurve.experienceForLevel(50));
        assertEquals(1_009_900L, LevelCurve.experienceForLevel(100));
        assertEquals(8_019_800L, LevelCurve.experienceForLevel(200));
    }

    @Test
    void shouldResolveExactLevelBoundaries() {
        for (long level = 1; level <= 200; level++) {
            long threshold = LevelCurve.experienceForLevel(level);

            assertEquals(level - 1, LevelCurve.levelForExperience(threshold - 1));

            assertEquals(level, LevelCurve.levelForExperience(threshold));

            assertEquals(level, LevelCurve.levelForExperience(threshold + 1));
        }
    }

    @Test
    void shouldCalculateProgressBetweenLevels() {
        assertEquals(12L, LevelCurve.levelForExperience(3_020));

        assertEquals(OptionalLong.of(464L), LevelCurve.experienceToNextLevel(3_020));
    }

    @Test
    void shouldStartAtLevelZero() {
        assertEquals(0L, LevelCurve.levelForExperience(0));

        assertEquals(OptionalLong.of(100L), LevelCurve.experienceToNextLevel(0));

        assertEquals(0L, LevelCurve.levelForExperience(99));

        assertEquals(OptionalLong.of(1L), LevelCurve.experienceToNextLevel(99));

        assertEquals(1L, LevelCurve.levelForExperience(100));

        assertEquals(OptionalLong.of(106L), LevelCurve.experienceToNextLevel(100));
    }

    @Test
    void shouldReturnEmptyWhenNextLevelExceedsExperienceCapacity() {
        long maximumLevel = 2_097_151L;
        long threshold = LevelCurve.experienceForLevel(maximumLevel);

        assertEquals(OptionalLong.empty(), LevelCurve.experienceToNextLevel(threshold));

        assertEquals(OptionalLong.empty(), LevelCurve.experienceToNextLevel(Long.MAX_VALUE));
    }

    @Test
    void shouldCalculateRemainingExperienceBeforeMaximumLevel() {
        long threshold = LevelCurve.experienceForLevel(2_097_151L);

        assertEquals(OptionalLong.of(1L), LevelCurve.experienceToNextLevel(threshold - 1));
    }

    @Test
    void shouldRejectNegativeInputs() {
        assertThrows(IllegalArgumentException.class, () -> LevelCurve.experienceForLevel(-1));

        assertThrows(IllegalArgumentException.class, () -> LevelCurve.levelForExperience(-1));

        assertThrows(IllegalArgumentException.class, () -> LevelCurve.experienceToNextLevel(-1));
    }

    @Test
    void shouldRejectUnrepresentableLevelThresholds() {
        assertThrows(ArithmeticException.class, () -> LevelCurve.experienceForLevel(2_097_152L));

        assertThrows(ArithmeticException.class, () -> LevelCurve.experienceForLevel(Long.MAX_VALUE));
    }

    @Test
    void shouldResolveLargestRepresentableLevel() {
        long maximumLevel = 2_097_151L;

        long threshold = LevelCurve.experienceForLevel(maximumLevel);

        assertEquals(maximumLevel - 1, LevelCurve.levelForExperience(threshold - 1));

        assertEquals(maximumLevel, LevelCurve.levelForExperience(threshold));

        assertEquals(maximumLevel, LevelCurve.levelForExperience(Long.MAX_VALUE));
    }
}
