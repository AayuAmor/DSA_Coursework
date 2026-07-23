package com.marketstream.util;

import java.awt.Cursor;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Factory for commonly styled Swing components used by the dashboard.
 */
public final class ComponentFactory {

    private ComponentFactory() {
    }

    public static JButton createPrimaryButton(final String text) {
        JButton button = createBaseButton(text);
        button.setBackground(UIConstants.BLACK);
        button.setForeground(UIConstants.WHITE);
        button.setBorder(BorderFactory.createLineBorder(UIConstants.BLACK));
        return button;
    }

    public static JButton createSecondaryButton(final String text) {
        JButton button = createBaseButton(text);
        button.setBackground(UIConstants.WHITE);
        button.setForeground(UIConstants.BLACK);
        button.setBorder(BorderFactory.createLineBorder(UIConstants.BLACK));
        return button;
    }

    public static JButton createDarkButton(final String text) {
        JButton button = createBaseButton(text);
        button.setBackground(UIConstants.DARK_GREY);
        button.setForeground(UIConstants.WHITE);
        button.setBorder(BorderFactory.createLineBorder(UIConstants.DARK_GREY));
        return button;
    }

    public static JLabel createSectionLabel(final String text) {
        JLabel label = new JLabel(text);
        label.setFont(UIConstants.SECTION_FONT);
        label.setForeground(UIConstants.BLACK);
        return label;
    }

    public static JLabel createFormLabel(final String text) {
        JLabel label = new JLabel(text);
        label.setFont(UIConstants.BODY_BOLD_FONT);
        label.setForeground(UIConstants.DARK_GREY);
        return label;
    }

    public static JTextField createTextField(final String text) {
        JTextField textField = new JTextField(text);
        textField.setFont(UIConstants.BODY_FONT);
        textField.setPreferredSize(UIConstants.CONTROL_FIELD_SIZE);
        textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.LIGHT_GREY),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        return textField;
    }

    public static JPanel createCardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(UIConstants.WHITE);
        panel.setBorder(UIConstants.CARD_BORDER);
        return panel;
    }

    private static JButton createBaseButton(final String text) {
        JButton button = new JButton(text);
        button.setFont(UIConstants.BODY_BOLD_FONT);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(150, 34));
        return button;
    }
}
