package com.marketstream.controller;

import com.marketstream.concurrency.ConsumerListener;
import com.marketstream.concurrency.ProducerListener;
import com.marketstream.concurrency.QuoteQueueManager;
import com.marketstream.concurrency.StockDataConsumer;
import com.marketstream.concurrency.StockDataProducer;
import com.marketstream.model.AppStatus;
import com.marketstream.model.IndicatorResult;
import com.marketstream.model.StockQuote;
import com.marketstream.service.HistoricalDataStore;
import com.marketstream.service.IndicatorEngine;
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
  private long receivedQuoteCount;

  public DashboardController(final DashboardFrame dashboardFrame) {
    this(
      dashboardFrame,
      new StockPriceGenerator(),
      new QuoteQueueManager(UIConstants.QUEUE_CAPACITY),
      new HistoricalDataStore()
    );
  }

  /**
   * Creates a controller with injectable Phase 4 services for testing and extension.
   */
  public DashboardController(
    final DashboardFrame dashboardFrame,
    final StockPriceGenerator stockPriceGenerator,
    final QuoteQueueManager quoteQueueManager,
    final HistoricalDataStore historicalDataStore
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
      .addActionListener(event -> handleCancelCalculationPlaceholder());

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
  }

  private void awaitFeedTermination() {
    try {
      stockDataProducer.awaitTermination(SHUTDOWN_WAIT_MILLIS);
      stockDataConsumer.awaitTermination(SHUTDOWN_WAIT_MILLIS);
    } catch (InterruptedException exception) {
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
    assert SwingUtilities.isEventDispatchThread() : "Indicator calculation is initiated on the EDT in Phase 5";
    IndicatorSettingsPanel settingsPanel =
      dashboardFrame.getIndicatorSettingsPanel();
    settingsPanel.resetProgress();

    String symbol = settingsPanel.getSelectedSymbol();
    OptionalInt parsedPeriod = InputValidator.parseIntegerInRange(
      settingsPanel.getWindowSizeText(),
      UIConstants.MIN_INDICATOR_PERIOD,
      UIConstants.MAX_INDICATOR_PERIOD
    );

    if (parsedPeriod.isEmpty()) {
      showValidationMessage(
        InputValidator.integerRangeError(
          "Window Size",
          UIConstants.MIN_INDICATOR_PERIOD,
          UIConstants.MAX_INDICATOR_PERIOD
        )
      );
      return;
    }

    int period = parsedPeriod.getAsInt();
    List<Double> prices;
    try {
      prices = historicalDataStore.getPriceSnapshot(symbol);
    } catch (IllegalArgumentException exception) {
      showValidationMessage(exception.getMessage());
      return;
    }

    if (prices.size() < period) {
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

    settingsPanel.setCalculationRunning(true);
    settingsPanel.setProgress(0);
    dashboardFrame
      .getStatusBarPanel()
      .setApplicationStatus(AppStatus.CALCULATING);
    dashboardFrame
      .getStatusBarPanel()
      .setMessage("Calculating SMA and EMA for " + symbol + ".");

    try {
      IndicatorResult result = IndicatorEngine.calculateIndicators(
        symbol,
        prices,
        period
      );
      dashboardFrame.getIndicatorResultPanel().displayResult(result);
      settingsPanel.setProgress(100);
      dashboardFrame
        .getStatusBarPanel()
        .setApplicationStatus(resolvePostCalculationStatus());
      dashboardFrame
        .getStatusBarPanel()
        .setMessage(
          "Calculated SMA and EMA for " +
            result.getSymbol() +
            " using " +
            period +
            " prices."
        );
    } catch (RuntimeException exception) {
      settingsPanel.resetProgress();
      dashboardFrame.getStatusBarPanel().setApplicationStatus(AppStatus.ERROR);
      dashboardFrame
        .getStatusBarPanel()
        .setMessage("Indicator calculation failed: " + exception.getMessage());
    } finally {
      settingsPanel.setCalculationRunning(false);
    }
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

  private void handleCancelCalculationPlaceholder() {
    dashboardFrame
      .getStatusBarPanel()
      .setMessage("Cancellation is reserved for a later coursework phase.");
  }
}
