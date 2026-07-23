package com.marketstream.model;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Immutable result of an indicator calculation for one symbol and period.
 */
public final class IndicatorResult {

  private final String symbol;
  private final int period;
  private final List<Double> prices;
  private final List<Double> smaValues;
  private final List<Double> emaValues;
  private final long calculationTimeMillis;

  public IndicatorResult(
    final String symbol,
    final int period,
    final List<Double> prices,
    final List<Double> smaValues,
    final List<Double> emaValues,
    final long calculationTimeMillis
  ) {
    this.symbol = normalizeSymbol(symbol);
    if (period <= 0) {
      throw new IllegalArgumentException("Period must be greater than zero.");
    }
    this.period = period;
    this.prices = List.copyOf(validatePrices(prices));
    this.smaValues = List.copyOf(
      validateIndicatorValues(smaValues, "SMA values")
    );
    this.emaValues = List.copyOf(
      validateIndicatorValues(emaValues, "EMA values")
    );
    if (
      this.prices.size() != this.smaValues.size() ||
      this.prices.size() != this.emaValues.size()
    ) {
      throw new IllegalArgumentException(
        "Prices, SMA values and EMA values must have equal lengths."
      );
    }
    if (calculationTimeMillis < 0L) {
      throw new IllegalArgumentException(
        "Calculation time cannot be negative."
      );
    }
    this.calculationTimeMillis = calculationTimeMillis;
  }

  public String getSymbol() {
    return symbol;
  }

  public int getPeriod() {
    return period;
  }

  public List<Double> getPrices() {
    return List.copyOf(prices);
  }

  public List<Double> getSmaValues() {
    return List.copyOf(smaValues);
  }

  public List<Double> getEmaValues() {
    return List.copyOf(emaValues);
  }

  public long getCalculationTimeMillis() {
    return calculationTimeMillis;
  }

  public double getLatestPrice() {
    if (prices.isEmpty()) {
      throw new IllegalStateException("No prices are available.");
    }
    return prices.get(prices.size() - 1);
  }

  /**
   * Returns the most recent finite SMA value.
   *
   * @throws IllegalStateException when no finite SMA value is available
   */
  public double getLatestSma() {
    return latestFiniteValue(smaValues, "SMA");
  }

  /**
   * Returns the most recent finite EMA value.
   *
   * @throws IllegalStateException when no finite EMA value is available
   */
  public double getLatestEma() {
    return latestFiniteValue(emaValues, "EMA");
  }

  public boolean hasCalculatedValues() {
    return hasFiniteValue(smaValues) && hasFiniteValue(emaValues);
  }

  private static String normalizeSymbol(final String symbol) {
    if (symbol == null || symbol.trim().isEmpty()) {
      throw new IllegalArgumentException("Symbol cannot be null or blank.");
    }
    return symbol.trim().toUpperCase(Locale.ROOT);
  }

  private static List<Double> validatePrices(final List<Double> values) {
    List<Double> safeValues = Objects.requireNonNull(
      values,
      "Prices cannot be null."
    );
    for (int index = 0; index < safeValues.size(); index++) {
      Double value = safeValues.get(index);
      if (value == null || !Double.isFinite(value) || value <= 0.0) {
        throw new IllegalArgumentException(
          "Prices contain an invalid value at index " + index + "."
        );
      }
    }
    return safeValues;
  }

  private static List<Double> validateIndicatorValues(
    final List<Double> values,
    final String fieldName
  ) {
    List<Double> safeValues = Objects.requireNonNull(
      values,
      fieldName + " cannot be null."
    );
    for (int index = 0; index < safeValues.size(); index++) {
      Double value = safeValues.get(index);
      if (value == null || Double.isInfinite(value)) {
        throw new IllegalArgumentException(
          fieldName + " contain an invalid value at index " + index + "."
        );
      }
    }
    return safeValues;
  }

  private static double latestFiniteValue(
    final List<Double> values,
    final String label
  ) {
    for (int index = values.size() - 1; index >= 0; index--) {
      double value = values.get(index);
      if (Double.isFinite(value)) {
        return value;
      }
    }
    throw new IllegalStateException(
      "No finite " + label + " value is available."
    );
  }

  private static boolean hasFiniteValue(final List<Double> values) {
    return values.stream().anyMatch(Double::isFinite);
  }
}
