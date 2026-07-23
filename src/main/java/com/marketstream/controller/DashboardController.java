package com.marketstream.controller;

import com.marketstream.model.StockQuote;
import com.marketstream.service.StockPriceGenerator;
import com.marketstream.util.UIConstants;
import com.marketstream.view.DashboardFrame;
import com.marketstream.view.components.FeedControlPanel;
import com.marketstream.view.components.IndicatorSettingsPanel;
import java.util.Locale;
import java.util.Objects;

/**
 * Controller coordinating Phase 2 synchronous stock quote generation and display.
 */
public final class DashboardController {

  private final DashboardFrame dashboardFrame;
  private final StockPriceGenerator stockPriceGenerator;
  private long receivedQuoteCount;

  public DashboardController(final DashboardFrame dashboardFrame) {
    this(dashboardFrame, new StockPriceGenerator());
  }

  /**
   * Creates a controller with injectable quote generation for testing and future extension.
   *
   * @param dashboardFrame main dashboard view
   * @param stockPriceGenerator stock quote generator service
   */
  public DashboardController(
    final DashboardFrame dashboardFrame,
    final StockPriceGenerator stockPriceGenerator
  ) {
    this.dashboardFrame = Objects.requireNonNull(
      dashboardFrame,
      "dashboardFrame"
    );
    this.stockPriceGenerator = Objects.requireNonNull(
      stockPriceGenerator,
      "stockPriceGenerator"
    );
    registerInterfaceListeners();
    initialisePhaseTwoStatistics();
  }

  private void registerInterfaceListeners() {
    FeedControlPanel feedControlPanel = dashboardFrame.getFeedControlPanel();
    feedControlPanel
      .getSpeedSlider()
      .addChangeListener(event -> updateDelayLabel());
    feedControlPanel
      .getStartFeedButton()
      .addActionListener(event -> handleStartFeedPlaceholder());
    feedControlPanel
      .getStopFeedButton()
      .addActionListener(event -> handleStopFeedPlaceholder());
    feedControlPanel
      .getGenerateTestQuoteButton()
      .addActionListener(event -> handleGenerateTestQuote());

    IndicatorSettingsPanel indicatorSettingsPanel =
      dashboardFrame.getIndicatorSettingsPanel();
    indicatorSettingsPanel
      .getCalculateButton()
      .addActionListener(event -> handleCalculateIndicatorsPlaceholder());
    indicatorSettingsPanel
      .getCancelButton()
      .addActionListener(event -> handleCancelCalculationPlaceholder());
  }

  private void initialisePhaseTwoStatistics() {
    dashboardFrame
      .getQuoteTablePanel()
      .getFeedStatisticsPanel()
      .setReceivedQuoteCount(0L);
    dashboardFrame
      .getQuoteTablePanel()
      .getFeedStatisticsPanel()
      .setDroppedQuoteCount(0L);
    dashboardFrame
      .getQuoteTablePanel()
      .getFeedStatisticsPanel()
      .setQueueUsage(0, UIConstants.QUEUE_CAPACITY);
  }

  private void updateDelayLabel() {
    FeedControlPanel feedControlPanel = dashboardFrame.getFeedControlPanel();
    feedControlPanel.setDelayText(feedControlPanel.getSpeedSlider().getValue());
  }

  private void handleGenerateTestQuote() {
    StockQuote quote = stockPriceGenerator.generateRandomQuote();
    dashboardFrame.getQuoteTablePanel().addQuote(quote);
    receivedQuoteCount++;
    dashboardFrame
      .getQuoteTablePanel()
      .getFeedStatisticsPanel()
      .setReceivedQuoteCount(receivedQuoteCount);
    dashboardFrame
      .getQuoteTablePanel()
      .getFeedStatisticsPanel()
      .setDroppedQuoteCount(0L);
    dashboardFrame
      .getQuoteTablePanel()
      .getFeedStatisticsPanel()
      .setQueueUsage(0, UIConstants.QUEUE_CAPACITY);
    dashboardFrame
      .getStatusBarPanel()
      .setMessage(formatGeneratedQuoteMessage(quote));
  }

  private String formatGeneratedQuoteMessage(final StockQuote quote) {
    return String.format(
      Locale.US,
      "Generated %s quote at $%.2f.",
      quote.getSymbol(),
      quote.getPrice()
    );
  }

  private void handleStartFeedPlaceholder() {
    dashboardFrame
      .getStatusBarPanel()
      .setMessage("Start Feed is reserved for a later coursework phase.");
  }

  private void handleStopFeedPlaceholder() {
    dashboardFrame
      .getStatusBarPanel()
      .setMessage("Stop Feed is reserved for a later coursework phase.");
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
