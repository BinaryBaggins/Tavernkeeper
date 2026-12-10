package io.github.binarybaggins.tavernkeeper.features.guilds;

import io.github.binarybaggins.tavernkeeper.persistence.DatabaseTaskExecutor;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Responsible for reconciling the registration of guilds in the system.
 */
public final class GuildRegistrationReconciler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GuildRegistrationReconciler.class);

    private final GuildRepository repository;
    private final DatabaseTaskExecutor executor;
    private final AtomicBoolean pending = new AtomicBoolean();

    /**
     * Constructs a new GuildRegistrationReconciler.
     *
     * @param repository the repository used to register guilds
     * @param executor the executor used to run database tasks
     */
    public GuildRegistrationReconciler(GuildRepository repository, DatabaseTaskExecutor executor) {
        this.repository = Objects.requireNonNull(repository);
        this.executor = Objects.requireNonNull(executor);
    }

    /**
     * Reconciles the registration of the specified guilds.
     *
     * @param guildIds the IDs of the guilds to reconcile
     */
    public void reconcile(Collection<String> guildIds) {
        var snapshot = List.copyOf(guildIds);

        if (snapshot.isEmpty() || !pending.compareAndSet(false, true)) {
            return;
        }

        boolean accepted = executor.tryExecute(() -> {
            try {
                for (String guildId : snapshot) {
                    try {
                        repository.register(guildId);
                    } catch (RuntimeException e) {
                        LOGGER.error("Failed to reconcile registration of guild {}.", guildId, e);
                    }
                }
            } finally {
                pending.set(false);
            }
        });

        if (!accepted) {
            pending.set(false);
            LOGGER.warn("Guild registration reconciliation task rejected.");
        }
    }
}
