package com.marketstream.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;

/**
 * Immutable model representing a single stock market quote update.
 */
public final class StockQuote {

  private static final DateTimeFormatter TIME_FORMATTER =
    DateTimeFormatter.ofPattern("HH:mm:ss");

  private final LocalDateTime timestamp;
  private final String symbol;
  private final double price;
  private final double previousPrice;

  /**
   * Creates a validated stock quote.
   *
   * @param timestamp quote creation time
   * @param symbol stock symbol, normalized to uppercase
   * @param price latest price, greater than zero and finite
   * @param previousPrice previous price, greater than zero and finite
   */
  public StockQuote(
    final LocalDateTime timestamp,
    final String symbol,
    final double price,
    final double previousPrice
  ) {
    this.timestamp = Objects.requireNonNull(
      timestamp,
      "timestamp cannot be null"
    );
    this.symbol = normalizeSymbol(symbol);
    this.price = validatePositiveFinite(price, "price");
    this.previousPrice = validatePositiveFinite(previousPrice, "previousPrice");
  }

  public LocalDateTime getTimestamp() {
    return timestamp;
  }

  public String getSymbol() {
    return symbol;
  }

  public double getPrice() {
    return price;
  }

  public double getPreviousPrice() {
    return previousPrice;
  }

  /**
   * Calculates the absolute price change from the previous price.
   *
   * @return latest price minus previous price
   */
  public double calculatePriceChange() {
    return price - previousPrice;
  }

  /**
   * Calculates the percentage price change relative to the previous price.
   *
   * @return derived percentage change
   */
  public double calculatePercentageChange() {
    return (calculatePriceChange() / previousPrice) * 100.0;
  }

  /**
   * Backward-compatible accessor-style alias for percentage change.
   *
   * @return derived percentage change
   */
  public double getPercentageChange() {
    return calculatePercentageChange();
  }

  public boolean isPriceIncrease() {
    return calculatePriceChange() > 0.0;
  }

  public boolean isPriceDecrease() {
    return calculatePriceChange() < 0.0;
  }

  public String getFormattedTimestamp() {
    return timestamp.format(TIME_FORMATTER);
  }

  @Override
  public String toString() {
    return (
      "StockQuote{" +
      "timestamp=" +
      timestamp +
      ", symbol='" +
      symbol +
      '\'' +
      ", price=" +
      price +
      ", previousPrice=" +
      previousPrice +
      ", priceChange=" +
      calculatePriceChange() +
      ", percentageChange=" +
      calculatePercentageChange() +
      '}'
    );
  }

  @Override
  public boolean equals(final Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof StockQuote that)) {
      return false;
    }
    return (
      Double.compare(that.price, price) == 0 &&
      Double.compare(that.previousPrice, previousPrice) == 0 &&
      timestamp.equals(that.timestamp) &&
      symbol.equals(that.symbol)
    );
  }

  @Override
  public int hashCode() {
    return Objects.hash(timestamp, symbol, price, previousPrice);
  }

  private static String normalizeSymbol(final String symbol) {
    if (symbol == null || symbol.trim().isEmpty()) {
      throw new IllegalArgumentException("symbol cannot be null or blank");
    }
    return symbol.trim().toUpperCase(Locale.ROOT);
  }

  private static double validatePositiveFinite(
    final double value,
    final String fieldName
  ) {
    if (!Double.isFinite(value)) {
      throw new IllegalArgumentException(fieldName + " must be finite");
    }
    if (value <= 0.0) {
      throw new IllegalArgumentException(
        fieldName + " must be greater than zero"
      );
    }
    return value;
  }
}
