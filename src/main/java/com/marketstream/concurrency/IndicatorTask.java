package com.marketstream.concurrency;

import com.marketstream.model.IndicatorResult;
import com.marketstream.service.IndicatorEngine;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;

/**
 * Background task that calculates SMA and EMA and reports staged progress.
 */
public final class IndicatorTask implements Callable<IndicatorResult> {

  private final String symbol;
  private final List<Double> priceSnapshot;
  private final int period;
  private final IndicatorTaskListener listener;
  private final Duration simulatedWorkDuration;
  private int lastProgress;

  public IndicatorTask(
    final String symbol,
    final List<Double> priceSnapshot,
    final int period,
    final IndicatorTaskListener listener
  ) {
    this(symbol, priceSnapshot, period, listener, Duration.ZERO);
  }

  /**
   * Creates a task. The optional simulated duration is for demonstration/tests only and is interruption-aware.
   */
  public IndicatorTask(
    final String symbol,
    final List<Double> priceSnapshot,
    final int period,
    final IndicatorTaskListener listener,
    final Duration simulatedWorkDuration
  ) {
    this.symbol = symbol;
    this.priceSnapshot = List.copyOf(
      Objects.requireNonNull(priceSnapshot, "priceSnapshot")
    );
    this.period = period;
    this.listener = Objects.requireNonNull(listener, "listener");
    this.simulatedWorkDuration = Objects.requireNonNull(
      simulatedWorkDuration,
      "simulatedWorkDuration"
    );
  }

  @Override
  public IndicatorResult call() {
    try {
      checkCancelled();
      notifyStarted();
      reportProgress(5);
      simulateStageWork();
      checkCancelled();

      validateSnapshot();
      reportProgress(15);
      simulateStageWork();
      checkCancelled();

      long startNanos = System.nanoTime();
      List<Double> smaValues = IndicatorEngine.calculateSma(
        priceSnapshot,
        period
      );
      reportProgress(50);
      simulateStageWork();
      checkCancelled();

      List<Double> emaValues = IndicatorEngine.calculateEma(
        priceSnapshot,
        period
      );
      reportProgress(85);
      simulateStageWork();
      checkCancelled();

      IndicatorResult result = new IndicatorResult(
        symbol,
        period,
        priceSnapshot,
        smaValues,
        emaValues,
        (System.nanoTime() - startNanos) / 1_000_000L
      );
      reportProgress(100);
      notifyCompleted(result);
      return result;
    } catch (CancellationException exception) {
      notifyCancelled();
      throw exception;
    } catch (RuntimeException exception) {
      notifyFailed(exception);
      throw exception;
    }
  }

  private void validateSnapshot() {
    IndicatorEngine.calculateSma(priceSnapshot, period);
  }

  private void checkCancelled() {
    if (Thread.currentThread().isInterrupted()) {
      throw new CancellationException("Indicator calculation was cancelled.");
    }
  }

  private void simulateStageWork() {
    if (simulatedWorkDuration.isZero() || simulatedWorkDuration.isNegative()) {
      return;
    }
    long remainingMillis = simulatedWorkDuration.toMillis() / 5L;
    while (remainingMillis > 0L) {
      checkCancelled();
      long chunk = Math.min(25L, remainingMillis);
      try {
        Thread.sleep(chunk);
      } catch (InterruptedException exception) {
        Thread.currentThread().interrupt();
        checkCancelled();
      }
      remainingMillis -= chunk;
    }
  }

  private void reportProgress(final int progress) {
    if (progress > lastProgress) {
      lastProgress = progress;
      listener.onProgressChanged(progress);
    }
  }

  private void notifyStarted() {
    listener.onTaskStarted();
  }

  private void notifyCompleted(final IndicatorResult result) {
    listener.onTaskCompleted(result);
  }

  private void notifyCancelled() {
    listener.onTaskCancelled();
  }

  private void notifyFailed(final Throwable error) {
    listener.onTaskFailed(error);
  }
}
