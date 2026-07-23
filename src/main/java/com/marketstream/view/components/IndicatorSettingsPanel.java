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
 * Indicator input settings card. Worker thread controls are visible for coursework continuity;
 * thread-pool calculation support is introduced in Phase 6.
 */
public final class IndicatorSettingsPanel extends JPanel {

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
    windowSizeField.setBackground(UIConstants.WHITE);
    workerThreadsField.setBackground(UIConstants.WHITE);
  }

  public void showWindowSizeValidationError() {
    windowSizeField.setBackground(UIConstants.PALE_GREY);
  }

  public void showWorkerCountValidationError() {
    workerThreadsField.setBackground(UIConstants.PALE_GREY);
  }

  public void setProgress(final int progress) {
    int safeProgress = Math.max(0, Math.min(100, progress));
    progressBar.setValue(safeProgress);
    progressTextLabel.setText(safeProgress + "%");
  }

  public void resetProgress() {
    setProgress(0);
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
