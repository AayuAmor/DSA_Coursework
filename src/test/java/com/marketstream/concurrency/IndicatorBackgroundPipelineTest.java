package com.marketstream.concurrency;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.marketstream.model.IndicatorResult;
import com.marketstream.model.StockQuote;
import com.marketstream.service.HistoricalDataStore;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class IndicatorBackgroundPipelineTest {

    @Test
    void backgroundPipelineCalculatesResultAndReportsProgress() throws Exception {
        HistoricalDataStore store = new HistoricalDataStore();
        store.addQuote(quote(100.0));
        store.addQuote(quote(102.0));
        store.addQuote(quote(104.0));
        store.addQuote(quote(106.0));
        IndicatorExecutorManager manager = new IndicatorExecutorManager(2);
        CountDownLatch completedLatch = new CountDownLatch(1);
        AtomicInteger maxProgress = new AtomicInteger();

        IndicatorTask task = new IndicatorTask("AAPL", store.getPriceSnapshot("AAPL"), 3, new IndicatorTaskListener() {
            @Override
            public void onProgressChanged(final int progress) {
                maxProgress.accumulateAndGet(progress, Math::max);
            }

            @Override
            public void onTaskStarted() {
            }

            @Override
            public void onTaskCompleted(final IndicatorResult result) {
                completedLatch.countDown();
            }

            @Override
            public void onTaskCancelled() {
            }

            @Override
            public void onTaskFailed(final Throwable error) {
            }
        });

        try {
            Future<IndicatorResult> future = manager.submit(task);
            IndicatorResult result = future.get(1, TimeUnit.SECONDS);
            assertTrue(completedLatch.await(1, TimeUnit.SECONDS));
            assertEquals("AAPL", result.getSymbol());
            assertEquals(104.0, result.getLatestSma(), 1e-9);
            assertEquals(100, maxProgress.get());
        } finally {
            manager.shutdownNow();
            assertTrue(manager.awaitTermination(1, TimeUnit.SECONDS));
        }
    }

    private StockQuote quote(final double price) {
        return new StockQuote(LocalDateTime.now(), "AAPL", price, price - 0.10);
    }
}
