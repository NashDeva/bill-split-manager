package controller;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Member;
import model.MemberDAO;
import model.Settlement;
import model.SettlementDAO;
import util.SettlementCalculator;
import util.SettlementCalculator.MemberBalance;
import util.SettlementCalculator.SettlementSuggestion;
import view.SettlementPanel;
import view.UiUtil;

public class SettlementController implements Refreshable {

    private final SettlementPanel view;
    private final SettlementDAO settlementDAO = new SettlementDAO();
    private final MemberDAO memberDAO = new MemberDAO();

    private List<SettlementSuggestion> suggestions = new ArrayList<>();
    private final List<Integer> filterMemberIds = new ArrayList<>(); // index 0 = "All Members" (-1)
    private Map<Integer, String> names = new HashMap<>();

    public SettlementController(SettlementPanel view) {
        this.view = view;
        bindActions();
        refresh();
    }

    private void bindActions() {
        view.getRefreshButton().addActionListener(e -> refresh());
        view.getMarkPaidButton().addActionListener(e -> markPaid());
        view.getFilterButton().addActionListener(e -> loadHistory());
        view.getEditButton().addActionListener(e -> editAmount());
        view.getDeleteButton().addActionListener(e -> deleteSettlement());
    }

    @Override
    public void refresh() {
        try {
            loadNamesAndFilter();
            List<MemberBalance> balances = SettlementCalculator.calculateMemberBalances();
            suggestions = SettlementCalculator.generateOptimalSettlements(balances);

            List<Object[]> rows = new ArrayList<>();
            for (SettlementSuggestion s : suggestions) {
                rows.add(new Object[] { s.getPayerName(), s.getReceiverName(), String.format("%.2f", s.getAmount()) });
            }
            view.setSuggestions(rows);
            loadHistory();
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void loadNamesAndFilter() throws SQLException {
        int previouslySelected = view.getFilterIndex() >= 0 && view.getFilterIndex() < filterMemberIds.size()
                ? filterMemberIds.get(view.getFilterIndex()) : -1;

        names = new HashMap<>();
        filterMemberIds.clear();
        filterMemberIds.add(-1);
        List<String> options = new ArrayList<>();
        options.add("All Members");
        int selectIndex = 0;
        for (Member m : memberDAO.getAllMembers()) {
            names.put(m.getMemberId(), m.getName());
            filterMemberIds.add(m.getMemberId());
            options.add(m.getName());
            if (m.getMemberId() == previouslySelected) {
                selectIndex = options.size() - 1;
            }
        }
        view.setFilterOptions(options, selectIndex);
    }

    private void loadHistory() {
        try {
            int idx = view.getFilterIndex();
            int memberId = (idx >= 0 && idx < filterMemberIds.size()) ? filterMemberIds.get(idx) : -1;
            List<Settlement> list = memberId < 0
                    ? settlementDAO.getAllSettlements()
                    : settlementDAO.getSettlementsByMemberId(memberId);

            List<Object[]> rows = new ArrayList<>();
            for (Settlement s : list) {
                rows.add(new Object[] { s.getSettlementId(), s.getSettlementDate(),
                        name(s.getPayerId()), name(s.getReceiverId()), String.format("%.2f", s.getAmount()) });
            }
            view.setHistory(rows);
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private String name(int memberId) {
        return names.getOrDefault(memberId, "Member #" + memberId);
    }

    private void markPaid() {
        int idx = view.getSelectedSuggestionIndex();
        if (idx < 0 || idx >= suggestions.size()) {
            UiUtil.warn(view, "Select a suggested transfer first.");
            return;
        }
        SettlementSuggestion s = suggestions.get(idx);
        String msg = String.format("Record that %s paid %s RM %.2f?", s.getPayerName(), s.getReceiverName(), s.getAmount());
        if (!UiUtil.confirm(view, msg)) return;
        try {
            Settlement record = new Settlement(s.getPayerId(), s.getReceiverId(), s.getAmount(),
                    new java.sql.Date(System.currentTimeMillis()));
            if (settlementDAO.addSettlement(record)) {
                refresh();
            }
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private Settlement findById(int id) throws SQLException {
        for (Settlement s : settlementDAO.getAllSettlements()) {
            if (s.getSettlementId() == id) return s;
        }
        return null;
    }

    private void editAmount() {
        int id = view.getSelectedSettlementId();
        if (id < 0) {
            UiUtil.warn(view, "Select a settlement in the history table first.");
            return;
        }
        try {
            Settlement s = findById(id);
            if (s == null) return;
            String text = view.promptAmount(s.getAmount());
            if (text == null) return;
            BigDecimal amount;
            try {
                amount = new BigDecimal(text).setScale(2, RoundingMode.HALF_UP);
            } catch (NumberFormatException ex) {
                UiUtil.warn(view, "Please enter a valid number.");
                return;
            }
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                UiUtil.warn(view, "Amount must be greater than 0.");
                return;
            }
            s.setAmount(amount);
            if (settlementDAO.updateSettlement(s)) {
                refresh();
            }
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void deleteSettlement() {
        int id = view.getSelectedSettlementId();
        if (id < 0) {
            UiUtil.warn(view, "Select a settlement in the history table first.");
            return;
        }
        if (!UiUtil.confirm(view, "Delete this settlement record? The amount will become payable again.")) return;
        try {
            if (settlementDAO.softDeleteSettlement(id)) {
                refresh();
            }
        } catch (SQLException ex) {
            showDbError(ex);
        }
    }

    private void showDbError(SQLException ex) {
        UiUtil.error(view, "Database error: " + ex.getMessage());
    }
}
