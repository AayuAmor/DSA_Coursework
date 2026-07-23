package com.marketstream.view.components;

import com.marketstream.util.UIConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Bottom application status bar with static Phase 1 state labels.
 */
public final class StatusBarPanel extends JPanel {

    private final JLabel messageLabel;

    public StatusBarPanel() {
        setLayout(new BorderLayout());
        setBackground(UIConstants.CHARCOAL);
        setBorder(BorderFactory.createEmptyBorder(6, 18, 6, 18));
        setPreferredSize(new Dimension(0, UIConstants.STATUS_BAR_HEIGHT));

        add(createLeftPanel(), BorderLayout.WEST);
        messageLabel = createStatusLabel("Ready. Click Start Feed to begin.");
        add(messageLabel, BorderLayout.EAST);
    }

    public void setMessage(final String message) {
        messageLabel.setText(message);
    }

    private JPanel createLeftPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 2));
        panel.setOpaque(false);
        panel.add(new CircleIndicator());
        panel.add(createStatusLabel("Status: Idle"));
        panel.add(createStatusLabel("Producer: Stopped"));
        panel.add(createStatusLabel("Consumer: Stopped"));
        panel.add(createStatusLabel("Queue: 0 / 100"));
        return panel;
    }

    private JLabel createStatusLabel(final String text) {
        JLabel label = new JLabel(text);
        label.setFont(UIConstants.SMALL_FONT);
        label.setForeground(UIConstants.LIGHT_GREY);
        return label;
    }

    private static final class CircleIndicator extends JPanel {
        private CircleIndicator() {
            setOpaque(false);
            setPreferredSize(new Dimension(10, 10));
        }

        @Override
        protected void paintComponent(final Graphics graphics) {
            super.paintComponent(graphics);
            graphics.setColor(UIConstants.MEDIUM_GREY);
            graphics.fillOval(1, 1, 8, 8);
        }
    }
}
