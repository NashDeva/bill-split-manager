package controller;

import java.sql.SQLException;
import java.util.List;
import model.Expense;
import model.ExpenseDAO;
import model.ExpenseSplitDAO;
import model.Member;
import model.MemberDAO;
import model.SettlementDAO;
import view.MemberPanel;
import view.UiUtil;

public class MemberController implements Refreshable {

    private final MemberPanel view;
    private final MemberDAO memberDAO = new MemberDAO();
    private final ExpenseDAO expenseDAO = new ExpenseDAO();
    private final ExpenseSplitDAO splitDAO = new ExpenseSplitDAO();
    private final SettlementDAO settlementDAO = new SettlementDAO();

    public MemberController(MemberPanel view) {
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
        view.getAddButton().addActionListener(e -> addMember());
        view.getUpdateButton().addActionListener(e -> updateMember());
        view.getDeleteButton().addActionListener(e -> deleteMember());
        view.getClearButton().addActionListener(e -> view.clearForm());
        view.getTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                view.fillFormFromSelection();
            }
        });
    }

    @Override
    public void refresh() {
        try {
            view.setMembers(memberDAO.getAllMembers());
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
            view.setMembers(memberDAO.searchMembers(keyword));
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private boolean validateForm() {
        String name = view.getNameText();
        String phone = view.getPhoneText();
        if (name.isEmpty()) {
            UiUtil.warn(view, "Name is required.");
            return false;
        }
        if (name.length() > 100) {
            UiUtil.warn(view, "Name must be 100 characters or fewer.");
            return false;
        }
        if (!phone.isEmpty() && !phone.matches("[0-9+\\- ]{7,30}")) {
            UiUtil.warn(view, "Phone may only contain digits, spaces, '+' and '-' (7 to 30 characters).");
            return false;
        }
        return true;
    }

    private void addMember() {
        if (!validateForm()) return;
        try {
            Member m = new Member(view.getNameText(), view.getPhoneText());
            if (memberDAO.addMember(m)) {
                view.clearForm();
                refresh();
                UiUtil.info(view, "Member added.");
            }
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void updateMember() {
        int id = view.getSelectedMemberId();
        if (id < 0) {
            UiUtil.warn(view, "Select a member in the table first.");
            return;
        }
        if (!validateForm()) return;
        try {
            Member m = new Member(id, view.getNameText(), view.getPhoneText(), 0);
            if (memberDAO.updateMember(m)) {
                view.clearForm();
                refresh();
                UiUtil.info(view, "Member updated.");
            }
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void deleteMember() {
        int id = view.getSelectedMemberId();
        if (id < 0) {
            UiUtil.warn(view, "Select a member in the table first.");
            return;
        }
        try {
            // Keep balances correct: do not hide a member who still appears in active records.
            boolean paidSomething = false;
            for (Expense e : expenseDAO.getAllExpenses()) {
                if (e.getPaidBy() == id) {
                    paidSomething = true;
                    break;
                }
            }
            boolean hasSplits = !splitDAO.getSplitsByMemberId(id).isEmpty();
            boolean hasSettlements = !settlementDAO.getSettlementsByMemberId(id).isEmpty();
            if (paidSomething || hasSplits || hasSettlements) {
                UiUtil.warn(view, "This member is still used by active expenses, splits or settlements.\n"
                        + "Delete or edit those records first, then delete the member.");
                return;
            }
            if (!UiUtil.confirm(view, "Delete the selected member?")) return;
            if (memberDAO.softDeleteMember(id)) {
                view.clearForm();
                refresh();
            }
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void showDbError(SQLException ex) {
        UiUtil.error(view, "Database error: " + ex.getMessage());
    }

    /** Convenience for other controllers. */
    public List<Member> loadMembers() throws SQLException {
        return memberDAO.getAllMembers();
    }
}
