package com.marketstream.view;

import com.marketstream.model.ThreadMonitorSnapshot;
import com.marketstream.util.ComponentFactory;
import com.marketstream.util.UIConstants;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;

/**
 * Non-modal runtime monitor for producer, consumer, queue and indicator executor state.
 *
 * <p>The dialog receives immutable {@link ThreadMonitorSnapshot} instances from the
 * controller and never inspects or manipulates concurrency services directly. Auto refresh
 * uses a Swing Timer so all table updates remain on the EDT.</p>
 */
public final class ThreadMonitorDialog extends JDialog {

  private static final int REFRESH_INTERVAL_MS = 750;
  private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern(
    "HH:mm:ss"
  );

  private final Supplier<ThreadMonitorSnapshot> snapshotSupplier;
  private final DefaultTableModel tableModel;
  private final JTable table;
  private final JLabel capturedAtLabel;
  private final JLabel queueUsageLabel;
  private final JLabel historicalQuoteCountLabel;
  private final JLabel activeWorkersLabel;
  private final JLabel completedTasksLabel;
  private final JCheckBox autoRefreshCheckBox;
  private final Timer refreshTimer;

  public ThreadMonitorDialog(
    final Frame owner,
    final Supplier<ThreadMonitorSnapshot> snapshotSupplier
  ) {
    super(owner, "Thread Monitor", false);
    this.snapshotSupplier = Objects.requireNonNull(
      snapshotSupplier,
      "snapshotSupplier"
    );
    tableModel = createTableModel();
    table = createTable(tableModel);
    capturedAtLabel = createValueLabel("Captured: --");
    queueUsageLabel = createValueLabel("Queue Usage: --");
    historicalQuoteCountLabel = createValueLabel("Historical Quotes: --");
    activeWorkersLabel = createValueLabel("Active Indicator Workers: --");
    completedTasksLabel = createValueLabel("Completed Indicator Tasks: --");
    autoRefreshCheckBox = new JCheckBox("Auto Refresh", true);
    autoRefreshCheckBox.setOpaque(false);
    autoRefreshCheckBox.setFont(UIConstants.BODY_FONT);
    refreshTimer = new Timer(REFRESH_INTERVAL_MS, event -> refreshSnapshot());

    configureDialog();
    assembleLayout();
    registerListeners();
    refreshSnapshot();
  }

  public void refreshSnapshot() {
    displaySnapshot(snapshotSupplier.get());
  }

  public void displaySnapshot(final ThreadMonitorSnapshot snapshot) {
    Objects.requireNonNull(snapshot, "snapshot");
    tableModel.setRowCount(0);
    tableModel.addRow(new Object[] {
      "Swing EDT",
      "GUI rendering and event handling",
      "Managed by Swing",
      "Yes",
      "Dashboard updates are marshalled to the EDT"
    });
    tableModel.addRow(new Object[] {
      "MarketStream-Producer",
      "Generating stock quotes",
      snapshot.producerState(),
      yesNo(snapshot.producerRunning()),
      "Delay: " + snapshot.producerDelayMillis() + " ms"
    });
    tableModel.addRow(new Object[] {
      "MarketStream-Consumer",
      "Consuming queued quotes",
      snapshot.consumerState(),
      yesNo(snapshot.consumerRunning()),
      "Queue: " + snapshot.queueSize() + " / " + snapshot.queueCapacity()
    });
    tableModel.addRow(new Object[] {
      "Indicator Executor",
      "Calculating SMA and EMA",
      executorState(snapshot),
      snapshot.activeIndicatorWorkers() + " / " + snapshot.indicatorPoolSize() + " workers",
      "Queued tasks: " + snapshot.queuedIndicatorTasks()
    });
    tableModel.addRow(new Object[] {
      "Current Indicator Task",
      "Current GUI indicator calculation",
      snapshot.calculationState(),
      yesNo(snapshot.calculationActive()),
      snapshot.calculationActive() ? "Calculation in progress" : "No active calculation"
    });

    capturedAtLabel.setText(
      "Captured: " + snapshot.capturedAt().format(TIMESTAMP_FORMAT)
    );
    queueUsageLabel.setText(
      "Queue Usage: " + snapshot.queueSize() + " / " + snapshot.queueCapacity()
    );
    historicalQuoteCountLabel.setText(
      "Historical Quotes: " + snapshot.historicalQuoteCount()
    );
    activeWorkersLabel.setText(
      "Active Indicator Workers: " +
      snapshot.activeIndicatorWorkers() +
      " / " +
      snapshot.indicatorPoolSize()
    );
    completedTasksLabel.setText(
      "Completed Indicator Tasks: " + snapshot.completedIndicatorTasks()
    );
  }

