package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.Expense;

/** Expenses screen: search, expense table, and the split breakdown of the selected expense. */
public class ExpensePanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final JTextField searchField = new JTextField(20);
    private final JButton searchButton = UiUtil.button("Search", UiUtil.PRIMARY);
    private final JButton showAllButton = UiUtil.button("Show All", UiUtil.NEUTRAL);

    private final DefaultTableModel expenseModel =
            UiUtil.readOnlyModel("ID", "Date", "Title", "Category", "Paid By", "Amount (RM)");
    private final JTable expenseTable = UiUtil.createTable(expenseModel);

    private final DefaultTableModel splitModel = UiUtil.readOnlyModel("Member", "Share (RM)");
    private final JTable splitTable = UiUtil.createTable(splitModel);
    private final JLabel splitTitle = UiUtil.sectionLabel("Split Breakdown");

    private final JButton addButton = UiUtil.button("Add Expense", UiUtil.SUCCESS);
    private final JButton editButton = UiUtil.button("Edit Selected", UiUtil.PRIMARY);
    private final JButton deleteButton = UiUtil.button("Delete Selected", UiUtil.DANGER);

    public ExpensePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setBackground(UiUtil.BACKGROUND);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.setOpaque(false);
        top.add(new JLabel("Search title / category:"));
        top.add(searchField);
        top.add(searchButton);
        top.add(showAllButton);
        add(top, BorderLayout.NORTH);

        UiUtil.alignRight(expenseTable, 5);
        UiUtil.alignRight(splitTable, 1);
        expenseTable.getColumnModel().getColumn(0).setMaxWidth(60);

        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.setOpaque(false);
        bottom.add(splitTitle, BorderLayout.NORTH);
        bottom.add(new JScrollPane(splitTable), BorderLayout.CENTER);
        bottom.setPreferredSize(new Dimension(100, 170));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(expenseTable), bottom);
        split.setResizeWeight(0.7);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        add(buttons, BorderLayout.SOUTH);
    }

    public void setExpenses(List<Expense> expenses) {
        List<Object[]> rows = new ArrayList<>();
        for (Expense e : expenses) {
            rows.add(new Object[] { e.getExpenseId(), e.getExpenseDate(), e.getTitle(), e.getCategory(),
                    e.getPaidByName(), String.format("%.2f", e.getTotalAmount()) });
        }
        UiUtil.fill(expenseModel, rows);
        setSplitRows(null, new ArrayList<>());
    }

    public void setSplitRows(String expenseTitle, List<Object[]> rows) {
        splitTitle.setText(expenseTitle == null ? "Split Breakdown (select an expense)"
                : "Split Breakdown - " + expenseTitle);
        UiUtil.fill(splitModel, rows);
    }

    public int getSelectedExpenseId() {
        int row = UiUtil.selectedModelRow(expenseTable);
        return row < 0 ? -1 : Integer.parseInt(expenseModel.getValueAt(row, 0).toString());
    }

    public String getSearchText() { return searchField.getText().trim(); }
    public void clearSearch() { searchField.setText(""); }

    public JTable getExpenseTable() { return expenseTable; }
    public JButton getSearchButton() { return searchButton; }
    public JButton getShowAllButton() { return showAllButton; }
    public JButton getAddButton() { return addButton; }
    public JButton getEditButton() { return editButton; }
    public JButton getDeleteButton() { return deleteButton; }
    public JTextField getSearchField() { return searchField; }
    {
    }
}
