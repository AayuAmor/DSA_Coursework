package com.marketstream.view.components;

import com.marketstream.model.IndicatorResult;
import com.marketstream.util.ComponentFactory;
import com.marketstream.util.UIConstants;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.Locale;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Displays calculated indicator summary values without performing calculations.
 */
public final class IndicatorResultPanel extends JPanel {

  private final JLabel latestPriceTitleLabel;
  private final JLabel latestPriceValueLabel;
  private final JLabel smaTitleLabel;
  private final JLabel smaValueLabel;
  private final JLabel emaTitleLabel;
  private final JLabel emaValueLabel;
  private final JLabel calculationTimeTitleLabel;
  private final JLabel calculationTimeValueLabel;

  public IndicatorResultPanel() {
    JPanel card = ComponentFactory.createCardPanel();
    card.setLayout(new BorderLayout(0, UIConstants.GAP_MEDIUM));
    card.add(
      ComponentFactory.createSectionLabel("INDICATOR RESULTS"),
      BorderLayout.NORTH
    );

    latestPriceTitleLabel = createTitleLabel("Latest Price");
    latestPriceValueLabel = createValueLabel();
    smaTitleLabel = createTitleLabel("SMA (20)");
    smaValueLabel = createValueLabel();
    emaTitleLabel = createTitleLabel("EMA (20)");
    emaValueLabel = createValueLabel();
    calculationTimeTitleLabel = createTitleLabel("Calculation Time");
    calculationTimeValueLabel = createValueLabel();

    card.add(createResultGrid(), BorderLayout.CENTER);

    setOpaque(false);
    setLayout(new BorderLayout());
    add(card, BorderLayout.CENTER);
    clearResult();
  }

  public void displayResult(final IndicatorResult result) {
    if (result == null) {
      clearResult();
      return;
    }
    latestPriceTitleLabel.setText("Latest Price");
    smaTitleLabel.setText("SMA (" + result.getPeriod() + ")");
    emaTitleLabel.setText("EMA (" + result.getPeriod() + ")");
    calculationTimeTitleLabel.setText("Calculation Time");

    latestPriceValueLabel.setText(formatCurrency(result.getLatestPrice()));
    latestPriceValueLabel.setForeground(UIConstants.PRICE_BLUE);
    smaValueLabel.setText(formatCurrency(result.getLatestSma()));
    smaValueLabel.setForeground(UIConstants.SMA_ORANGE);
    emaValueLabel.setText(formatCurrency(result.getLatestEma()));
    emaValueLabel.setForeground(UIConstants.EMA_GREEN);
    calculationTimeValueLabel.setText(
      result.getCalculationTimeMillis() + " ms"
    );
    calculationTimeValueLabel.setForeground(UIConstants.DARK_GREY);
  }

  public void clearResult() {
    latestPriceTitleLabel.setText("Latest Price");
    smaTitleLabel.setText("SMA (20)");
    emaTitleLabel.setText("EMA (20)");
    calculationTimeTitleLabel.setText("Calculation Time");
    latestPriceValueLabel.setText("—");
    smaValueLabel.setText("—");
    emaValueLabel.setText("—");
    calculationTimeValueLabel.setText("—");
    latestPriceValueLabel.setForeground(UIConstants.BLACK);
    smaValueLabel.setForeground(UIConstants.BLACK);
    emaValueLabel.setForeground(UIConstants.BLACK);
    calculationTimeValueLabel.setForeground(UIConstants.BLACK);
  }

  private JPanel createResultGrid() {
    JPanel grid = new JPanel(new GridLayout(1, 4, UIConstants.GAP_MEDIUM, 0));
    grid.setOpaque(false);
    grid.add(createResultBox(latestPriceTitleLabel, latestPriceValueLabel));
    grid.add(createResultBox(smaTitleLabel, smaValueLabel));
    grid.add(createResultBox(emaTitleLabel, emaValueLabel));
    grid.add(
      createResultBox(calculationTimeTitleLabel, calculationTimeValueLabel)
    );
    return grid;
  }

  private JPanel createResultBox(
    final JLabel titleLabel,
    final JLabel valueLabel
  ) {
    JPanel panel = new JPanel(new BorderLayout(0, 4));
    panel.setBackground(UIConstants.OFF_WHITE);
    panel.setBorder(
      javax.swing.BorderFactory.createCompoundBorder(
        javax.swing.BorderFactory.createLineBorder(UIConstants.LIGHT_GREY),
        javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12)
      )
    );
    panel.add(titleLabel, BorderLayout.NORTH);
    panel.add(valueLabel, BorderLayout.CENTER);
    return panel;
  }

  private JLabel createTitleLabel(final String text) {
    JLabel label = new JLabel(text);
    label.setFont(UIConstants.SMALL_FONT);
    label.setForeground(UIConstants.MEDIUM_GREY);
    return label;
  }

  private JLabel createValueLabel() {
    JLabel label = new JLabel("—");
    label.setFont(UIConstants.METRIC_FONT);
    label.setForeground(UIConstants.BLACK);
    return label;
  }

  private String formatCurrency(final double value) {
    return String.format(Locale.US, "$%.2f", value);
  }
}
