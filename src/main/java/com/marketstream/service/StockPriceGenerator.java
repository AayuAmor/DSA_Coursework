package com.marketstream.service;

import com.marketstream.model.StockQuote;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

/**
 * Generates synchronous simulated stock quotes for supported MarketStream symbols.
 */
public final class StockPriceGenerator {

    private static final double MIN_PERCENTAGE_MOVEMENT = -0.50;
    private static final double MAX_PERCENTAGE_MOVEMENT = 0.50;
    private static final double MINIMUM_PRICE = 0.01;

    private final Random random;
    private final Map<String, Double> latestPrices;

    public StockPriceGenerator() {
        this(new Random());
    }

    /**
     * Creates a generator with injectable randomness for deterministic tests.
     *
     * @param random random source used for symbol and price movement selection
     */
    public StockPriceGenerator(final Random random) {
        this.random = Objects.requireNonNull(random, "random cannot be null");
        latestPrices = new LinkedHashMap<>();
        latestPrices.put("AAPL", 182.40);
        latestPrices.put("GOOG", 174.80);
        latestPrices.put("MSFT", 421.10);
    }

    /**
     * Generates one quote for a randomly selected supported symbol.
     *
     * @return generated quote
     */
    public StockQuote generateRandomQuote() {
        String[] symbols = latestPrices.keySet().toArray(String[]::new);
        return generateQuote(symbols[random.nextInt(symbols.length)]);
    }

    /**
     * Generates one quote for the requested supported symbol.
     *
     * @param symbol supported stock symbol
     * @return generated quote
     */
    public StockQuote generateQuote(final String symbol) {
        String normalizedSymbol = normalizeSupportedSymbol(symbol);
        double previousPrice = latestPrices.get(normalizedSymbol);
        double movementPercentage = randomPercentageMovement();
        double newPrice = roundToTwoDecimals(previousPrice * (1.0 + movementPercentage / 100.0));
        newPrice = Math.max(MINIMUM_PRICE, newPrice);
        latestPrices.put(normalizedSymbol, newPrice);
        return new StockQuote(LocalDateTime.now(), normalizedSymbol, newPrice, previousPrice);
    }

    public double getLatestPrice(final String symbol) {
        return latestPrices.get(normalizeSupportedSymbol(symbol));
    }

    public Set<String> getSupportedSymbols() {
        return Collections.unmodifiableSet(latestPrices.keySet());
    }

    private double randomPercentageMovement() {
        return MIN_PERCENTAGE_MOVEMENT + (random.nextDouble() * (MAX_PERCENTAGE_MOVEMENT - MIN_PERCENTAGE_MOVEMENT));
    }

    private String normalizeSupportedSymbol(final String symbol) {
        if (symbol == null || symbol.trim().isEmpty()) {
            throw new IllegalArgumentException("symbol cannot be null or blank");
        }
        String normalized = symbol.trim().toUpperCase(Locale.ROOT);
        if (!latestPrices.containsKey(normalized)) {
            throw new IllegalArgumentException("Unsupported symbol: " + symbol);
        }
        return normalized;
    }

    private static double roundToTwoDecimals(final double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
