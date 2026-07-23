package com.marketstream.view;

import com.marketstream.util.UIConstants;
import com.marketstream.view.components.FeedControlPanel;
import com.marketstream.view.components.HeaderPanel;
import com.marketstream.view.components.IndicatorResultPanel;
import com.marketstream.view.components.IndicatorSettingsPanel;
import com.marketstream.view.components.QuoteTablePanel;
import com.marketstream.view.components.StatusBarPanel;
import com.marketstream.view.components.StockChartPanel;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * Main JFrame composing the MarketStream Phase 1 dashboard shell.
 */
public final class DashboardFrame extends JFrame {

    private final FeedControlPanel feedControlPanel;
    private final IndicatorSettingsPanel indicatorSettingsPanel;
    private final QuoteTablePanel quoteTablePanel;
    private final StockChartPanel stockChartPanel;
    private final IndicatorResultPanel indicatorResultPanel;
    private final StatusBarPanel statusBarPanel;

    public DashboardFrame() {
        super(UIConstants.APPLICATION_TITLE);

        feedControlPanel = new FeedControlPanel();
        indicatorSettingsPanel = new IndicatorSettingsPanel();
        quoteTablePanel = new QuoteTablePanel();
        stockChartPanel = new StockChartPanel();
        indicatorResultPanel = new IndicatorResultPanel();
        statusBarPanel = new StatusBarPanel();

        configureFrame();
        assembleLayout();
    }

    public FeedControlPanel getFeedControlPanel() {
        return feedControlPanel;
    }

    public IndicatorSettingsPanel getIndicatorSettingsPanel() {
        return indicatorSettingsPanel;
    }

    public StatusBarPanel getStatusBarPanel() {
        return statusBarPanel;
    }

    private void configureFrame() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(UIConstants.INITIAL_WINDOW_SIZE);
        setMinimumSize(UIConstants.MINIMUM_WINDOW_SIZE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UIConstants.PALE_GREY);
        setLayout(new BorderLayout());
    }

    private void assembleLayout() {
        add(new HeaderPanel(), BorderLayout.NORTH);
        add(createContentPanel(), BorderLayout.CENTER);
        add(statusBarPanel, BorderLayout.SOUTH);
    }

    private JPanel createContentPanel() {
        JPanel contentPanel = new JPanel();
        contentPanel.setBackground(UIConstants.PALE_GREY);
        contentPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(
                UIConstants.GAP_MEDIUM,
                UIConstants.GAP_MEDIUM,
                UIConstants.GAP_MEDIUM,
                UIConstants.GAP_MEDIUM
        ));
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));

        contentPanel.add(feedControlPanel);
        contentPanel.add(javax.swing.Box.createVerticalStrut(UIConstants.GAP_MEDIUM));
        contentPanel.add(indicatorSettingsPanel);
        contentPanel.add(javax.swing.Box.createVerticalStrut(UIConstants.GAP_MEDIUM));
        contentPanel.add(createMainSplitArea());
        return contentPanel;
    }

    private JPanel createMainSplitArea() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridy = 0;
        constraints.fill = GridBagConstraints.BOTH;
        constraints.insets = new Insets(0, 0, 0, UIConstants.GAP_MEDIUM);
        constraints.weightx = 0.36;
        constraints.weighty = 1.0;
        panel.add(quoteTablePanel, constraints);

        constraints.gridx = 1;
        constraints.insets = new Insets(0, 0, 0, 0);
        constraints.weightx = 0.64;
        panel.add(createRightPanel(), constraints);
        return panel;
    }

    private JPanel createRightPanel() {
        JPanel rightPanel = new JPanel();
        rightPanel.setOpaque(false);
        rightPanel.setLayout(new GridBagLayout());

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.fill = GridBagConstraints.BOTH;
        constraints.weightx = 1.0;
        constraints.gridy = 0;
        constraints.weighty = 1.0;
        constraints.insets = new Insets(0, 0, UIConstants.GAP_MEDIUM, 0);
        rightPanel.add(stockChartPanel, constraints);

        constraints.gridy = 1;
        constraints.weighty = 0.0;
        constraints.insets = new Insets(0, 0, 0, 0);
        rightPanel.add(indicatorResultPanel, constraints);
        return rightPanel;
    }
}
