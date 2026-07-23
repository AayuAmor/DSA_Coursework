package com.marketstream.model;

import java.util.List;
import java.util.Objects;

/**
 * Immutable placeholder model for future indicator calculation results.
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
        this.symbol = Objects.requireNonNull(symbol, "symbol");
        this.period = period;
        this.prices = List.copyOf(Objects.requireNonNull(prices, "prices"));
        this.smaValues = List.copyOf(Objects.requireNonNull(smaValues, "smaValues"));
        this.emaValues = List.copyOf(Objects.requireNonNull(emaValues, "emaValues"));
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
}
