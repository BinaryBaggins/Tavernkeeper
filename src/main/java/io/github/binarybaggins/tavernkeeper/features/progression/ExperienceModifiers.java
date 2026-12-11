package io.github.binarybaggins.tavernkeeper.features.progression;

import java.util.Collection;
import java.util.Objects;

/**
 * Calculates experience awards using additive percentage modifiers.
 */
public final class ExperienceModifiers {

    public static final int MIN_MODIFIER_PERCENT = -100;
    public static final int MAX_MODIFIER_PERCENT = 900;

    private static final int BASE_PERCENT = 100;

    private ExperienceModifiers() {}

    /**
     * Validates an individual experience modifier.
     *
     * @throws IllegalArgumentException if the modifier is outside
     *                                  the supported range
     */
    public static void validateModifier(int modifierPercent) {
        if (modifierPercent < MIN_MODIFIER_PERCENT || modifierPercent > MAX_MODIFIER_PERCENT) {
            throw new IllegalArgumentException("Experience modifier must be between -100% and +900%.");
        }
    }

    /**
     * Calculates the effective experience percentage after applying
     * all supplied modifiers additively.
     * @param modifiers the collection of experience modifiers to apply
     * @throws IllegalArgumentException if a modifier is invalid
     * @throws NullPointerException if the modifiers collection is null
     * @return the effective experience percentage, not less than 0%
     */
    public static long effectivePercentage(Collection<Integer> modifiers) {
        Objects.requireNonNull(modifiers);

        long percentage = BASE_PERCENT;

        for (int modifier : modifiers) {
            validateModifier(modifier);
            percentage = Math.addExact(percentage, modifier);
        }

        return Math.max(0L, percentage);
    }

    /**
     * Calculates the awarded experience, rounding half-up after
     * applying all modifiers.
     * @param baseExperience the base experience to modify
     * @param modifiers the collection of experience modifiers to apply
     * @return the awarded experience after applying all modifiers
     * @throws NullPointerException if the modifiers collection is null
     * @throws IllegalArgumentException if base experience is not positive
     *                                  or a modifier is invalid
     * @throws ArithmeticException if the result exceeds long capacity
     */
    public static long apply(int baseExperience, Collection<Integer> modifiers) {
        Objects.requireNonNull(modifiers);
        if (baseExperience <= 0) {
            throw new IllegalArgumentException("Base experience must be positive.");
        }

        long percentage = effectivePercentage(modifiers);

        long whole = Math.multiplyExact((long) baseExperience, percentage / BASE_PERCENT);

        long fraction = baseExperience * (percentage % BASE_PERCENT);

        long roundedFraction = (fraction + BASE_PERCENT / 2) / BASE_PERCENT;

        return Math.addExact(whole, roundedFraction);
    }
}
