package com.marketstream.concurrency;

import com.marketstream.model.StockQuote;
import com.marketstream.service.HistoricalDataStore;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Dedicated background consumer that waits on {@link QuoteQueueManager#take()},
 * stores consumed quotes in history and reports lifecycle events.
 */
public final class StockDataConsumer implements Runnable {

    public static final String THREAD_NAME = "MarketStream-Consumer";

    private final QuoteQueueManager quoteQueueManager;
    private final HistoricalDataStore historicalDataStore;
    private final ConsumerListener consumerListener;
    private final AtomicBoolean running;
    private Thread consumerThread;

    public StockDataConsumer(
            final QuoteQueueManager quoteQueueManager,
            final HistoricalDataStore historicalDataStore,
            final ConsumerListener consumerListener
    ) {
        this.quoteQueueManager = Objects.requireNonNull(quoteQueueManager, "quoteQueueManager");
        this.historicalDataStore = Objects.requireNonNull(historicalDataStore, "historicalDataStore");
        this.consumerListener = Objects.requireNonNull(consumerListener, "consumerListener");
        running = new AtomicBoolean(false);
    }

    /**
     * Starts one dedicated consumer thread. Calling start twice is safe.
     */
    public synchronized void start() {
        if (running.get()) {
            return;
        }
        running.set(true);
        consumerThread = new Thread(this, THREAD_NAME);
        consumerThread.start();
    }

    /**
     * Requests cooperative shutdown and interrupts a blocking take() call.
     */
    public synchronized void stop() {
        running.set(false);
        if (consumerThread != null) {
            consumerThread.interrupt();
        }
    }

    public boolean isRunning() {
        return running.get();
    }

    public boolean awaitTermination(final long timeoutMillis) throws InterruptedException {
        Thread threadSnapshot;
        synchronized (this) {
            threadSnapshot = consumerThread;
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
                if (quoteQueueManager.isEmpty()) {
                    notifyWaiting();
                }
                StockQuote quote = quoteQueueManager.take();
                historicalDataStore.addQuote(quote);
                notifyQuoteConsumed(quote);
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        } catch (Throwable error) {
            notifyError(error);
        } finally {
            running.set(false);
            synchronized (this) {
                if (Thread.currentThread() == consumerThread) {
                    consumerThread = null;
                }
            }
            notifyStopped();
        }
    }

    private void notifyStarted() {
        try {
            consumerListener.onConsumerStarted();
        } catch (RuntimeException ignored) {
            // Listener failures must not prevent lifecycle cleanup.
        }
    }

    private void notifyQuoteConsumed(final StockQuote quote) {
        try {
            consumerListener.onQuoteConsumed(
                    quote,
                    quoteQueueManager.size(),
                    quoteQueueManager.capacity(),
                    historicalDataStore.getTotalQuoteCount()
            );
        } catch (RuntimeException ignored) {
            // Listener failures must not terminate consumption.
        }
    }

    private void notifyWaiting() {
        try {
            consumerListener.onConsumerWaiting();
        } catch (RuntimeException ignored) {
            // Waiting callbacks are informational only.
        }
    }

    private void notifyStopped() {
        try {
            consumerListener.onConsumerStopped();
        } catch (RuntimeException ignored) {
            // Shutdown notification is best-effort.
        }
    }

    private void notifyError(final Throwable error) {
        try {
            consumerListener.onConsumerError(error);
        } catch (RuntimeException ignored) {
            // Avoid masking the original consumer failure.
        }
    }
}
