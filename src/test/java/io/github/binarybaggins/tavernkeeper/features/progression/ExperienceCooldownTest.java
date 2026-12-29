package io.github.binarybaggins.tavernkeeper.features.progression;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class ExperienceCooldownTest {

    private static final Instant LAST_AWARD_AT = Instant.parse("2026-01-01T12:00:00Z");

    private static final int COOLDOWN_SECONDS = 60;

    @Test
    void shouldAllowFirstExperienceAward() {
        assertTrue(ExperienceCooldown.isEligible(null, LAST_AWARD_AT, COOLDOWN_SECONDS));
    }

    @Test
    void shouldRejectMessageDuringCooldown() {
        assertFalse(ExperienceCooldown.isEligible(LAST_AWARD_AT, LAST_AWARD_AT.plusSeconds(30), COOLDOWN_SECONDS));
    }

    @Test
    void shouldRejectMessageImmediatelyBeforeCooldownExpires() {
        assertFalse(
            ExperienceCooldown.isEligible(LAST_AWARD_AT, LAST_AWARD_AT.plusSeconds(60).minusMillis(1), COOLDOWN_SECONDS)
        );
    }

    @Test
    void shouldAllowMessageAtExactCooldownBoundary() {
        assertTrue(ExperienceCooldown.isEligible(LAST_AWARD_AT, LAST_AWARD_AT.plusSeconds(60), COOLDOWN_SECONDS));
    }

    @Test
    void shouldAllowMessageAfterCooldownExpires() {
        assertTrue(ExperienceCooldown.isEligible(LAST_AWARD_AT, LAST_AWARD_AT.plusSeconds(61), COOLDOWN_SECONDS));
    }

    @Test
    void shouldRejectIdenticalTimestampWithPositiveCooldown() {
        assertFalse(ExperienceCooldown.isEligible(LAST_AWARD_AT, LAST_AWARD_AT, COOLDOWN_SECONDS));
    }

    @Test
    void shouldAllowIdenticalTimestampWithZeroCooldown() {
        assertTrue(ExperienceCooldown.isEligible(LAST_AWARD_AT, LAST_AWARD_AT, 0));
    }

    @Test
    void shouldAllowLaterMessageWithZeroCooldown() {
        assertTrue(ExperienceCooldown.isEligible(LAST_AWARD_AT, LAST_AWARD_AT.plusMillis(1), 0));
    }

    @Test
    void shouldRejectOutOfOrderMessages() {
        assertFalse(ExperienceCooldown.isEligible(LAST_AWARD_AT, LAST_AWARD_AT.minusMillis(1), COOLDOWN_SECONDS));
    }

    @Test
    void shouldRejectOutOfOrderMessagesEvenWithZeroCooldown() {
        assertFalse(ExperienceCooldown.isEligible(LAST_AWARD_AT, LAST_AWARD_AT.minusMillis(1), 0));
    }

    @Test
    void shouldApplyCurrentCooldownDuration() {
        var messageAt = LAST_AWARD_AT.plusSeconds(45);

        assertFalse(ExperienceCooldown.isEligible(LAST_AWARD_AT, messageAt, 60));

        assertTrue(ExperienceCooldown.isEligible(LAST_AWARD_AT, messageAt, 30));
    }

    @Test
    void shouldSupportMaximumCooldownDuration() {
        assertFalse(
            ExperienceCooldown.isEligible(
                LAST_AWARD_AT,
                LAST_AWARD_AT.plusSeconds(Integer.MAX_VALUE - 1L),
                Integer.MAX_VALUE
            )
        );

        assertTrue(
            ExperienceCooldown.isEligible(
                LAST_AWARD_AT,
                LAST_AWARD_AT.plusSeconds(Integer.MAX_VALUE),
                Integer.MAX_VALUE
            )
        );
    }

    @Test
    void shouldRejectNegativeCooldown() {
        assertThrows(
            IllegalArgumentException.class,
            () -> ExperienceCooldown.isEligible(LAST_AWARD_AT, LAST_AWARD_AT, -1)
        );

        assertThrows(IllegalArgumentException.class, () -> ExperienceCooldown.isEligible(null, LAST_AWARD_AT, -1));
    }

    @Test
    void shouldRejectNullMessageTimestamp() {
        assertThrows(
            NullPointerException.class,
            () -> ExperienceCooldown.isEligible(LAST_AWARD_AT, null, COOLDOWN_SECONDS)
        );

        assertThrows(NullPointerException.class, () -> ExperienceCooldown.isEligible(null, null, COOLDOWN_SECONDS));
    }
}
