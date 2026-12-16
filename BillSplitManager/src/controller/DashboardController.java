package controller;

import java.awt.Desktop;
import java.io.File;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Expense;
import model.ExpenseDAO;
import model.MemberDAO;
import util.PdfReportExporter;
import util.SettlementCalculator;
import util.SettlementCalculator.MemberBalance;
import view.DashboardPanel;
import view.UiUtil;

public class DashboardController implements Refreshable {

    private final DashboardPanel view;
    private final MemberDAO memberDAO = new MemberDAO();
    private final ExpenseDAO expenseDAO = new ExpenseDAO();

    public DashboardController(DashboardPanel view) {
        this.view = view;
        view.getRefreshButton().addActionListener(e -> refresh());
        view.getExportButton().addActionListener(e -> exportPdf());
        refresh();
    }

    @Override
    public void refresh() {
        try {
            int memberCount = memberDAO.getAllMembers().size();
            List<Expense> expenses = expenseDAO.getAllExpenses();
            BigDecimal total = BigDecimal.ZERO;
            for (Expense e : expenses) {
                total = total.add(e.getTotalAmount());
            }

            List<MemberBalance> balances = SettlementCalculator.calculateMemberBalances();
            BigDecimal outstanding = BigDecimal.ZERO;
            List<Object[]> rows = new ArrayList<>();
            for (MemberBalance mb : balances) {
                BigDecimal net = mb.getNetBalance();
                String status = net.signum() > 0 ? "To Receive" : net.signum() < 0 ? "To Pay" : "Settled";
                if (net.signum() > 0) {
                    outstanding = outstanding.add(net);
                }
                rows.add(new Object[] { mb.getMemberName(), String.format("%.2f", mb.getTotalPaid()),
                        String.format("%.2f", mb.getTotalShare()), String.format("%+.2f", net), status });
            }

            view.setSummary(String.valueOf(memberCount), String.valueOf(expenses.size()),
                    String.format("RM %.2f", total), String.format("RM %.2f", outstanding));
            view.setBalances(rows);
        } catch (SQLException ex) {
            UiUtil.error(view, "Database error: " + ex.getMessage());
        }
    }

    private void exportPdf() {
        String path = view.chooseSavePath();
        if (path == null) return;
        try {
            String saved = PdfReportExporter.exportSettlementReport(path);
            if (UiUtil.confirm(view, "Report saved to:\n" + saved + "\n\nOpen it now?")) {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(new File(saved));
                }
            }
        } catch (Exception ex) {
            UiUtil.error(view, "Could not create the PDF report:\n" + ex.getMessage());
        }
    }
}
