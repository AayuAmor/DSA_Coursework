package com.marketstream.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Immutable snapshot of MarketStream runtime monitoring state.
 */
public record ThreadMonitorSnapshot(
        boolean producerRunning,
        String producerState,
        boolean consumerRunning,
        String consumerState,
        int queueSize,
        int queueCapacity,
        int indicatorPoolSize,
        int activeIndicatorWorkers,
        int queuedIndicatorTasks,
        long completedIndicatorTasks,
        boolean calculationActive,
        String calculationState,
        int historicalQuoteCount,
        int producerDelayMillis,
        LocalDateTime capturedAt
) {
    public ThreadMonitorSnapshot {
        producerState = requireText(producerState, "producerState");
        consumerState = requireText(consumerState, "consumerState");
        calculationState = requireText(calculationState, "calculationState");
        Objects.requireNonNull(capturedAt, "capturedAt cannot be null");
        if (queueCapacity < 0) {
            throw new IllegalArgumentException("Queue capacity cannot be negative.");
        }
        if (queueSize < 0 || queueSize > queueCapacity) {
            throw new IllegalArgumentException("Queue size must be between zero and capacity.");
        }
        if (indicatorPoolSize < 0 || activeIndicatorWorkers < 0 || queuedIndicatorTasks < 0) {
            throw new IllegalArgumentException("Worker counts cannot be negative.");
        }
        if (completedIndicatorTasks < 0L) {
            throw new IllegalArgumentException("Completed task count cannot be negative.");
        }
        if (historicalQuoteCount < 0 || producerDelayMillis < 0) {
            throw new IllegalArgumentException("Runtime counters cannot be negative.");
        }
    }

    private static String requireText(final String text, final String fieldName) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank.");
        }
        return text.trim();
    }
}
