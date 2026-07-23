package com.marketstream.view.components;

import com.marketstream.model.AppStatus;
import com.marketstream.util.UIConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Bottom application status bar with mutable producer and queue state labels.
 */
public final class StatusBarPanel extends JPanel {

  private final CircleIndicator statusIndicator;
  private final JLabel applicationStatusLabel;
  private final JLabel producerStateLabel;
  private final JLabel consumerStateLabel;
  private final JLabel queueStateLabel;
  private final JLabel messageLabel;

  public StatusBarPanel() {
    setLayout(new BorderLayout());
    setBackground(UIConstants.CHARCOAL);
    setBorder(BorderFactory.createEmptyBorder(6, 18, 6, 18));
    setPreferredSize(new Dimension(0, UIConstants.STATUS_BAR_HEIGHT));

    statusIndicator = new CircleIndicator();
    applicationStatusLabel = createStatusLabel("Status: Idle");
    producerStateLabel = createStatusLabel("Producer: Stopped");
    consumerStateLabel = createStatusLabel("Consumer: Not Started");
    queueStateLabel = createStatusLabel("Queue: 0 / 100");
    messageLabel = createStatusLabel("Ready. Click Start Feed to begin.");

    add(createLeftPanel(), BorderLayout.WEST);
    add(messageLabel, BorderLayout.EAST);
    setApplicationStatus(AppStatus.IDLE);
  }

  public void setApplicationStatus(final AppStatus status) {
    AppStatus safeStatus = status == null ? AppStatus.IDLE : status;
    applicationStatusLabel.setText("Status: " + safeStatus.getDisplayText());
    statusIndicator.setIndicatorColor(resolveIndicatorColor(safeStatus));
  }

  public void setProducerState(final String state) {
    producerStateLabel.setText("Producer: " + state);
  }

  public void setConsumerState(final String state) {
    consumerStateLabel.setText("Consumer: " + state);
  }

  public void setQueueState(final int size, final int capacity) {
    queueStateLabel.setText(
      "Queue: " + Math.max(0, size) + " / " + Math.max(0, capacity)
    );
  }

  public void setMessage(final String message) {
    messageLabel.setText(message == null ? "" : message);
  }

  private JPanel createLeftPanel() {
    JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 2));
    panel.setOpaque(false);
    panel.add(statusIndicator);
    panel.add(applicationStatusLabel);
    panel.add(producerStateLabel);
    panel.add(consumerStateLabel);
    panel.add(queueStateLabel);
    return panel;
  }

  private JLabel createStatusLabel(final String text) {
    JLabel label = new JLabel(text);
    label.setFont(UIConstants.SMALL_FONT);
    label.setForeground(UIConstants.LIGHT_GREY);
    return label;
  }

  private Color resolveIndicatorColor(final AppStatus status) {
    return switch (status) {
      case FEED_ACTIVE -> UIConstants.STATUS_GREEN;
      case WARNING -> UIConstants.SMA_ORANGE;
      case ERROR -> UIConstants.LATEST_RED;
      default -> UIConstants.MEDIUM_GREY;
    };
  }

  private static final class CircleIndicator extends JPanel {

    private Color indicatorColor = UIConstants.MEDIUM_GREY;

    private CircleIndicator() {
      setOpaque(false);
      setPreferredSize(new Dimension(10, 10));
    }

    private void setIndicatorColor(final Color indicatorColor) {
      this.indicatorColor = indicatorColor;
      repaint();
    }

    @Override
    protected void paintComponent(final Graphics graphics) {
      super.paintComponent(graphics);
      graphics.setColor(indicatorColor);
      graphics.fillOval(1, 1, 8, 8);
    }
  }
}
