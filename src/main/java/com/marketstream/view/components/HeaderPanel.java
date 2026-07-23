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
 * Top application header with branding and static system readiness status.
 */
public final class HeaderPanel extends JPanel {

    public HeaderPanel() {
        setLayout(new BorderLayout());
        setBackground(UIConstants.BLACK);
        setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));
        setPreferredSize(new Dimension(0, UIConstants.HEADER_HEIGHT));

        add(createBrandPanel(), BorderLayout.WEST);
        add(createSystemStatusPanel(), BorderLayout.EAST);
    }

    private JPanel createBrandPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BorderLayout(0, 4));

        JLabel title = new JLabel("MARKETSTREAM");
        title.setForeground(UIConstants.WHITE);
        title.setFont(UIConstants.TITLE_FONT);

        JLabel subtitle = new JLabel("Concurrent stock analytics desktop application");
        subtitle.setForeground(UIConstants.LIGHT_GREY);
        subtitle.setFont(UIConstants.SUBTITLE_FONT);

        panel.add(title, BorderLayout.NORTH);
        panel.add(subtitle, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createSystemStatusPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 14));
        panel.setOpaque(false);

        JLabel statusText = new JLabel("SYSTEM READY");
        statusText.setForeground(UIConstants.WHITE);
        statusText.setFont(UIConstants.BODY_BOLD_FONT);

        JLabel clock = new JLabel("14:32:16");
        clock.setForeground(UIConstants.LIGHT_GREY);
        clock.setFont(UIConstants.BODY_FONT);

        panel.add(new CircleIndicator(UIConstants.STATUS_GREEN));
        panel.add(statusText);
        panel.add(clock);
        return panel;
    }

    private static final class CircleIndicator extends JPanel {
        private final java.awt.Color color;

        private CircleIndicator(final java.awt.Color color) {
            this.color = color;
            setOpaque(false);
            setPreferredSize(new Dimension(12, 12));
        }

        @Override
        protected void paintComponent(final Graphics graphics) {
            super.paintComponent(graphics);
            graphics.setColor(color);
            graphics.fillOval(1, 1, 10, 10);
        }
    }
}
