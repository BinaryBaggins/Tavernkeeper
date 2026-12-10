package io.github.binarybaggins.tavernkeeper.discord.commands;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;

import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.interactions.commands.Command;
import net.dv8tion.jda.api.interactions.commands.build.CommandData;
import net.dv8tion.jda.api.requests.restaction.CommandListUpdateAction;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Collection;
import java.util.List;

class CommandRegistryTest {

    private CommandRegistry registry;

    @BeforeEach
    void setUp() {
        registry = new CommandRegistry();
    }

    @Test
    void shouldRegisterCommand() {
        var command = new PingCommand();

        registry.register(command);

        assertSame(command, registry.find("ping").orElseThrow());
    }

    @Test
    void shouldReturnEmptyForUnknownCommand() {
        assertTrue(registry.find("unknown").isEmpty());
    }

    @Test
    void shouldRejectDuplicateCommand() {
        registry.register(new PingCommand());

        assertThrows(
                IllegalArgumentException.class,
                () -> registry.register(new PingCommand()));
    }

    @Test
    void shouldPreserveOriginalCommandAfterDuplicateRegistration() {
        var original = new PingCommand();

        registry.register(original);

        assertThrows(
                IllegalArgumentException.class,
                () -> registry.register(new PingCommand()));

        assertSame(original, registry.find("ping").orElseThrow());
    }

    @Test
    void shouldSynchronizeRegisteredCommands() {
        registry.register(new PingCommand());

        var jda = mock(JDA.class);
        var action = mock(CommandListUpdateAction.class);
        var registered = mock(Command.class);

        when(jda.updateCommands()).thenReturn(action);
        when(action.addCommands(anyCollection())).thenReturn(action);
        when(action.complete()).thenReturn(List.of(registered));

        registry.synchronize(jda);

        var order = inOrder(jda, action);

        order.verify(jda).updateCommands();
        order.verify(action).addCommands(
                ArgumentMatchers.<Collection<? extends CommandData>>argThat(
                        definitions -> definitions.size() == 1
                                && definitions.iterator().next()
                                        .getName().equals("ping")));
        order.verify(action).complete();

        verify(action, never()).queue();
    }

    @Test
    void shouldPropagateSynchronizationFailure() {
        registry.register(new PingCommand());

        var jda = mock(JDA.class);
        var action = mock(CommandListUpdateAction.class);

        when(jda.updateCommands()).thenReturn(action);
        when(action.addCommands(anyCollection())).thenReturn(action);

        var failure = new IllegalStateException(
                "Command synchronization failed");

        when(action.complete()).thenThrow(failure);

        var thrown = assertThrows(
                IllegalStateException.class,
                () -> registry.synchronize(jda));

        assertSame(failure, thrown);
    }

    @Test
    void shouldSynchronizeEmptyRegistry() {
        var jda = mock(JDA.class);
        var action = mock(CommandListUpdateAction.class);

        when(jda.updateCommands()).thenReturn(action);
        when(action.addCommands(anyCollection())).thenReturn(action);
        when(action.complete()).thenReturn(List.of());

        registry.synchronize(jda);

        verify(action).addCommands(
                ArgumentMatchers.<Collection<? extends CommandData>>argThat(
                        Collection::isEmpty));

        verify(action).complete();
    }

}
