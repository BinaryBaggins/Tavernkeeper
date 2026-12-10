
package io.github.binarybaggins.tavernkeeper.persistence;

import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseTaskExecutorTest {

    @Test
    void shouldExecuteTaskOnDedicatedThread() throws Exception {
        var completed = new CountDownLatch(1);
        var worker = new AtomicReference<Thread>();

        try (var executor = new DatabaseTaskExecutor()) {
            assertTrue(executor.tryExecute(() -> {
                worker.set(Thread.currentThread());
                completed.countDown();
            }));

            assertTrue(completed.await(5, TimeUnit.SECONDS));

            assertNotSame(Thread.currentThread(), worker.get());

            assertTrue(worker.get().getName()
                    .startsWith("tavernkeeper-database-"));
        }
    }

    @Test
    void shouldExecuteTasksSequentially() {
        var executionOrder = new ConcurrentLinkedQueue<Integer>();

        try (var executor = new DatabaseTaskExecutor()) {
            assertTrue(executor.tryExecute(
                    () -> executionOrder.add(1)));

            assertTrue(executor.tryExecute(
                    () -> executionOrder.add(2)));

            assertTrue(executor.tryExecute(
                    () -> executionOrder.add(3)));
        }

        assertEquals(
                List.of(1, 2, 3),
                List.copyOf(executionOrder));
    }

    @Test
    void shouldRejectTasksWhenQueueIsFull() throws Exception {
        var started = new CountDownLatch(1);
        var release = new CountDownLatch(1);

        try (var executor = new DatabaseTaskExecutor(1)) {
            try {
                assertTrue(executor.tryExecute(() -> {
                    started.countDown();
                    await(release);
                }));

                assertTrue(started.await(5, TimeUnit.SECONDS));

                assertTrue(executor.tryExecute(() -> {
                }));

                assertFalse(executor.tryExecute(() -> {
                }));
            } finally {
                release.countDown();
            }
        }
    }

    @Test
    void shouldContinueAfterTaskFailure() throws Exception {
        var completed = new CountDownLatch(1);

        try (var executor = new DatabaseTaskExecutor()) {
            assertTrue(executor.tryExecute(() -> {
                throw new IllegalStateException(
                        "Simulated database failure");
            }));

            assertTrue(executor.tryExecute(
                    completed::countDown));

            assertTrue(completed.await(5, TimeUnit.SECONDS));
        }
    }

    @Test
    void shouldCompleteAcceptedTasksDuringShutdown() {
        var completed = new CountDownLatch(10);

        try (var executor = new DatabaseTaskExecutor()) {
            for (int i = 0; i < 10; i++) {
                assertTrue(executor.tryExecute(
                        completed::countDown));
            }
        }

        assertEquals(0, completed.getCount());
    }

    @Test
    void shouldRejectTasksAfterShutdown() {
        var executor = new DatabaseTaskExecutor();

        executor.close();

        assertFalse(executor.tryExecute(() -> {
        }));
    }

    @Test
    void shouldRejectInvalidQueueCapacity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new DatabaseTaskExecutor(0));

        assertThrows(
                IllegalArgumentException.class,
                () -> new DatabaseTaskExecutor(-1));
    }

    @Test
    void shouldRejectNullTask() {
        try (var executor = new DatabaseTaskExecutor()) {
            assertThrows(
                    NullPointerException.class,
                    () -> executor.tryExecute(null));
        }
    }

    private static void await(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
