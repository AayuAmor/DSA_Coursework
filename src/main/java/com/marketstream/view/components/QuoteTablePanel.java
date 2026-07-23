package com.marketstream.view.components;

import com.marketstream.util.ComponentFactory;
import com.marketstream.util.UIConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;

/**
 * Market quote table card with removable static preview data for Phase 1.
 */
public final class QuoteTablePanel extends JPanel {

    private static final String[] COLUMNS = {"Time", "Symbol", "Price", "Change"};

    private final DefaultTableModel tableModel;
    private final JTable quoteTable;

    public QuoteTablePanel() {
        JPanel card = ComponentFactory.createCardPanel();
        card.setLayout(new BorderLayout(0, UIConstants.GAP_MEDIUM));
        card.add(createHeaderPanel(), BorderLayout.NORTH);

        tableModel = createTableModel();
        quoteTable = createTable();
        loadPreviewData();

        JScrollPane scrollPane = new JScrollPane(quoteTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(UIConstants.LIGHT_GREY));
        card.add(scrollPane, BorderLayout.CENTER);
        card.add(new FeedStatisticsPanel(), BorderLayout.SOUTH);

        setOpaque(false);
        setLayout(new BorderLayout());
        add(card, BorderLayout.CENTER);
    }

    /**
     * Loads temporary preview rows for static visual confirmation during Phase 1.
     */
    public void loadPreviewData() {
        tableModel.setRowCount(0);
        tableModel.addRow(new Object[] {"14:32:01", "AAPL", "$182.43", "+0.31%"});
        tableModel.addRow(new Object[] {"14:32:02", "GOOG", "$174.91", "-0.18%"});
        tableModel.addRow(new Object[] {"14:32:03", "MSFT", "$421.12", "+0.44%"});
        tableModel.addRow(new Object[] {"14:32:04", "AAPL", "$182.88", "+0.25%"});
        tableModel.addRow(new Object[] {"14:32:05", "GOOG", "$175.08", "+0.10%"});
        tableModel.addRow(new Object[] {"14:32:06", "MSFT", "$420.76", "-0.09%"});
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.add(ComponentFactory.createSectionLabel("LIVE MARKET QUOTES"), BorderLayout.WEST);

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

    private static final class QuoteTableCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                final JTable table,
                final Object value,
                final boolean isSelected,
                final boolean hasFocus,
                final int row,
                final int column
        ) {
            Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            component.setFont(UIConstants.BODY_FONT);

            if (isSelected) {
                component.setBackground(UIConstants.DARK_GREY);
                component.setForeground(UIConstants.WHITE);
            } else {
                component.setBackground(row % 2 == 0 ? UIConstants.WHITE : UIConstants.OFF_WHITE);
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
