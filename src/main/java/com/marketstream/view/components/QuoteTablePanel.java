package com.marketstream.view.components;

import com.marketstream.model.StockQuote;
import com.marketstream.util.ComponentFactory;
import com.marketstream.util.UIConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Rectangle;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;

/**
 * Market quote table card that displays generated {@link StockQuote} values.
 */
public final class QuoteTablePanel extends JPanel {

  private static final String[] COLUMNS = {
    "Time",
    "Symbol",
    "Price",
    "Change",
  };

  private final DefaultTableModel tableModel;
  private final JTable quoteTable;
  private final FeedStatisticsPanel feedStatisticsPanel;

  public QuoteTablePanel() {
    JPanel card = ComponentFactory.createCardPanel();
    card.setLayout(new BorderLayout(0, UIConstants.GAP_MEDIUM));
    card.add(createHeaderPanel(), BorderLayout.NORTH);

    tableModel = createTableModel();
    quoteTable = createTable();
    feedStatisticsPanel = new FeedStatisticsPanel();

    JScrollPane scrollPane = new JScrollPane(quoteTable);
    scrollPane.setBorder(
      BorderFactory.createLineBorder(UIConstants.LIGHT_GREY)
    );
    card.add(scrollPane, BorderLayout.CENTER);
    card.add(feedStatisticsPanel, BorderLayout.SOUTH);

    setOpaque(false);
    setLayout(new BorderLayout());
    add(card, BorderLayout.CENTER);
  }

  /**
   * Appends a generated quote to the table, preserving the maximum row limit.
   *
   * @param quote quote to display; null values are ignored safely
   */
  public void addQuote(final StockQuote quote) {
    assert SwingUtilities.isEventDispatchThread() : "Quote table updates must run on the EDT";
    if (quote == null) {
      return;
    }

    tableModel.addRow(new Object[] {
      quote.getFormattedTimestamp(),
      quote.getSymbol(),
      formatPrice(quote.getPrice()),
      formatPercentageChange(quote.calculatePercentageChange()),
    });

    while (tableModel.getRowCount() > UIConstants.MAX_QUOTE_TABLE_ROWS) {
      tableModel.removeRow(0);
    }

    scrollToNewestRow();
  }

  public int getDisplayedQuoteCount() {
    return tableModel.getRowCount();
  }

  public void clearQuotes() {
    tableModel.setRowCount(0);
  }

  public FeedStatisticsPanel getFeedStatisticsPanel() {
    return feedStatisticsPanel;
  }

  private JPanel createHeaderPanel() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setOpaque(false);
    panel.add(
      ComponentFactory.createSectionLabel("LIVE MARKET QUOTES"),
      BorderLayout.WEST
    );

    JLabel queueLabel = new JLabel("Queue: 0 / 100");
    queueLabel.setFont(UIConstants.SMALL_FONT);
    queueLabel.setForeground(UIConstants.MEDIUM_GREY);
    panel.add(queueLabel, BorderLayout.EAST);
    return panel;
  }

  private DefaultTableModel createTableModel() {
    return new DefaultTableModel(COLUMNS, 0) {
      @Override
      public boolean isCellEditable(final int row, final int column) {
        return false;
      }
    };
  }

  private JTable createTable() {
    JTable table = new JTable(tableModel);
    table.setFont(UIConstants.BODY_FONT);
    table.setRowHeight(34);
    table.setShowHorizontalLines(false);
    table.setShowVerticalLines(false);
    table.setIntercellSpacing(new java.awt.Dimension(0, 0));
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    table.setRowSorter(new TableRowSorter<>(tableModel));
    table.setDefaultRenderer(Object.class, new QuoteTableCellRenderer());

    JTableHeader header = table.getTableHeader();
    header.setBackground(UIConstants.CHARCOAL);
    header.setForeground(UIConstants.WHITE);
    header.setFont(UIConstants.BODY_BOLD_FONT);
    header.setReorderingAllowed(false);
    header.setPreferredSize(new java.awt.Dimension(0, 36));
    return table;
  }

  private void scrollToNewestRow() {
    SwingUtilities.invokeLater(() -> {
      int newestModelRow = tableModel.getRowCount() - 1;
      if (newestModelRow < 0) {
        return;
      }
      int newestViewRow = quoteTable.convertRowIndexToView(newestModelRow);
      if (newestViewRow >= 0) {
        Rectangle rowBounds = quoteTable.getCellRect(newestViewRow, 0, true);
        quoteTable.scrollRectToVisible(rowBounds);
      }
    });
  }

  private static String formatPrice(final double price) {
    return String.format(Locale.US, "$%.2f", price);
  }

  private static String formatPercentageChange(final double percentageChange) {
    return String.format(Locale.US, "%+.2f%%", percentageChange);
  }

  private static final class QuoteTableCellRenderer
    extends DefaultTableCellRenderer
  {

    @Override
    public Component getTableCellRendererComponent(
      final JTable table,
      final Object value,
      final boolean isSelected,
      final boolean hasFocus,
      final int row,
      final int column
    ) {
      Component component = super.getTableCellRendererComponent(
        table,
        value,
        isSelected,
        hasFocus,
        row,
        column
      );
      component.setFont(UIConstants.BODY_FONT);

      if (isSelected) {
        component.setBackground(UIConstants.DARK_GREY);
        component.setForeground(UIConstants.WHITE);
      } else {
        component.setBackground(
          row % 2 == 0 ? UIConstants.WHITE : UIConstants.OFF_WHITE
        );
        component.setForeground(resolveTextColor(value, column));
      }

      setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
      return component;
    }

    private Color resolveTextColor(final Object value, final int column) {
      if (column == 3 && value != null) {
        String text = value.toString();
        if (text.startsWith("+")) {
          return UIConstants.EMA_GREEN;
        }
        if (text.startsWith("-")) {
          return UIConstants.LATEST_RED;
        }
      }
      return UIConstants.BLACK;
    }
  }
}
