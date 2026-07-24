package com.marketstream.view.chart;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.marketstream.view.chart.ChartDataMapper.ChartRange;
import com.marketstream.view.chart.ChartDataMapper.ChartSeries;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class ChartDataMapperTest {

    @Test
    void trimsListsToLatestAlignedElements() {
        List<Double> prices = values(70, 100.0);
        List<Double> sma = values(70, 90.0);
        List<Double> ema = values(70, 95.0);

        ChartSeries series = ChartDataMapper.trimToLatest(prices, sma, ema, 60);

        assertEquals(60, series.pointCount());
        assertEquals(prices.get(10), series.prices().get(0));
        assertEquals(sma.get(10), series.smaValues().get(0));
        assertEquals(ema.get(10), series.emaValues().get(0));
    }

    @Test
    void shorterListsAreUnchanged() {
        ChartSeries series = ChartDataMapper.trimToLatest(List.of(1.0, 2.0), List.of(Double.NaN, 1.5), List.of(Double.NaN, 1.5), 60);

        assertEquals(2, series.pointCount());
    }

    @Test
    void dynamicRangeIncludesPriceSmaAndEmaAndIgnoresNaN() {
        ChartSeries series = new ChartSeries(
                List.of(100.0, 110.0),
                List.of(Double.NaN, 90.0),
                List.of(Double.NaN, 120.0)
        );

        ChartRange range = ChartDataMapper.calculateRange(series);

        assertTrue(range.minimum() < 90.0);
        assertTrue(range.maximum() > 120.0);
    }

    @Test
    void equalValueSeriesReceivesSafePadding() {
        ChartSeries series = new ChartSeries(List.of(100.0), List.of(Double.NaN), List.of(Double.NaN));

        ChartRange range = ChartDataMapper.calculateRange(series);

        assertTrue(range.minimum() < 100.0);
        assertTrue(range.maximum() > 100.0);
    }

    @Test
    void coordinateMappingHandlesOnePointAndBounds() {
        ChartRange range = new ChartRange(100.0, 200.0);

        assertEquals(50, ChartDataMapper.mapX(0, 1, 0, 100));
        assertEquals(0, ChartDataMapper.mapX(0, 2, 0, 100));
        assertEquals(100, ChartDataMapper.mapX(1, 2, 0, 100));
        assertEquals(0, ChartDataMapper.mapY(200.0, range, 0, 100));
        assertEquals(100, ChartDataMapper.mapY(100.0, range, 0, 100));
    }

    @Test
    void invalidSeriesIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> ChartDataMapper.trimToLatest(List.of(1.0), List.of(1.0, 2.0), List.of(1.0), 60));
        assertThrows(IllegalArgumentException.class, () -> new ChartSeries(List.of(0.0), List.of(Double.NaN), List.of(Double.NaN)));
        assertThrows(IllegalArgumentException.class, () -> new ChartSeries(List.of(1.0), List.of(Double.POSITIVE_INFINITY), List.of(Double.NaN)));
    }

    private List<Double> values(final int count, final double start) {
        List<Double> values = new ArrayList<>();
        for (int index = 0; index < count; index++) {
            values.add(start + index);
        }
        return Collections.unmodifiableList(values);
    }
}
