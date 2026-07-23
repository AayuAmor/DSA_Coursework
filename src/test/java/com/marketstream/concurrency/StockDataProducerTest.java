package com.marketstream.concurrency;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.marketstream.model.StockQuote;
import com.marketstream.service.StockPriceGenerator;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class StockDataProducerTest {

    private StockDataProducer producer;

    @AfterEach
    void stopProducer() throws InterruptedException {
        if (producer != null) {
            producer.stop();
            producer.awaitTermination(1_000L);
        }
    }

    @Test
    void startProducesAtLeastOneQuote() throws InterruptedException {
        CountDownLatch producedLatch = new CountDownLatch(1);
        QuoteQueueManager queueManager = new QuoteQueueManager(3);
        producer = createProducer(queueManager, new RecordingProducerListener(producedLatch));

        producer.start();

        assertTrue(producedLatch.await(1, TimeUnit.SECONDS));
        assertTrue(queueManager.size() >= 1);
    }

    @Test
    void startCalledTwiceDoesNotCreateDuplicateProducerThreads() throws InterruptedException {
        CountDownLatch waitingLatch = new CountDownLatch(1);
        QuoteQueueManager queueManager = new QuoteQueueManager(1);
        producer = createProducer(queueManager, new RecordingProducerListener(null, waitingLatch, null, null));

        producer.start();
        producer.start();

        assertTrue(waitingLatch.await(1, TimeUnit.SECONDS));
        assertEquals(1, countProducerThreads());
    }

    @Test
    void stopTerminatesProducer() throws InterruptedException {
        CountDownLatch producedLatch = new CountDownLatch(1);
        producer = createProducer(new QuoteQueueManager(3), new RecordingProducerListener(producedLatch));
        producer.start();
        assertTrue(producedLatch.await(1, TimeUnit.SECONDS));

        producer.stop();

        assertTrue(producer.awaitTermination(1_000L));
        assertFalse(producer.isRunning());
    }

    @Test
    void producerRespectsQueueCapacity() throws InterruptedException {
        CountDownLatch waitingLatch = new CountDownLatch(1);
        QuoteQueueManager queueManager = new QuoteQueueManager(2);
        producer = createProducer(queueManager, new RecordingProducerListener(null, waitingLatch, null, null));

        producer.start();

        assertTrue(waitingLatch.await(1, TimeUnit.SECONDS));
        assertEquals(2, queueManager.size());
        assertTrue(queueManager.isFull());
    }

    @Test
    void queueBecomesFullWithoutDroppingItems() throws InterruptedException {
        CountDownLatch waitingLatch = new CountDownLatch(1);
        QuoteQueueManager queueManager = new QuoteQueueManager(2);
        AtomicInteger producedCount = new AtomicInteger();
        producer = createProducer(queueManager, new RecordingProducerListener(null, waitingLatch, null, producedCount));

        producer.start();

        assertTrue(waitingLatch.await(1, TimeUnit.SECONDS));
        assertEquals(2, queueManager.size());
        assertEquals(2, producedCount.get());
    }

    @Test
    void producerCanBeInterruptedWhileBlockedOnPut() throws InterruptedException {
        CountDownLatch waitingLatch = new CountDownLatch(1);
        QuoteQueueManager queueManager = new QuoteQueueManager(1);
        producer = createProducer(queueManager, new RecordingProducerListener(null, waitingLatch, null, null));
        producer.start();
        assertTrue(waitingLatch.await(1, TimeUnit.SECONDS));

        producer.stop();

        assertTrue(producer.awaitTermination(1_000L));
        assertFalse(producer.isRunning());
    }

    @Test
    void delayCanBeChangedSafely() {
        producer = createProducer(new QuoteQueueManager(2), new RecordingProducerListener());

        producer.setDelayMillis(250);

        assertEquals(250, producer.getDelayMillis());
    }

    @Test
    void listenerReceivesStartAndStopEvents() throws InterruptedException {
        CountDownLatch startedLatch = new CountDownLatch(1);
        CountDownLatch stoppedLatch = new CountDownLatch(1);
        producer = createProducer(new QuoteQueueManager(3), new RecordingProducerListener(null, null, startedLatch, null, stoppedLatch));

        producer.start();
        assertTrue(startedLatch.await(1, TimeUnit.SECONDS));
        producer.stop();

        assertTrue(stoppedLatch.await(1, TimeUnit.SECONDS));
    }

    @Test
    void listenerReceivesProducedQuoteNotification() throws InterruptedException {
        CountDownLatch producedLatch = new CountDownLatch(1);
        AtomicInteger producedCount = new AtomicInteger();
        producer = createProducer(new QuoteQueueManager(3), new RecordingProducerListener(producedLatch, null, null, producedCount));

        producer.start();

        assertTrue(producedLatch.await(1, TimeUnit.SECONDS));
        assertEquals(1, producedCount.get());
    }

    @Test
    void listenerErrorDoesNotCorruptRunningState() throws InterruptedException {
        CountDownLatch waitingLatch = new CountDownLatch(1);
        QuoteQueueManager queueManager = new QuoteQueueManager(1);
        producer = createProducer(queueManager, new ProducerListener() {
            @Override
            public void onQuoteProduced(final StockQuote quote, final int queueSize, final int capacity) {
                throw new IllegalStateException("listener failure");
            }

            @Override
            public void onProducerStarted() {
            }

            @Override
            public void onProducerStopped() {
            }

            @Override
            public void onProducerWaitingForCapacity(final int queueSize, final int capacity) {
                waitingLatch.countDown();
            }

            @Override
            public void onProducerError(final Throwable error) {
            }
        });

        producer.start();

        assertTrue(waitingLatch.await(1, TimeUnit.SECONDS));
        assertTrue(producer.isRunning());
    }

    private StockDataProducer createProducer(final QuoteQueueManager queueManager, final ProducerListener listener) {
        return new StockDataProducer(new StockPriceGenerator(new Random(123)), queueManager, listener, 10);
    }

    private int countProducerThreads() {
        int count = 0;
        for (Thread thread : Thread.getAllStackTraces().keySet()) {
            if (StockDataProducer.THREAD_NAME.equals(thread.getName()) && thread.isAlive()) {
                count++;
            }
        }
        return count;
    }

    private static final class RecordingProducerListener implements ProducerListener {
        private final CountDownLatch producedLatch;
        private final CountDownLatch waitingLatch;
        private final CountDownLatch startedLatch;
        private final AtomicInteger producedCount;
        private final CountDownLatch stoppedLatch;

        private RecordingProducerListener() {
            this(null, null, null, null, null);
        }

        private RecordingProducerListener(final CountDownLatch producedLatch) {
            this(producedLatch, null, null, null, null);
        }

        private RecordingProducerListener(
                final CountDownLatch producedLatch,
                final CountDownLatch waitingLatch,
                final CountDownLatch startedLatch,
                final AtomicInteger producedCount
        ) {
            this(producedLatch, waitingLatch, startedLatch, producedCount, null);
        }

        private RecordingProducerListener(
                final CountDownLatch producedLatch,
                final CountDownLatch waitingLatch,
                final CountDownLatch startedLatch,
                final AtomicInteger producedCount,
                final CountDownLatch stoppedLatch
        ) {
            this.producedLatch = producedLatch;
            this.waitingLatch = waitingLatch;
            this.startedLatch = startedLatch;
            this.producedCount = producedCount;
            this.stoppedLatch = stoppedLatch;
        }

        @Override
        public void onQuoteProduced(final StockQuote quote, final int queueSize, final int capacity) {
            if (producedCount != null) {
                producedCount.incrementAndGet();
            }
            if (producedLatch != null) {
                producedLatch.countDown();
            }
        }

        @Override
        public void onProducerStarted() {
            if (startedLatch != null) {
                startedLatch.countDown();
            }
        }

        @Override
        public void onProducerStopped() {
            if (stoppedLatch != null) {
                stoppedLatch.countDown();
            }
        }

        @Override
        public void onProducerWaitingForCapacity(final int queueSize, final int capacity) {
            if (waitingLatch != null) {
                waitingLatch.countDown();
            }
        }

        @Override
        public void onProducerError(final Throwable error) {
        }
    }
}
