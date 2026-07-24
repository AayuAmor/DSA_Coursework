package com.marketstream.controller;

import com.marketstream.concurrency.ConsumerListener;
import com.marketstream.concurrency.IndicatorExecutorManager;
import com.marketstream.concurrency.IndicatorTask;
import com.marketstream.concurrency.IndicatorTaskListener;
import com.marketstream.concurrency.ProducerListener;
import com.marketstream.concurrency.QuoteQueueManager;
import com.marketstream.concurrency.StockDataConsumer;
import com.marketstream.concurrency.StockDataProducer;
import com.marketstream.model.AppStatus;
import com.marketstream.model.IndicatorResult;
import com.marketstream.model.StockQuote;
import com.marketstream.service.HistoricalDataStore;
import com.marketstream.service.StockPriceGenerator;
import com.marketstream.util.InputValidator;
import com.marketstream.util.UIConstants;
import com.marketstream.view.DashboardFrame;
import com.marketstream.view.components.FeedControlPanel;
import com.marketstream.view.components.FeedStatisticsPanel;
import com.marketstream.view.components.IndicatorSettingsPanel;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import javax.swing.SwingUtilities;

/**
 * Controller coordinating the Phase 4 producer-consumer lifecycle and EDT-safe UI updates.
 */
public final class DashboardController {

  private static final long SHUTDOWN_WAIT_MILLIS = 1_000L;

  private final DashboardFrame dashboardFrame;
  private final QuoteQueueManager quoteQueueManager;
  private final HistoricalDataStore historicalDataStore;
  private final StockDataProducer stockDataProducer;
  private final StockDataConsumer stockDataConsumer;
  private final IndicatorExecutorManager indicatorExecutorManager;
  private final AtomicLong calculationSequence;
  private Future<IndicatorResult> currentIndicatorFuture;
  private long activeCalculationId;
  private long receivedQuoteCount;

  public DashboardController(final DashboardFrame dashboardFrame) {
    this(
      dashboardFrame,
      new StockPriceGenerator(),
      new QuoteQueueManager(UIConstants.QUEUE_CAPACITY),
      new HistoricalDataStore(),
      new IndicatorExecutorManager()
    );
  }

  /**
   * Creates a controller with injectable Phase 4 services for testing and extension.
   */
  public DashboardController(
    final DashboardFrame dashboardFrame,
    final StockPriceGenerator stockPriceGenerator,
    final QuoteQueueManager quoteQueueManager,
    final HistoricalDataStore historicalDataStore,
    final IndicatorExecutorManager indicatorExecutorManager
  ) {
    this.dashboardFrame = Objects.requireNonNull(
      dashboardFrame,
      "dashboardFrame"
    );
    this.quoteQueueManager = Objects.requireNonNull(
      quoteQueueManager,
      "quoteQueueManager"
    );
    this.historicalDataStore = Objects.requireNonNull(
      historicalDataStore,
      "historicalDataStore"
    );
    this.indicatorExecutorManager = Objects.requireNonNull(
      indicatorExecutorManager,
      "indicatorExecutorManager"
    );
    calculationSequence = new AtomicLong();
    Objects.requireNonNull(stockPriceGenerator, "stockPriceGenerator");
    stockDataProducer = new StockDataProducer(
      stockPriceGenerator,
      quoteQueueManager,
      createProducerListener(),
      UIConstants.DEFAULT_FEED_DELAY_MS
    );
    stockDataConsumer = new StockDataConsumer(
      quoteQueueManager,
      historicalDataStore,
      createConsumerListener()
    );
    registerInterfaceListeners();
    initialisePhaseFourState();
  }

  private void registerInterfaceListeners() {
    FeedControlPanel feedControlPanel = dashboardFrame.getFeedControlPanel();
    feedControlPanel
      .getSpeedSlider()
      .addChangeListener(event -> handleDelayChanged());
    feedControlPanel
      .getStartFeedButton()
      .addActionListener(event -> handleStartFeed());
    feedControlPanel
      .getStopFeedButton()
      .addActionListener(event -> handleStopFeed());

    IndicatorSettingsPanel indicatorSettingsPanel =
      dashboardFrame.getIndicatorSettingsPanel();
    indicatorSettingsPanel
      .getCalculateButton()
      .addActionListener(event -> handleCalculateIndicators());
    indicatorSettingsPanel
      .getCancelButton()
      .addActionListener(event -> handleCancelCalculation());

    dashboardFrame.addWindowListener(
      new WindowAdapter() {
        @Override
        public void windowClosing(final WindowEvent event) {
          handleWindowClosing();
        }
      }
    );
  }

