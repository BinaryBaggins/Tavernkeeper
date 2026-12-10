package io.github.binarybaggins.tavernkeeper.features.guilds.settings.discord;

import java.util.Comparator;
import java.util.Locale;
import java.util.Objects;

import io.github.binarybaggins.tavernkeeper.discord.commands.DeferredReply;
import io.github.binarybaggins.tavernkeeper.discord.commands.GuildCommandChecks;
import io.github.binarybaggins.tavernkeeper.discord.commands.SlashCommand;
import io.github.binarybaggins.tavernkeeper.features.guilds.settings.GuildSettingsService;

import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.interactions.commands.build.OptionData;
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData;
import net.dv8tion.jda.api.interactions.commands.build.SubcommandData;

/**
 * Handles the /settings command for managing guild settings.
 */
public final class GuildSettingsCommand implements SlashCommand {

    private final GuildSettingsService service;
    private final DeferredReply deferredReply;

    /**
     * Constructs a new GuildSettingsCommand with the specified service.
     *
     * @param service the guild settings service
     */
    public GuildSettingsCommand(GuildSettingsService service, DeferredReply deferredReply) {
        this.service = Objects.requireNonNull(service);
        this.deferredReply = Objects.requireNonNull(deferredReply);
    }

    /**
     * Returns the definition of the /settings command.
     *
     * @return the slash command data
     */
    @Override
    public SlashCommandData definition() {
        var languageOption = new OptionData(
                OptionType.STRING,
                "language",
                "The preferred server language",
                true);

        service.supportedLocales().stream()
                .sorted(Comparator.comparing(Locale::toLanguageTag))
                .forEach(locale -> languageOption.addChoice(
                        locale.getDisplayName(Locale.ENGLISH),
                        locale.toLanguageTag()));

        return Commands.slash("settings", "Manage server settings")
                .addSubcommands(
                        new SubcommandData(
                                "show",
                                "Display current server settings"),
                        new SubcommandData(
                                "language",
                                "Change the server language")
                                .addOptions(languageOption));
    }

    /**
     * Executes the /settings command based on the subcommand.
     *
     * @param event the slash command interaction event
     */
    @Override
    public void execute(SlashCommandInteractionEvent event) {
        switch (event.getSubcommandName()) {
            case "show" -> showSettings(event);
            case "language" -> setLanguage(event);
            case null, default -> event.reply("Unknown settings command.")
                    .setEphemeral(true)
                    .queue();
        }
    }

    private void showSettings(SlashCommandInteractionEvent event) {
        var guild = GuildCommandChecks.requireGuild(event);

        if (guild.isEmpty()) {
            return;
        }

        String guildId = guild.get().getId();

        deferredReply.send(event, () -> {
            var settings = service.getSettings(guildId);

            return "**Server settings**\nLanguage: "
                    + settings.locale().getDisplayName(Locale.ENGLISH);
        });
    }

    private void setLanguage(SlashCommandInteractionEvent event) {
        var guild = GuildCommandChecks.requireGuildManager(event);

        if (guild.isEmpty()) {
            return;
        }

        var option = event.getOption("language");

        if (option == null) {
            event.reply("A language must be specified.")
                    .setEphemeral(true)
                    .queue();

            return;
        }

        var locale = Locale.forLanguageTag(option.getAsString());

        if (!service.supportedLocales().contains(locale)) {
            event.reply("This language is not supported.")
                    .setEphemeral(true)
                    .queue();

            return;
        }

        String guildId = guild.get().getId();

        deferredReply.send(event, () -> {
            service.setLocale(guildId, locale);

            return "Server language changed to **"
                    + locale.getDisplayName(Locale.ENGLISH)
                    + "**.";
        });
    }
}
