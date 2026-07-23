package com.marketstream.concurrency;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.marketstream.model.StockQuote;
import com.marketstream.service.HistoricalDataStore;
import java.time.LocalDateTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class StockDataConsumerTest {

    private StockDataConsumer consumer;

    @AfterEach
    void stopConsumer() throws InterruptedException {
        if (consumer != null) {
            consumer.stop();
            consumer.awaitTermination(1_000L);
        }
    }

    @Test
    void startLaunchesOneConsumer() throws InterruptedException {
        CountDownLatch startedLatch = new CountDownLatch(1);
        consumer = createConsumer(new QuoteQueueManager(2), new HistoricalDataStore(), new RecordingConsumerListener(startedLatch, null, null, null, null));

        consumer.start();

        assertTrue(startedLatch.await(1, TimeUnit.SECONDS));
        assertTrue(consumer.isRunning());
    }

    @Test
    void duplicateStartDoesNotCreateSecondConsumer() throws InterruptedException {
        consumer = createConsumer(new QuoteQueueManager(2), new HistoricalDataStore(), new RecordingConsumerListener());

        consumer.start();
        consumer.start();

        assertEquals(1, countConsumerThreads());
    }

    @Test
    void consumerTakesQueuedQuoteAndStoresIt() throws InterruptedException {
        QuoteQueueManager queueManager = new QuoteQueueManager(2);
        HistoricalDataStore store = new HistoricalDataStore();
        CountDownLatch consumedLatch = new CountDownLatch(1);
        queueManager.put(quote("AAPL", 182.50));
        consumer = createConsumer(queueManager, store, new RecordingConsumerListener(null, consumedLatch, null, null, null));

        consumer.start();

        assertTrue(consumedLatch.await(1, TimeUnit.SECONDS));
        assertEquals(1, store.getQuoteCount("AAPL"));
        assertEquals(0, queueManager.size());
    }

    @Test
    void listenerReceivesConsumedCallback() throws InterruptedException {
        QuoteQueueManager queueManager = new QuoteQueueManager(2);
        CountDownLatch consumedLatch = new CountDownLatch(1);
        AtomicInteger consumedCount = new AtomicInteger();
        queueManager.put(quote("MSFT", 421.50));
        consumer = createConsumer(queueManager, new HistoricalDataStore(), new RecordingConsumerListener(null, consumedLatch, null, null, consumedCount));

        consumer.start();

        assertTrue(consumedLatch.await(1, TimeUnit.SECONDS));
        assertEquals(1, consumedCount.get());
    }

    @Test
    void stopTerminatesConsumerBlockedOnTake() throws InterruptedException {
        CountDownLatch waitingLatch = new CountDownLatch(1);
        consumer = createConsumer(new QuoteQueueManager(1), new HistoricalDataStore(), new RecordingConsumerListener(null, null, waitingLatch, null, null));
        consumer.start();
        assertTrue(waitingLatch.await(1, TimeUnit.SECONDS));

        consumer.stop();

        assertTrue(consumer.awaitTermination(1_000L));
        assertFalse(consumer.isRunning());
    }

    @Test
    void listenerReceivesStartedAndStoppedCallbacks() throws InterruptedException {
        CountDownLatch startedLatch = new CountDownLatch(1);
        CountDownLatch stoppedLatch = new CountDownLatch(1);
        consumer = createConsumer(new QuoteQueueManager(1), new HistoricalDataStore(), new RecordingConsumerListener(startedLatch, null, null, stoppedLatch, null));

        consumer.start();
        assertTrue(startedLatch.await(1, TimeUnit.SECONDS));
        consumer.stop();

        assertTrue(stoppedLatch.await(1, TimeUnit.SECONDS));
    }

    @Test
    void unexpectedErrorChangesRunningStateSafely() throws InterruptedException {
        QuoteQueueManager queueManager = new QuoteQueueManager(1);
        HistoricalDataStore store = new HistoricalDataStore();
        CountDownLatch errorLatch = new CountDownLatch(1);
        queueManager.put(new StockQuote(LocalDateTime.now(), "TSLA", 250.0, 249.0));
        consumer = createConsumer(queueManager, store, new RecordingConsumerListener(null, null, null, null, null) {
            @Override
            public void onConsumerError(final Throwable error) {
                errorLatch.countDown();
            }
        });

        consumer.start();

        assertTrue(errorLatch.await(1, TimeUnit.SECONDS));
        assertTrue(consumer.awaitTermination(1_000L));
        assertFalse(consumer.isRunning());
    }

    private StockDataConsumer createConsumer(
            final QuoteQueueManager queueManager,
            final HistoricalDataStore store,
            final ConsumerListener listener
    ) {
        return new StockDataConsumer(queueManager, store, listener);
    }

    private int countConsumerThreads() {
        int count = 0;
        for (Thread thread : Thread.getAllStackTraces().keySet()) {
            if (StockDataConsumer.THREAD_NAME.equals(thread.getName()) && thread.isAlive()) {
                count++;
            }
        }
        return count;
    }

    private static StockQuote quote(final String symbol, final double price) {
        return new StockQuote(LocalDateTime.now(), symbol, price, price - 0.10);
    }

    private static class RecordingConsumerListener implements ConsumerListener {
        private final CountDownLatch startedLatch;
        private final CountDownLatch consumedLatch;
        private final CountDownLatch waitingLatch;
        private final CountDownLatch stoppedLatch;
        private final AtomicInteger consumedCount;

        RecordingConsumerListener() {
            this(null, null, null, null, null);
        }

        RecordingConsumerListener(
                final CountDownLatch startedLatch,
                final CountDownLatch consumedLatch,
                final CountDownLatch waitingLatch,
                final CountDownLatch stoppedLatch,
                final AtomicInteger consumedCount
        ) {
            this.startedLatch = startedLatch;
            this.consumedLatch = consumedLatch;
            this.waitingLatch = waitingLatch;
            this.stoppedLatch = stoppedLatch;
            this.consumedCount = consumedCount;
        }

        @Override
        public void onConsumerStarted() {
            if (startedLatch != null) {
                startedLatch.countDown();
            }
        }

        @Override
        public void onQuoteConsumed(final StockQuote quote, final int queueSize, final int queueCapacity, final int totalHistoricalCount) {
            if (consumedCount != null) {
                consumedCount.incrementAndGet();
            }
            if (consumedLatch != null) {
                consumedLatch.countDown();
            }
        }

        @Override
        public void onConsumerWaiting() {
            if (waitingLatch != null) {
                waitingLatch.countDown();
            }
        }

        @Override
        public void onConsumerStopped() {
            if (stoppedLatch != null) {
                stoppedLatch.countDown();
            }
        }

        @Override
        public void onConsumerError(final Throwable error) {
        }
    }
}