  private void initialisePhaseFourState() {
    FeedControlPanel feedControlPanel = dashboardFrame.getFeedControlPanel();
    feedControlPanel.setDelayText(feedControlPanel.getSelectedDelayMillis());
    feedControlPanel.setFeedRunning(false);
    updateStatistics(
      0L,
      quoteQueueManager.size(),
      quoteQueueManager.capacity()
    );
    dashboardFrame.getStatusBarPanel().setApplicationStatus(AppStatus.IDLE);
    dashboardFrame.getStatusBarPanel().setProducerState("Stopped");
    dashboardFrame.getStatusBarPanel().setConsumerState("Stopped");
    dashboardFrame
      .getStatusBarPanel()
      .setQueueState(quoteQueueManager.size(), quoteQueueManager.capacity());
    dashboardFrame
      .getStatusBarPanel()
      .setMessage("Ready. Click Start Feed to begin.");
  }

  private ProducerListener createProducerListener() {
    return new ProducerListener() {
      @Override
      public void onQuoteProduced(
        final StockQuote quote,
        final int queueSize,
        final int capacity
      ) {
        SwingUtilities.invokeLater(() -> {
          dashboardFrame.getStatusBarPanel().setProducerState("Running");
          dashboardFrame.getStatusBarPanel().setQueueState(queueSize, capacity);
          getFeedStatisticsPanel().setQueueUsage(queueSize, capacity);
        });
      }

      @Override
      public void onProducerStarted() {
        SwingUtilities.invokeLater(() -> {
          dashboardFrame
            .getStatusBarPanel()
            .setApplicationStatus(AppStatus.FEED_ACTIVE);
          dashboardFrame.getStatusBarPanel().setProducerState("Running");
        });
      }

      @Override
      public void onProducerStopped() {
        SwingUtilities.invokeLater(() ->
          dashboardFrame.getStatusBarPanel().setProducerState("Stopped")
        );
      }

      @Override
      public void onProducerWaitingForCapacity(
        final int queueSize,
        final int capacity
      ) {
        SwingUtilities.invokeLater(() -> {
          dashboardFrame.getStatusBarPanel().setProducerState("Waiting");
          dashboardFrame.getStatusBarPanel().setQueueState(queueSize, capacity);
          getFeedStatisticsPanel().setQueueUsage(queueSize, capacity);
        });
      }

      @Override
      public void onProducerError(final Throwable error) {
        SwingUtilities.invokeLater(() -> {
          dashboardFrame.getFeedControlPanel().setFeedRunning(false);
          dashboardFrame
            .getStatusBarPanel()
            .setApplicationStatus(AppStatus.ERROR);
          dashboardFrame.getStatusBarPanel().setProducerState("Stopped");
          dashboardFrame
            .getStatusBarPanel()
            .setMessage(
              "Producer stopped after an error: " + error.getMessage()
            );
        });
      }
    };
  }

  private ConsumerListener createConsumerListener() {
    return new ConsumerListener() {
      @Override
      public void onConsumerStarted() {
        SwingUtilities.invokeLater(() -> {
          dashboardFrame
            .getStatusBarPanel()
            .setApplicationStatus(AppStatus.FEED_ACTIVE);
          dashboardFrame.getStatusBarPanel().setConsumerState("Waiting");
        });
      }

      @Override
      public void onQuoteConsumed(
        final StockQuote quote,
        final int queueSize,
        final int queueCapacity,
        final int totalHistoricalCount
      ) {
        SwingUtilities.invokeLater(() ->
          handleQuoteConsumedOnEdt(
            quote,
            queueSize,
            queueCapacity,
            totalHistoricalCount
          )
        );
      }

      @Override
      public void onConsumerWaiting() {
        SwingUtilities.invokeLater(() -> {
          if (stockDataConsumer.isRunning()) {
            dashboardFrame.getStatusBarPanel().setConsumerState("Waiting");
          }
        });
      }

      @Override
      public void onConsumerStopped() {
        SwingUtilities.invokeLater(() ->
          dashboardFrame.getStatusBarPanel().setConsumerState("Stopped")
        );
      }

      @Override
      public void onConsumerError(final Throwable error) {
        SwingUtilities.invokeLater(() -> {
          dashboardFrame.getFeedControlPanel().setFeedRunning(false);
          dashboardFrame
            .getStatusBarPanel()
            .setApplicationStatus(AppStatus.ERROR);
          dashboardFrame.getStatusBarPanel().setConsumerState("Stopped");
          dashboardFrame
            .getStatusBarPanel()
            .setMessage(
              "Consumer stopped after an error: " + error.getMessage()
            );
        });
      }
    };
  }

