package com.marketstream.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.marketstream.model.IndicatorResult;
import java.util.List;
import org.junit.jupiter.api.Test;

class IndicatorEngineTest {

    private static final double TOLERANCE = 1e-9;

    @Test
    void calculatesKnownThreePeriodSma() {
        List<Double> result = IndicatorEngine.calculateSma(List.of(100.0, 102.0, 104.0, 106.0), 3);

        assertEquals(4, result.size());
        assertTrue(Double.isNaN(result.get(0)));
        assertTrue(Double.isNaN(result.get(1)));
        assertEquals(102.0, result.get(2), TOLERANCE);
        assertEquals(104.0, result.get(3), TOLERANCE);
    }

    @Test
    void smaSupportsPeriodOneAndFullLengthPeriod() {
        assertEquals(List.of(10.0, 20.0, 30.0), IndicatorEngine.calculateSma(List.of(10.0, 20.0, 30.0), 1));
        List<Double> full = IndicatorEngine.calculateSma(List.of(10.0, 20.0, 30.0), 3);
        assertTrue(Double.isNaN(full.get(0)));
        assertTrue(Double.isNaN(full.get(1)));
        assertEquals(20.0, full.get(2), TOLERANCE);
    }

    @Test
    void smaRejectsInvalidInputs() {
        assertThrows(IllegalArgumentException.class, () -> IndicatorEngine.calculateSma(List.of(1.0), 2));
        assertThrows(IllegalArgumentException.class, () -> IndicatorEngine.calculateSma(List.of(1.0), 0));
        assertThrows(IllegalArgumentException.class, () -> IndicatorEngine.calculateSma(List.of(1.0), -1));
        assertThrows(IllegalArgumentException.class, () -> IndicatorEngine.calculateSma(null, 1));
        assertThrows(IllegalArgumentException.class, () -> IndicatorEngine.calculateSma(List.of(), 1));
        assertThrows(IllegalArgumentException.class, () -> IndicatorEngine.calculateSma(java.util.Arrays.asList(1.0, null), 1));
        assertThrows(IllegalArgumentException.class, () -> IndicatorEngine.calculateSma(List.of(1.0, Double.NaN), 1));
        assertThrows(IllegalArgumentException.class, () -> IndicatorEngine.calculateSma(List.of(1.0, Double.POSITIVE_INFINITY), 1));
        assertThrows(IllegalArgumentException.class, () -> IndicatorEngine.calculateSma(List.of(1.0, 0.0), 1));
        assertThrows(IllegalArgumentException.class, () -> IndicatorEngine.calculateSma(List.of(1.0, -1.0), 1));
    }

    @Test
    void calculatesKnownEmaValues() {
        List<Double> result = IndicatorEngine.calculateEma(List.of(100.0, 102.0, 104.0, 106.0), 3);

        assertEquals(4, result.size());
        assertTrue(Double.isNaN(result.get(0)));
        assertTrue(Double.isNaN(result.get(1)));
        assertEquals(102.0, result.get(2), TOLERANCE);
        assertEquals(104.0, result.get(3), TOLERANCE);
    }

    @Test
    void emaUsesRecursiveFormula() {
        List<Double> result = IndicatorEngine.calculateEma(List.of(10.0, 20.0, 30.0, 40.0, 50.0), 3);

        assertEquals(20.0, result.get(2), TOLERANCE);
        assertEquals(30.0, result.get(3), TOLERANCE);
        assertEquals(40.0, result.get(4), TOLERANCE);
    }

    @Test
    void emaSupportsFullLengthPeriodAndRejectsInvalidInputs() {
        List<Double> full = IndicatorEngine.calculateEma(List.of(10.0, 20.0, 30.0), 3);
        assertTrue(Double.isNaN(full.get(0)));
        assertTrue(Double.isNaN(full.get(1)));
        assertEquals(20.0, full.get(2), TOLERANCE);

        assertThrows(IllegalArgumentException.class, () -> IndicatorEngine.calculateEma(List.of(1.0), 2));
        assertThrows(IllegalArgumentException.class, () -> IndicatorEngine.calculateEma(List.of(1.0), 0));
        assertThrows(IllegalArgumentException.class, () -> IndicatorEngine.calculateEma(List.of(1.0), -1));
        assertThrows(IllegalArgumentException.class, () -> IndicatorEngine.calculateEma(null, 1));
        assertThrows(IllegalArgumentException.class, () -> IndicatorEngine.calculateEma(List.of(), 1));
        assertThrows(IllegalArgumentException.class, () -> IndicatorEngine.calculateEma(java.util.Arrays.asList(1.0, null), 1));
        assertThrows(IllegalArgumentException.class, () -> IndicatorEngine.calculateEma(List.of(1.0, Double.NaN), 1));
        assertThrows(IllegalArgumentException.class, () -> IndicatorEngine.calculateEma(List.of(1.0, Double.NEGATIVE_INFINITY), 1));
        assertThrows(IllegalArgumentException.class, () -> IndicatorEngine.calculateEma(List.of(1.0, -1.0), 1));
    }

    @Test
    void calculateIndicatorsReturnsAlignedResult() {
        List<Double> prices = List.of(100.0, 102.0, 104.0, 106.0);

        IndicatorResult result = IndicatorEngine.calculateIndicators(" aapl ", prices, 3);

        assertEquals("AAPL", result.getSymbol());
        assertEquals(3, result.getPeriod());
        assertEquals(prices, result.getPrices());
        assertEquals(4, result.getSmaValues().size());
        assertEquals(4, result.getEmaValues().size());
        assertTrue(result.getCalculationTimeMillis() >= 0L);
        assertEquals(106.0, result.getLatestPrice(), TOLERANCE);
        assertEquals(104.0, result.getLatestSma(), TOLERANCE);
        assertEquals(104.0, result.getLatestEma(), TOLERANCE);
    }
}
