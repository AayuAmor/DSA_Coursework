package com.marketstream.concurrency;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.marketstream.model.IndicatorResult;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class IndicatorTaskTest {

    private ExecutorService executorService;

    @AfterEach
    void shutdownExecutor() throws InterruptedException {
        if (executorService != null) {
            executorService.shutdownNow();
            executorService.awaitTermination(1, TimeUnit.SECONDS);
        }
    }

    @Test
    void successfulTaskReturnsCorrectResultAndCallbacks() throws Exception {
        RecordingListener listener = new RecordingListener();
        IndicatorTask task = new IndicatorTask(" aapl ", List.of(100.0, 102.0, 104.0, 106.0), 3, listener);

        IndicatorResult result = task.call();

        assertEquals("AAPL", result.getSymbol());
        assertEquals(104.0, result.getLatestSma(), 1e-9);
        assertEquals(104.0, result.getLatestEma(), 1e-9);
        assertTrue(listener.startedLatch.await(1, TimeUnit.SECONDS));
        assertTrue(listener.completedLatch.await(1, TimeUnit.SECONDS));
        assertEquals(1, listener.completedCount.get());
        assertEquals(100, listener.lastProgress);
        assertTrue(listener.progressIsMonotonic);
    }

    @Test
    void defensiveInputCopyPreventsExternalMutation() throws Exception {
        RecordingListener listener = new RecordingListener();
        List<Double> prices = new ArrayList<>(List.of(10.0, 20.0, 30.0));
        IndicatorTask task = new IndicatorTask("MSFT", prices, 2, listener);
        prices.clear();

        IndicatorResult result = task.call();

        assertEquals(3, result.getPrices().size());
    }

    @Test
    void cancellationBeforeStartExitsCleanly() throws InterruptedException {
        RecordingListener listener = new RecordingListener();
        IndicatorTask task = new IndicatorTask("AAPL", List.of(1.0, 2.0), 2, listener);
        CountDownLatch doneLatch = new CountDownLatch(1);

        Thread thread = new Thread(() -> {
            Thread.currentThread().interrupt();
            assertThrows(CancellationException.class, task::call);
            doneLatch.countDown();
        });
        thread.start();

        assertTrue(doneLatch.await(1, TimeUnit.SECONDS));
        assertTrue(listener.cancelledLatch.await(1, TimeUnit.SECONDS));
        assertEquals(0, listener.completedCount.get());
    }

    @Test
    void cancellationDuringStagedWorkExitsCleanly() throws Exception {
        RecordingListener listener = new RecordingListener();
        executorService = Executors.newSingleThreadExecutor();
        IndicatorTask task = new IndicatorTask(
                "AAPL",
                List.of(100.0, 102.0, 104.0, 106.0),
                3,
                listener,
                Duration.ofMillis(250)
        );

        Future<IndicatorResult> future = executorService.submit(task);
        assertTrue(listener.startedLatch.await(1, TimeUnit.SECONDS));
        future.cancel(true);

        assertTrue(listener.cancelledLatch.await(1, TimeUnit.SECONDS));
        assertTrue(future.isCancelled());
        assertEquals(0, listener.completedCount.get());
    }

    @Test
    void invalidInputReportsFailureOnce() {
        RecordingListener listener = new RecordingListener();
        IndicatorTask task = new IndicatorTask("AAPL", List.of(100.0), 2, listener);

        assertThrows(RuntimeException.class, task::call);

        assertEquals(1, listener.failedCount.get());
        assertEquals(0, listener.completedCount.get());
    }

    @Test
    void listenerRuntimeFailureIsReportedAsTaskFailure() {
        IndicatorTask task = new IndicatorTask("AAPL", List.of(1.0, 2.0), 2, new IndicatorTaskListener() {
            @Override
            public void onProgressChanged(final int progress) {
                throw new IllegalStateException("progress failure");
            }

            @Override
            public void onTaskStarted() {
            }

            @Override
            public void onTaskCompleted(final IndicatorResult result) {
            }

            @Override
            public void onTaskCancelled() {
            }

            @Override
            public void onTaskFailed(final Throwable error) {
            }
        });

        assertThrows(RuntimeException.class, task::call);
    }

    private static final class RecordingListener implements IndicatorTaskListener {
        private final CountDownLatch startedLatch = new CountDownLatch(1);
        private final CountDownLatch completedLatch = new CountDownLatch(1);
        private final CountDownLatch cancelledLatch = new CountDownLatch(1);
        private final AtomicInteger completedCount = new AtomicInteger();
        private final AtomicInteger failedCount = new AtomicInteger();
        private int lastProgress;
        private boolean progressIsMonotonic = true;

        @Override
        public void onProgressChanged(final int progress) {
            if (progress < lastProgress) {
                progressIsMonotonic = false;
            }
            lastProgress = progress;
        }

        @Override
        public void onTaskStarted() {
            startedLatch.countDown();
        }

        @Override
        public void onTaskCompleted(final IndicatorResult result) {
            completedCount.incrementAndGet();
            completedLatch.countDown();
        }

        @Override
        public void onTaskCancelled() {
            cancelledLatch.countDown();
        }

        @Override
        public void onTaskFailed(final Throwable error) {
            failedCount.incrementAndGet();
        }
    }
}
