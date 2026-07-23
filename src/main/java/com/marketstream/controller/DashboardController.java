package com.marketstream.controller;

import com.marketstream.view.DashboardFrame;
import com.marketstream.view.components.FeedControlPanel;
import com.marketstream.view.components.IndicatorSettingsPanel;
import java.util.Objects;

/**
 * Phase 1 controller for basic interface wiring only.
 */
public final class DashboardController {

    private final DashboardFrame dashboardFrame;

    public DashboardController(final DashboardFrame dashboardFrame) {
        this.dashboardFrame = Objects.requireNonNull(dashboardFrame, "dashboardFrame");
        registerInterfaceListeners();
    }

    private void registerInterfaceListeners() {
        FeedControlPanel feedControlPanel = dashboardFrame.getFeedControlPanel();
        feedControlPanel.getSpeedSlider().addChangeListener(event -> updateDelayLabel());
        feedControlPanel.getStartFeedButton().addActionListener(event -> handleStartFeedPlaceholder());
        feedControlPanel.getStopFeedButton().addActionListener(event -> handleStopFeedPlaceholder());

        IndicatorSettingsPanel indicatorSettingsPanel = dashboardFrame.getIndicatorSettingsPanel();
        indicatorSettingsPanel.getCalculateButton().addActionListener(event -> handleCalculateIndicatorsPlaceholder());
        indicatorSettingsPanel.getCancelButton().addActionListener(event -> handleCancelCalculationPlaceholder());
    }

    private void updateDelayLabel() {
        FeedControlPanel feedControlPanel = dashboardFrame.getFeedControlPanel();
        feedControlPanel.setDelayText(feedControlPanel.getSpeedSlider().getValue());
    }

    private void handleStartFeedPlaceholder() {
        dashboardFrame.getStatusBarPanel().setMessage("Start Feed is reserved for a later coursework phase.");
    }

    private void handleStopFeedPlaceholder() {
        dashboardFrame.getStatusBarPanel().setMessage("Stop Feed is reserved for a later coursework phase.");
    }

    private void handleCalculateIndicatorsPlaceholder() {
        dashboardFrame.getStatusBarPanel().setMessage("Indicator calculation is reserved for a later coursework phase.");
    }

    private void handleCancelCalculationPlaceholder() {
        dashboardFrame.getStatusBarPanel().setMessage("Cancellation is reserved for a later coursework phase.");
    }
}
