package io.github.binarybaggins.tavernkeeper.discord.commands;

import java.util.function.Consumer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import io.github.binarybaggins.tavernkeeper.persistence.DatabaseTaskExecutor;

import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.InteractionHook;
import net.dv8tion.jda.api.requests.restaction.interactions.ReplyCallbackAction;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DeferredReplyTest {

    private DatabaseTaskExecutor executor;
    private DeferredReply deferredReply;

    private SlashCommandInteractionEvent event;
    private ReplyCallbackAction replyAction;
    private InteractionHook hook;

    private Consumer<InteractionHook> acknowledgement;

    @BeforeEach
    void setUp() {
        executor = mock(DatabaseTaskExecutor.class);
        deferredReply = new DeferredReply(executor);

        event = mock(SlashCommandInteractionEvent.class);
        replyAction = mock(ReplyCallbackAction.class);
        hook = mock(InteractionHook.class, RETURNS_DEEP_STUBS);

        when(event.getName()).thenReturn("test");
        when(event.deferReply(true)).thenReturn(replyAction);

        doAnswer(invocation -> {
            acknowledgement = invocation.getArgument(0);
            return null;
        }).when(replyAction).queue(any());
    }

    @Test
    void shouldWaitForAcknowledgementBeforeSubmittingTask() {
        when(executor.tryExecute(any(Runnable.class)))
                .thenReturn(true);

        deferredReply.send(event, () -> "Success");

        verify(event).deferReply(true);
        verifyNoInteractions(executor, hook);

        assertNotNull(acknowledgement);
        acknowledgement.accept(hook);

        verify(executor).tryExecute(any(Runnable.class));
    }

    @Test
    void shouldSendResponseAfterTaskExecution() {
        when(executor.tryExecute(any(Runnable.class)))
                .thenReturn(true);

        deferredReply.send(event, () -> "Success");

        acknowledgement.accept(hook);

        var captor = ArgumentCaptor.forClass(Runnable.class);

        verify(executor).tryExecute(captor.capture());
        verifyNoInteractions(hook);

        captor.getValue().run();

        verify(hook).editOriginal("Success");
    }

    @Test
    void shouldSendBusyResponseWhenTaskIsRejected() {
        when(executor.tryExecute(any(Runnable.class)))
                .thenReturn(false);

        deferredReply.send(event, () -> {
            fail("Rejected task must not be executed.");
            return "Unexpected response";
        });

        acknowledgement.accept(hook);

        verify(executor).tryExecute(any(Runnable.class));

        verify(hook).editOriginal(
                "Tavernkeeper is temporarily busy. "
                        + "Please try again later.");
    }

    @Test
    void shouldHandleTaskFailure() {
        when(executor.tryExecute(any(Runnable.class)))
                .thenReturn(true);

        deferredReply.send(event, () -> {
            throw new IllegalStateException(
                    "Simulated database failure");
        });

        acknowledgement.accept(hook);

        var captor = ArgumentCaptor.forClass(Runnable.class);

        verify(executor).tryExecute(captor.capture());

        assertDoesNotThrow(() -> captor.getValue().run());

        verify(hook).editOriginal(
                "An unexpected error occurred.");
    }
}
