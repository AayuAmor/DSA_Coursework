package com.marketstream.concurrency;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.marketstream.model.StockQuote;
import com.marketstream.service.HistoricalDataStore;
import com.marketstream.service.StockPriceGenerator;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class ProducerConsumerStressTest {

  @Test
  void highFrequencyPipelineRemainsBoundedAndTerminatesCleanly()
    throws InterruptedException {
    QuoteQueueManager queueManager = new QuoteQueueManager(25);
    HistoricalDataStore historicalDataStore = new HistoricalDataStore();
    CountDownLatch consumedLatch = new CountDownLatch(20);
    AtomicInteger producedCount = new AtomicInteger();
    AtomicInteger consumedCount = new AtomicInteger();
    AtomicInteger maxObservedQueueSize = new AtomicInteger();
    AtomicReference<Throwable> producerError = new AtomicReference<>();
    AtomicReference<Throwable> consumerError = new AtomicReference<>();

    StockDataConsumer consumer = new StockDataConsumer(
      queueManager,
      historicalDataStore,
      new ConsumerListener() {
        @Override
        public void onConsumerStarted() {}

        @Override
        public void onQuoteConsumed(
          final StockQuote quote,
          final int queueSize,
          final int queueCapacity,
          final int totalHistoricalCount
        ) {
          assertTrue(quote.getPrice() > 0.0);
          consumedCount.incrementAndGet();
          maxObservedQueueSize.accumulateAndGet(queueSize, Math::max);
          consumedLatch.countDown();
        }

        @Override
        public void onConsumerWaiting() {}

        @Override
        public void onConsumerStopped() {}

        @Override
        public void onConsumerError(final Throwable error) {
          consumerError.set(error);
        }
      }
    );

    StockDataProducer producer = new StockDataProducer(
      new StockPriceGenerator(new Random(123)),
      queueManager,
      new ProducerListener() {
        @Override
        public void onQuoteProduced(
          final StockQuote quote,
          final int queueSize,
          final int capacity
        ) {
          assertTrue(quote.getPrice() > 0.0);
          producedCount.incrementAndGet();
          maxObservedQueueSize.accumulateAndGet(queueSize, Math::max);
        }

        @Override
        public void onProducerStarted() {}

        @Override
        public void onProducerStopped() {}

        @Override
        public void onProducerWaitingForCapacity(
          final int queueSize,
          final int capacity
        ) {
          maxObservedQueueSize.accumulateAndGet(queueSize, Math::max);
        }

        @Override
        public void onProducerError(final Throwable error) {
          producerError.set(error);
        }
      },
      1
    );

    try {
      consumer.start();
      producer.start();
      assertTrue(consumedLatch.await(5, TimeUnit.SECONDS));
      assertTrue(producer.isRunning());
      assertTrue(consumer.isRunning());
    } finally {
      producer.stop();
      consumer.stop();
    }

    assertTrue(producer.awaitTermination(1_000L));
    assertTrue(consumer.awaitTermination(1_000L));
    assertFalse(producer.isRunning());
    assertFalse(consumer.isRunning());
    assertTrue(maxObservedQueueSize.get() <= queueManager.capacity());
    assertTrue(historicalDataStore.getTotalQuoteCount() >= consumedCount.get());
    assertEquals(
      producedCount.get(),
      consumedCount.get() + queueManager.size(),
      "Produced quotes should equal consumed quotes plus the valid queue remainder."
    );
    assertEquals(null, producerError.get());
    assertEquals(null, consumerError.get());
  }
}
