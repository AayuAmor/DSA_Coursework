package com.marketstream.util;

import java.util.concurrent.CancellationException;
import java.util.concurrent.RejectedExecutionException;

/**
 * Maps exceptions to safe natural-language messages for the GUI.
 */
public final class ErrorMessageMapper {

    private ErrorMessageMapper() {
    }

    public static String toUserMessage(final Throwable error) {
        if (error instanceof CancellationException) {
            return "Indicator calculation was cancelled.";
        }
        if (error instanceof RejectedExecutionException) {
            return "Indicator service is not available.";
        }
        if (error instanceof IllegalArgumentException && error.getMessage() != null && !error.getMessage().isBlank()) {
            return error.getMessage();
        }
        return "An unexpected error occurred. Please try again.";
    }

    public static String insufficientHistoryMessage(final String symbol, final int required, final int available) {
        return "At least " + required + " " + symbol + " prices are required, but only " + available + " are available.";
    }
}
