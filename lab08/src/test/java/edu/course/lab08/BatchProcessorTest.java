package edu.course.lab08;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BatchProcessorTest {
    private final BatchProcessor<Integer, Integer> processor = new BatchProcessor<>();

    @Test
    void preparationReturnsSubmissionOrder() throws Exception {
        assertEquals(List.of(10, 20, 30), BatchDemo.preparation());
    }

    @Test
    void emptyInputDoesNotCallFunction() throws Exception {
        var executor = Executors.newSingleThreadExecutor();
        try {
            TaskFunction<Integer, Integer> unexpected = value -> fail("No task expected");
            assertTrue(processor.processSequentially(List.of(), unexpected).isEmpty());
            assertTrue(processor.processConcurrently(List.of(), unexpected, executor).isEmpty());
        } finally {
            executor.shutdown();
        }
        assertTrue(executor.isShutdown());
    }

    @Test
    void bothModesKeepSuccessesAndInputsOnFailure() throws Exception {
        var input = new ArrayList<>(List.of(3, -1, 2));
        var error = new IOException("part failed");
        TaskFunction<Integer, Integer> task = value -> {
            if (value < 0) {
                throw error;
            }
            return value * 10;
        };
        var executor = Executors.newFixedThreadPool(2);
        try {
            var sequential = processor.processSequentially(input, task);
            var concurrent = processor.processConcurrently(input, task, executor);
            for (var results : List.of(sequential, concurrent)) {
                assertEquals(List.of(0, 1, 2), results.stream().map(TaskResult::index).toList());
                assertTrue(results.get(0).isSuccess());
                assertEquals(30, results.get(0).value());
                assertFalse(results.get(1).isSuccess());
                assertSame(error, results.get(1).error());
                assertEquals(20, results.get(2).value());
            }
            assertEquals(List.of(3, -1, 2), input);
            assertFalse(executor.isShutdown());
            assertEquals(42, executor.submit(() -> 42).get(5, TimeUnit.SECONDS));
        } finally {
            executor.shutdown();
        }
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
    }

    @Test
    void preservesInputOrderWhenSecondFutureCompletesFirst() throws Exception {
        var secondFinished = new CountDownLatch(1);
        // Первая задача ждёт. Первый afterExecute поэтому принадлежит второй.
        var executor = new ThreadPoolExecutor(2, 2, 0, TimeUnit.SECONDS, new LinkedBlockingQueue<>()) {
            @Override
            protected void afterExecute(Runnable task, Throwable failure) {
                secondFinished.countDown();
            }
        };
        try {
            var results = processor.processConcurrently(List.of(10, 20), value -> {
                if (value == 10 && !secondFinished.await(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Second task did not finish");
                }
                return value;
            }, executor);
            assertTrue(results.stream().allMatch(TaskResult::isSuccess));
            assertEquals(List.of(10, 20), results.stream().map(TaskResult::value).toList());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void interruptionReachesCallerAndCancelsRunningTask() {
        assertTimeoutPreemptively(Duration.ofSeconds(10), () -> {
            var running = new CountDownLatch(1);
            var cancelled = new CountDownLatch(1);
            var release = new CountDownLatch(1);
            var executor = Executors.newSingleThreadExecutor();
            var waiter = new FutureTask<Void>(() -> {
                assertThrows(InterruptedException.class, () ->
                        processor.processConcurrently(List.of(1), value -> {
                            running.countDown();
                            try {
                                release.await();
                            } catch (InterruptedException exception) {
                                cancelled.countDown();
                                throw exception;
                            }
                            return value;
                        }, executor));
                return null;
            });
            var caller = new Thread(waiter);
            caller.start();
            try {
                assertTrue(running.await(3, TimeUnit.SECONDS));
                caller.interrupt();
                waiter.get(3, TimeUnit.SECONDS);
                assertTrue(cancelled.await(3, TimeUnit.SECONDS));
                assertFalse(executor.isShutdown());
            } finally {
                release.countDown();
                executor.shutdownNow();
            }
        });
    }

    @Test
    void dataPartsProduceSumsMeansAndLocalErrors() throws InterruptedException {
        var results = BatchDemo.processParts(List.of(
                new double[]{2, 4}, new double[]{}, new double[]{-3, 0, 9}));
        assertEquals(new BatchDemo.Summary(6, 3), results.get(0).value());
        assertInstanceOf(IllegalArgumentException.class, results.get(1).error());
        assertEquals(new BatchDemo.Summary(6, 2), results.get(2).value());
        assertThrows(IllegalArgumentException.class, () -> BatchDemo.summarize(new double[]{Double.NaN}));
    }
}
