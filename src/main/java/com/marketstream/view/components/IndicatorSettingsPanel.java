package com.marketstream.view.components;

import com.marketstream.util.ComponentFactory;
import com.marketstream.util.UIConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Indicator input settings card. Worker thread controls are visible for coursework continuity;
 * thread-pool calculation support is introduced in Phase 6.
 */
public final class IndicatorSettingsPanel extends JPanel {

  private static final java.awt.Color VALIDATION_ERROR_BACKGROUND =
    new java.awt.Color(255, 244, 244);
  private static final Border NORMAL_FIELD_BORDER =
    BorderFactory.createCompoundBorder(
      BorderFactory.createLineBorder(UIConstants.LIGHT_GREY),
      BorderFactory.createEmptyBorder(4, 8, 4, 8)
    );
  private static final Border ERROR_FIELD_BORDER =
    BorderFactory.createCompoundBorder(
      BorderFactory.createLineBorder(UIConstants.LATEST_RED),
      BorderFactory.createEmptyBorder(4, 8, 4, 8)
    );

  private final JComboBox<String> symbolComboBox;
  private final JTextField windowSizeField;
  private final JTextField workerThreadsField;
  private final JButton calculateButton;
  private final JButton cancelButton;
  private final JProgressBar progressBar;
  private final JLabel progressTextLabel;

  public IndicatorSettingsPanel() {
    JPanel card = ComponentFactory.createCardPanel();
    card.setLayout(new BorderLayout(0, UIConstants.GAP_MEDIUM));

    symbolComboBox = new JComboBox<>(new String[] { "AAPL", "GOOG", "MSFT" });
    symbolComboBox.setPreferredSize(new Dimension(110, 32));
    windowSizeField = ComponentFactory.createTextField("20");
    workerThreadsField = ComponentFactory.createTextField(
      String.valueOf(UIConstants.DEFAULT_INDICATOR_WORKERS)
    );
    calculateButton = ComponentFactory.createPrimaryButton(
      "Calculate Indicators"
    );
    cancelButton = ComponentFactory.createDarkButton("Cancel");
    progressBar = createProgressBar();
    progressTextLabel = createProgressTextLabel();
    cancelButton.setEnabled(false);
    windowSizeField.setBorder(NORMAL_FIELD_BORDER);
    workerThreadsField.setBorder(NORMAL_FIELD_BORDER);
    installValidationClearListeners();

    card.add(
      ComponentFactory.createSectionLabel("INDICATOR SETTINGS"),
      BorderLayout.NORTH
    );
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

  public String getSelectedSymbol() {
    Object selectedItem = symbolComboBox.getSelectedItem();
    return selectedItem == null ? "" : selectedItem.toString();
  }

  public String getWindowSizeText() {
    return windowSizeField.getText();
  }

  public String getWorkerThreadsText() {
    return workerThreadsField.getText();
  }

  public void setCalculationRunning(final boolean running) {
    calculateButton.setEnabled(!running);
    cancelButton.setEnabled(running);
    symbolComboBox.setEnabled(!running);
    windowSizeField.setEnabled(!running);
    workerThreadsField.setEnabled(!running);
  }

  public void setWorkerThreadText(final String text) {
    workerThreadsField.setText(text);
  }

  public void clearValidationState() {
    clearAllValidationErrors();
  }

  public void clearAllValidationErrors() {
    clearWindowSizeError();
    clearWorkerCountError();
  }

  public void showWindowSizeValidationError() {
    showWindowSizeError("Window Size is invalid.");
  }

  public void showWorkerCountValidationError() {
    showWorkerCountError("Worker Threads is invalid.");
  }

  public void showWindowSizeError(final String message) {
    showFieldError(windowSizeField, message);
  }

  public void showWorkerCountError(final String message) {
    showFieldError(workerThreadsField, message);
  }

  public void clearWindowSizeError() {
    clearFieldError(windowSizeField);
  }

  public void clearWorkerCountError() {
    clearFieldError(workerThreadsField);
  }

  public void setControlsEnabled(final boolean enabled) {
    calculateButton.setEnabled(enabled);
    cancelButton.setEnabled(false);
    symbolComboBox.setEnabled(enabled);
    windowSizeField.setEnabled(enabled);
    workerThreadsField.setEnabled(enabled);
  }

  public void setProgress(final int progress) {
    int safeProgress = Math.max(0, Math.min(100, progress));
    progressBar.setValue(safeProgress);
    progressTextLabel.setText(safeProgress + "%");
  }

  public void resetProgress() {
    setProgress(0);
  }

  private void installValidationClearListeners() {
    windowSizeField.getDocument().addDocumentListener(
      new FieldValidationClearer() {
        @Override
        protected void clear() {
          clearWindowSizeError();
        }
      }
    );
    workerThreadsField.getDocument().addDocumentListener(
      new FieldValidationClearer() {
        @Override
        protected void clear() {
          clearWorkerCountError();
        }
      }
    );
  }

  private void showFieldError(final JTextField field, final String message) {
    field.setBackground(VALIDATION_ERROR_BACKGROUND);
    field.setBorder(ERROR_FIELD_BORDER);
    field.setToolTipText(message);
  }

  private void clearFieldError(final JTextField field) {
    field.setBackground(UIConstants.WHITE);
    field.setBorder(NORMAL_FIELD_BORDER);
    field.setToolTipText(null);
  }

  private JPanel createControlsPanel() {
    JPanel panel = new JPanel(
      new FlowLayout(FlowLayout.LEFT, UIConstants.GAP_MEDIUM, 0)
    );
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
    JPanel panel = new JPanel(
      new FlowLayout(FlowLayout.LEFT, UIConstants.GAP_SMALL, 0)
    );
    panel.setOpaque(false);

    JLabel label = ComponentFactory.createFormLabel("Calculation Progress");
    panel.add(label);
    panel.add(progressBar);
    panel.add(progressTextLabel);
    return panel;
  }

  private JLabel createProgressTextLabel() {
    JLabel label = new JLabel("0%");
    label.setFont(UIConstants.BODY_BOLD_FONT);
    label.setForeground(UIConstants.DARK_GREY);
    return label;
  }

  private abstract static class FieldValidationClearer
    implements DocumentListener
  {

    @Override
    public void insertUpdate(final DocumentEvent event) {
      clear();
    }

    @Override
    public void removeUpdate(final DocumentEvent event) {
      clear();
    }

    @Override
    public void changedUpdate(final DocumentEvent event) {
      clear();
    }

    protected abstract void clear();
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
