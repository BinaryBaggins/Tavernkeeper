package io.github.binarybaggins.tavernkeeper.features.progression;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * Resolves applicable channel and role rules for experience acquisition.
 */
public final class ProgressionRuleResolver {

    private ProgressionRuleResolver() {}

    /**
     * Represents the resolved experience acquisition rules.
     */
    public record Resolution(boolean excluded, List<Integer> modifiers) {
        /**
         * Constructs and validates a resolution.
         *
         * @param excluded whether experience acquisition is prohibited
         * @param modifiers the resolved experience modifier percentages
         * @throws NullPointerException if modifiers or any element is null
         * @throws IllegalArgumentException if a modifier is invalid or
         *                                  an excluded resolution contains modifiers
         */
        public Resolution {
            modifiers = List.copyOf(modifiers);

            if (excluded && !modifiers.isEmpty()) {
                throw new IllegalArgumentException("An excluded resolution must not contain modifiers.");
            }

            for (int modifier : modifiers) {
                ExperienceModifiers.validateModifier(modifier);
            }
        }
    }

    /**
     * Resolves channel inheritance and additive role modifiers.
     *
     * @param guildId the guild to which all supplied rules belong
     * @param channelRules applicable channel rules, ordered from
     *                     the source channel to its outermost ancestor
     * @param roleRules applicable rules for distinct member roles
     * @return the resolved experience acquisition rules
     */
    public static Resolution resolve(
        String guildId,
        List<ProgressionChannelRule> channelRules,
        Collection<ProgressionRoleRule> roleRules
    ) {
        Objects.requireNonNull(guildId, "Guild ID must not be null.");
        Objects.requireNonNull(channelRules, "Channel rules must not be null.");
        Objects.requireNonNull(roleRules, "Role rules must not be null.");

        if (guildId.isBlank()) {
            throw new IllegalArgumentException("Guild ID must not be blank.");
        }

        boolean excluded = false;
        Integer channelModifier = null;

        for (var rule : channelRules) {
            requireMatchingGuild(guildId, rule.guildId());

            excluded |= rule.excluded();

            if (channelModifier == null) {
                channelModifier = rule.experienceModifierPercent();
            }
        }

        var modifiers = new ArrayList<Integer>();

        if (channelModifier != null) {
            modifiers.add(channelModifier);
        }

        for (var rule : roleRules) {
            requireMatchingGuild(guildId, rule.guildId());

            excluded |= rule.excluded();

            if (rule.experienceModifierPercent() != null) {
                modifiers.add(rule.experienceModifierPercent());
            }
        }

        return new Resolution(excluded, excluded ? List.of() : modifiers);
    }

    private static void requireMatchingGuild(String expectedGuildId, String actualGuildId) {
        if (!expectedGuildId.equals(actualGuildId)) {
            throw new IllegalArgumentException("All progression rules must belong to the same guild.");
        }
    }
}
