package io.github.binarybaggins.tavernkeeper.discord.commands;

import java.util.Objects;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.github.binarybaggins.tavernkeeper.persistence.DatabaseTaskExecutor;

import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;

/**
 * Utility class for sending deferred replies to slash commands.
 */
public final class DeferredReply {

    private static final Logger LOGGER = LoggerFactory.getLogger(DeferredReply.class);

    private final DatabaseTaskExecutor executor;

    /**
     * Creates a new DeferredReply instance with the given database task executor.
     *
     * @param executor the database task executor to use for executing tasks
     */
    public DeferredReply(DatabaseTaskExecutor executor) {
        this.executor = Objects.requireNonNull(executor);
    }

    /**
     * Sends a deferred reply to the given slash command interaction event.
     *
     * @param event    the slash command interaction event
     * @param response a supplier that provides the response message
     */
    public void send(
            SlashCommandInteractionEvent event,
            Supplier<String> response) {

        event.deferReply(true).queue(hook -> {
            boolean accepted = executor.tryExecute(() -> {
                try {
                    hook.editOriginal(response.get()).queue();
                } catch (RuntimeException e) {
                    LOGGER.error(
                            "Failed to process command /{}.",
                            event.getName(), e);

                    hook.editOriginal(
                            "An unexpected error occurred.")
                            .queue();
                }
            });

            if (!accepted) {
                hook.editOriginal(
                        "Tavernkeeper is temporarily busy. "
                                + "Please try again later.")
                        .queue();
            }
        });
    }
}
