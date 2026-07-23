package com.marketstream.concurrency;

import com.marketstream.model.IndicatorResult;

/**
 * Receives indicator task callbacks from an indicator worker thread.
 * Implementations must marshal Swing updates to the EDT.
 */
public interface IndicatorTaskListener {

    void onProgressChanged(int progress);

    void onTaskStarted();

    void onTaskCompleted(IndicatorResult result);

    void onTaskCancelled();

    void onTaskFailed(Throwable error);
}
