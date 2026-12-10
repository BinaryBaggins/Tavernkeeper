package io.github.binarybaggins.tavernkeeper.features.guilds;

import static org.junit.jupiter.api.Assertions.*;

import io.github.binarybaggins.tavernkeeper.features.guilds.activation.GuildFeatureService;
import io.github.binarybaggins.tavernkeeper.features.guilds.activation.persistence.JdbiGuildFeatureRepository;
import io.github.binarybaggins.tavernkeeper.features.guilds.persistence.JdbiGuildRepository;
import io.github.binarybaggins.tavernkeeper.features.guilds.settings.GuildSettings;
import io.github.binarybaggins.tavernkeeper.features.guilds.settings.GuildSettingsService;
import io.github.binarybaggins.tavernkeeper.features.guilds.settings.persistence.JdbiGuildSettingsRepository;
import io.github.binarybaggins.tavernkeeper.persistence.Database;
import io.github.binarybaggins.tavernkeeper.persistence.DatabaseTaskExecutor;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GuildRegistrationIntegrationTest {

    private static final String GUILD_ID = "123456789012345678";
    private static final String OTHER_GUILD_ID = "987654321098765432";
    private static final String PROGRESSION = "progression";

    @TempDir
    Path tempDir;

    private GuildRepository guildRepository;
    private JdbiGuildSettingsRepository settingsRepository;
    private JdbiGuildFeatureRepository featureRepository;

    @BeforeEach
    void setUp() throws IOException {
        var jdbi = Database.initialize(tempDir.resolve("test.db"));

        guildRepository = new JdbiGuildRepository(jdbi);
        settingsRepository = new JdbiGuildSettingsRepository(jdbi);
        featureRepository = new JdbiGuildFeatureRepository(jdbi);
    }

    @Test
    void shouldRegisterMissingGuildWhenSavingSettings() {
        var service = new GuildSettingsService(settingsRepository, guildRepository);

        assertTrue(guildRepository.findById(GUILD_ID).isEmpty());

        service.setLocale(GUILD_ID, Locale.ENGLISH);

        assertTrue(guildRepository.findById(GUILD_ID).isPresent());

        assertEquals(
            new GuildSettings(GUILD_ID, Locale.ENGLISH),
            settingsRepository.findByGuildId(GUILD_ID).orElseThrow()
        );
    }

    @Test
    void shouldRegisterMissingGuildWhenEnablingFeature() {
        var service = new GuildFeatureService(featureRepository, guildRepository, Set.of(PROGRESSION));

        assertTrue(guildRepository.findById(GUILD_ID).isEmpty());

        service.setEnabled(GUILD_ID, PROGRESSION, true);

        assertTrue(guildRepository.findById(GUILD_ID).isPresent());

        assertEquals(Set.of(PROGRESSION), featureRepository.findEnabledFeatures(GUILD_ID));
    }

    @Test
    void shouldReconcileMissingGuildWithoutChangingExistingRegistration() {
        guildRepository.register(GUILD_ID);

        var original = guildRepository.findById(GUILD_ID).orElseThrow();

        assertTrue(guildRepository.findById(OTHER_GUILD_ID).isEmpty());

        try (var executor = new DatabaseTaskExecutor()) {
            var reconciler = new GuildRegistrationReconciler(guildRepository, executor);

            reconciler.reconcile(List.of(GUILD_ID, OTHER_GUILD_ID));
        }

        assertEquals(original, guildRepository.findById(GUILD_ID).orElseThrow());

        assertTrue(guildRepository.findById(OTHER_GUILD_ID).isPresent());
    }
}
