package com.marketstream.concurrency;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.marketstream.model.IndicatorResult;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class IndicatorExecutorManagerTest {

  private IndicatorExecutorManager manager;

  @AfterEach
  void shutdownManager() throws InterruptedException {
    if (manager != null && !manager.isShutdown()) {
      manager.shutdownNow();
      manager.awaitTermination(1, TimeUnit.SECONDS);
    }
  }

  @Test
  void validPoolCreationAndConfiguredSize() {
    manager = new IndicatorExecutorManager(2);

    assertEquals(2, manager.getConfiguredPoolSize());
    assertFalse(manager.isShutdown());
  }

  @Test
  void invalidWorkerCountRejected() {
    assertThrows(IllegalArgumentException.class, () ->
      new IndicatorExecutorManager(0)
    );
    assertThrows(IllegalArgumentException.class, () ->
      new IndicatorExecutorManager(9)
    );
  }

  @Test
  void taskSubmissionWorksAndCompletedCountIncreases() throws Exception {
    manager = new IndicatorExecutorManager(1);

    Future<IndicatorResult> future = manager.submit(() -> result());

    assertEquals("AAPL", future.get(1, TimeUnit.SECONDS).getSymbol());
    waitUntilCompletedCountAtLeast(1L);
    assertTrue(manager.getCompletedTaskCount() >= 1L);
  }

  @Test
  void activeAndQueuedCountsAreObservable() throws Exception {
    manager = new IndicatorExecutorManager(1);
    CountDownLatch taskStarted = new CountDownLatch(1);
    CountDownLatch releaseTask = new CountDownLatch(1);

    Future<IndicatorResult> first = manager.submit(() -> {
      taskStarted.countDown();
      releaseTask.await(1, TimeUnit.SECONDS);
      return result();
    });
    Future<IndicatorResult> second = manager.submit(() -> result());

    assertTrue(taskStarted.await(1, TimeUnit.SECONDS));
    assertEquals(1, manager.getActiveWorkerCount());
    assertEquals(1, manager.getQueuedTaskCount());
    releaseTask.countDown();
    first.get(1, TimeUnit.SECONDS);
    second.get(1, TimeUnit.SECONDS);
  }

  @Test
  void samePoolSizeReusesExecutorAndChangedSizeReplacesSafely() {
    manager = new IndicatorExecutorManager(2);
    manager.configurePoolSize(2);
    assertEquals(2, manager.getConfiguredPoolSize());

    manager.configurePoolSize(3);

    assertEquals(3, manager.getConfiguredPoolSize());
  }

  @Test
  void shutdownRejectsNewTasksAndAwaitTerminationWorks()
    throws InterruptedException {
    manager = new IndicatorExecutorManager(1);

    manager.shutdown();

    assertTrue(manager.awaitTermination(1, TimeUnit.SECONDS));
    assertTrue(manager.isShutdown());
    assertThrows(IllegalStateException.class, () ->
      manager.submit(() -> result())
    );
  }

  @Test
  void customWorkerNamesUseMarketStreamPrefix() throws Exception {
    manager = new IndicatorExecutorManager(1);

    Future<IndicatorResult> future = manager.submit(() -> {
      assertTrue(
        Thread.currentThread().getName().startsWith("MarketStream-Indicator-")
      );
      return result();
    });

    assertEquals("AAPL", future.get(1, TimeUnit.SECONDS).getSymbol());
  }

  private void waitUntilCompletedCountAtLeast(final long minimum)
    throws InterruptedException {
    long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(1);
    while (
      System.nanoTime() < deadline && manager.getCompletedTaskCount() < minimum
    ) {
      Thread.sleep(5L);
    }
  }

  private IndicatorResult result() {
    return new IndicatorResult(
      "AAPL",
      2,
      List.of(1.0, 2.0),
      List.of(Double.NaN, 1.5),
      List.of(Double.NaN, 1.5),
      0L
    );
  }
}
