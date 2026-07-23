package com.marketstream.view.components;

import com.marketstream.util.ComponentFactory;
import com.marketstream.util.UIConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextField;

/**
 * Indicator input settings card with static Phase 1 controls.
 */
public final class IndicatorSettingsPanel extends JPanel {

    private final JComboBox<String> symbolComboBox;
    private final JTextField windowSizeField;
    private final JTextField workerThreadsField;
    private final JButton calculateButton;
    private final JButton cancelButton;
    private final JProgressBar progressBar;

    public IndicatorSettingsPanel() {
        JPanel card = ComponentFactory.createCardPanel();
        card.setLayout(new BorderLayout(0, UIConstants.GAP_MEDIUM));

        symbolComboBox = new JComboBox<>(new String[] {"AAPL", "GOOG", "MSFT"});
        symbolComboBox.setPreferredSize(new Dimension(110, 32));
        windowSizeField = ComponentFactory.createTextField("20");
        workerThreadsField = ComponentFactory.createTextField("4");
        calculateButton = ComponentFactory.createPrimaryButton("Calculate Indicators");
        cancelButton = ComponentFactory.createDarkButton("Cancel");
        progressBar = createProgressBar();

        card.add(ComponentFactory.createSectionLabel("INDICATOR SETTINGS"), BorderLayout.NORTH);
        card.add(createControlsPanel(), BorderLayout.CENTER);

        setLayout(new BorderLayout());
        setOpaque(false);
        add(card, BorderLayout.CENTER);
    }

    public JButton getCalculateButton() {
        return calculateButton;
    }

    public JButton getCancelButton() {
        return cancelButton;
    }

    private JPanel createControlsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, UIConstants.GAP_MEDIUM, 0));
        panel.setOpaque(false);

        panel.add(ComponentFactory.createFormLabel("Symbol"));
        panel.add(symbolComboBox);
        panel.add(ComponentFactory.createFormLabel("Window Size"));
        panel.add(windowSizeField);
        panel.add(ComponentFactory.createFormLabel("Worker Threads"));
        panel.add(workerThreadsField);
        panel.add(calculateButton);
        panel.add(cancelButton);
        panel.add(createProgressPanel());
        return panel;
    }

    private JPanel createProgressPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, UIConstants.GAP_SMALL, 0));
        panel.setOpaque(false);

        JLabel label = ComponentFactory.createFormLabel("Calculation Progress");
        JLabel progressText = new JLabel("0%");
        progressText.setFont(UIConstants.BODY_BOLD_FONT);
        progressText.setForeground(UIConstants.DARK_GREY);

        panel.add(label);
        panel.add(progressBar);
        panel.add(progressText);
        return panel;
    }

    private JProgressBar createProgressBar() {
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(0);
        bar.setStringPainted(false);
        bar.setPreferredSize(new Dimension(170, 18));
        bar.setForeground(UIConstants.BLACK);
        bar.setBackground(UIConstants.PALE_GREY);
        return bar;
    }
}
