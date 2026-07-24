package com.marketstream.view.components;

import com.marketstream.model.IndicatorResult;
import com.marketstream.util.ComponentFactory;
import com.marketstream.util.UIConstants;
import com.marketstream.view.chart.ChartDataMapper;
import com.marketstream.view.chart.ChartDataMapper.ChartRange;
import com.marketstream.view.chart.ChartDataMapper.ChartSeries;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.util.List;
import java.util.Locale;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Custom Swing chart that renders real {@link IndicatorResult} price, SMA and EMA data.
 *
 * <p>The panel calculates a dynamic range, skips unavailable NaN indicator values,
 * trims to the latest aligned points and repaints responsively on the EDT.</p>
 */
public final class StockChartPanel extends JPanel {

  private static final int TOP_PADDING = 28;
  private static final int LEFT_PADDING = 64;
  private static final int RIGHT_PADDING = 34;
  private static final int BOTTOM_PADDING = 58;
  private static final int MIN_CHART_WIDTH = 120;
  private static final int MIN_CHART_HEIGHT = 100;

  private final JLabel subtitleLabel;
  private final ChartCanvas chartCanvas;
  private String symbol;
  private int period;
  private ChartSeries chartSeries;

  public StockChartPanel() {
    JPanel card = ComponentFactory.createCardPanel();
    card.setLayout(new BorderLayout(0, UIConstants.GAP_MEDIUM));
    subtitleLabel = createSubtitleLabel();
    chartCanvas = new ChartCanvas();
    card.add(createTitlePanel(), BorderLayout.NORTH);
    card.add(chartCanvas, BorderLayout.CENTER);

    setOpaque(false);
    setLayout(new BorderLayout());
    add(card, BorderLayout.CENTER);
    clearChart();
  }

  public void displayResult(final IndicatorResult result) {
    if (!SwingUtilities.isEventDispatchThread()) {
      SwingUtilities.invokeLater(() -> displayResult(result));
      return;
    }
    if (result == null) {
      throw new IllegalArgumentException("Indicator result cannot be null.");
    }
    ChartSeries trimmedSeries = ChartDataMapper.trimToLatest(
      result.getPrices(),
      result.getSmaValues(),
      result.getEmaValues(),
      UIConstants.MAX_CHART_POINTS
    );
    symbol = result.getSymbol();
    period = result.getPeriod();
    chartSeries = trimmedSeries;
    subtitleLabel.setText(
      symbol +
        " • Period " +
        period +
        " • " +
        trimmedSeries.pointCount() +
        " prices"
    );
    chartCanvas.repaint();
  }

  public void clearChart() {
    if (!SwingUtilities.isEventDispatchThread()) {
      SwingUtilities.invokeLater(this::clearChart);
      return;
    }
    symbol = "";
    period = 0;
    chartSeries = null;
    subtitleLabel.setText("Select a symbol and calculate indicators");
    chartCanvas.repaint();
  }

  public boolean hasChartData() {
    return chartSeries != null && chartSeries.pointCount() > 0;
  }

  public String getDisplayedSymbol() {
    return symbol;
  }

  public int getDisplayedPeriod() {
    return period;
  }

