package io.github.binarybaggins.tavernkeeper.features.progression;

import java.util.Objects;

/**
 * Defines experience acquisition rules for a channel or category.
 */
public record ProgressionChannelRule(
    String guildId,
    String channelId,
    boolean excluded,
    Integer experienceModifierPercent
) {
    /**
     * Constructs and validates a progression channel rule.
     *
     * @param guildId the ID of the guild
     * @param channelId the ID of the channel or category
     * @param excluded whether the channel is excluded from experience acquisition
     * @param experienceModifierPercent the experience modifier percentage, if applicable
     * @throws NullPointerException if guildId or channelId is null
     * @throws IllegalArgumentException if guildId or channelId is blank, or if experienceModifierPercent is invalid
     */
    public ProgressionChannelRule {
        Objects.requireNonNull(guildId, "Guild ID must not be null.");
        Objects.requireNonNull(channelId, "Channel ID must not be null.");

        if (guildId.isBlank()) {
            throw new IllegalArgumentException("Guild ID must not be blank.");
        }

        if (channelId.isBlank()) {
            throw new IllegalArgumentException("Channel ID must not be blank.");
        }

        if (experienceModifierPercent != null) {
            ExperienceModifiers.validateModifier(experienceModifierPercent);
        }
    }
}