  private void handleQuoteConsumedOnEdt(
    final StockQuote quote,
    final int queueSize,
    final int queueCapacity,
    final int totalHistoricalCount
  ) {
    receivedQuoteCount++;
    dashboardFrame.getQuoteTablePanel().addQuote(quote);
    updateStatistics(receivedQuoteCount, queueSize, queueCapacity);
    dashboardFrame
      .getStatusBarPanel()
      .setApplicationStatus(AppStatus.FEED_ACTIVE);
    dashboardFrame
      .getStatusBarPanel()
      .setProducerState(stockDataProducer.isRunning() ? "Running" : "Stopped");
    dashboardFrame.getStatusBarPanel().setConsumerState("Processing");
    dashboardFrame.getStatusBarPanel().setQueueState(queueSize, queueCapacity);
    dashboardFrame
      .getStatusBarPanel()
      .setMessage(
        String.format(
          "Consumed %s quote at $%.2f. History contains %d quotes.",
          quote.getSymbol(),
          quote.getPrice(),
          totalHistoricalCount
        )
      );
  }

  private void handleStartFeed() {
    if (stockDataProducer.isRunning() || stockDataConsumer.isRunning()) {
      return;
    }
    int selectedDelay = dashboardFrame
      .getFeedControlPanel()
      .getSelectedDelayMillis();
    stockDataProducer.setDelayMillis(selectedDelay);
    stockDataConsumer.start();
    stockDataProducer.start();
    dashboardFrame.getFeedControlPanel().setFeedRunning(true);
    dashboardFrame
      .getStatusBarPanel()
      .setApplicationStatus(AppStatus.FEED_ACTIVE);
    dashboardFrame.getStatusBarPanel().setProducerState("Running");
    dashboardFrame.getStatusBarPanel().setConsumerState("Waiting");
    dashboardFrame
      .getStatusBarPanel()
      .setQueueState(quoteQueueManager.size(), quoteQueueManager.capacity());
    dashboardFrame
      .getStatusBarPanel()
      .setMessage("Data feed started. Producer and consumer are running.");
  }

  private void handleStopFeed() {
    requestFeedStop();
    dashboardFrame.getFeedControlPanel().setFeedRunning(false);
    dashboardFrame.getStatusBarPanel().setApplicationStatus(AppStatus.STOPPED);
    dashboardFrame.getStatusBarPanel().setProducerState("Stopped");
    dashboardFrame.getStatusBarPanel().setConsumerState("Stopped");
    dashboardFrame
      .getStatusBarPanel()
      .setQueueState(quoteQueueManager.size(), quoteQueueManager.capacity());
    dashboardFrame
      .getStatusBarPanel()
      .setMessage(
        "Data feed stopped safely. " +
          quoteQueueManager.size() +
          " quotes remain queued and " +
          historicalDataStore.getTotalQuoteCount() +
          " quotes are stored."
      );
  }

  private void handleDelayChanged() {
    FeedControlPanel feedControlPanel = dashboardFrame.getFeedControlPanel();
    int selectedDelay = feedControlPanel.getSelectedDelayMillis();
    feedControlPanel.setDelayText(selectedDelay);
    stockDataProducer.setDelayMillis(selectedDelay);
    if (stockDataProducer.isRunning()) {
      dashboardFrame
        .getStatusBarPanel()
        .setMessage("Producer delay updated to " + selectedDelay + " ms.");
    }
  }

  private void handleWindowClosing() {
    requestFeedStop();
    Thread shutdownWaiter = new Thread(() -> {
      awaitFeedTermination();
      SwingUtilities.invokeLater(dashboardFrame::dispose);
    }, "MarketStream-Shutdown");
    shutdownWaiter.setDaemon(true);
    shutdownWaiter.start();
  }

  private void requestFeedStop() {
    stockDataProducer.stop();
    stockDataConsumer.stop();
    cancelActiveIndicatorCalculation();
  }

  private void awaitFeedTermination() {
    try {
      stockDataProducer.awaitTermination(SHUTDOWN_WAIT_MILLIS);
      stockDataConsumer.awaitTermination(SHUTDOWN_WAIT_MILLIS);
      indicatorExecutorManager.shutdown();
      if (
        !indicatorExecutorManager.awaitTermination(
          SHUTDOWN_WAIT_MILLIS,
          TimeUnit.MILLISECONDS
        )
      ) {
        indicatorExecutorManager.shutdownNow();
      }
    } catch (InterruptedException exception) {
      indicatorExecutorManager.shutdownNow();
      Thread.currentThread().interrupt();
    }
  }

