package com.marketstream.view.components;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.marketstream.model.IndicatorResult;
import com.marketstream.service.IndicatorEngine;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

class IndicatorChartPipelineTest {

    @Test
    void indicatorResultDisplaysInChartAndPaints() throws Exception {
        IndicatorResult result = IndicatorEngine.calculateIndicators("AAPL", List.of(100.0, 102.0, 104.0, 106.0, 108.0), 3);
        AtomicReference<StockChartPanel> panelReference = new AtomicReference<>();

        SwingUtilities.invokeAndWait(() -> {
            StockChartPanel panel = new StockChartPanel();
            panel.displayResult(result);
            panelReference.set(panel);
        });

        StockChartPanel panel = panelReference.get();
        assertTrue(panel.hasChartData());
        assertEquals("AAPL", panel.getDisplayedSymbol());
        assertEquals(3, panel.getDisplayedPeriod());
        assertDoesNotThrow(() -> paintOnEdt(panel));
    }

    private void paintOnEdt(final StockChartPanel panel) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            panel.setSize(800, 420);
            BufferedImage image = new BufferedImage(800, 420, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = image.createGraphics();
            try {
                panel.paint(graphics);
            } finally {
                graphics.dispose();
            }
        });
    }
}
