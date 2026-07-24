package com.marketstream.view.components;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.marketstream.view.components.FeedStatisticsPanel.QueuePressure;
import org.junit.jupiter.api.Test;

class FeedStatisticsPanelTest {

    @Test
    void classifiesNormalElevatedAndHighQueuePressure() {
        assertEquals(QueuePressure.NORMAL, FeedStatisticsPanel.determineQueuePressure(0, 100));
        assertEquals(QueuePressure.NORMAL, FeedStatisticsPanel.determineQueuePressure(69, 100));
        assertEquals(QueuePressure.ELEVATED, FeedStatisticsPanel.determineQueuePressure(70, 100));
        assertEquals(QueuePressure.ELEVATED, FeedStatisticsPanel.determineQueuePressure(89, 100));
        assertEquals(QueuePressure.HIGH, FeedStatisticsPanel.determineQueuePressure(90, 100));
        assertEquals(QueuePressure.HIGH, FeedStatisticsPanel.determineQueuePressure(100, 100));
    }

    @Test
    void invalidCapacityFallsBackToNormalPressure() {
        assertEquals(QueuePressure.NORMAL, FeedStatisticsPanel.determineQueuePressure(10, 0));
        assertEquals(QueuePressure.NORMAL, FeedStatisticsPanel.determineQueuePressure(10, -1));
    }
}
