package io.github.binarybaggins.tavernkeeper.features.progression;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/**
 * Determines whether a member is eligible for another activity-based
 * experience award.
 */
public final class ExperienceCooldown {

    private ExperienceCooldown() {}

    /**
     * Determines whether the configured cooldown has elapsed.
     *
     * @param lastAwardAt the previous activity award timestamp,
     *                    or null if no award has occurred
     * @param messageAt the creation timestamp of the incoming message
     * @param cooldownSeconds the currently configured cooldown duration
     * @return whether the message is eligible under the cooldown
     * @throws IllegalArgumentException if the cooldown is negative
     * @throws NullPointerException if the message timestamp is null
     */
    public static boolean isEligible(Instant lastAwardAt, Instant messageAt, int cooldownSeconds) {
        Objects.requireNonNull(messageAt, "Message timestamp must not be null.");

        if (cooldownSeconds < 0) {
            throw new IllegalArgumentException("Cooldown must not be negative.");
        }

        if (lastAwardAt == null) {
            return true;
        }

        Duration elapsed = Duration.between(lastAwardAt, messageAt);

        return elapsed.compareTo(Duration.ofSeconds(cooldownSeconds)) >= 0;
    }
}
