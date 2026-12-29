package io.github.binarybaggins.tavernkeeper.features.progression;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ProgressionSettingsTest {

    private static final String GUILD_ID = "123456789012345678";
    private static final String CHANNEL_ID = "987654321098765432";

    @Test
    void shouldProvideDefaultSettings() {
        var settings = ProgressionSettings.defaults(GUILD_ID);

        assertEquals(GUILD_ID, settings.guildId());
        assertEquals(15, settings.minMessageExperience());
        assertEquals(25, settings.maxMessageExperience());
        assertEquals(60, settings.cooldownSeconds());
        assertEquals(LevelUpNotificationMode.SOURCE_CHANNEL, settings.notificationMode());
        assertNull(settings.notificationChannelId());
    }

    @Test
    void shouldAcceptFixedExperienceRewards() {
        var settings = new ProgressionSettings(GUILD_ID, 20, 20, 60, LevelUpNotificationMode.SOURCE_CHANNEL, null);

        assertEquals(settings.minMessageExperience(), settings.maxMessageExperience());
    }

    @Test
    void shouldAcceptZeroCooldown() {
        var settings = new ProgressionSettings(GUILD_ID, 15, 25, 0, LevelUpNotificationMode.SOURCE_CHANNEL, null);

        assertEquals(0, settings.cooldownSeconds());
    }

    @Test
    void shouldRejectNullGuildId() {
        assertThrows(NullPointerException.class, () -> ProgressionSettings.defaults(null));
    }

    @Test
    void shouldRejectBlankGuildId() {
        assertThrows(IllegalArgumentException.class, () -> ProgressionSettings.defaults(" "));
    }

    @Test
    void shouldRejectNonPositiveMinimumExperience() {
        for (int minimum : new int[] {
            0,
            -1
        }) {
            assertThrows(
                IllegalArgumentException.class,
                () -> new ProgressionSettings(GUILD_ID, minimum, 25, 60, LevelUpNotificationMode.SOURCE_CHANNEL, null)
            );
        }
    }

    @Test
    void shouldRejectInvertedExperienceRange() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new ProgressionSettings(GUILD_ID, 25, 15, 60, LevelUpNotificationMode.SOURCE_CHANNEL, null)
        );
    }

    @Test
    void shouldRejectNegativeCooldown() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new ProgressionSettings(GUILD_ID, 15, 25, -1, LevelUpNotificationMode.SOURCE_CHANNEL, null)
        );
    }

    @Test
    void shouldRejectNullNotificationMode() {
        assertThrows(NullPointerException.class, () -> new ProgressionSettings(GUILD_ID, 15, 25, 60, null, null));
    }

    @Test
    void shouldAcceptDesignatedNotificationChannel() {
        var settings = new ProgressionSettings(
            GUILD_ID,
            15,
            25,
            60,
            LevelUpNotificationMode.DESIGNATED_CHANNEL,
            CHANNEL_ID
        );

        assertEquals(CHANNEL_ID, settings.notificationChannelId());
        assertEquals(LevelUpNotificationMode.DESIGNATED_CHANNEL, settings.notificationMode());
    }

    @Test
    void shouldRejectMissingDesignatedNotificationChannel() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new ProgressionSettings(GUILD_ID, 15, 25, 60, LevelUpNotificationMode.DESIGNATED_CHANNEL, null)
        );
    }

    @Test
    void shouldRejectBlankDesignatedNotificationChannel() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new ProgressionSettings(GUILD_ID, 15, 25, 60, LevelUpNotificationMode.DESIGNATED_CHANNEL, " ")
        );
    }

    @ParameterizedTest
    @EnumSource(value = LevelUpNotificationMode.class, names = "DESIGNATED_CHANNEL", mode = EnumSource.Mode.EXCLUDE)
    void shouldAcceptNotificationModeWithoutChannel(LevelUpNotificationMode mode) {
        var settings = new ProgressionSettings(GUILD_ID, 15, 25, 60, mode, null);

        assertEquals(mode, settings.notificationMode());
        assertNull(settings.notificationChannelId());
    }

    @ParameterizedTest
    @EnumSource(value = LevelUpNotificationMode.class, names = "DESIGNATED_CHANNEL", mode = EnumSource.Mode.EXCLUDE)
    void shouldRejectChannelForNonDesignatedNotificationMode(LevelUpNotificationMode mode) {
        assertThrows(
            IllegalArgumentException.class,
            () -> new ProgressionSettings(GUILD_ID, 15, 25, 60, mode, CHANNEL_ID)
        );
    }
}
