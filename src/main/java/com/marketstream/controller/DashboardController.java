package com.marketstream.controller;

import com.marketstream.concurrency.ProducerListener;
import com.marketstream.concurrency.QuoteQueueManager;
import com.marketstream.concurrency.StockDataProducer;
import com.marketstream.model.AppStatus;
import com.marketstream.model.StockQuote;
import com.marketstream.service.StockPriceGenerator;
import com.marketstream.util.UIConstants;
import com.marketstream.view.DashboardFrame;
import com.marketstream.view.components.FeedControlPanel;
import com.marketstream.view.components.FeedStatisticsPanel;
import com.marketstream.view.components.IndicatorSettingsPanel;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Objects;
import javax.swing.SwingUtilities;

/**
 * Controller coordinating the Phase 3 producer and bounded queue lifecycle.
 */
public final class DashboardController {

  private static final long PRODUCER_SHUTDOWN_WAIT_MILLIS = 1_000L;

  private final DashboardFrame dashboardFrame;
  private final QuoteQueueManager quoteQueueManager;
  private final StockDataProducer stockDataProducer;
  private long receivedQuoteCount;

  public DashboardController(final DashboardFrame dashboardFrame) {
    this(
      dashboardFrame,
      new StockPriceGenerator(),
      new QuoteQueueManager(UIConstants.QUEUE_CAPACITY)
    );
  }

