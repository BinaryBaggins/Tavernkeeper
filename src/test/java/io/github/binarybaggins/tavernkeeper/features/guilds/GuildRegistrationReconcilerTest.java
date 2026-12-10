package io.github.binarybaggins.tavernkeeper.features.guilds;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import io.github.binarybaggins.tavernkeeper.persistence.DatabaseTaskExecutor;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class GuildRegistrationReconcilerTest {

    private static final String GUILD_ID = "123456789012345678";
    private static final String OTHER_GUILD_ID = "987654321098765432";

    private GuildRepository repository;
    private DatabaseTaskExecutor executor;
    private GuildRegistrationReconciler reconciler;

    @BeforeEach
    void setUp() {
        repository = mock(GuildRepository.class);
        executor = mock(DatabaseTaskExecutor.class);

        reconciler = new GuildRegistrationReconciler(repository, executor);
    }

    @Test
    void shouldSkipEmptyGuildCollection() {
        reconciler.reconcile(List.of());

        verifyNoInteractions(executor, repository);
    }

    @Test
    void shouldDeferRegistrationUntilTaskExecution() {
        when(executor.tryExecute(any(Runnable.class))).thenReturn(true);

        reconciler.reconcile(List.of(GUILD_ID, OTHER_GUILD_ID));

        var captor = ArgumentCaptor.forClass(Runnable.class);

        verify(executor).tryExecute(captor.capture());
        verifyNoInteractions(repository);

        captor.getValue().run();

        verify(repository).register(GUILD_ID);
        verify(repository).register(OTHER_GUILD_ID);
    }

    @Test
    void shouldCaptureImmutableGuildSnapshot() {
        when(executor.tryExecute(any(Runnable.class))).thenReturn(true);

        var guildIds = new ArrayList<>(List.of(GUILD_ID));

        reconciler.reconcile(guildIds);

        guildIds.clear();
        guildIds.add(OTHER_GUILD_ID);

        var captor = ArgumentCaptor.forClass(Runnable.class);

        verify(executor).tryExecute(captor.capture());

        captor.getValue().run();

        verify(repository).register(GUILD_ID);
        verify(repository, never()).register(OTHER_GUILD_ID);
    }

    @Test
    void shouldSkipReconciliationWhileTaskIsPending() {
        when(executor.tryExecute(any(Runnable.class))).thenReturn(true);

        reconciler.reconcile(List.of(GUILD_ID));
        reconciler.reconcile(List.of(OTHER_GUILD_ID));

        verify(executor, times(1)).tryExecute(any(Runnable.class));
    }

    @Test
    void shouldAllowReconciliationAfterTaskCompletion() {
        when(executor.tryExecute(any(Runnable.class))).thenAnswer(invocation -> {
            Runnable task = invocation.getArgument(0);
            task.run();
            return true;
        });

        reconciler.reconcile(List.of(GUILD_ID));
        reconciler.reconcile(List.of(OTHER_GUILD_ID));

        verify(executor, times(2)).tryExecute(any(Runnable.class));
        verify(repository).register(GUILD_ID);
        verify(repository).register(OTHER_GUILD_ID);
    }

    @Test
    void shouldAllowReconciliationAfterTaskRejection() {
        when(executor.tryExecute(any(Runnable.class)))
            .thenReturn(false)
            .thenAnswer(invocation -> {
                Runnable task = invocation.getArgument(0);
                task.run();
                return true;
            });

        reconciler.reconcile(List.of(GUILD_ID));

        verifyNoInteractions(repository);

        reconciler.reconcile(List.of(GUILD_ID));

        verify(executor, times(2)).tryExecute(any(Runnable.class));
        verify(repository).register(GUILD_ID);
    }

    @Test
    void shouldContinueAfterIndividualRegistrationFailure() {
        when(executor.tryExecute(any(Runnable.class))).thenAnswer(invocation -> {
            Runnable task = invocation.getArgument(0);
            task.run();
            return true;
        });

        doThrow(new IllegalStateException("Simulated database failure"))
            .doNothing()
            .when(repository)
            .register(GUILD_ID);

        assertDoesNotThrow(() -> reconciler.reconcile(List.of(GUILD_ID, OTHER_GUILD_ID)));

        verify(repository).register(GUILD_ID);
        verify(repository).register(OTHER_GUILD_ID);

        reconciler.reconcile(List.of(GUILD_ID));

        verify(repository, times(2)).register(GUILD_ID);
        verify(executor, times(2)).tryExecute(any(Runnable.class));
    }
}
