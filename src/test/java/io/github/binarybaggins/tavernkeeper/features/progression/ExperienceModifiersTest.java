package io.github.binarybaggins.tavernkeeper.features.progression;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class ExperienceModifiersTest {

    @Test
    void shouldPreserveBaseExperienceWithoutModifiers() {
        assertEquals(100L, ExperienceModifiers.effectivePercentage(List.of()));
        assertEquals(20L, ExperienceModifiers.apply(20, List.of()));
        assertEquals(20L, ExperienceModifiers.apply(20, List.of(0, 0)));
    }

    @Test
    void shouldStackModifiersAdditively() {
        var modifiers = List.of(50, 100, 100);

        assertEquals(350L, ExperienceModifiers.effectivePercentage(modifiers));
        assertEquals(70L, ExperienceModifiers.apply(20, modifiers));
    }

    @Test
    void shouldOffsetPositiveAndNegativeModifiers() {
        var modifiers = List.of(50, -50);

        assertEquals(100L, ExperienceModifiers.effectivePercentage(modifiers));
        assertEquals(20L, ExperienceModifiers.apply(20, modifiers));

        assertEquals(10L, ExperienceModifiers.apply(20, List.of(-50)));
    }

    @Test
    void shouldClampEffectivePercentageAtZero() {
        assertEquals(0L, ExperienceModifiers.apply(20, List.of(-100)));
        assertEquals(0L, ExperienceModifiers.apply(20, List.of(-50, -50)));
        assertEquals(0L, ExperienceModifiers.apply(20, List.of(-75, -75)));

        assertEquals(0L, ExperienceModifiers.effectivePercentage(List.of(-100, -100)));
    }

    @Test
    void shouldRoundHalfUpAfterStacking() {
        assertEquals(23L, ExperienceModifiers.apply(15, List.of(50)));
        assertEquals(40L, ExperienceModifiers.apply(23, List.of(75)));
        assertEquals(17L, ExperienceModifiers.apply(15, List.of(5, 5)));
        assertEquals(0L, ExperienceModifiers.apply(15, List.of(-97)));
    }

    @Test
    void shouldAcceptModifierBoundaries() {
        assertDoesNotThrow(() -> ExperienceModifiers.validateModifier(-100));
        assertDoesNotThrow(() -> ExperienceModifiers.validateModifier(900));

        assertEquals(200L, ExperienceModifiers.apply(20, List.of(900)));
        assertEquals(180L, ExperienceModifiers.apply(20, List.of(900, -100)));
    }

    @Test
    void shouldRejectOutOfRangeModifiers() {
        assertThrows(IllegalArgumentException.class, () -> ExperienceModifiers.validateModifier(-101));

        assertThrows(IllegalArgumentException.class, () -> ExperienceModifiers.validateModifier(901));

        assertThrows(IllegalArgumentException.class, () -> ExperienceModifiers.apply(20, List.of(50, 901)));
    }

    @Test
    void shouldRejectNonPositiveBaseExperience() {
        assertThrows(IllegalArgumentException.class, () -> ExperienceModifiers.apply(0, List.of()));

        assertThrows(IllegalArgumentException.class, () -> ExperienceModifiers.apply(-1, List.of()));
    }

    @Test
    void shouldRejectNullModifiers() {
        assertThrows(NullPointerException.class, () -> ExperienceModifiers.effectivePercentage(null));

        assertThrows(NullPointerException.class, () -> ExperienceModifiers.apply(20, Arrays.asList(50, null)));
    }

    @Test
    void shouldSupportAwardsBeyondIntegerCapacity() {
        assertEquals(40_802_189_293L, ExperienceModifiers.apply(Integer.MAX_VALUE, List.of(900, 900)));
    }
}
