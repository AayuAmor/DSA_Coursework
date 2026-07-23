package com.marketstream.view.components;

import com.marketstream.util.ComponentFactory;
import com.marketstream.util.UIConstants;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Displays neutral placeholder indicator results for Phase 1.
 */
public final class IndicatorResultPanel extends JPanel {

    public IndicatorResultPanel() {
        JPanel card = ComponentFactory.createCardPanel();
        card.setLayout(new BorderLayout(0, UIConstants.GAP_MEDIUM));
        card.add(ComponentFactory.createSectionLabel("INDICATOR RESULTS"), BorderLayout.NORTH);
        card.add(createResultGrid(), BorderLayout.CENTER);

        setOpaque(false);
        setLayout(new BorderLayout());
        add(card, BorderLayout.CENTER);
    }

    private JPanel createResultGrid() {
        JPanel grid = new JPanel(new GridLayout(1, 4, UIConstants.GAP_MEDIUM, 0));
        grid.setOpaque(false);
        grid.add(createResultBox("Latest Price", "—"));
        grid.add(createResultBox("SMA (20)", "—"));
        grid.add(createResultBox("EMA (20)", "—"));
        grid.add(createResultBox("Calculation Time", "—"));
        return grid;
    }

    private JPanel createResultBox(final String title, final String value) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setBackground(UIConstants.OFF_WHITE);
        panel.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(UIConstants.LIGHT_GREY),
                javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UIConstants.SMALL_FONT);
        titleLabel.setForeground(UIConstants.MEDIUM_GREY);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(UIConstants.METRIC_FONT);
        valueLabel.setForeground(UIConstants.BLACK);

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(valueLabel, BorderLayout.CENTER);
        return panel;
    }
}
