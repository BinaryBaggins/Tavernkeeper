package io.github.binarybaggins.tavernkeeper.features.progression;

/**
 * Determines where level-up notifications are delivered.
 */
public enum LevelUpNotificationMode {
    DISABLED,
    SOURCE_CHANNEL,
    DESIGNATED_CHANNEL,
    DIRECT_MESSAGE,
}
