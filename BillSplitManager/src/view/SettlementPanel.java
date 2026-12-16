package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** Settlements screen: suggested "who owes whom" plan (top) and payment history (bottom). */
public class SettlementPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final DefaultTableModel suggestionModel =
            UiUtil.readOnlyModel("Payer (From)", "Receiver (To)", "Amount (RM)");
    private final JTable suggestionTable = UiUtil.createTable(suggestionModel);
    private final JButton markPaidButton = UiUtil.button("Mark as Paid", UiUtil.SUCCESS);
    private final JButton refreshButton = UiUtil.button("Refresh", UiUtil.NEUTRAL);

    private final DefaultTableModel historyModel =
            UiUtil.readOnlyModel("ID", "Date", "Payer", "Receiver", "Amount (RM)");
    private final JTable historyTable = UiUtil.createTable(historyModel);
    private final JComboBox<String> filterBox = new JComboBox<>();
    private final JButton filterButton = UiUtil.button("Filter", UiUtil.PRIMARY);
    private final JButton editButton = UiUtil.button("Edit Amount", UiUtil.PRIMARY);
    private final JButton deleteButton = UiUtil.button("Delete (Undo)", UiUtil.DANGER);

    public SettlementPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setBackground(UiUtil.BACKGROUND);

        UiUtil.alignRight(suggestionTable, 2);
        UiUtil.alignRight(historyTable, 4);
        historyTable.getColumnModel().getColumn(0).setMaxWidth(60);

        // top: suggestions
        JPanel top = new JPanel(new BorderLayout(0, 6));
        top.setOpaque(false);
        top.add(UiUtil.sectionLabel("Suggested Settlement Plan (fewest transfers)"), BorderLayout.NORTH);
        top.add(new JScrollPane(suggestionTable), BorderLayout.CENTER);
        JPanel topButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        topButtons.setOpaque(false);
        topButtons.add(markPaidButton);
        topButtons.add(refreshButton);
        top.add(topButtons, BorderLayout.SOUTH);

        // bottom: history
        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.setOpaque(false);
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        header.setOpaque(false);
        header.add(UiUtil.sectionLabel("Settlement History"));
        header.add(new JLabel("   Member:"));
        header.add(filterBox);
        header.add(filterButton);
        bottom.add(header, BorderLayout.NORTH);
        bottom.add(new JScrollPane(historyTable), BorderLayout.CENTER);
        JPanel bottomButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        bottomButtons.setOpaque(false);
        bottomButtons.add(editButton);
        bottomButtons.add(deleteButton);
        bottom.add(bottomButtons, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top, bottom);
        split.setResizeWeight(0.45);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);
    }

    public void setSuggestions(List<Object[]> rows) { UiUtil.fill(suggestionModel, rows); }
    public void setHistory(List<Object[]> rows) { UiUtil.fill(historyModel, rows); }

    /** Row index in the suggestion list (same order as the controller's list), or -1. */
    public int getSelectedSuggestionIndex() { return UiUtil.selectedModelRow(suggestionTable); }

    public int getSelectedSettlementId() {
        int row = UiUtil.selectedModelRow(historyTable);
        return row < 0 ? -1 : Integer.parseInt(historyModel.getValueAt(row, 0).toString());
    }

    public void setFilterOptions(List<String> names, int selectedIndex) {
        filterBox.removeAllItems();
        for (String n : names) filterBox.addItem(n);
        if (selectedIndex >= 0 && selectedIndex < names.size()) filterBox.setSelectedIndex(selectedIndex);
    }

    public int getFilterIndex() { return filterBox.getSelectedIndex(); }

    /** Asks for a new amount; returns the typed text or null if cancelled. */
    public String promptAmount(BigDecimal current) {
        Object result = JOptionPane.showInputDialog(this, "New amount (RM):", "Edit Settlement",
                JOptionPane.PLAIN_MESSAGE, null, null, current.toPlainString());
        return result == null ? null : result.toString().trim();
    }

    public JButton getMarkPaidButton() { return markPaidButton; }
    public JButton getRefreshButton() { return refreshButton; }
    public JButton getFilterButton() { return filterButton; }
    public JButton getEditButton() { return editButton; }
    public JButton getDeleteButton() { return deleteButton; }
}
