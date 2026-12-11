package io.github.binarybaggins.tavernkeeper.features.progression;

import java.util.Objects;

/**
 * Immutable progression configuration for a guild.
 */
public record ProgressionSettings(
    String guildId,
    int minMessageExperience,
    int maxMessageExperience,
    int cooldownSeconds,
    LevelUpNotificationMode notificationMode,
    String notificationChannelId
) {
    public static final int DEFAULT_MIN_MESSAGE_EXPERIENCE = 15;
    public static final int DEFAULT_MAX_MESSAGE_EXPERIENCE = 25;
    public static final int DEFAULT_COOLDOWN_SECONDS = 60;

    /**
     * Constructs and validates progression settings.
     *
     * @param guildId the ID of the guild
     * @param minMessageExperience the minimum experience awarded per message
     * @param maxMessageExperience the maximum experience awarded per message
     * @param cooldownSeconds the cooldown period between experience awards
     * @param notificationMode the mode for level-up notifications
     * @param notificationChannelId the ID of the notification channel, if applicable
     * @throws NullPointerException if guildId or notificationMode is null
     * @throws IllegalArgumentException if minMessageExperience is not positive, maxMessageExperience is less than minMessageExperience,
     * cooldownSeconds is negative, or notificationChannelId is invalid for the given notificationMode
     * @throws IllegalArgumentException if notificationMode is DESIGNATED_CHANNEL and notificationChannelId is null or blank
     * @throws IllegalArgumentException if notificationMode is not DESIGNATED_CHANNEL and notificationChannelId is not null
     *
     */
    public ProgressionSettings {
        Objects.requireNonNull(guildId, "Guild ID must not be null.");
        Objects.requireNonNull(notificationMode, "Notification mode must not be null.");

        if (guildId.isBlank()) {
            throw new IllegalArgumentException("Guild ID must not be blank.");
        }

        if (minMessageExperience <= 0) {
            throw new IllegalArgumentException("Minimum message experience must be positive.");
        }

        if (maxMessageExperience < minMessageExperience) {
            throw new IllegalArgumentException(
                "Maximum message experience must not be lower than minimum message experience."
            );
        }

        if (cooldownSeconds < 0) {
            throw new IllegalArgumentException("Cooldown must not be negative.");
        }

        if (notificationMode == LevelUpNotificationMode.DESIGNATED_CHANNEL) {
            if (notificationChannelId == null || notificationChannelId.isBlank()) {
                throw new IllegalArgumentException("Designated channel notifications require a channel ID.");
            }
        } else if (notificationChannelId != null) {
            throw new IllegalArgumentException(
                "A notification channel ID is only supported in designated channel mode."
            );
        }
    }

    /**
     * Returns the default progression settings for the given guild.
     * @param guildId the ID of the guild for which to return default settings
     * @return the default progression settings for the given guild
     */
    public static ProgressionSettings defaults(String guildId) {
        return new ProgressionSettings(
            guildId,
            DEFAULT_MIN_MESSAGE_EXPERIENCE,
            DEFAULT_MAX_MESSAGE_EXPERIENCE,
            DEFAULT_COOLDOWN_SECONDS,
            LevelUpNotificationMode.SOURCE_CHANNEL,
            null
        );
    }
}
