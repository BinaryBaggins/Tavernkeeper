
package io.github.binarybaggins.tavernkeeper.persistence;

import java.util.Objects;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Executes database tasks asynchronously using a single-threaded executor.
 * Provides a mechanism to attempt task execution and handles shutdown
 * gracefully.
 */
public final class DatabaseTaskExecutor implements AutoCloseable {

    private static final Logger LOGGER = LoggerFactory.getLogger(DatabaseTaskExecutor.class);

    private static final int DEFAULT_QUEUE_CAPACITY = 1024;
    private static final int SHUTDOWN_TIMEOUT_SECONDS = 10;

    private final ThreadPoolExecutor executor;

    /**
     * Creates a new database task executor with the default queue capacity.
     */
    public DatabaseTaskExecutor() {
        this(DEFAULT_QUEUE_CAPACITY);
    }

    /**
     * Creates a new database task executor with the specified queue capacity.
     *
     * @param queueCapacity the capacity of the task queue
     * @throws IllegalArgumentException if the queue capacity is not positive
     */
    public DatabaseTaskExecutor(int queueCapacity) {
        if (queueCapacity <= 0) {
            throw new IllegalArgumentException(
                    "Queue capacity must be positive.");
        }

        this.executor = new ThreadPoolExecutor(
                1,
                1,
                0L,
                TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(queueCapacity),
                Thread.ofPlatform()
                        .name("tavernkeeper-database-", 0)
                        .factory(),
                new ThreadPoolExecutor.AbortPolicy());
    }

    /**
     * Attempts to execute the given database task asynchronously.
     *
     * @param task the task to execute
     * @return {@code true} if the task was successfully submitted, {@code false} if
     *         the executor is full or shut down
     * @throws NullPointerException if the task is {@code null}
     */
    public boolean tryExecute(Runnable task) {
        Objects.requireNonNull(task);

        try {
            executor.execute(() -> {
                try {
                    task.run();
                } catch (RuntimeException e) {
                    LOGGER.error("Database task failed.", e);
                }
            });

            return true;
        } catch (RejectedExecutionException e) {
            return false;
        }
    }

    /**
     * Shuts down the database task executor gracefully, waiting for ongoing tasks
     * to complete.
     * If the shutdown times out or is interrupted, a forced shutdown is performed.
     * 
     * @override {@link AutoCloseable#close()}
     */
    @Override
    public void close() {
        LOGGER.info("Shutting down database task executor...");

        executor.shutdown();

        try {
            if (!executor.awaitTermination(
                    SHUTDOWN_TIMEOUT_SECONDS,
                    TimeUnit.SECONDS)) {

                LOGGER.warn(
                        "Database executor shutdown timed out.");

                forceShutdown();
            }
        } catch (InterruptedException e) {
            forceShutdown();
            Thread.currentThread().interrupt();
        }
    }

    private void forceShutdown() {
        var discarded = executor.shutdownNow();

        LOGGER.warn(
                "Forced database executor shutdown; "
                        + "{} queued tasks discarded.",
                discarded.size());
    }
}
