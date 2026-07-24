package com.marketstream.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ThreadMonitorSnapshotTest {

    @Test
    void validConstructionStoresValues() {
        LocalDateTime capturedAt = LocalDateTime.now();
        ThreadMonitorSnapshot snapshot = snapshot(capturedAt);

        assertTrue(snapshot.producerRunning());
        assertEquals("Running", snapshot.producerState());
        assertEquals(5, snapshot.queueSize());
        assertEquals(100, snapshot.queueCapacity());
        assertEquals(4, snapshot.indicatorPoolSize());
        assertEquals(capturedAt, snapshot.capturedAt());
    }

    @Test
    void rejectsInvalidQueueValues() {
        assertThrows(IllegalArgumentException.class, () -> new ThreadMonitorSnapshot(
                true, "Running", true, "Waiting", -1, 100, 4, 0, 0, 0L,
                false, "Idle", 0, 800, LocalDateTime.now()
        ));
        assertThrows(IllegalArgumentException.class, () -> new ThreadMonitorSnapshot(
                true, "Running", true, "Waiting", 101, 100, 4, 0, 0, 0L,
                false, "Idle", 0, 800, LocalDateTime.now()
        ));
    }

    @Test
    void rejectsNegativeWorkerAndTaskCounts() {
        assertThrows(IllegalArgumentException.class, () -> new ThreadMonitorSnapshot(
                true, "Running", true, "Waiting", 0, 100, -1, 0, 0, 0L,
                false, "Idle", 0, 800, LocalDateTime.now()
        ));
        assertThrows(IllegalArgumentException.class, () -> new ThreadMonitorSnapshot(
                true, "Running", true, "Waiting", 0, 100, 4, -1, 0, 0L,
                false, "Idle", 0, 800, LocalDateTime.now()
        ));
        assertThrows(IllegalArgumentException.class, () -> new ThreadMonitorSnapshot(
                true, "Running", true, "Waiting", 0, 100, 4, 0, -1, 0L,
                false, "Idle", 0, 800, LocalDateTime.now()
        ));
        assertThrows(IllegalArgumentException.class, () -> new ThreadMonitorSnapshot(
                true, "Running", true, "Waiting", 0, 100, 4, 0, 0, -1L,
                false, "Idle", 0, 800, LocalDateTime.now()
        ));
    }

    @Test
    void rejectsBlankStatesAndNullTimestamp() {
        assertThrows(IllegalArgumentException.class, () -> new ThreadMonitorSnapshot(
                true, " ", true, "Waiting", 0, 100, 4, 0, 0, 0L,
                false, "Idle", 0, 800, LocalDateTime.now()
        ));
        assertThrows(IllegalArgumentException.class, () -> new ThreadMonitorSnapshot(
                true, "Running", true, "", 0, 100, 4, 0, 0, 0L,
                false, "Idle", 0, 800, LocalDateTime.now()
        ));
        assertThrows(IllegalArgumentException.class, () -> new ThreadMonitorSnapshot(
                true, "Running", true, "Waiting", 0, 100, 4, 0, 0, 0L,
                false, " ", 0, 800, LocalDateTime.now()
        ));
        assertThrows(NullPointerException.class, () -> new ThreadMonitorSnapshot(
                true, "Running", true, "Waiting", 0, 100, 4, 0, 0, 0L,
                false, "Idle", 0, 800, null
        ));
    }

    @Test
    void rejectsNegativeRuntimeCounters() {
        assertThrows(IllegalArgumentException.class, () -> new ThreadMonitorSnapshot(
                true, "Running", true, "Waiting", 0, 100, 4, 0, 0, 0L,
                false, "Idle", -1, 800, LocalDateTime.now()
        ));
        assertThrows(IllegalArgumentException.class, () -> new ThreadMonitorSnapshot(
                true, "Running", true, "Waiting", 0, 100, 4, 0, 0, 0L,
                false, "Idle", 0, -1, LocalDateTime.now()
        ));
    }

    private ThreadMonitorSnapshot snapshot(final LocalDateTime capturedAt) {
        return new ThreadMonitorSnapshot(
                true, "Running", true, "Waiting", 5, 100, 4, 1, 2, 3L,
                true, "Running", 42, 800, capturedAt
        );
    }
}
