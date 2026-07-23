package com.marketstream.view.components;

import com.marketstream.util.ComponentFactory;
import com.marketstream.util.UIConstants;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Custom static chart preview. Phase 5 calculates indicators for the summary panel only;
 * dynamic chart integration is reserved for a later phase.
 */
public final class StockChartPanel extends JPanel {

  private static final double[] PREVIEW_PRICE_VALUES = {
    182.1,
    182.4,
    182.2,
    182.7,
    182.5,
    183.0,
    182.9,
    183.3,
    183.1,
    183.5,
    183.7,
    183.4,
  };
  private static final double[] PREVIEW_SMA_VALUES = {
    181.9,
    182.0,
    182.1,
    182.2,
    182.35,
    182.5,
    182.65,
    182.8,
    182.95,
    183.05,
    183.15,
    183.25,
  };
  private static final double[] PREVIEW_EMA_VALUES = {
    182.0,
    182.12,
    182.18,
    182.34,
    182.42,
    182.6,
    182.7,
    182.88,
    182.95,
    183.12,
    183.3,
    183.36,
  };

  public StockChartPanel() {
    JPanel card = ComponentFactory.createCardPanel();
    card.setLayout(new BorderLayout(0, UIConstants.GAP_MEDIUM));
    card.add(createTitlePanel(), BorderLayout.NORTH);
    card.add(new ChartCanvas(), BorderLayout.CENTER);

    setOpaque(false);
    setLayout(new BorderLayout());
    add(card, BorderLayout.CENTER);
  }

  private JPanel createTitlePanel() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setOpaque(false);

    JLabel title = ComponentFactory.createSectionLabel(
      "LIVE PRICE & INDICATOR CHART"
    );
    JLabel subtitle = new JLabel("AAPL • Last 60 quotes");
    subtitle.setFont(UIConstants.SMALL_FONT);
    subtitle.setForeground(UIConstants.MEDIUM_GREY);

