package io.github.binarybaggins.tavernkeeper.discord.commands;

import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData;

/**
 * Represents a slash command that can be registered with Discord and executed
 * when invoked by a user.
 */
public interface SlashCommand {
    SlashCommandData definition();

    void execute(SlashCommandInteractionEvent event);
}
