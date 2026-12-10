package io.github.binarybaggins.tavernkeeper.discord;

import io.github.binarybaggins.tavernkeeper.config.BotConfig;
import io.github.binarybaggins.tavernkeeper.discord.commands.CommandListener;
import io.github.binarybaggins.tavernkeeper.discord.commands.CommandRegistry;
import io.github.binarybaggins.tavernkeeper.features.guilds.GuildRegistrationReconciler;
import io.github.binarybaggins.tavernkeeper.features.guilds.GuildRepository;
import io.github.binarybaggins.tavernkeeper.features.guilds.discord.GuildRegistrationListener;
import io.github.binarybaggins.tavernkeeper.persistence.DatabaseTaskExecutor;
import java.time.Duration;
import java.util.Objects;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.entities.Guild;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A Discord bot that manages the connection to the Discord API and handles
 * slash commands.
 */
public final class DiscordBot implements AutoCloseable {

    private static final Logger LOGGER = LoggerFactory.getLogger(DiscordBot.class);
    private static final Duration RECONCILIATION_INTERVAL = Duration.ofMinutes(5);

    private final CommandRegistry registry;
    private final GuildRepository guildRepository;
    private final JDA jda;
    private final GuildRegistrationReconciler guildReconciler;

    /**
     * Constructs a new DiscordBot with the given configuration, command registry,
     * guild repository, and database executor.
     *
     * @param config           the bot configuration, must not be null
     * @param registry         the command registry, must not be null
     * @param guildRepository  the guild repository, must not be null
     * @param databaseExecutor the database task executor, must not be null
     */
    public DiscordBot(
        BotConfig config,
        CommandRegistry registry,
        GuildRepository guildRepository,
        DatabaseTaskExecutor databaseExecutor
    ) {
        this.registry = registry;
        this.guildRepository = Objects.requireNonNull(guildRepository);
        this.guildReconciler = new GuildRegistrationReconciler(guildRepository, databaseExecutor);

        this.jda = JDABuilder.createLight(config.token())
            .setEnableShutdownHook(false)
            .addEventListeners(
                new CommandListener(registry),
                new GuildRegistrationListener(guildRepository, databaseExecutor)
            )
            .build();
    }

    /**
     * Waits for the bot to be fully connected and ready.
     *
     * @throws InterruptedException if the current thread is interrupted while
     *                              waiting
     */
    public void awaitReady() throws InterruptedException {
        jda.awaitReady();

        LOGGER.info("Connected to Discord as {}.", jda.getSelfUser().getName());

        var guilds = jda.getGuilds();
        for (var guild : guilds) {
            guildRepository.register(guild.getId());
        }

        LOGGER.info("Ensured registration of {} guild(s).", guilds.size());

        registry.synchronize(jda);
    }

    /**
     * Waits for the bot to shut down while periodically reconciling
     * guild registrations.
     *
     * @throws InterruptedException if the current thread is interrupted
     *                              while waiting
     */
    public void awaitShutdown() throws InterruptedException {
        while (!jda.awaitShutdown(RECONCILIATION_INTERVAL)) {
            var guildIds = jda.getGuilds().stream().map(Guild::getId).toList();

            guildReconciler.reconcile(guildIds);
        }
    }

    /**
     * Closes the Discord bot, initiating a graceful shutdown.
     */
    @Override
    public void close() {
        LOGGER.info("Shutting down Discord connection...");

        jda.shutdown();

        try {
            if (!jda.awaitShutdown(Duration.ofSeconds(10))) {
                LOGGER.warn("Graceful shutdown timed out.");
                jda.shutdownNow();
            }
        } catch (InterruptedException e) {
            jda.shutdownNow();
            Thread.currentThread().interrupt();
        }

        LOGGER.info("Discord shutdown procedure completed.");
    }
}
