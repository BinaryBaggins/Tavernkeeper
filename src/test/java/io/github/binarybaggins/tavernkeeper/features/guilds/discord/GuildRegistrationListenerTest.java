package io.github.binarybaggins.tavernkeeper.features.guilds.discord;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import io.github.binarybaggins.tavernkeeper.features.guilds.GuildRepository;
import io.github.binarybaggins.tavernkeeper.persistence.DatabaseTaskExecutor;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.events.guild.GuildJoinEvent;
import net.dv8tion.jda.api.events.guild.GuildAvailableEvent;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class GuildRegistrationListenerTest {

    private static final String GUILD_ID = "123456789012345678";

    private GuildRepository repository;
    private GuildRegistrationListener listener;
    private Guild guild;
    private DatabaseTaskExecutor executor;

    @BeforeEach
    void setUp() {
        repository = mock(GuildRepository.class);
        executor = mock(DatabaseTaskExecutor.class);

        when(executor.tryExecute(any(Runnable.class)))
                .thenAnswer(invocation -> {
                    Runnable task = invocation.getArgument(0);
                    task.run();
                    return true;
                });

        listener = new GuildRegistrationListener(repository, executor);

        guild = mock(Guild.class);

        when(guild.getId()).thenReturn(GUILD_ID);
        when(guild.getName()).thenReturn("Test Guild");
    }

    @Test
    void shouldRegisterGuildOnJoin() {
        var event = mock(GuildJoinEvent.class);

        when(event.getGuild()).thenReturn(guild);

        listener.onGuildJoin(event);

        verify(repository).register(GUILD_ID);
    }

    @Test
    void shouldRegisterGuildWhenAvailable() {
        var event = mock(GuildAvailableEvent.class);

        when(event.getGuild()).thenReturn(guild);

        listener.onGuildAvailable(event);

        verify(repository).register(GUILD_ID);
    }

    @Test
    void shouldHandleRepositoryFailure() {
        var event = mock(GuildJoinEvent.class);

        when(event.getGuild()).thenReturn(guild);

        doThrow(new IllegalStateException("Database failure"))
                .when(repository).register(GUILD_ID);

        assertDoesNotThrow(() -> listener.onGuildJoin(event));

        verify(repository).register(GUILD_ID);
    }

    @Test
    void shouldDeferRegistrationUntilTaskExecution() {
        var event = mock(GuildJoinEvent.class);

        when(event.getGuild()).thenReturn(guild);

        when(executor.tryExecute(any(Runnable.class)))
                .thenReturn(true);

        listener.onGuildJoin(event);

        var captor = ArgumentCaptor.forClass(Runnable.class);

        verify(executor).tryExecute(captor.capture());

        verifyNoInteractions(repository);

        captor.getValue().run();

        verify(repository).register(GUILD_ID);
    }

    @Test
    void shouldHandleRejectedGuildJoinTask() {
        var event = mock(GuildJoinEvent.class);

        when(event.getGuild()).thenReturn(guild);

        when(executor.tryExecute(any(Runnable.class)))
                .thenReturn(false);

        assertDoesNotThrow(() -> listener.onGuildJoin(event));

        verify(executor).tryExecute(any(Runnable.class));

        verifyNoInteractions(repository);
    }

    @Test
    void shouldHandleRejectedGuildAvailableTask() {
        var event = mock(GuildAvailableEvent.class);

        when(event.getGuild()).thenReturn(guild);

        when(executor.tryExecute(any(Runnable.class)))
                .thenReturn(false);

        assertDoesNotThrow(() -> listener.onGuildAvailable(event));

        verify(executor).tryExecute(any(Runnable.class));

        verifyNoInteractions(repository);
    }

}
