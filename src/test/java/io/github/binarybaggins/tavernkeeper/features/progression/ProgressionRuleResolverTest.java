package io.github.binarybaggins.tavernkeeper.features.progression;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ProgressionRuleResolverTest {

    private static final String GUILD_ID = "123456789012345678";
    private static final String OTHER_GUILD_ID = "987654321098765432";

    private static final String CATEGORY_ID = "100";
    private static final String CHANNEL_ID = "200";
    private static final String THREAD_ID = "300";

    private static final String ROLE_A_ID = "400";
    private static final String ROLE_B_ID = "500";

    @Test
    void shouldResolveEmptyRules() {
        var result = ProgressionRuleResolver.resolve(GUILD_ID, List.of(), List.of());

        assertFalse(result.excluded());
        assertTrue(result.modifiers().isEmpty());
    }

    @Test
    void shouldInheritCategoryModifier() {
        var result = ProgressionRuleResolver.resolve(
            GUILD_ID,
            List.of(
                channelRule(THREAD_ID, false, null),
                channelRule(CHANNEL_ID, false, null),
                channelRule(CATEGORY_ID, false, 50)
            ),
            List.of()
        );

        assertFalse(result.excluded());
        assertEquals(List.of(50), result.modifiers());
    }

    @Test
    void shouldPreferChannelModifierOverCategoryModifier() {
        var result = ProgressionRuleResolver.resolve(
            GUILD_ID,
            List.of(channelRule(CHANNEL_ID, false, 25), channelRule(CATEGORY_ID, false, 50)),
            List.of()
        );

        assertEquals(List.of(25), result.modifiers());
    }

    @Test
    void shouldPreferThreadModifierOverParentModifiers() {
        var result = ProgressionRuleResolver.resolve(
            GUILD_ID,
            List.of(
                channelRule(THREAD_ID, false, -25),
                channelRule(CHANNEL_ID, false, 25),
                channelRule(CATEGORY_ID, false, 50)
            ),
            List.of()
        );

        assertEquals(List.of(-25), result.modifiers());
    }

    @Test
    void shouldRespectExplicitNeutralModifier() {
        var result = ProgressionRuleResolver.resolve(
            GUILD_ID,
            List.of(channelRule(CHANNEL_ID, false, 0), channelRule(CATEGORY_ID, false, 50)),
            List.of()
        );

        assertFalse(result.excluded());
        assertEquals(List.of(0), result.modifiers());
    }

    @Test
    void shouldStackChannelAndRoleModifiers() {
        var result = ProgressionRuleResolver.resolve(
            GUILD_ID,
            List.of(channelRule(CHANNEL_ID, false, 25)),
            List.of(roleRule(ROLE_A_ID, false, 50), roleRule(ROLE_B_ID, false, -25))
        );

        assertFalse(result.excluded());
        assertEquals(List.of(25, 50, -25), result.modifiers());
        assertEquals(30L, ExperienceModifiers.apply(20, result.modifiers()));
    }

    @Test
    void shouldPreserveIdenticalRoleModifiers() {
        var result = ProgressionRuleResolver.resolve(
            GUILD_ID,
            List.of(),
            List.of(roleRule(ROLE_A_ID, false, 50), roleRule(ROLE_B_ID, false, 50))
        );

        assertEquals(List.of(50, 50), result.modifiers());
        assertEquals(40L, ExperienceModifiers.apply(20, result.modifiers()));
    }

    @Test
    void shouldIgnoreUnsetRoleModifiers() {
        var result = ProgressionRuleResolver.resolve(
            GUILD_ID,
            List.of(),
            List.of(roleRule(ROLE_A_ID, false, null), roleRule(ROLE_B_ID, false, 25))
        );

        assertEquals(List.of(25), result.modifiers());
    }

    @Test
    void shouldRespectSourceChannelExclusion() {
        var result = ProgressionRuleResolver.resolve(
            GUILD_ID,
            List.of(channelRule(CHANNEL_ID, true, 50), channelRule(CATEGORY_ID, false, 100)),
            List.of(roleRule(ROLE_A_ID, false, 900))
        );

        assertTrue(result.excluded());
        assertTrue(result.modifiers().isEmpty());
    }

    @Test
    void shouldRespectParentChannelExclusion() {
        var result = ProgressionRuleResolver.resolve(
            GUILD_ID,
            List.of(channelRule(THREAD_ID, false, 100), channelRule(CHANNEL_ID, true, null)),
            List.of()
        );

        assertTrue(result.excluded());
        assertTrue(result.modifiers().isEmpty());
    }

    @Test
    void shouldRespectCategoryExclusion() {
        var result = ProgressionRuleResolver.resolve(
            GUILD_ID,
            List.of(
                channelRule(THREAD_ID, false, 100),
                channelRule(CHANNEL_ID, false, 50),
                channelRule(CATEGORY_ID, true, null)
            ),
            List.of()
        );

        assertTrue(result.excluded());
        assertTrue(result.modifiers().isEmpty());
    }

    @Test
    void shouldRespectRoleExclusion() {
        var result = ProgressionRuleResolver.resolve(
            GUILD_ID,
            List.of(channelRule(CHANNEL_ID, false, 900)),
            List.of(roleRule(ROLE_A_ID, false, 900), roleRule(ROLE_B_ID, true, null))
        );

        assertTrue(result.excluded());
        assertTrue(result.modifiers().isEmpty());
    }

    @Test
    void shouldNotTreatNegativeHundredPercentAsExclusion() {
        var result = ProgressionRuleResolver.resolve(
            GUILD_ID,
            List.of(channelRule(CHANNEL_ID, false, -100)),
            List.of(roleRule(ROLE_A_ID, false, 50))
        );

        assertFalse(result.excluded());
        assertEquals(List.of(-100, 50), result.modifiers());
        assertEquals(10L, ExperienceModifiers.apply(20, result.modifiers()));
    }

    @Test
    void shouldRejectChannelRuleFromAnotherGuild() {
        assertThrows(
            IllegalArgumentException.class,
            () -> ProgressionRuleResolver.resolve(
                GUILD_ID,
                List.of(new ProgressionChannelRule(OTHER_GUILD_ID, CHANNEL_ID, false, 50)),
                List.of()
            )
        );
    }

    @Test
    void shouldRejectRoleRuleFromAnotherGuild() {
        assertThrows(
            IllegalArgumentException.class,
            () -> ProgressionRuleResolver.resolve(
                GUILD_ID,
                List.of(),
                List.of(new ProgressionRoleRule(OTHER_GUILD_ID, ROLE_A_ID, false, 50))
            )
        );
    }

    @Test
    void shouldRejectForeignRulesEvenWhenExcluded() {
        assertThrows(
            IllegalArgumentException.class,
            () -> ProgressionRuleResolver.resolve(
                GUILD_ID,
                List.of(channelRule(CHANNEL_ID, true, null)),
                List.of(new ProgressionRoleRule(OTHER_GUILD_ID, ROLE_A_ID, false, 50))
            )
        );
    }

    @Test
    void shouldRejectInvalidArguments() {
        assertThrows(NullPointerException.class, () -> ProgressionRuleResolver.resolve(null, List.of(), List.of()));

        assertThrows(IllegalArgumentException.class, () -> ProgressionRuleResolver.resolve(" ", List.of(), List.of()));

        assertThrows(NullPointerException.class, () -> ProgressionRuleResolver.resolve(GUILD_ID, null, List.of()));

        assertThrows(NullPointerException.class, () -> ProgressionRuleResolver.resolve(GUILD_ID, List.of(), null));
    }

    @Test
    void shouldExposeImmutableModifierList() {
        var result = ProgressionRuleResolver.resolve(GUILD_ID, List.of(channelRule(CHANNEL_ID, false, 50)), List.of());

        assertThrows(UnsupportedOperationException.class, () -> result.modifiers().add(100));
    }

    @Test
    void shouldDefensivelyCopyResolutionModifiers() {
        var modifiers = new ArrayList<>(List.of(50));

        var result = new ProgressionRuleResolver.Resolution(false, modifiers);

        modifiers.add(100);

        assertEquals(List.of(50), result.modifiers());
    }

    private static ProgressionChannelRule channelRule(String channelId, boolean excluded, Integer modifier) {
        return new ProgressionChannelRule(GUILD_ID, channelId, excluded, modifier);
    }

    private static ProgressionRoleRule roleRule(String roleId, boolean excluded, Integer modifier) {
        return new ProgressionRoleRule(GUILD_ID, roleId, excluded, modifier);
    }

    @Test
    void shouldRejectModifiersForExcludedResolution() {
        assertThrows(IllegalArgumentException.class, () -> new ProgressionRuleResolver.Resolution(true, List.of(50)));
    }

    @Test
    void shouldRejectInvalidResolutionModifiers() {
        assertThrows(IllegalArgumentException.class, () -> new ProgressionRuleResolver.Resolution(false, List.of(901)));

        assertThrows(
            IllegalArgumentException.class,
            () -> new ProgressionRuleResolver.Resolution(false, List.of(-101))
        );
    }

    @Test
    void shouldRejectNullResolutionModifiers() {
        assertThrows(NullPointerException.class, () -> new ProgressionRuleResolver.Resolution(false, null));

        assertThrows(
            NullPointerException.class,
            () -> new ProgressionRuleResolver.Resolution(false, java.util.Arrays.asList(50, null))
        );
    }
}
