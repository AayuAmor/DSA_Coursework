package com.marketstream.view.chart;

import java.util.ArrayList;
import java.util.List;

/**
 * Swing-independent helpers for aligned chart trimming, range calculation and coordinate mapping.
 */
public final class ChartDataMapper {

  private ChartDataMapper() {}

  public static ChartSeries trimToLatest(
    final List<Double> prices,
    final List<Double> smaValues,
    final List<Double> emaValues,
    final int maximumPoints
  ) {
    validateAlignedLists(prices, smaValues, emaValues);
    if (maximumPoints <= 0) {
      throw new IllegalArgumentException(
        "Maximum chart points must be greater than zero."
      );
    }
    int fromIndex = Math.max(0, prices.size() - maximumPoints);
    return new ChartSeries(
      List.copyOf(prices.subList(fromIndex, prices.size())),
      List.copyOf(smaValues.subList(fromIndex, smaValues.size())),
      List.copyOf(emaValues.subList(fromIndex, emaValues.size()))
    );
  }

  public static ChartRange calculateRange(final ChartSeries series) {
    List<Double> finiteValues = new ArrayList<>();
    series
      .prices()
      .stream()
      .filter(Double::isFinite)
      .forEach(finiteValues::add);
    series
      .smaValues()
      .stream()
      .filter(Double::isFinite)
      .forEach(finiteValues::add);
    series
      .emaValues()
      .stream()
      .filter(Double::isFinite)
      .forEach(finiteValues::add);
    if (finiteValues.isEmpty()) {
      throw new IllegalArgumentException(
        "Chart data must contain at least one finite value."
      );
    }

    double minimum = finiteValues
      .stream()
      .mapToDouble(Double::doubleValue)
      .min()
      .orElseThrow();
    double maximum = finiteValues
      .stream()
      .mapToDouble(Double::doubleValue)
      .max()
      .orElseThrow();
    double padding;
    if (maximum > minimum) {
      padding = (maximum - minimum) * 0.10;
    } else {
      padding = Math.max(Math.abs(maximum) * 0.01, 1.0);
    }
    return new ChartRange(minimum - padding, maximum + padding);
  }

  public static double normalize(final double value, final ChartRange range) {
    if (!Double.isFinite(value)) {
      throw new IllegalArgumentException("Value must be finite.");
    }
    return (value - range.minimum()) / (range.maximum() - range.minimum());
  }

  public static int mapX(
    final int index,
    final int pointCount,
    final int x,
    final int width
  ) {
    if (pointCount <= 1) {
      return x + width / 2;
    }
    return (int) Math.round(x + ((double) index / (pointCount - 1.0)) * width);
  }

  public static int mapY(
    final double value,
    final ChartRange range,
    final int y,
    final int height
  ) {
    return (int) Math.round(y + height - normalize(value, range) * height);
  }

  public static void validateAlignedLists(
    final List<Double> prices,
    final List<Double> smaValues,
    final List<Double> emaValues
  ) {
    if (prices == null || smaValues == null || emaValues == null) {
      throw new IllegalArgumentException("Chart series cannot be null.");
    }
    if (prices.isEmpty()) {
      throw new IllegalArgumentException("Chart requires at least one price.");
    }
    if (
      prices.size() != smaValues.size() || prices.size() != emaValues.size()
    ) {
      throw new IllegalArgumentException(
        "Chart series must have equal lengths."
      );
    }
    for (int index = 0; index < prices.size(); index++) {
      Double price = prices.get(index);
      if (price == null || !Double.isFinite(price) || price <= 0.0) {
        throw new IllegalArgumentException(
          "Invalid price at chart index " + index + "."
        );
      }
      validateIndicatorValue(smaValues.get(index), "SMA", index);
      validateIndicatorValue(emaValues.get(index), "EMA", index);
    }
  }

  private static void validateIndicatorValue(
    final Double value,
    final String label,
    final int index
  ) {
    if (value == null || Double.isInfinite(value)) {
      throw new IllegalArgumentException(
        "Invalid " + label + " value at chart index " + index + "."
      );
    }
  }

  public record ChartSeries(
    List<Double> prices,
    List<Double> smaValues,
    List<Double> emaValues
  ) {
    public ChartSeries {
      validateAlignedLists(prices, smaValues, emaValues);
      prices = List.copyOf(prices);
      smaValues = List.copyOf(smaValues);
      emaValues = List.copyOf(emaValues);
    }

    public int pointCount() {
      return prices.size();
    }
  }

  public record ChartRange(double minimum, double maximum) {
    public ChartRange {
      if (
        !Double.isFinite(minimum) ||
        !Double.isFinite(maximum) ||
        maximum <= minimum
      ) {
        throw new IllegalArgumentException(
          "Chart range must be finite and increasing."
        );
      }
    }
  }
}
