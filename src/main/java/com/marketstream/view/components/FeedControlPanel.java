package com.marketstream.view.components;

import com.marketstream.util.ComponentFactory;
import com.marketstream.util.UIConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.plaf.basic.BasicSliderUI;

/**
 * Data feed control card for starting, stopping and tuning producer speed.
 */
public final class FeedControlPanel extends JPanel {

  public static final int MIN_DELAY_MS = UIConstants.MIN_FEED_DELAY_MS;
  public static final int MAX_DELAY_MS = UIConstants.MAX_FEED_DELAY_MS;
  public static final int DEFAULT_DELAY_MS = UIConstants.DEFAULT_FEED_DELAY_MS;

  private final JButton startFeedButton;
  private final JButton stopFeedButton;
  private final JSlider speedSlider;
  private final JLabel delayLabel;

  public FeedControlPanel() {
    JPanel card = ComponentFactory.createCardPanel();
    card.setLayout(new BorderLayout(0, UIConstants.GAP_MEDIUM));

    startFeedButton = ComponentFactory.createPrimaryButton("Start Feed");
    stopFeedButton = ComponentFactory.createSecondaryButton("Stop Feed");
    speedSlider = createSpeedSlider();
    delayLabel = new JLabel("Delay: 800 ms");
    delayLabel.setFont(UIConstants.BODY_BOLD_FONT);
    delayLabel.setForeground(UIConstants.DARK_GREY);

    card.add(
      ComponentFactory.createSectionLabel("DATA FEED CONTROLS"),
      BorderLayout.NORTH
    );
    card.add(createControlsPanel(), BorderLayout.CENTER);

    setLayout(new BorderLayout());
    setOpaque(false);
    add(card, BorderLayout.CENTER);
    setFeedRunning(false);
  }

  public JButton getStartFeedButton() {
    return startFeedButton;
  }

  public JButton getStopFeedButton() {
    return stopFeedButton;
  }

  public JSlider getSpeedSlider() {
    return speedSlider;
  }

  public int getSelectedDelayMillis() {
    return speedSlider.getValue();
  }

  public void setDelayText(final int delayMillis) {
    delayLabel.setText("Delay: " + delayMillis + " ms");
  }

  public void setFeedRunning(final boolean running) {
    startFeedButton.setEnabled(!running);
    stopFeedButton.setEnabled(running);
    speedSlider.setEnabled(true);
  }

  public void setControlsEnabled(final boolean enabled) {
    startFeedButton.setEnabled(enabled && !stopFeedButton.isEnabled());
    stopFeedButton.setEnabled(enabled && stopFeedButton.isEnabled());
    speedSlider.setEnabled(enabled);
  }

  public void disableAllControls() {
    startFeedButton.setEnabled(false);
    stopFeedButton.setEnabled(false);
    speedSlider.setEnabled(false);
  }

  private JPanel createControlsPanel() {
    JPanel panel = new JPanel(
      new FlowLayout(FlowLayout.LEFT, UIConstants.GAP_LARGE, 0)
    );
    panel.setOpaque(false);
    panel.add(startFeedButton);
    panel.add(stopFeedButton);
    panel.add(ComponentFactory.createFormLabel("Update Speed"));
    panel.add(speedSlider);
    panel.add(delayLabel);
    return panel;
  }

  private JSlider createSpeedSlider() {
    JSlider slider = new JSlider(MIN_DELAY_MS, MAX_DELAY_MS, DEFAULT_DELAY_MS);
    slider.setPreferredSize(new Dimension(360, 34));
    slider.setOpaque(false);
    slider.setMajorTickSpacing(500);
    slider.setMinorTickSpacing(100);
    slider.setUI(new MonochromeSliderUi(slider));
    return slider;
  }

  private static final class MonochromeSliderUi extends BasicSliderUI {

    private MonochromeSliderUi(final JSlider slider) {
      super(slider);
    }

    @Override
    public void paintTrack(final Graphics graphics) {
      Graphics2D graphics2D = (Graphics2D) graphics.create();
      Rectangle track = trackRect;
      int centerY = track.y + track.height / 2 - 2;
      graphics2D.setColor(UIConstants.LIGHT_GREY);
      graphics2D.fillRoundRect(track.x, centerY, track.width, 4, 4, 4);
      graphics2D.setColor(UIConstants.BLACK);
      int filledWidth = xPositionForValue(slider.getValue()) - track.x;
      graphics2D.fillRoundRect(
        track.x,
        centerY,
        Math.max(0, filledWidth),
        4,
        4,
        4
      );
      graphics2D.dispose();
    }

    @Override
    public void paintThumb(final Graphics graphics) {
      Graphics2D graphics2D = (Graphics2D) graphics.create();
      graphics2D.setColor(UIConstants.BLACK);
      graphics2D.fillOval(thumbRect.x, thumbRect.y + 2, 14, 14);
      graphics2D.dispose();
    }

    @Override
    protected Dimension getThumbSize() {
      return new Dimension(16, 18);
    }
  }
}
