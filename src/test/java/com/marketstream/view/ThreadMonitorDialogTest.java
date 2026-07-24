package com.marketstream.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import com.marketstream.model.ThreadMonitorSnapshot;
import java.awt.GraphicsEnvironment;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

class ThreadMonitorDialogTest {

    @Test
    void dialogCanDisplaySnapshotRowsAndStopsTimerOnDispose() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        AtomicReference<ThreadMonitorDialog> reference = new AtomicReference<>();

        runOnEdt(() -> reference.set(new ThreadMonitorDialog(null, () -> snapshot(5, 1, 4))));
        ThreadMonitorDialog dialog = reference.get();

        try {
            runOnEdt(() -> dialog.setVisible(true));
            assertEquals(5, dialog.getMonitorRowCount());
            assertEquals("MarketStream-Producer", dialog.getValueAt(1, 0));
            assertEquals("Queue: 5 / 100", dialog.getValueAt(2, 4));
            assertEquals("1 / 4 workers", dialog.getValueAt(3, 3));
        } finally {
            runOnEdt(dialog::dispose);
        }

        assertFalse(dialog.isAutoRefreshRunning());
    }

    @Test
    void refreshUsesLatestSupplierSnapshot() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless());
        AtomicInteger queueSize = new AtomicInteger(3);
        AtomicReference<ThreadMonitorDialog> reference = new AtomicReference<>();

        runOnEdt(() -> reference.set(new ThreadMonitorDialog(null, () -> snapshot(queueSize.get(), 0, 4))));
        ThreadMonitorDialog dialog = reference.get();

        try {
            assertEquals("Queue: 3 / 100", dialog.getValueAt(2, 4));
            queueSize.set(72);
            runOnEdt(dialog::refreshSnapshot);
            assertEquals("Queue: 72 / 100", dialog.getValueAt(2, 4));
        } finally {
            runOnEdt(dialog::dispose);
        }
    }

    private ThreadMonitorSnapshot snapshot(final int queueSize, final int activeWorkers, final int poolSize) {
        return new ThreadMonitorSnapshot(
                true, "Running", true, "Waiting for quotes", queueSize, 100,
                poolSize, activeWorkers, 0, 7L, activeWorkers > 0, activeWorkers > 0 ? "Running" : "Idle",
                55, 800, LocalDateTime.now()
        );
    }

    private void runOnEdt(final Runnable runnable) throws Exception {
        if (SwingUtilities.isEventDispatchThread()) {
            runnable.run();
        } else {
            SwingUtilities.invokeAndWait(runnable);
        }
    }
}
