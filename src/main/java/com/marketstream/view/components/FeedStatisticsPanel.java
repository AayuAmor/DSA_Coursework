package com.marketstream.view.components;

import com.marketstream.util.UIConstants;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Displays static feed and queue metrics for the Phase 1 dashboard.
 */
public final class FeedStatisticsPanel extends JPanel {

    public FeedStatisticsPanel() {
        setOpaque(false);
        setLayout(new GridLayout(2, 2, UIConstants.GAP_SMALL, UIConstants.GAP_SMALL));

        add(createMetricLabel("Queue: 0 / 100"));
        add(createMetricLabel("Quotes Received: 0"));
        add(createMetricLabel("Dropped Quotes: 0"));
        add(createMetricLabel("Queue Capacity: 0 / 100"));
    }

    private JLabel createMetricLabel(final String text) {
        JLabel label = new JLabel(text);
        label.setFont(UIConstants.SMALL_FONT);
        label.setForeground(UIConstants.DARK_GREY);
        return label;
    }
}
