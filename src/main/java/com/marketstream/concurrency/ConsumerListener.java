package com.marketstream.concurrency;

import com.marketstream.model.StockQuote;

/**
 * Receives consumer lifecycle callbacks from the consumer thread.
 *
 * <p>Implementations must marshal Swing updates to the Event Dispatch Thread.</p>
 */
public interface ConsumerListener {

    void onConsumerStarted();

    void onQuoteConsumed(StockQuote quote, int queueSize, int queueCapacity, int totalHistoricalCount);

    void onConsumerWaiting();

    void onConsumerStopped();

    void onConsumerError(Throwable error);
}
