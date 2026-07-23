package com.marketstream.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.marketstream.model.StockQuote;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

class StockPriceGeneratorTest {

    @Test
    void generatesSupportedSymbolsOnly() {
        StockPriceGenerator generator = new StockPriceGenerator(new Random(42));
        Set<String> supportedSymbols = generator.getSupportedSymbols();

        for (int index = 0; index < 50; index++) {
            StockQuote quote = generator.generateRandomQuote();
            assertTrue(supportedSymbols.contains(quote.getSymbol()));
        }
    }

    @Test
    void generatedPricesRemainPositive() {
        StockPriceGenerator generator = new StockPriceGenerator(new Random(7));

        for (int index = 0; index < 100; index++) {
            StockQuote quote = generator.generateRandomQuote();
            assertTrue(quote.getPrice() > 0.0);
            assertTrue(quote.getPreviousPrice() > 0.0);
        }
    }

    @Test
    void previousPriceMatchesPriorStoredValue() {
        StockPriceGenerator generator = new StockPriceGenerator(new Random(11));
        double priorPrice = generator.getLatestPrice("AAPL");

        StockQuote quote = generator.generateQuote("AAPL");

        assertEquals(priorPrice, quote.getPreviousPrice(), 0.0001);
    }

    @Test
    void latestPriceUpdatesAfterGeneration() {
        StockPriceGenerator generator = new StockPriceGenerator(new Random(15));

        StockQuote quote = generator.generateQuote("GOOG");

        assertEquals(quote.getPrice(), generator.getLatestPrice("GOOG"), 0.0001);
    }

    @Test
    void explicitSymbolGenerationWorks() {
        StockPriceGenerator generator = new StockPriceGenerator(new Random(21));

        StockQuote quote = generator.generateQuote(" msft ");

        assertEquals("MSFT", quote.getSymbol());
    }

    @Test
    void unsupportedSymbolIsRejected() {
        StockPriceGenerator generator = new StockPriceGenerator(new Random(30));

        assertThrows(IllegalArgumentException.class, () -> generator.generateQuote("TSLA"));
    }

    @Test
    void resultIsRoundedToTwoDecimalPlaces() {
        StockPriceGenerator generator = new StockPriceGenerator(new Random(99));

        for (int index = 0; index < 30; index++) {
            StockQuote quote = generator.generateRandomQuote();
            double cents = quote.getPrice() * 100.0;
            assertEquals(Math.rint(cents), cents, 0.0001);
        }
    }
}
