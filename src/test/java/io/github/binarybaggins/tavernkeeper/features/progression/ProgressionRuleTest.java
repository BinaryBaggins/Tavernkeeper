package io.github.binarybaggins.tavernkeeper.features.progression;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ProgressionRuleTest {

    private static final String GUILD_ID = "123456789012345678";
    private static final String CHANNEL_ID = "987654321098765432";
    private static final String ROLE_ID = "234567890123456789";

    @Test
    void shouldAcceptUnsetModifiers() {
        var channelRule = new ProgressionChannelRule(GUILD_ID, CHANNEL_ID, false, null);

        var roleRule = new ProgressionRoleRule(GUILD_ID, ROLE_ID, false, null);

        assertNull(channelRule.experienceModifierPercent());
        assertNull(roleRule.experienceModifierPercent());
    }

    @ParameterizedTest
    @ValueSource(ints = {
        -100,
        -50,
        0,
        50,
        900
    })
    void shouldAcceptValidModifiers(int modifier) {
        var channelRule = new ProgressionChannelRule(GUILD_ID, CHANNEL_ID, false, modifier);

        var roleRule = new ProgressionRoleRule(GUILD_ID, ROLE_ID, false, modifier);

        assertEquals(modifier, channelRule.experienceModifierPercent());
        assertEquals(modifier, roleRule.experienceModifierPercent());
    }

    @ParameterizedTest
    @ValueSource(ints = {
        -101,
        901
    })
    void shouldRejectInvalidModifiers(int modifier) {
        assertThrows(
            IllegalArgumentException.class,
            () -> new ProgressionChannelRule(GUILD_ID, CHANNEL_ID, false, modifier)
        );

        assertThrows(IllegalArgumentException.class, () -> new ProgressionRoleRule(GUILD_ID, ROLE_ID, false, modifier));
    }

    @Test
    void shouldPreserveModifierWhenExcluded() {
        var channelRule = new ProgressionChannelRule(GUILD_ID, CHANNEL_ID, true, 50);

        var roleRule = new ProgressionRoleRule(GUILD_ID, ROLE_ID, true, 50);

        assertTrue(channelRule.excluded());
        assertTrue(roleRule.excluded());

        assertEquals(50, channelRule.experienceModifierPercent());
        assertEquals(50, roleRule.experienceModifierPercent());
    }

    @Test
    void shouldAcceptExclusionWithoutModifier() {
        var channelRule = new ProgressionChannelRule(GUILD_ID, CHANNEL_ID, true, null);

        var roleRule = new ProgressionRoleRule(GUILD_ID, ROLE_ID, true, null);

        assertTrue(channelRule.excluded());
        assertTrue(roleRule.excluded());

        assertNull(channelRule.experienceModifierPercent());
        assertNull(roleRule.experienceModifierPercent());
    }

    @Test
    void shouldRejectNullGuildIds() {
        assertThrows(NullPointerException.class, () -> new ProgressionChannelRule(null, CHANNEL_ID, false, null));

        assertThrows(NullPointerException.class, () -> new ProgressionRoleRule(null, ROLE_ID, false, null));
    }

    @Test
    void shouldRejectNullEntityIds() {
        assertThrows(NullPointerException.class, () -> new ProgressionChannelRule(GUILD_ID, null, false, null));

        assertThrows(NullPointerException.class, () -> new ProgressionRoleRule(GUILD_ID, null, false, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "",
        " "
    })
    void shouldRejectBlankGuildIds(String guildId) {
        assertThrows(
            IllegalArgumentException.class,
            () -> new ProgressionChannelRule(guildId, CHANNEL_ID, false, null)
        );

        assertThrows(IllegalArgumentException.class, () -> new ProgressionRoleRule(guildId, ROLE_ID, false, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "",
        " "
    })
    void shouldRejectBlankEntityIds(String entityId) {
        assertThrows(IllegalArgumentException.class, () -> new ProgressionChannelRule(GUILD_ID, entityId, false, null));

        assertThrows(IllegalArgumentException.class, () -> new ProgressionRoleRule(GUILD_ID, entityId, false, null));
    }
}
