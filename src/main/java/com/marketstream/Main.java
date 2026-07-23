package com.marketstream;

import com.formdev.flatlaf.FlatLightLaf;
import com.marketstream.controller.DashboardController;
import com.marketstream.view.DashboardFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Application entry point for the MarketStream desktop dashboard.
 */
public final class Main {

    private Main() {
    }

    public static void main(final String[] args) {
        configureLookAndFeel();

        SwingUtilities.invokeLater(() -> {
            DashboardFrame dashboardFrame = new DashboardFrame();
            new DashboardController(dashboardFrame);
            dashboardFrame.setVisible(true);
        });
    }

    private static void configureLookAndFeel() {
        FlatLightLaf.setup();
        UIManager.put("Button.arc", 8);
        UIManager.put("Component.arc", 8);
        UIManager.put("ProgressBar.arc", 8);
        UIManager.put("TextComponent.arc", 8);
    }
}
