package com.marketstream.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class StockQuoteTest {

    private static final LocalDateTime TIMESTAMP = LocalDateTime.of(2026, 7, 23, 12, 0, 0);

    @Test
    void calculatesPositivePriceChange() {
        StockQuote quote = new StockQuote(TIMESTAMP, "AAPL", 105.50, 100.00);

        assertEquals(5.50, quote.calculatePriceChange(), 0.0001);
        assertTrue(quote.isPriceIncrease());
        assertFalse(quote.isPriceDecrease());
    }

    @Test
    void calculatesNegativePriceChange() {
        StockQuote quote = new StockQuote(TIMESTAMP, "GOOG", 98.25, 100.00);

        assertEquals(-1.75, quote.calculatePriceChange(), 0.0001);
        assertTrue(quote.isPriceDecrease());
        assertFalse(quote.isPriceIncrease());
    }

    @Test
    void calculatesPercentageChangeCorrectly() {
        StockQuote quote = new StockQuote(TIMESTAMP, "MSFT", 110.00, 100.00);

        assertEquals(10.0, quote.calculatePercentageChange(), 0.0001);
        assertEquals(10.0, quote.getPercentageChange(), 0.0001);
    }

    @Test
    void normalizesSymbol() {
        StockQuote quote = new StockQuote(TIMESTAMP, " aapl ", 182.40, 181.90);

        assertEquals("AAPL", quote.getSymbol());
    }

    @Test
    void rejectsBlankSymbol() {
        assertThrows(IllegalArgumentException.class, () -> new StockQuote(TIMESTAMP, " ", 100.0, 99.0));
    }

    @Test
    void rejectsZeroOrNegativePrices() {
        assertThrows(IllegalArgumentException.class, () -> new StockQuote(TIMESTAMP, "AAPL", 0.0, 99.0));
        assertThrows(IllegalArgumentException.class, () -> new StockQuote(TIMESTAMP, "AAPL", -1.0, 99.0));
        assertThrows(IllegalArgumentException.class, () -> new StockQuote(TIMESTAMP, "AAPL", 100.0, 0.0));
        assertThrows(IllegalArgumentException.class, () -> new StockQuote(TIMESTAMP, "AAPL", 100.0, -1.0));
    }

    @Test
    void rejectsNaNAndInfinity() {
        assertThrows(IllegalArgumentException.class, () -> new StockQuote(TIMESTAMP, "AAPL", Double.NaN, 99.0));
        assertThrows(IllegalArgumentException.class, () -> new StockQuote(TIMESTAMP, "AAPL", Double.POSITIVE_INFINITY, 99.0));
        assertThrows(IllegalArgumentException.class, () -> new StockQuote(TIMESTAMP, "AAPL", 100.0, Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> new StockQuote(TIMESTAMP, "AAPL", 100.0, Double.NEGATIVE_INFINITY));
    }
}