  private void updateStatistics(
    final long receivedCount,
    final int queueSize,
    final int capacity
  ) {
    FeedStatisticsPanel statisticsPanel = getFeedStatisticsPanel();
    statisticsPanel.setReceivedQuoteCount(receivedCount);
    statisticsPanel.setDroppedQuoteCount(0L);
    statisticsPanel.setQueueUsage(queueSize, capacity);
  }

  private FeedStatisticsPanel getFeedStatisticsPanel() {
    return dashboardFrame.getQuoteTablePanel().getFeedStatisticsPanel();
  }

  private void handleCalculateIndicators() {
    assert SwingUtilities.isEventDispatchThread() : "Indicator calculation must be submitted from the EDT";
    IndicatorSettingsPanel settingsPanel =
      dashboardFrame.getIndicatorSettingsPanel();
    if (isIndicatorCalculationActive()) {
      dashboardFrame
        .getStatusBarPanel()
        .setMessage("An indicator calculation is already running.");
      return;
    }

    settingsPanel.clearValidationState();
    settingsPanel.resetProgress();
    String symbol = settingsPanel.getSelectedSymbol();

    OptionalInt parsedPeriod = InputValidator.parseIntegerInRange(
      settingsPanel.getWindowSizeText(),
      UIConstants.MIN_INDICATOR_PERIOD,
      UIConstants.MAX_INDICATOR_PERIOD
    );
    if (parsedPeriod.isEmpty()) {
      settingsPanel.showWindowSizeValidationError();
      showValidationMessage(
        InputValidator.integerRangeError(
          "Window Size",
          UIConstants.MIN_INDICATOR_PERIOD,
          UIConstants.MAX_INDICATOR_PERIOD
        )
      );
      return;
    }

    OptionalInt parsedWorkers = InputValidator.parseIntegerInRange(
      settingsPanel.getWorkerThreadsText(),
      UIConstants.MIN_INDICATOR_WORKERS,
      UIConstants.MAX_INDICATOR_WORKERS
    );
    if (parsedWorkers.isEmpty()) {
      settingsPanel.showWorkerCountValidationError();
      showValidationMessage(
        "Worker Threads must be a whole number between 1 and 8."
      );
      return;
    }

    int period = parsedPeriod.getAsInt();
    int workerCount = parsedWorkers.getAsInt();
    List<Double> prices;
    try {
      prices = historicalDataStore.getPriceSnapshot(symbol);
    } catch (IllegalArgumentException exception) {
      showValidationMessage(exception.getMessage());
      return;
    }

    if (prices.size() < period) {
      settingsPanel.showWindowSizeValidationError();
      showValidationMessage(
        "At least " +
          period +
          " " +
          symbol +
          " prices are required, but only " +
          prices.size() +
          " are available."
      );
      return;
    }

    long calculationId = calculationSequence.incrementAndGet();
    activeCalculationId = calculationId;
    try {
      indicatorExecutorManager.configurePoolSize(workerCount);
      IndicatorTask task = new IndicatorTask(
        symbol,
        prices,
        period,
        createIndicatorTaskListener(calculationId, workerCount)
      );
      settingsPanel.setCalculationRunning(true);
      settingsPanel.setProgress(0);
      dashboardFrame
        .getStatusBarPanel()
        .setApplicationStatus(AppStatus.CALCULATING);
      dashboardFrame
        .getStatusBarPanel()
        .setMessage(
          "Indicator calculation submitted to background worker pool."
        );
      currentIndicatorFuture = indicatorExecutorManager.submit(task);
    } catch (RuntimeException exception) {
      activeCalculationId = 0L;
      currentIndicatorFuture = null;
      settingsPanel.setCalculationRunning(false);
      settingsPanel.resetProgress();
      dashboardFrame.getStatusBarPanel().setApplicationStatus(AppStatus.ERROR);
      dashboardFrame
        .getStatusBarPanel()
        .setMessage(
          "Indicator calculation could not start: " + exception.getMessage()
        );
    }
  }