  public int getMonitorRowCount() {
    return tableModel.getRowCount();
  }

  public String getValueAt(final int row, final int column) {
    Object value = tableModel.getValueAt(row, column);
    return value == null ? "" : value.toString();
  }

  public boolean isAutoRefreshRunning() {
    return refreshTimer.isRunning();
  }

  @Override
  public void setVisible(final boolean visible) {
    super.setVisible(visible);
    if (visible && autoRefreshCheckBox.isSelected()) {
      refreshTimer.start();
    } else if (!visible) {
      refreshTimer.stop();
    }
  }

  @Override
  public void dispose() {
    refreshTimer.stop();
    super.dispose();
  }

  private void configureDialog() {
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    setSize(840, 420);
    setLocationRelativeTo(getOwner());
    getContentPane().setBackground(UIConstants.PALE_GREY);
  }

  private void assembleLayout() {
    setLayout(new BorderLayout(UIConstants.GAP_MEDIUM, UIConstants.GAP_MEDIUM));
    add(createHeaderPanel(), BorderLayout.NORTH);
    add(new JScrollPane(table), BorderLayout.CENTER);
    add(createFooterPanel(), BorderLayout.SOUTH);
  }

  private JPanel createHeaderPanel() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBackground(UIConstants.BLACK);
    panel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

    JLabel title = new JLabel("THREAD MONITOR");
    title.setForeground(UIConstants.WHITE);
    title.setFont(UIConstants.SECTION_FONT);
    panel.add(title, BorderLayout.WEST);

    JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, UIConstants.GAP_SMALL, 0));
    actions.setOpaque(false);
    capturedAtLabel.setForeground(UIConstants.LIGHT_GREY);
    JButton refreshButton = ComponentFactory.createSecondaryButton("Refresh");
    refreshButton.addActionListener(event -> refreshSnapshot());
    actions.add(capturedAtLabel);
    actions.add(refreshButton);
    actions.add(autoRefreshCheckBox);
    panel.add(actions, BorderLayout.EAST);
    return panel;
  }

  private JPanel createFooterPanel() {
    JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, UIConstants.GAP_LARGE, 8));
    panel.setBackground(UIConstants.WHITE);
    panel.setBorder(BorderFactory.createLineBorder(UIConstants.LIGHT_GREY));
    panel.add(queueUsageLabel);
    panel.add(historicalQuoteCountLabel);
    panel.add(activeWorkersLabel);
    panel.add(completedTasksLabel);
    return panel;
  }

  private void registerListeners() {
    autoRefreshCheckBox.addActionListener(event -> {
      if (autoRefreshCheckBox.isSelected() && isVisible()) {
        refreshTimer.start();
      } else {
        refreshTimer.stop();
      }
    });
  }

  private static DefaultTableModel createTableModel() {
    return new DefaultTableModel(
      new Object[] { "Thread", "Responsibility", "State", "Active", "Details" },
      0
    ) {
      @Override
      public boolean isCellEditable(final int row, final int column) {
        return false;
      }
    };
  }

  private static JTable createTable(final DefaultTableModel model) {
    JTable table = new JTable(model);
    table.setFont(UIConstants.BODY_FONT);
    table.setRowHeight(28);
    table.setFillsViewportHeight(true);
    table.setBackground(UIConstants.WHITE);
    table.setForeground(UIConstants.DARK_GREY);
    table.getTableHeader().setBackground(UIConstants.CHARCOAL);
    table.getTableHeader().setForeground(UIConstants.WHITE);
    table.getTableHeader().setFont(UIConstants.BODY_BOLD_FONT);
    return table;
  }

  private static JLabel createValueLabel(final String text) {
    JLabel label = new JLabel(text);
    label.setFont(UIConstants.SMALL_FONT);
    label.setForeground(UIConstants.DARK_GREY);
    return label;
  }

  private static String executorState(final ThreadMonitorSnapshot snapshot) {
    if (snapshot.activeIndicatorWorkers() > 0) {
      return "ACTIVE";
    }
    return snapshot.indicatorPoolSize() > 0 ? "READY" : "STOPPED";
  }

  private static String yesNo(final boolean value) {
    return value ? "Yes" : "No";
  }
}
