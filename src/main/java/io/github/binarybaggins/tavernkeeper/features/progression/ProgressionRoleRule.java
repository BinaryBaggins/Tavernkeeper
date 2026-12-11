package io.github.binarybaggins.tavernkeeper.features.progression;

import java.util.Objects;

/**
 * Defines experience acquisition rules for a guild role.
 */
public record ProgressionRoleRule(String guildId, String roleId, boolean excluded, Integer experienceModifierPercent) {
    /**
     * Constructs and validates a progression role rule.
     *
     * @param guildId the ID of the guild
     * @param roleId the ID of the role
     * @param excluded whether the role is excluded from experience acquisition
     * @param experienceModifierPercent the experience modifier percentage, if applicable
     * @throws NullPointerException if guildId or roleId is null
     * @throws IllegalArgumentException if guildId or roleId is blank, or if experienceModifierPercent is invalid
     */
    public ProgressionRoleRule {
        Objects.requireNonNull(guildId, "Guild ID must not be null.");
        Objects.requireNonNull(roleId, "Role ID must not be null.");

        if (guildId.isBlank()) {
            throw new IllegalArgumentException("Guild ID must not be blank.");
        }

        if (roleId.isBlank()) {
            throw new IllegalArgumentException("Role ID must not be blank.");
        }

        if (experienceModifierPercent != null) {
            ExperienceModifiers.validateModifier(experienceModifierPercent);
        }
    }
}