  /**
   * Creates a controller with injectable Phase 3 services for testability.
   *
   * @param dashboardFrame main dashboard view
   * @param stockPriceGenerator stock quote generator service
   * @param quoteQueueManager bounded quote queue
   */
  public DashboardController(
    final DashboardFrame dashboardFrame,
    final StockPriceGenerator stockPriceGenerator,
    final QuoteQueueManager quoteQueueManager
  ) {
    this.dashboardFrame = Objects.requireNonNull(
      dashboardFrame,
      "dashboardFrame"
    );
    this.quoteQueueManager = Objects.requireNonNull(
      quoteQueueManager,
      "quoteQueueManager"
    );
    Objects.requireNonNull(stockPriceGenerator, "stockPriceGenerator");
    stockDataProducer = new StockDataProducer(
      stockPriceGenerator,
      quoteQueueManager,
      createProducerListener(),
      UIConstants.DEFAULT_FEED_DELAY_MS
    );
    registerInterfaceListeners();
    initialisePhaseThreeState();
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
      .addActionListener(event -> handleCalculateIndicatorsPlaceholder());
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

  private void initialisePhaseThreeState() {
    FeedControlPanel feedControlPanel = dashboardFrame.getFeedControlPanel();
    feedControlPanel.setDelayText(feedControlPanel.getSelectedDelayMillis());
    feedControlPanel.setFeedRunning(false);
    updateStatistics(0L, 0, quoteQueueManager.capacity());

    dashboardFrame.getStatusBarPanel().setApplicationStatus(AppStatus.IDLE);
    dashboardFrame.getStatusBarPanel().setProducerState("Stopped");
    dashboardFrame.getStatusBarPanel().setConsumerState("Not Started");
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
        SwingUtilities.invokeLater(() ->
          handleQuoteProducedOnEdt(queueSize, capacity)
        );
      }

      @Override
      public void onProducerStarted() {
        SwingUtilities.invokeLater(() -> {
          dashboardFrame
            .getStatusBarPanel()
            .setApplicationStatus(AppStatus.FEED_ACTIVE);
          dashboardFrame.getStatusBarPanel().setProducerState("Running");
          dashboardFrame.getStatusBarPanel().setConsumerState("Not Started");
          dashboardFrame
            .getStatusBarPanel()
            .setQueueState(
              quoteQueueManager.size(),
              quoteQueueManager.capacity()
            );
        });
      }

      @Override
      public void onProducerStopped() {
        SwingUtilities.invokeLater(() -> {
          dashboardFrame.getFeedControlPanel().setFeedRunning(false);
          dashboardFrame
            .getStatusBarPanel()
            .setApplicationStatus(AppStatus.STOPPED);
          dashboardFrame.getStatusBarPanel().setProducerState("Stopped");
          dashboardFrame.getStatusBarPanel().setConsumerState("Not Started");
          dashboardFrame
            .getStatusBarPanel()
            .setQueueState(
              quoteQueueManager.size(),
              quoteQueueManager.capacity()
            );
        });
      }

      @Override
      public void onProducerWaitingForCapacity(
        final int queueSize,
        final int capacity
      ) {
        SwingUtilities.invokeLater(() -> {
          dashboardFrame
            .getStatusBarPanel()
            .setApplicationStatus(AppStatus.WARNING);
          dashboardFrame.getStatusBarPanel().setProducerState("Waiting");
          dashboardFrame.getStatusBarPanel().setConsumerState("Not Started");
          dashboardFrame.getStatusBarPanel().setQueueState(queueSize, capacity);
          dashboardFrame
            .getStatusBarPanel()
            .setMessage(
              "Queue is full. Producer is waiting for Phase 4 consumer capacity."
            );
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

  private void handleQuoteProducedOnEdt(
    final int queueSize,
    final int capacity
  ) {
    receivedQuoteCount++;
    updateStatistics(receivedQuoteCount, queueSize, capacity);
    dashboardFrame
      .getStatusBarPanel()
      .setApplicationStatus(AppStatus.FEED_ACTIVE);
    dashboardFrame.getStatusBarPanel().setProducerState("Running");
    dashboardFrame.getStatusBarPanel().setConsumerState("Not Started");
    dashboardFrame.getStatusBarPanel().setQueueState(queueSize, capacity);
    dashboardFrame
      .getStatusBarPanel()
      .setMessage(
        "Quote produced and queued. Waiting for consumer implementation."
      );
  }

  private void handleStartFeed() {
    if (stockDataProducer.isRunning()) {
      return;
    }
    int selectedDelay = dashboardFrame
      .getFeedControlPanel()
      .getSelectedDelayMillis();
    stockDataProducer.setDelayMillis(selectedDelay);
    stockDataProducer.start();
    dashboardFrame.getFeedControlPanel().setFeedRunning(true);
    dashboardFrame
      .getStatusBarPanel()
      .setApplicationStatus(AppStatus.FEED_ACTIVE);
    dashboardFrame.getStatusBarPanel().setProducerState("Running");
    dashboardFrame.getStatusBarPanel().setConsumerState("Not Started");
    dashboardFrame
      .getStatusBarPanel()
      .setQueueState(quoteQueueManager.size(), quoteQueueManager.capacity());
    dashboardFrame
      .getStatusBarPanel()
      .setMessage(
        "Data feed started. Producer is generating quotes every " +
          selectedDelay +
          " ms."
      );
  }

  private void handleStopFeed() {
    stockDataProducer.stop();
    dashboardFrame.getFeedControlPanel().setFeedRunning(false);
    dashboardFrame.getStatusBarPanel().setApplicationStatus(AppStatus.STOPPED);
    dashboardFrame.getStatusBarPanel().setProducerState("Stopped");
    dashboardFrame.getStatusBarPanel().setConsumerState("Not Started");
    dashboardFrame
      .getStatusBarPanel()
      .setQueueState(quoteQueueManager.size(), quoteQueueManager.capacity());
    dashboardFrame
      .getStatusBarPanel()
      .setMessage(
        "Data feed stopped safely. " +
          quoteQueueManager.size() +
          " quotes remain in the queue."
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
    stockDataProducer.stop();
    try {
      stockDataProducer.awaitTermination(PRODUCER_SHUTDOWN_WAIT_MILLIS);
    } catch (InterruptedException exception) {
      Thread.currentThread().interrupt();
    }
    dashboardFrame.dispose();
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

  private void handleCalculateIndicatorsPlaceholder() {
    dashboardFrame
      .getStatusBarPanel()
      .setMessage(
        "Indicator calculation is reserved for a later coursework phase."
      );
  }

  private void handleCancelCalculationPlaceholder() {
    dashboardFrame
      .getStatusBarPanel()
      .setMessage("Cancellation is reserved for a later coursework phase.");
  }
}
