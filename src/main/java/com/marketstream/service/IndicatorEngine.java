package com.marketstream.service;

import com.marketstream.model.IndicatorResult;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Stateless financial indicator algorithms for MarketStream.
 */
public final class IndicatorEngine {

    private IndicatorEngine() {
    }

    /**
     * Calculates Simple Moving Average using a sliding window.
     *
     * <p>Time complexity: O(n). Auxiliary space: O(1), excluding the returned list.</p>
     */
    public static List<Double> calculateSma(final List<Double> prices, final int period) {
        List<Double> validatedPrices = validatePricesAndPeriod(prices, period);
        List<Double> result = new ArrayList<>(validatedPrices.size());
        double runningSum = 0.0;

        for (int index = 0; index < validatedPrices.size(); index++) {
            runningSum += validatedPrices.get(index);
            if (index >= period) {
                runningSum -= validatedPrices.get(index - period);
            }
            if (index < period - 1) {
                result.add(Double.NaN);
            } else {
                result.add(runningSum / period);
            }
        }
        return result;
    }

    /**
     * Calculates Exponential Moving Average in one pass.
     *
     * <p>Time complexity: O(n). Auxiliary space: O(1), excluding the returned list.</p>
     */
    public static List<Double> calculateEma(final List<Double> prices, final int period) {
        List<Double> validatedPrices = validatePricesAndPeriod(prices, period);
        List<Double> result = new ArrayList<>(validatedPrices.size());
        double runningSum = 0.0;
        double previousEma = Double.NaN;
        double multiplier = 2.0 / (period + 1.0);

        for (int index = 0; index < validatedPrices.size(); index++) {
            double currentPrice = validatedPrices.get(index);
            runningSum += currentPrice;
            if (index < period - 1) {
                result.add(Double.NaN);
            } else if (index == period - 1) {
                previousEma = runningSum / period;
                result.add(previousEma);
            } else {
                previousEma = (currentPrice * multiplier) + (previousEma * (1.0 - multiplier));
                result.add(previousEma);
            }
        }
        return result;
    }

    /**
     * Calculates SMA and EMA and returns an immutable result.
     */
    public static IndicatorResult calculateIndicators(final String symbol, final List<Double> prices, final int period) {
        String normalizedSymbol = validateSymbol(symbol);
        List<Double> validatedPrices = validatePricesAndPeriod(prices, period);
        long startNanos = System.nanoTime();
        List<Double> smaValues = calculateSma(validatedPrices, period);
        List<Double> emaValues = calculateEma(validatedPrices, period);
        long elapsedMillis = (System.nanoTime() - startNanos) / 1_000_000L;
        return new IndicatorResult(normalizedSymbol, period, validatedPrices, smaValues, emaValues, elapsedMillis);
    }

    private static List<Double> validatePricesAndPeriod(final List<Double> prices, final int period) {
        if (prices == null) {
            throw new IllegalArgumentException("Price history cannot be null.");
        }
        if (prices.isEmpty()) {
            throw new IllegalArgumentException("Price history cannot be empty.");
        }
        if (period <= 0) {
            throw new IllegalArgumentException("Period must be greater than zero.");
        }
        if (period > prices.size()) {
            throw new IllegalArgumentException("At least " + period + " prices are required for a period of " + period + ".");
        }
        for (int index = 0; index < prices.size(); index++) {
            Double price = prices.get(index);
            if (price == null || !Double.isFinite(price) || price <= 0.0) {
                throw new IllegalArgumentException("Price history contains an invalid value at index " + index + ".");
            }
        }
        return List.copyOf(prices);
    }

    private static String validateSymbol(final String symbol) {
        if (symbol == null || symbol.trim().isEmpty()) {
            throw new IllegalArgumentException("Symbol cannot be null or blank.");
        }
        return symbol.trim().toUpperCase(Locale.ROOT);
    }
}
