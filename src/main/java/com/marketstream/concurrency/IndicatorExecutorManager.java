package com.marketstream.concurrency;

import com.marketstream.model.IndicatorResult;
import com.marketstream.util.UIConstants;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Owns the fixed-size ExecutorService used for background indicator calculations.
 */
public final class IndicatorExecutorManager {

    private final AtomicInteger threadNumber = new AtomicInteger(1);
    private ThreadPoolExecutor executor;
    private int configuredPoolSize;
    private boolean finalShutdown;

    public IndicatorExecutorManager() {
        this(UIConstants.DEFAULT_INDICATOR_WORKERS);
    }

    public IndicatorExecutorManager(final int workerCount) {
        validateWorkerCount(workerCount);
        configuredPoolSize = workerCount;
        executor = createExecutor(workerCount);
    }

    public synchronized void configurePoolSize(final int workerCount) {
        validateWorkerCount(workerCount);
        ensureNotShutdown();
        if (workerCount == configuredPoolSize) {
            return;
        }
        if (executor.getActiveCount() > 0 || executor.getQueue().size() > 0) {
            throw new IllegalStateException("Cannot reconfigure indicator workers while calculations are active.");
        }
        ThreadPoolExecutor oldExecutor = executor;
        oldExecutor.shutdown();
        configuredPoolSize = workerCount;
        executor = createExecutor(workerCount);
    }

    public synchronized Future<IndicatorResult> submit(final Callable<IndicatorResult> task) {
        ensureNotShutdown();
        return executor.submit(task);
    }

    public synchronized int getConfiguredPoolSize() {
        return configuredPoolSize;
    }

    public int getActiveWorkerCount() {
        ThreadPoolExecutor current = currentExecutor();
        return current == null ? 0 : current.getActiveCount();
    }

    public long getCompletedTaskCount() {
        ThreadPoolExecutor current = currentExecutor();
        return current == null ? 0L : current.getCompletedTaskCount();
    }

    public int getQueuedTaskCount() {
        ThreadPoolExecutor current = currentExecutor();
        return current == null ? 0 : current.getQueue().size();
    }

    public synchronized void shutdown() {
        finalShutdown = true;
        executor.shutdown();
    }

    public synchronized List<Runnable> shutdownNow() {
        finalShutdown = true;
        return executor.shutdownNow();
    }

    public boolean awaitTermination(final long timeout, final TimeUnit unit) throws InterruptedException {
        return currentExecutor().awaitTermination(timeout, unit);
    }

    public boolean isShutdown() {
        return currentExecutor().isShutdown();
    }

    public boolean isTerminated() {
        return currentExecutor().isTerminated();
    }

    private synchronized ThreadPoolExecutor currentExecutor() {
        return executor;
    }

    private ThreadPoolExecutor createExecutor(final int workerCount) {
        return new ThreadPoolExecutor(
                workerCount,
                workerCount,
                0L,
                TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>(),
                createThreadFactory()
        );
    }

    private ThreadFactory createThreadFactory() {
        return runnable -> new Thread(runnable, "MarketStream-Indicator-" + threadNumber.getAndIncrement());
    }

    private void validateWorkerCount(final int workerCount) {
        if (workerCount < UIConstants.MIN_INDICATOR_WORKERS || workerCount > UIConstants.MAX_INDICATOR_WORKERS) {
            throw new IllegalArgumentException("Worker Threads must be a whole number between 1 and 8.");
        }
    }

    private void ensureNotShutdown() {
        if (finalShutdown) {
            throw new IllegalStateException("Indicator executor has been shut down.");
        }
    }
}
