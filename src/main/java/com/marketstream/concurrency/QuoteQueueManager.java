package com.marketstream.concurrency;

import com.marketstream.model.StockQuote;
import java.util.Objects;
import java.util.concurrent.ArrayBlockingQueue;

/**
 * Encapsulates a bounded thread-safe queue of {@link StockQuote} objects.
 *
 * <p>The bounded queue provides backpressure: when capacity is reached,
 * {@link #put(StockQuote)} blocks the producer safely until a future consumer
 * removes an item or the producer thread is interrupted.</p>
 */
public final class QuoteQueueManager {

    private final ArrayBlockingQueue<StockQuote> queue;
    private final int capacity;

    public QuoteQueueManager(final int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be greater than zero");
        }
        this.capacity = capacity;
        queue = new ArrayBlockingQueue<>(capacity);
    }

    public void put(final StockQuote quote) throws InterruptedException {
        queue.put(Objects.requireNonNull(quote, "quote cannot be null"));
    }

    public StockQuote take() throws InterruptedException {
        return queue.take();
    }

    public StockQuote poll() {
        return queue.poll();
    }

    public int size() {
        return queue.size();
    }

    public int capacity() {
        return capacity;
    }

    public int remainingCapacity() {
        return queue.remainingCapacity();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }

    public boolean isFull() {
        return queue.remainingCapacity() == 0;
    }

    public void clear() {
        queue.clear();
    }
}
