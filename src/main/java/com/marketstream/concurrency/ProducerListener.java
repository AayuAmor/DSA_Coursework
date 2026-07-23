package com.marketstream.concurrency;

import com.marketstream.model.StockQuote;

/**
 * Receives producer lifecycle callbacks from the producer thread.
 *
 * <p>Implementations must not directly update Swing components from these
 * callbacks. GUI work should be marshalled to the Swing Event Dispatch Thread.</p>
 */
public interface ProducerListener {

    void onQuoteProduced(StockQuote quote, int queueSize, int capacity);

    void onProducerStarted();

    void onProducerStopped();

    void onProducerWaitingForCapacity(int queueSize, int capacity);

    void onProducerError(Throwable error);
}
