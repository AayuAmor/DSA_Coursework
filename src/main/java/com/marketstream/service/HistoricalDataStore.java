package com.marketstream.service;

import com.marketstream.model.StockQuote;
import com.marketstream.util.UIConstants;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;

/**
 * Thread-safe retained storage for consumed stock quotes.
 *
 * <p>The queue is temporary transport between producer and consumer; this store
 * keeps consumed quote history for future indicator calculations. A per-symbol
 * retention limit prevents unlimited in-memory growth.</p>
 */
public final class HistoricalDataStore {

    private final Map<String, List<StockQuote>> quotesBySymbol;
    private final ReentrantReadWriteLock lock;
    private final int maxQuotesPerSymbol;

    public HistoricalDataStore() {
        this(UIConstants.MAX_HISTORICAL_QUOTES_PER_SYMBOL);
    }

    public HistoricalDataStore(final int maxQuotesPerSymbol) {
        if (maxQuotesPerSymbol <= 0) {
            throw new IllegalArgumentException("maxQuotesPerSymbol must be greater than zero");
        }
        this.maxQuotesPerSymbol = maxQuotesPerSymbol;
        quotesBySymbol = new HashMap<>();
        quotesBySymbol.put("AAPL", new ArrayList<>());
        quotesBySymbol.put("GOOG", new ArrayList<>());
        quotesBySymbol.put("MSFT", new ArrayList<>());
        lock = new ReentrantReadWriteLock();
    }

    public void addQuote(final StockQuote quote) {
        StockQuote safeQuote = Objects.requireNonNull(quote, "quote cannot be null");
        String symbol = normalizeSupportedSymbol(safeQuote.getSymbol());
        lock.writeLock().lock();
        try {
            List<StockQuote> quotes = quotesBySymbol.get(symbol);
            quotes.add(safeQuote);
            while (quotes.size() > maxQuotesPerSymbol) {
                quotes.remove(0);
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    public List<StockQuote> getQuoteSnapshot(final String symbol) {
        String normalizedSymbol = normalizeSupportedSymbol(symbol);
        lock.readLock().lock();
        try {
            return List.copyOf(quotesBySymbol.get(normalizedSymbol));
        } finally {
            lock.readLock().unlock();
        }
    }

    public List<Double> getPriceSnapshot(final String symbol) {
        String normalizedSymbol = normalizeSupportedSymbol(symbol);
        lock.readLock().lock();
        try {
            return quotesBySymbol.get(normalizedSymbol).stream()
                    .map(StockQuote::getPrice)
                    .collect(Collectors.toUnmodifiableList());
        } finally {
            lock.readLock().unlock();
        }
    }

    public int getQuoteCount(final String symbol) {
        String normalizedSymbol = normalizeSupportedSymbol(symbol);
        lock.readLock().lock();
        try {
            return quotesBySymbol.get(normalizedSymbol).size();
        } finally {
            lock.readLock().unlock();
        }
    }

    public int getTotalQuoteCount() {
        lock.readLock().lock();
        try {
            return quotesBySymbol.values().stream().mapToInt(List::size).sum();
        } finally {
            lock.readLock().unlock();
        }
    }

    public Set<String> getAvailableSymbols() {
        lock.readLock().lock();
        try {
            return Set.copyOf(quotesBySymbol.keySet());
        } finally {
            lock.readLock().unlock();
        }
    }

    public void clear() {
        lock.writeLock().lock();
        try {
            quotesBySymbol.values().forEach(List::clear);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void clearSymbol(final String symbol) {
        String normalizedSymbol = normalizeSupportedSymbol(symbol);
        lock.writeLock().lock();
        try {
            quotesBySymbol.get(normalizedSymbol).clear();
        } finally {
            lock.writeLock().unlock();
        }
    }

    private String normalizeSupportedSymbol(final String symbol) {
        if (symbol == null || symbol.trim().isEmpty()) {
            throw new IllegalArgumentException("symbol cannot be null or blank");
        }
        String normalized = symbol.trim().toUpperCase(Locale.ROOT);
        if (!quotesBySymbol.containsKey(normalized)) {
            throw new IllegalArgumentException("Unsupported symbol: " + symbol);
        }
        return normalized;
    }
}
