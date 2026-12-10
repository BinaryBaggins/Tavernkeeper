
package io.github.binarybaggins.tavernkeeper.features.guilds.discord;

import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.github.binarybaggins.tavernkeeper.features.guilds.GuildRepository;
import io.github.binarybaggins.tavernkeeper.persistence.DatabaseTaskExecutor;

import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.events.guild.GuildJoinEvent;
import net.dv8tion.jda.api.events.guild.GuildAvailableEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

/**
 * Listener for registering guilds when the bot joins or when a guild becomes
 * available.
 */
public final class GuildRegistrationListener extends ListenerAdapter {

    private static final Logger LOGGER = LoggerFactory.getLogger(GuildRegistrationListener.class);

    private final GuildRepository repository;
    private final DatabaseTaskExecutor executor;

    /**
     * Constructs a new listener for registering guilds.
     *
     * @param repository the guild repository
     * @param executor   the database task executor
     */
    public GuildRegistrationListener(
            GuildRepository repository,
            DatabaseTaskExecutor executor) {

        this.repository = Objects.requireNonNull(repository);
        this.executor = Objects.requireNonNull(executor);
    }

    /**
     * Called when the bot joins a new guild.
     *
     * @param event the guild join event
     */
    @Override
    public void onGuildJoin(GuildJoinEvent event) {
        registerGuild(event.getGuild());
    }

    /**
     * Called when a guild becomes available.
     *
     * @param event the guild available event
     */
    @Override
    public void onGuildAvailable(GuildAvailableEvent event) {
        registerGuild(event.getGuild());
    }

    private void registerGuild(Guild guild) {
        String guildId = guild.getId();
        String guildName = guild.getName();

        boolean accepted = executor.tryExecute(() -> {
            try {
                repository.register(guildId);

                LOGGER.info(
                        "Ensured registration of guild '{}' ({}).",
                        guildName, guildId);
            } catch (RuntimeException e) {
                LOGGER.error(
                        "Failed to register guild {}.",
                        guildId, e);
            }
        });

        if (!accepted) {
            LOGGER.warn(
                    "Guild registration task rejected for guild {}.",
                    guildId);
        }
    }
}
