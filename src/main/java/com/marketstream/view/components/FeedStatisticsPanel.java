package com.marketstream.view.components;

import com.marketstream.util.UIConstants;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Displays feed and queue metrics for the dashboard.
 */
public final class FeedStatisticsPanel extends JPanel {

  private final JLabel queueUsageLabel;
  private final JLabel receivedQuoteCountLabel;
  private final JLabel droppedQuoteCountLabel;
  private final JLabel queueCapacityLabel;
  private final JLabel pressureLabel;

  public FeedStatisticsPanel() {
    setOpaque(false);
    setLayout(
      new GridLayout(3, 2, UIConstants.GAP_SMALL, UIConstants.GAP_SMALL)
    );

    queueUsageLabel = createMetricLabel("Queue: 0 / 100");
    receivedQuoteCountLabel = createMetricLabel("Quotes Received: 0");
    droppedQuoteCountLabel = createMetricLabel("Dropped Quotes: 0");
    queueCapacityLabel = createMetricLabel("Queue Capacity: 0 / 100");
    pressureLabel = createMetricLabel("Pressure: Normal");

    add(queueUsageLabel);
    add(receivedQuoteCountLabel);
    add(droppedQuoteCountLabel);
    add(queueCapacityLabel);
    add(pressureLabel);
  }

  public void setReceivedQuoteCount(final long count) {
    receivedQuoteCountLabel.setText("Quotes Received: " + Math.max(0L, count));
  }

  public void setDroppedQuoteCount(final long count) {
    droppedQuoteCountLabel.setText("Dropped Quotes: " + Math.max(0L, count));
  }

  public void setQueueUsage(final int currentSize, final int capacity) {
    int safeCurrentSize = Math.max(0, currentSize);
    int safeCapacity = Math.max(0, capacity);
    QueuePressure pressure = determineQueuePressure(
      safeCurrentSize,
      safeCapacity
    );
    queueUsageLabel.setText(
      "Queue Usage: " + safeCurrentSize + " / " + safeCapacity
    );
    queueCapacityLabel.setText(
      "Queue Capacity: " + safeCurrentSize + " / " + safeCapacity
    );
    pressureLabel.setText("Pressure: " + pressure.displayText());
    pressureLabel.setForeground(pressure.color());
  }

  public static QueuePressure determineQueuePressure(
    final int currentSize,
    final int capacity
  ) {
    if (capacity <= 0) {
      return QueuePressure.NORMAL;
    }
    double usage = Math.max(0, currentSize) / (double) capacity;
    if (usage >= 0.90) {
      return QueuePressure.HIGH;
    }
    if (usage >= 0.70) {
      return QueuePressure.ELEVATED;
    }
    return QueuePressure.NORMAL;
  }

  public enum QueuePressure {
    NORMAL("Normal", UIConstants.STATUS_GREEN),
    ELEVATED("Elevated", UIConstants.SMA_ORANGE),
    HIGH("High pressure", UIConstants.LATEST_RED);

    private final String displayText;
    private final java.awt.Color color;

    QueuePressure(final String displayText, final java.awt.Color color) {
      this.displayText = displayText;
      this.color = color;
    }

    public String displayText() {
      return displayText;
    }

    private java.awt.Color color() {
      return color;
    }
  }

  private JLabel createMetricLabel(final String text) {
    JLabel label = new JLabel(text);
    label.setFont(UIConstants.SMALL_FONT);
    label.setForeground(UIConstants.DARK_GREY);
    return label;
  }
}
