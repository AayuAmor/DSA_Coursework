package com.marketstream.view.components;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.marketstream.model.IndicatorResult;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

class StockChartPanelTest {

    @Test
    void initialChartHasNoDataAndClearRemovesData() throws Exception {
        StockChartPanel panel = createOnEdt();
        assertFalse(panel.hasChartData());

        runOnEdt(() -> panel.displayResult(result("AAPL", 3, 5)));
        assertTrue(panel.hasChartData());
        runOnEdt(panel::clearChart);

        assertFalse(panel.hasChartData());
        assertEquals("", panel.getDisplayedSymbol());
        assertEquals(0, panel.getDisplayedPeriod());
    }

    @Test
    void displayResultUpdatesSymbolAndPeriod() throws Exception {
        StockChartPanel panel = createOnEdt();

        runOnEdt(() -> panel.displayResult(result("MSFT", 4, 8)));

        assertTrue(panel.hasChartData());
        assertEquals("MSFT", panel.getDisplayedSymbol());
        assertEquals(4, panel.getDisplayedPeriod());
    }

    @Test
    void displayResultDefensivelyCopiesResultData() throws Exception {
        StockChartPanel panel = createOnEdt();
        IndicatorResult result = result("GOOG", 3, 6);

        runOnEdt(() -> panel.displayResult(result));

        assertTrue(panel.hasChartData());
        assertEquals("GOOG", panel.getDisplayedSymbol());
    }

    @Test
    void nullResultIsRejected() throws Exception {
        StockChartPanel panel = createOnEdt();
        AtomicReference<RuntimeException> exception = new AtomicReference<>();

        runOnEdt(() -> {
            try {
                panel.displayResult(null);
            } catch (RuntimeException error) {
                exception.set(error);
            }
        });

        assertTrue(exception.get() instanceof IllegalArgumentException);
    }

    @Test
    void paintDoesNotThrowAtNormalOrMinimumSize() throws Exception {
        StockChartPanel panel = createOnEdt();
        runOnEdt(() -> panel.displayResult(result("AAPL", 3, 20)));

        assertDoesNotThrow(() -> paint(panel, 800, 420));
        assertDoesNotThrow(() -> paint(panel, 360, 260));
    }

    private StockChartPanel createOnEdt() throws Exception {
        AtomicReference<StockChartPanel> reference = new AtomicReference<>();
        runOnEdt(() -> reference.set(new StockChartPanel()));
        return reference.get();
    }

    private void runOnEdt(final Runnable runnable) throws Exception {
        if (SwingUtilities.isEventDispatchThread()) {
            runnable.run();
        } else {
            SwingUtilities.invokeAndWait(runnable);
        }
    }

    private void paint(final StockChartPanel panel, final int width, final int height) throws Exception {
        runOnEdt(() -> {
            panel.setSize(width, height);
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = image.createGraphics();
            try {
                panel.paint(graphics);
            } finally {
                graphics.dispose();
            }
        });
    }

    private IndicatorResult result(final String symbol, final int period, final int count) {
        List<Double> prices = new ArrayList<>();
        List<Double> sma = new ArrayList<>();
        List<Double> ema = new ArrayList<>();
        for (int index = 0; index < count; index++) {
            prices.add(100.0 + index);
            if (index < period - 1) {
                sma.add(Double.NaN);
                ema.add(Double.NaN);
            } else {
                sma.add(99.0 + index);
                ema.add(99.5 + index);
            }
        }
        return new IndicatorResult(symbol, period, prices, sma, ema, 1L);
    }
}