    panel.add(title, BorderLayout.WEST);
    panel.add(subtitle, BorderLayout.EAST);
    return panel;
  }

  private static final class ChartCanvas extends JPanel {

    private static final int TOP_PADDING = 28;
    private static final int LEFT_PADDING = 64;
    private static final int RIGHT_PADDING = 30;
    private static final int BOTTOM_PADDING = 54;
    private static final int GRID_LINES = 5;

    private ChartCanvas() {
      setBackground(UIConstants.WHITE);
      setPreferredSize(new Dimension(640, 390));
      setMinimumSize(new Dimension(360, 260));
    }

    @Override
    protected void paintComponent(final Graphics graphics) {
      super.paintComponent(graphics);
      Graphics2D graphics2D = (Graphics2D) graphics.create();
      graphics2D.setRenderingHint(
        RenderingHints.KEY_ANTIALIASING,
        RenderingHints.VALUE_ANTIALIAS_ON
      );

      int chartX = LEFT_PADDING;
      int chartY = TOP_PADDING;
      int chartWidth = Math.max(120, getWidth() - LEFT_PADDING - RIGHT_PADDING);
      int chartHeight = Math.max(
        100,
        getHeight() - TOP_PADDING - BOTTOM_PADDING
      );

      drawGridAndAxes(graphics2D, chartX, chartY, chartWidth, chartHeight);
      double minValue = 181.7;
      double maxValue = 183.9;
      drawLine(
        graphics2D,
        PREVIEW_SMA_VALUES,
        UIConstants.SMA_ORANGE,
        chartX,
        chartY,
        chartWidth,
        chartHeight,
        minValue,
        maxValue
      );
      drawLine(
        graphics2D,
        PREVIEW_EMA_VALUES,
        UIConstants.EMA_GREEN,
        chartX,
        chartY,
        chartWidth,
        chartHeight,
        minValue,
        maxValue
      );
      drawLine(
        graphics2D,
        PREVIEW_PRICE_VALUES,
        UIConstants.PRICE_BLUE,
        chartX,
        chartY,
        chartWidth,
        chartHeight,
        minValue,
        maxValue
      );
      drawLatestMarker(
        graphics2D,
        chartX,
        chartY,
        chartWidth,
        chartHeight,
        minValue,
        maxValue
      );
      drawLegend(graphics2D, chartX, chartY + chartHeight + 26);

      graphics2D.dispose();
    }

    private void drawGridAndAxes(
      final Graphics2D graphics2D,
      final int x,
      final int y,
      final int width,
      final int height
    ) {
      graphics2D.setFont(UIConstants.SMALL_FONT);
      FontMetrics metrics = graphics2D.getFontMetrics();

      for (int index = 0; index <= GRID_LINES; index++) {
        int lineY = y + (height * index) / GRID_LINES;
        graphics2D.setColor(UIConstants.LIGHT_GREY);
        graphics2D.drawLine(x, lineY, x + width, lineY);

        double value = 183.9 - ((183.9 - 181.7) * index) / GRID_LINES;
        String label = String.format("$%.2f", value);
        graphics2D.setColor(UIConstants.MEDIUM_GREY);
        graphics2D.drawString(
          label,
          x - metrics.stringWidth(label) - 10,
          lineY + 4
        );
      }

      for (int index = 0; index <= 6; index++) {
        int lineX = x + (width * index) / 6;
        graphics2D.setColor(UIConstants.PALE_GREY);
        graphics2D.drawLine(lineX, y, lineX, y + height);
      }

      graphics2D.setColor(UIConstants.DARK_GREY);
      graphics2D.setStroke(new BasicStroke(1.5f));
      graphics2D.drawLine(x, y, x, y + height);
      graphics2D.drawLine(x, y + height, x + width, y + height);
    }

    private void drawLine(
      final Graphics2D graphics2D,
      final double[] values,
      final Color color,
      final int x,
      final int y,
      final int width,
      final int height,
      final double minValue,
      final double maxValue
    ) {
      Path2D path = new Path2D.Double();
      for (int index = 0; index < values.length; index++) {
        double xPosition = x + ((double) width * index) / (values.length - 1);
        double yPosition =
          y +
          height -
          ((values[index] - minValue) / (maxValue - minValue)) * height;
        if (index == 0) {
          path.moveTo(xPosition, yPosition);
        } else {
          path.lineTo(xPosition, yPosition);
        }
      }

      graphics2D.setColor(color);
      graphics2D.setStroke(
        new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
      );
      graphics2D.draw(path);
    }

    private void drawLatestMarker(
      final Graphics2D graphics2D,
      final int x,
      final int y,
      final int width,
      final int height,
      final double minValue,
      final double maxValue
    ) {
      double latestValue = PREVIEW_PRICE_VALUES[
        PREVIEW_PRICE_VALUES.length - 1
      ];
      int markerX = x + width;
      int markerY = (int) Math.round(
        y + height - ((latestValue - minValue) / (maxValue - minValue)) * height
      );
      graphics2D.setColor(UIConstants.LATEST_RED);
      graphics2D.fillOval(markerX - 5, markerY - 5, 10, 10);
    }

    private void drawLegend(
      final Graphics2D graphics2D,
      final int x,
      final int y
    ) {
      drawLegendItem(graphics2D, x, y, UIConstants.PRICE_BLUE, "Price");
      drawLegendItem(graphics2D, x + 95, y, UIConstants.SMA_ORANGE, "SMA");
      drawLegendItem(graphics2D, x + 175, y, UIConstants.EMA_GREEN, "EMA");
    }

    private void drawLegendItem(
      final Graphics2D graphics2D,
      final int x,
      final int y,
      final Color color,
      final String text
    ) {
      graphics2D.setColor(color);
      graphics2D.setStroke(new BasicStroke(3f));
      graphics2D.drawLine(x, y - 4, x + 24, y - 4);
      graphics2D.setColor(UIConstants.DARK_GREY);
      graphics2D.setFont(UIConstants.SMALL_FONT);
      graphics2D.drawString(text, x + 32, y);
    }
  }
}
