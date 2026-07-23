package com.marketstream.concurrency;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.marketstream.model.StockQuote;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class QuoteQueueManagerTest {

    @Test
    void acceptsValidCapacity() {
        QuoteQueueManager queueManager = new QuoteQueueManager(3);

        assertEquals(3, queueManager.capacity());
        assertEquals(3, queueManager.remainingCapacity());
        assertTrue(queueManager.isEmpty());
    }

    @Test
    void rejectsInvalidCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new QuoteQueueManager(0));
        assertThrows(IllegalArgumentException.class, () -> new QuoteQueueManager(-1));
    }

    @Test
    void putIncreasesSize() throws InterruptedException {
        QuoteQueueManager queueManager = new QuoteQueueManager(2);

        queueManager.put(createQuote());

        assertEquals(1, queueManager.size());
    }

    @Test
    void pollRemovesQuote() throws InterruptedException {
        QuoteQueueManager queueManager = new QuoteQueueManager(2);
        StockQuote quote = createQuote();
        queueManager.put(quote);

        StockQuote polledQuote = queueManager.poll();

        assertSame(quote, polledQuote);
        assertTrue(queueManager.isEmpty());
    }

    @Test
    void clearEmptiesQueue() throws InterruptedException {
        QuoteQueueManager queueManager = new QuoteQueueManager(2);
        queueManager.put(createQuote());
        queueManager.put(new StockQuote(LocalDateTime.now(), "MSFT", 421.12, 421.10));

        queueManager.clear();

        assertEquals(0, queueManager.size());
        assertTrue(queueManager.isEmpty());
    }

    @Test
    void remainingCapacityIsCorrect() throws InterruptedException {
        QuoteQueueManager queueManager = new QuoteQueueManager(3);

        queueManager.put(createQuote());

        assertEquals(2, queueManager.remainingCapacity());
    }

    @Test
    void isFullIsTrueAtCapacity() throws InterruptedException {
        QuoteQueueManager queueManager = new QuoteQueueManager(1);

        queueManager.put(createQuote());

        assertTrue(queueManager.isFull());
        assertFalse(queueManager.isEmpty());
    }

    @Test
    void rejectsNullQuote() {
        QuoteQueueManager queueManager = new QuoteQueueManager(1);

        assertThrows(NullPointerException.class, () -> queueManager.put(null));
    }

    @Test
    void capacityIsFixed() throws InterruptedException {
        QuoteQueueManager queueManager = new QuoteQueueManager(1);
        queueManager.put(createQuote());
        queueManager.poll();

        assertEquals(1, queueManager.capacity());
        assertEquals(1, queueManager.remainingCapacity());
    }

    private StockQuote createQuote() {
        return new StockQuote(LocalDateTime.now(), "AAPL", 182.50, 182.40);
    }
}
