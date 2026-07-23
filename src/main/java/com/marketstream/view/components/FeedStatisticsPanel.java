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

  public FeedStatisticsPanel() {
    setOpaque(false);
    setLayout(
      new GridLayout(2, 2, UIConstants.GAP_SMALL, UIConstants.GAP_SMALL)
    );

    queueUsageLabel = createMetricLabel("Queue: 0 / 100");
    receivedQuoteCountLabel = createMetricLabel("Quotes Received: 0");
    droppedQuoteCountLabel = createMetricLabel("Dropped Quotes: 0");
    queueCapacityLabel = createMetricLabel("Queue Capacity: 0 / 100");

    add(queueUsageLabel);
    add(receivedQuoteCountLabel);
    add(droppedQuoteCountLabel);
    add(queueCapacityLabel);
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
    queueUsageLabel.setText("Queue: " + safeCurrentSize + " / " + safeCapacity);
    queueCapacityLabel.setText(
      "Queue Capacity: " + safeCurrentSize + " / " + safeCapacity
    );
  }

  private JLabel createMetricLabel(final String text) {
    JLabel label = new JLabel(text);
    label.setFont(UIConstants.SMALL_FONT);
    label.setForeground(UIConstants.DARK_GREY);
    return label;
  }
}