  private IndicatorTaskListener createIndicatorTaskListener(
    final long calculationId,
    final int workerCount
  ) {
    return new IndicatorTaskListener() {
      @Override
      public void onProgressChanged(final int progress) {
        SwingUtilities.invokeLater(() -> {
          if (isCurrentCalculation(calculationId)) {
            dashboardFrame.getIndicatorSettingsPanel().setProgress(progress);
          }
        });
      }

      @Override
      public void onTaskStarted() {
        SwingUtilities.invokeLater(() -> {
          if (isCurrentCalculation(calculationId)) {
            dashboardFrame
              .getStatusBarPanel()
              .setApplicationStatus(AppStatus.CALCULATING);
            dashboardFrame
              .getStatusBarPanel()
              .setMessage("Indicator worker is calculating SMA and EMA.");
          }
        });
      }

      @Override
      public void onTaskCompleted(final IndicatorResult result) {
        SwingUtilities.invokeLater(() ->
          handleIndicatorCompleted(calculationId, result, workerCount)
        );
      }

      @Override
      public void onTaskCancelled() {
        SwingUtilities.invokeLater(() ->
          handleIndicatorCancelled(calculationId)
        );
      }

      @Override
      public void onTaskFailed(final Throwable error) {
        SwingUtilities.invokeLater(() -> handleIndicatorFailed(calculationId));
      }
    };
  }

  private void handleIndicatorCompleted(
    final long calculationId,
    final IndicatorResult result,
    final int workerCount
  ) {
    if (!isCurrentCalculation(calculationId)) {
      return;
    }
    dashboardFrame.getIndicatorResultPanel().displayResult(result);
    dashboardFrame.getStockChartPanel().displayResult(result);
    dashboardFrame.getIndicatorSettingsPanel().setProgress(100);
    restoreIndicatorControls();
    dashboardFrame
      .getStatusBarPanel()
      .setApplicationStatus(resolvePostCalculationStatus());
    dashboardFrame
      .getStatusBarPanel()
      .setMessage(
        "Calculated and charted SMA and EMA for " +
          result.getSymbol() +
          " using period " +
          result.getPeriod() +
          ". Pool configured with " +
          workerCount +
          " workers."
      );
  }

  private void handleIndicatorCancelled(final long calculationId) {
    if (!isCurrentCalculation(calculationId)) {
      return;
    }
    dashboardFrame.getIndicatorSettingsPanel().resetProgress();
    restoreIndicatorControls();
    dashboardFrame
      .getStatusBarPanel()
      .setApplicationStatus(resolvePostCalculationStatus());
    dashboardFrame
      .getStatusBarPanel()
      .setMessage("Indicator calculation was cancelled.");
  }

  private void handleIndicatorFailed(final long calculationId) {
    if (!isCurrentCalculation(calculationId)) {
      return;
    }
    dashboardFrame.getIndicatorSettingsPanel().resetProgress();
    restoreIndicatorControls();
    dashboardFrame.getStatusBarPanel().setApplicationStatus(AppStatus.ERROR);
    dashboardFrame
      .getStatusBarPanel()
      .setMessage("Indicator calculation failed. Please try again.");
  }

  private void restoreIndicatorControls() {
    dashboardFrame.getIndicatorSettingsPanel().setCalculationRunning(false);
    currentIndicatorFuture = null;
    activeCalculationId = 0L;
  }

  private boolean isCurrentCalculation(final long calculationId) {
    return calculationId != 0L && calculationId == activeCalculationId;
  }

  private boolean isIndicatorCalculationActive() {
    return currentIndicatorFuture != null && !currentIndicatorFuture.isDone();
  }

  private void showValidationMessage(final String message) {
    dashboardFrame.getIndicatorSettingsPanel().resetProgress();
    dashboardFrame.getIndicatorSettingsPanel().setCalculationRunning(false);
    dashboardFrame.getStatusBarPanel().setApplicationStatus(AppStatus.WARNING);
    dashboardFrame.getStatusBarPanel().setMessage(message);
  }

  private AppStatus resolvePostCalculationStatus() {
    if (stockDataProducer.isRunning() || stockDataConsumer.isRunning()) {
      return AppStatus.FEED_ACTIVE;
    }
    return AppStatus.STOPPED;
  }

  private void handleCancelCalculation() {
    assert SwingUtilities.isEventDispatchThread() : "Indicator cancellation must be requested from the EDT";
    if (!isIndicatorCalculationActive()) {
      dashboardFrame
        .getStatusBarPanel()
        .setMessage("No indicator calculation is running.");
      return;
    }
    long calculationId = activeCalculationId;
    boolean cancellationRequested = currentIndicatorFuture.cancel(true);
    if (cancellationRequested) {
      dashboardFrame
        .getStatusBarPanel()
        .setMessage("Cancelling indicator calculation...");
      if (
        currentIndicatorFuture != null && currentIndicatorFuture.isCancelled()
      ) {
        handleIndicatorCancelled(calculationId);
      }
    }
  }

  private void cancelActiveIndicatorCalculation() {
    Future<IndicatorResult> future = currentIndicatorFuture;
    if (future != null && !future.isDone()) {
      future.cancel(true);
    }
  }
}
