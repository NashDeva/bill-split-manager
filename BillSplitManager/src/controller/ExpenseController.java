package controller;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.SwingUtilities;
import model.Expense;
import model.ExpenseDAO;
import model.ExpenseSplit;
import model.ExpenseSplitDAO;
import model.Member;
import model.MemberDAO;
import view.ExpenseDialog;
import view.ExpensePanel;
import view.UiUtil;

public class ExpenseController implements Refreshable {

    private final ExpensePanel view;
    private final ExpenseDAO expenseDAO = new ExpenseDAO();
    private final ExpenseSplitDAO splitDAO = new ExpenseSplitDAO();
    private final MemberDAO memberDAO = new MemberDAO();

    private final Map<Integer, Expense> shown = new HashMap<>();

    public ExpenseController(ExpensePanel view) {
        this.view = view;
        bindActions();
        refresh();
    }

    private void bindActions() {
        view.getSearchButton().addActionListener(e -> search());
        view.getSearchField().addActionListener(e -> search());
        view.getShowAllButton().addActionListener(e -> {
            view.clearSearch();
            refresh();
        });
        view.getAddButton().addActionListener(e -> addExpense());
        view.getEditButton().addActionListener(e -> editExpense());
        view.getDeleteButton().addActionListener(e -> deleteExpense());
        view.getExpenseTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSplits();
            }
        });
    }

    @Override
    public void refresh() {
        try {
            display(expenseDAO.getAllExpenses());
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void search() {
        String keyword = view.getSearchText();
        if (keyword.isEmpty()) {
            refresh();
            return;
        }
        try {
            display(expenseDAO.searchExpenses(keyword));
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void display(List<Expense> expenses) {
        shown.clear();
        for (Expense e : expenses) {
            shown.put(e.getExpenseId(), e);
        }
        view.setExpenses(expenses);
    }

    private void showSplits() {
        int id = view.getSelectedExpenseId();
        if (id < 0) {
            view.setSplitRows(null, new ArrayList<>());
            return;
        }
        try {
            Map<Integer, String> names = memberNames();
            List<Object[]> rows = new ArrayList<>();
            for (ExpenseSplit s : splitDAO.getSplitsByExpenseId(id)) {
                rows.add(new Object[] { names.getOrDefault(s.getMemberId(), "Member #" + s.getMemberId()),
                        String.format("%.2f", s.getShareAmount()) });
            }
            Expense e = shown.get(id);
            view.setSplitRows(e == null ? null : e.getTitle(), rows);
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private Map<Integer, String> memberNames() throws SQLException {
        Map<Integer, String> map = new HashMap<>();
        for (Member m : memberDAO.getAllMembers()) {
            map.put(m.getMemberId(), m.getName());
        }
        return map;
    }

    private void addExpense() {
        try {
            List<Member> members = memberDAO.getAllMembers();
            if (members.isEmpty()) {
                UiUtil.warn(view, "Add at least one member before recording an expense.");
                return;
            }
            ExpenseDialog dialog = new ExpenseDialog(SwingUtilities.getWindowAncestor(view), members, null, null);
            dialog.setVisible(true);
            if (!dialog.isConfirmed()) return;

            int newId = expenseDAO.addExpense(dialog.getTitleText(), dialog.getCategory(),
                    dialog.getAmount(), dialog.getPaidBy(), dialog.getExpenseDate());
            if (newId < 0) {
                UiUtil.error(view, "Could not save the expense.");
                return;
            }
            saveSplits(newId, dialog.getShares());
            refresh();
            UiUtil.info(view, "Expense saved and split among " + dialog.getShares().size() + " member(s).");
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void editExpense() {
        int id = view.getSelectedExpenseId();
        Expense expense = shown.get(id);
        if (expense == null) {
            UiUtil.warn(view, "Select an expense in the table first.");
            return;
        }
        try {
            List<Member> members = memberDAO.getAllMembers();
            Map<Integer, BigDecimal> existing = new LinkedHashMap<>();
            for (ExpenseSplit s : splitDAO.getSplitsByExpenseId(id)) {
                existing.put(s.getMemberId(), s.getShareAmount());
            }
            ExpenseDialog dialog = new ExpenseDialog(SwingUtilities.getWindowAncestor(view), members, expense, existing);
            dialog.setVisible(true);
            if (!dialog.isConfirmed()) return;

            expenseDAO.updateExpense(id, dialog.getTitleText(), dialog.getCategory(),
                    dialog.getAmount(), dialog.getPaidBy(), dialog.getExpenseDate());
            // replace the old split rows: soft delete them, then insert the new ones
            splitDAO.softDeleteSplitsByExpenseId(id);
            saveSplits(id, dialog.getShares());
            refresh();
            UiUtil.info(view, "Expense updated.");
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void deleteExpense() {
        int id = view.getSelectedExpenseId();
        if (id < 0) {
            UiUtil.warn(view, "Select an expense in the table first.");
            return;
        }
        if (!UiUtil.confirm(view, "Delete the selected expense and its splits?")) return;
        try {
            expenseDAO.softDeleteExpense(id);
            splitDAO.softDeleteSplitsByExpenseId(id);
            refresh();
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void saveSplits(int expenseId, Map<Integer, BigDecimal> shares) throws SQLException {
        for (Map.Entry<Integer, BigDecimal> entry : shares.entrySet()) {
            splitDAO.addExpenseSplit(new ExpenseSplit(expenseId, entry.getKey(), entry.getValue()));
        }
    }

    private void showDbError(SQLException ex) {
        UiUtil.error(view, "Database error: " + ex.getMessage());
    }
}
