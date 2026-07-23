package com.marketstream.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Immutable placeholder model representing a stock quote snapshot.
 */
public final class StockQuote {

    private final LocalDateTime timestamp;
    private final String symbol;
    private final double price;
    private final double previousPrice;

    public StockQuote(final LocalDateTime timestamp, final String symbol, final double price, final double previousPrice) {
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp");
        this.symbol = Objects.requireNonNull(symbol, "symbol");
        this.price = price;
        this.previousPrice = previousPrice;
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
     * Calculates the percentage price change relative to the previous price.
     *
     * @return percentage change, or 0 when the previous price is zero
     */
    public double getPercentageChange() {
        if (previousPrice == 0.0) {
            return 0.0;
        }
        return ((price - previousPrice) / previousPrice) * 100.0;
    }

    @Override
    public String toString() {
        return "StockQuote{"
                + "timestamp=" + timestamp
                + ", symbol='" + symbol + '\''
                + ", price=" + price
                + ", previousPrice=" + previousPrice
                + ", percentageChange=" + getPercentageChange()
                + '}';
    }
}
