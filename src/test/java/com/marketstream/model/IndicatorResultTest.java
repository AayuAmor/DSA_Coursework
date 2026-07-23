package com.marketstream.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class IndicatorResultTest {

    @Test
    void createsDefensiveCopiesOfInputLists() {
        List<Double> prices = new ArrayList<>(List.of(100.0, 102.0, 104.0));
        IndicatorResult result = new IndicatorResult("AAPL", 3, prices, List.of(Double.NaN, Double.NaN, 102.0), List.of(Double.NaN, Double.NaN, 102.0), 1L);
        prices.add(106.0);

        assertEquals(3, result.getPrices().size());
        assertThrows(UnsupportedOperationException.class, () -> result.getPrices().add(108.0));
    }

    @Test
    void normalizesSymbolAndRejectsInvalidConstructorValues() {
        IndicatorResult result = validResult(" aapl ");
        assertEquals("AAPL", result.getSymbol());

        assertThrows(IllegalArgumentException.class, () -> validResult(" "));
        assertThrows(IllegalArgumentException.class, () -> new IndicatorResult("AAPL", 0, List.of(1.0), List.of(1.0), List.of(1.0), 0L));
        assertThrows(IllegalArgumentException.class, () -> new IndicatorResult("AAPL", 1, List.of(1.0, 2.0), List.of(1.0), List.of(1.0), 0L));
        assertThrows(IllegalArgumentException.class, () -> new IndicatorResult("AAPL", 1, List.of(1.0), List.of(1.0), List.of(1.0), -1L));
    }

    @Test
    void rejectsInvalidPricesButAllowsLeadingIndicatorNaN() {
        assertThrows(IllegalArgumentException.class, () -> new IndicatorResult("AAPL", 1, List.of(Double.NaN), List.of(Double.NaN), List.of(Double.NaN), 0L));
        IndicatorResult result = new IndicatorResult("AAPL", 2, List.of(1.0, 2.0), List.of(Double.NaN, 1.5), List.of(Double.NaN, 1.5), 0L);
        assertTrue(result.hasCalculatedValues());
    }

    @Test
    void latestMethodsReturnExpectedValues() {
        IndicatorResult result = new IndicatorResult(
                "MSFT",
                3,
                List.of(100.0, 102.0, 104.0, 106.0),
                List.of(Double.NaN, Double.NaN, 102.0, 104.0),
                List.of(Double.NaN, Double.NaN, 102.0, 104.0),
                3L
        );

        assertEquals(106.0, result.getLatestPrice());
        assertEquals(104.0, result.getLatestSma());
        assertEquals(104.0, result.getLatestEma());
    }

    @Test
    void noFiniteIndicatorValueThrowsClearException() {
        IndicatorResult result = new IndicatorResult("GOOG", 2, List.of(1.0, 2.0), List.of(Double.NaN, Double.NaN), List.of(Double.NaN, Double.NaN), 0L);

        assertThrows(IllegalStateException.class, result::getLatestSma);
        assertThrows(IllegalStateException.class, result::getLatestEma);
    }

    private IndicatorResult validResult(final String symbol) {
        return new IndicatorResult(symbol, 3, List.of(100.0, 102.0, 104.0), List.of(Double.NaN, Double.NaN, 102.0), List.of(Double.NaN, Double.NaN, 102.0), 1L);
    }
}
