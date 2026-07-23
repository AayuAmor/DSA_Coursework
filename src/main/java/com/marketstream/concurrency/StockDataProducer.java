package com.marketstream.concurrency;

import com.marketstream.model.StockQuote;
import com.marketstream.service.StockPriceGenerator;
import com.marketstream.util.UIConstants;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Dedicated background producer that continuously generates quotes and places
 * them into a bounded {@link QuoteQueueManager}.
 */
public final class StockDataProducer implements Runnable {

    public static final String THREAD_NAME = "MarketStream-Producer";

    private final StockPriceGenerator stockPriceGenerator;
    private final QuoteQueueManager quoteQueueManager;
    private final ProducerListener producerListener;
    private final AtomicBoolean running;
    private final AtomicInteger delayMillis;
    private Thread producerThread;

    public StockDataProducer(
            final StockPriceGenerator stockPriceGenerator,
            final QuoteQueueManager quoteQueueManager,
            final ProducerListener producerListener,
            final int initialDelayMillis
    ) {
        this.stockPriceGenerator = Objects.requireNonNull(stockPriceGenerator, "stockPriceGenerator");
        this.quoteQueueManager = Objects.requireNonNull(quoteQueueManager, "quoteQueueManager");
        this.producerListener = Objects.requireNonNull(producerListener, "producerListener");
        running = new AtomicBoolean(false);
        delayMillis = new AtomicInteger(clampDelay(initialDelayMillis));
    }

    /**
     * Starts the dedicated producer thread. Calling this method while already
     * running is safe and does not create duplicate producer threads.
     */
    public synchronized void start() {
        if (running.get()) {
            return;
        }
        running.set(true);
        producerThread = new Thread(this, THREAD_NAME);
        producerThread.start();
    }

    /**
     * Requests cooperative shutdown and interrupts blocking put/sleep calls.
     */
    public synchronized void stop() {
        running.set(false);
        if (producerThread != null) {
            producerThread.interrupt();
        }
    }

    public boolean isRunning() {
        return running.get();
    }

    public void setDelayMillis(final int delayMillis) {
        this.delayMillis.set(clampDelay(delayMillis));
    }

    public int getDelayMillis() {
        return delayMillis.get();
    }

    public boolean awaitTermination(final long timeoutMillis) throws InterruptedException {
        Thread threadSnapshot;
        synchronized (this) {
            threadSnapshot = producerThread;
        }
        if (threadSnapshot == null) {
            return true;
        }
        threadSnapshot.join(Math.max(0L, timeoutMillis));
        return !threadSnapshot.isAlive();
    }

    @Override
    public void run() {
        notifyStarted();
        try {
            while (running.get()) {
                StockQuote quote = stockPriceGenerator.generateRandomQuote();
                if (quoteQueueManager.isFull()) {
                    notifyWaitingForCapacity();
                }
                quoteQueueManager.put(quote);
                notifyQuoteProduced(quote);
                Thread.sleep(delayMillis.get());
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        } catch (Throwable error) {
            notifyError(error);
        } finally {
            running.set(false);
            synchronized (this) {
                if (Thread.currentThread() == producerThread) {
                    producerThread = null;
                }
            }
            notifyStopped();
        }
    }

    private void notifyStarted() {
        try {
            producerListener.onProducerStarted();
        } catch (RuntimeException ignored) {
            // Listener failures must not prevent producer lifecycle cleanup.
        }
    }

    private void notifyQuoteProduced(final StockQuote quote) {
        try {
            producerListener.onQuoteProduced(quote, quoteQueueManager.size(), quoteQueueManager.capacity());
        } catch (RuntimeException ignored) {
            // Listener failures must not terminate quote production.
        }
    }

    private void notifyWaitingForCapacity() {
        try {
            producerListener.onProducerWaitingForCapacity(quoteQueueManager.size(), quoteQueueManager.capacity());
        } catch (RuntimeException ignored) {
            // Listener failures must not prevent queue backpressure.
        }
    }

    private void notifyError(final Throwable error) {
        try {
            producerListener.onProducerError(error);
        } catch (RuntimeException ignored) {
            // Avoid masking the original producer failure.
        }
    }

    private void notifyStopped() {
        try {
            producerListener.onProducerStopped();
        } catch (RuntimeException ignored) {
            // Shutdown notification is best-effort.
        }
    }

    private static int clampDelay(final int delayMillis) {
        return Math.max(UIConstants.MIN_FEED_DELAY_MS, Math.min(UIConstants.MAX_FEED_DELAY_MS, delayMillis));
    }
}