  private JPanel createTitlePanel() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setOpaque(false);
    JLabel title = ComponentFactory.createSectionLabel(
      "LIVE PRICE & INDICATOR CHART"
    );
    panel.add(title, BorderLayout.WEST);
    panel.add(subtitleLabel, BorderLayout.EAST);
    return panel;
  }

  private JLabel createSubtitleLabel() {
    JLabel label = new JLabel("Select a symbol and calculate indicators");
    label.setFont(UIConstants.SMALL_FONT);
    label.setForeground(UIConstants.MEDIUM_GREY);
    return label;
  }

  private final class ChartCanvas extends JPanel {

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
      int chartWidth = Math.max(
        MIN_CHART_WIDTH,
        getWidth() - LEFT_PADDING - RIGHT_PADDING
      );
      int chartHeight = Math.max(
        MIN_CHART_HEIGHT,
        getHeight() - TOP_PADDING - BOTTOM_PADDING
      );

      if (!hasChartData()) {
        drawEmptyState(graphics2D);
      } else {
        ChartRange range = ChartDataMapper.calculateRange(chartSeries);
        drawGridAndAxes(
          graphics2D,
          chartX,
          chartY,
          chartWidth,
          chartHeight,
          range
        );
        drawSegmentedLine(
          graphics2D,
          chartSeries.smaValues(),
          UIConstants.SMA_ORANGE,
          chartX,
          chartY,
          chartWidth,
          chartHeight,
          range
        );
        drawSegmentedLine(
          graphics2D,
          chartSeries.emaValues(),
          UIConstants.EMA_GREEN,
          chartX,
          chartY,
          chartWidth,
          chartHeight,
          range
        );
        drawPriceLine(
          graphics2D,
          chartX,
          chartY,
          chartWidth,
          chartHeight,
          range
        );
        drawLatestMarker(
          graphics2D,
          chartX,
          chartY,
          chartWidth,
          chartHeight,
          range
        );
        drawLegend(graphics2D, chartX, chartY + chartHeight + 28);
      }
      graphics2D.dispose();
    }

    private void drawEmptyState(final Graphics2D graphics2D) {
      graphics2D.setColor(UIConstants.DARK_GREY);
      graphics2D.setFont(UIConstants.BODY_BOLD_FONT);
      String heading = "No indicator data available";
      FontMetrics headingMetrics = graphics2D.getFontMetrics();
      int centerX = getWidth() / 2;
      int centerY = Math.max(100, getHeight() / 2 - 8);
      graphics2D.drawString(
        heading,
        centerX - headingMetrics.stringWidth(heading) / 2,
        centerY
      );

      graphics2D.setColor(UIConstants.MEDIUM_GREY);
      graphics2D.setFont(UIConstants.SMALL_FONT);
      String detail =
        "Start the feed, collect prices and calculate indicators.";
      FontMetrics detailMetrics = graphics2D.getFontMetrics();
      graphics2D.drawString(
        detail,
        centerX - detailMetrics.stringWidth(detail) / 2,
        centerY + 24
      );
    }

    private void drawGridAndAxes(
      final Graphics2D graphics2D,
      final int x,
      final int y,
      final int width,
      final int height,
      final ChartRange range
    ) {
      graphics2D.setFont(UIConstants.SMALL_FONT);
      FontMetrics metrics = graphics2D.getFontMetrics();
      for (
        int index = 0;
        index <= UIConstants.CHART_HORIZONTAL_GRID_LINES;
        index++
      ) {
        int lineY =
          y + (height * index) / UIConstants.CHART_HORIZONTAL_GRID_LINES;
        graphics2D.setColor(UIConstants.LIGHT_GREY);
        graphics2D.drawLine(x, lineY, x + width, lineY);

        double value =
          range.maximum() -
          ((range.maximum() - range.minimum()) * index) /
            UIConstants.CHART_HORIZONTAL_GRID_LINES;
        String label = String.format(Locale.US, "$%.2f", value);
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
      graphics2D.setColor(UIConstants.MEDIUM_GREY);
      graphics2D.drawString("Older", x, y + height + 22);
      graphics2D.drawString(
        "Latest",
        x + width - metrics.stringWidth("Latest"),
        y + height + 22
      );
    }

    private void drawPriceLine(
      final Graphics2D graphics2D,
      final int x,
      final int y,
      final int width,
      final int height,
      final ChartRange range
    ) {
      List<Double> prices = chartSeries.prices();
      graphics2D.setColor(UIConstants.PRICE_BLUE);
      graphics2D.setStroke(
        new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
      );
      if (prices.size() == 1) {
        int pointX = ChartDataMapper.mapX(0, 1, x, width);
        int pointY = ChartDataMapper.mapY(prices.get(0), range, y, height);
        graphics2D.fillOval(pointX - 4, pointY - 4, 8, 8);
        return;
      }
      Path2D path = new Path2D.Double();
      for (int index = 0; index < prices.size(); index++) {
        int pointX = ChartDataMapper.mapX(index, prices.size(), x, width);
        int pointY = ChartDataMapper.mapY(prices.get(index), range, y, height);
        if (index == 0) {
          path.moveTo(pointX, pointY);
        } else {
          path.lineTo(pointX, pointY);
        }
      }
      graphics2D.draw(path);
    }

    private void drawSegmentedLine(
      final Graphics2D graphics2D,
      final List<Double> values,
      final Color color,
      final int x,
      final int y,
      final int width,
      final int height,
      final ChartRange range
    ) {
      graphics2D.setColor(color);
      graphics2D.setStroke(
        new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
      );
      Path2D path = new Path2D.Double();
      boolean activeSegment = false;
      boolean hasDrawableSegment = false;
      for (int index = 0; index < values.size(); index++) {
        double value = values.get(index);
        if (Double.isFinite(value)) {
          int pointX = ChartDataMapper.mapX(index, values.size(), x, width);
          int pointY = ChartDataMapper.mapY(value, range, y, height);
          if (!activeSegment) {
            path.moveTo(pointX, pointY);
            activeSegment = true;
          } else {
            path.lineTo(pointX, pointY);
            hasDrawableSegment = true;
          }
        } else {
          activeSegment = false;
        }
      }
      if (hasDrawableSegment) {
        graphics2D.draw(path);
      }
    }

    private void drawLatestMarker(
      final Graphics2D graphics2D,
      final int x,
      final int y,
      final int width,
      final int height,
      final ChartRange range
    ) {
      List<Double> prices = chartSeries.prices();
      double latestValue = prices.get(prices.size() - 1);
      int markerX = ChartDataMapper.mapX(
        prices.size() - 1,
        prices.size(),
        x,
        width
      );
      int markerY = ChartDataMapper.mapY(latestValue, range, y, height);
      graphics2D.setColor(UIConstants.WHITE);
      graphics2D.fillOval(markerX - 7, markerY - 7, 14, 14);
      graphics2D.setColor(UIConstants.LATEST_RED);
      graphics2D.fillOval(markerX - 5, markerY - 5, 10, 10);
      graphics2D.setColor(UIConstants.WHITE);
      graphics2D.drawOval(markerX - 6, markerY - 6, 12, 12);
      drawLatestLabel(graphics2D, markerX, markerY, latestValue, x, width);
    }

    private void drawLatestLabel(
      final Graphics2D graphics2D,
      final int markerX,
      final int markerY,
      final double latestValue,
      final int chartX,
      final int chartWidth
    ) {
      String text = String.format(Locale.US, "$%.2f", latestValue);
      graphics2D.setFont(UIConstants.SMALL_FONT);
      FontMetrics metrics = graphics2D.getFontMetrics();
      int labelWidth = metrics.stringWidth(text) + 12;
      int labelHeight = 20;
      int labelX = Math.min(markerX + 10, chartX + chartWidth - labelWidth);
      int labelY = Math.max(4, markerY - labelHeight - 8);
      graphics2D.setColor(UIConstants.WHITE);
      graphics2D.fillRoundRect(labelX, labelY, labelWidth, labelHeight, 8, 8);
      graphics2D.setColor(UIConstants.LIGHT_GREY);
      graphics2D.drawRoundRect(labelX, labelY, labelWidth, labelHeight, 8, 8);
      graphics2D.setColor(UIConstants.DARK_GREY);
      graphics2D.drawString(text, labelX + 6, labelY + 14);
    }

    private void drawLegend(
      final Graphics2D graphics2D,
      final int x,
      final int y
    ) {
      drawLegendItem(graphics2D, x, y, UIConstants.PRICE_BLUE, "Price");
      drawLegendItem(
        graphics2D,
        x + 95,
        y,
        UIConstants.SMA_ORANGE,
        "SMA (" + period + ")"
      );
      drawLegendItem(
        graphics2D,
        x + 205,
        y,
        UIConstants.EMA_GREEN,
        "EMA (" + period + ")"
      );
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
