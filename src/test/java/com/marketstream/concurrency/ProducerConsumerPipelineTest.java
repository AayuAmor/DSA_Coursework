package com.marketstream.concurrency;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.marketstream.model.StockQuote;
import com.marketstream.service.HistoricalDataStore;
import com.marketstream.service.StockPriceGenerator;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class ProducerConsumerPipelineTest {

    @Test
    void producerConsumerPipelineStoresConsumedQuotesAndTerminates() throws InterruptedException {
        QuoteQueueManager queueManager = new QuoteQueueManager(5);
        HistoricalDataStore historicalDataStore = new HistoricalDataStore();
        CountDownLatch consumedLatch = new CountDownLatch(4);
        AtomicInteger consumedCount = new AtomicInteger();
        AtomicInteger maxObservedQueueSize = new AtomicInteger();

        StockDataConsumer consumer = new StockDataConsumer(queueManager, historicalDataStore, new ConsumerListener() {
            @Override
            public void onConsumerStarted() {
            }

            @Override
            public void onQuoteConsumed(final StockQuote quote, final int queueSize, final int queueCapacity, final int totalHistoricalCount) {
                consumedCount.incrementAndGet();
                maxObservedQueueSize.accumulateAndGet(queueSize, Math::max);
                consumedLatch.countDown();
            }

            @Override
            public void onConsumerWaiting() {
            }

            @Override
            public void onConsumerStopped() {
            }

            @Override
            public void onConsumerError(final Throwable error) {
            }
        });

        StockDataProducer producer = new StockDataProducer(
                new StockPriceGenerator(new Random(123)),
                queueManager,
                new ProducerListener() {
                    @Override
                    public void onQuoteProduced(final StockQuote quote, final int queueSize, final int capacity) {
                        maxObservedQueueSize.accumulateAndGet(queueSize, Math::max);
                    }

                    @Override
                    public void onProducerStarted() {
                    }

                    @Override
                    public void onProducerStopped() {
                    }

                    @Override
                    public void onProducerWaitingForCapacity(final int queueSize, final int capacity) {
                        maxObservedQueueSize.accumulateAndGet(queueSize, Math::max);
                    }

                    @Override
                    public void onProducerError(final Throwable error) {
                    }
                },
                10
        );

        try {
            consumer.start();
            producer.start();
            assertTrue(consumedLatch.await(2, TimeUnit.SECONDS));
        } finally {
            producer.stop();
            consumer.stop();
        }

        assertTrue(producer.awaitTermination(1_000L));
        assertTrue(consumer.awaitTermination(1_000L));
        assertTrue(historicalDataStore.getTotalQuoteCount() > 0);
        assertTrue(consumedCount.get() > 0);
        assertTrue(maxObservedQueueSize.get() <= queueManager.capacity());
        assertFalse(producer.isRunning());
        assertFalse(consumer.isRunning());
    }
}
