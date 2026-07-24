package com.marketstream.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.marketstream.model.StockQuote;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class HistoricalDataStoreTest {

  @Test
  void addQuoteStoresQuoteUnderCorrectSymbol() {
    HistoricalDataStore store = new HistoricalDataStore();
    StockQuote quote = quote("aapl", 182.50);

    store.addQuote(quote);

    assertEquals(List.of(quote), store.getQuoteSnapshot("AAPL"));
  }

  @Test
  void totalAndPerSymbolCountsIncrease() {
    HistoricalDataStore store = new HistoricalDataStore();
    store.addQuote(quote("AAPL", 182.50));
    store.addQuote(quote("MSFT", 421.50));

    assertEquals(1, store.getQuoteCount("AAPL"));
    assertEquals(1, store.getQuoteCount("MSFT"));
    assertEquals(2, store.getTotalQuoteCount());
  }

  @Test
  void getPriceSnapshotReturnsPrices() {
    HistoricalDataStore store = new HistoricalDataStore();
    store.addQuote(quote("GOOG", 174.90));
    store.addQuote(quote("GOOG", 175.10));

    assertEquals(List.of(174.90, 175.10), store.getPriceSnapshot("goog"));
  }

  @Test
  void returnedSnapshotIsDefensive() {
    HistoricalDataStore store = new HistoricalDataStore();
    store.addQuote(quote("AAPL", 182.50));
    List<StockQuote> snapshot = store.getQuoteSnapshot("AAPL");

    assertThrows(UnsupportedOperationException.class, () ->
      snapshot.add(quote("AAPL", 183.00))
    );
    assertEquals(1, store.getQuoteCount("AAPL"));
  }

  @Test
  void unsupportedOrBlankSymbolsAreRejected() {
    HistoricalDataStore store = new HistoricalDataStore();

    assertThrows(IllegalArgumentException.class, () ->
      store.getQuoteSnapshot("TSLA")
    );
    assertThrows(IllegalArgumentException.class, () ->
      store.getQuoteSnapshot(" ")
    );
  }

  @Test
  void clearSymbolClearsOnlyOneSymbol() {
    HistoricalDataStore store = new HistoricalDataStore();
    store.addQuote(quote("AAPL", 182.50));
    store.addQuote(quote("MSFT", 421.50));

    store.clearSymbol("aapl");

    assertEquals(0, store.getQuoteCount("AAPL"));
    assertEquals(1, store.getQuoteCount("MSFT"));
  }

  @Test
  void clearClearsAllData() {
    HistoricalDataStore store = new HistoricalDataStore();
    store.addQuote(quote("AAPL", 182.50));
    store.addQuote(quote("MSFT", 421.50));

    store.clear();

    assertEquals(0, store.getTotalQuoteCount());
  }

  @Test
  void nullQuoteIsRejected() {
    HistoricalDataStore store = new HistoricalDataStore();

    assertThrows(NullPointerException.class, () -> store.addQuote(null));
  }

  @Test
  void concurrentWritesDoNotCorruptStore() throws InterruptedException {
    HistoricalDataStore store = new HistoricalDataStore();
    int taskCount = 40;
    CountDownLatch startLatch = new CountDownLatch(1);
    ExecutorService executorService = Executors.newFixedThreadPool(4);

    for (int index = 0; index < taskCount; index++) {
      executorService.submit(() -> {
        try {
          startLatch.await(1, TimeUnit.SECONDS);
          store.addQuote(quote("AAPL", 182.50));
        } catch (InterruptedException exception) {
          Thread.currentThread().interrupt();
        }
      });
    }

    startLatch.countDown();
    executorService.shutdown();
    assertTrue(executorService.awaitTermination(2, TimeUnit.SECONDS));
    assertEquals(taskCount, store.getQuoteCount("AAPL"));
  }

  @Test
  void concurrentReadersAndWritersKeepSnapshotsSafeAndRetentionBounded()
    throws InterruptedException {
    HistoricalDataStore store = new HistoricalDataStore(150);
    int writerTasks = 300;
    int readerTasks = 80;
    CountDownLatch startLatch = new CountDownLatch(1);
    ExecutorService executorService = Executors.newFixedThreadPool(8);
    AtomicReference<Throwable> failure = new AtomicReference<>();

    try {
      for (int index = 0; index < writerTasks; index++) {
        final int quoteIndex = index;
        executorService.submit(() -> {
          try {
            startLatch.await(1, TimeUnit.SECONDS);
            String symbol =
              quoteIndex % 3 == 0
                ? "AAPL"
                : quoteIndex % 3 == 1
                  ? "GOOG"
                  : "MSFT";
            store.addQuote(quote(symbol, 100.0 + quoteIndex));
          } catch (Throwable error) {
            failure.compareAndSet(null, error);
            Thread.currentThread().interrupt();
          }
        });
      }
      for (int index = 0; index < readerTasks; index++) {
        executorService.submit(() -> {
          try {
            startLatch.await(1, TimeUnit.SECONDS);
            for (String symbol : store.getAvailableSymbols()) {
              List<Double> prices = store.getPriceSnapshot(symbol);
              assertTrue(prices.size() <= 150);
              assertTrue(prices.stream().allMatch(price -> price > 0.0));
              assertThrows(UnsupportedOperationException.class, () ->
                prices.add(1.0)
              );
            }
          } catch (Throwable error) {
            failure.compareAndSet(null, error);
            Thread.currentThread().interrupt();
          }
        });
      }

      startLatch.countDown();
      executorService.shutdown();
      assertTrue(executorService.awaitTermination(5, TimeUnit.SECONDS));
    } finally {
      executorService.shutdownNow();
    }

    assertEquals(null, failure.get());
    assertTrue(store.getQuoteCount("AAPL") > 0);
    assertTrue(store.getQuoteCount("GOOG") > 0);
    assertTrue(store.getQuoteCount("MSFT") > 0);
    assertTrue(store.getQuoteCount("AAPL") <= 150);
    assertTrue(store.getQuoteCount("GOOG") <= 150);
    assertTrue(store.getQuoteCount("MSFT") <= 150);
  }

  @Test
  void retentionLimitIsEnforced() {
    HistoricalDataStore store = new HistoricalDataStore(2);
    store.addQuote(quote("AAPL", 181.00));
    store.addQuote(quote("AAPL", 182.00));
    store.addQuote(quote("AAPL", 183.00));

    List<Double> prices = store.getPriceSnapshot("AAPL");
    assertEquals(List.of(182.00, 183.00), prices);
  }

  private static StockQuote quote(final String symbol, final double price) {
    return new StockQuote(LocalDateTime.now(), symbol, price, price - 0.10);
  }
}
