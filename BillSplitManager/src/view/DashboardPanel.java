package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** DashboardPanel: summary cards, member balance table, and PDF export. */
public class DashboardPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final JLabel membersValue = new JLabel("0");
    private final JLabel expensesValue = new JLabel("0");
    private final JLabel totalValue = new JLabel("RM 0.00");
    private final JLabel outstandingValue = new JLabel("RM 0.00");

    private final DefaultTableModel balanceModel = UiUtil.readOnlyModel(
            "Member", "Total Paid (RM)", "Total Share (RM)", "Net Balance (RM)", "Status");
    private final JTable balanceTable = UiUtil.createTable(balanceModel);

    private final JButton refreshButton = UiUtil.button("Refresh", UiUtil.NEUTRAL);
    private final JButton exportButton = UiUtil.button("Export PDF Report", UiUtil.PRIMARY);

    public DashboardPanel() {
        setLayout(new BorderLayout(10, 12));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setBackground(UiUtil.BACKGROUND);

        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 0));
        cards.setOpaque(false);
        cards.add(card("Active Members", membersValue));
        cards.add(card("Expenses Recorded", expensesValue));
        cards.add(card("Total Group Spending", totalValue));
        cards.add(card("Outstanding To Settle", outstandingValue));
        add(cards, BorderLayout.NORTH);

        UiUtil.alignRight(balanceTable, 1, 2, 3);
        balanceTable.getColumnModel().getColumn(4).setCellRenderer(new StatusRenderer());
        JPanel center = new JPanel(new BorderLayout(0, 6));
        center.setOpaque(false);
        center.add(UiUtil.sectionLabel("Member Net Balances"), BorderLayout.NORTH);
        center.add(new JScrollPane(balanceTable), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(refreshButton);
        buttons.add(exportButton);
        add(buttons, BorderLayout.SOUTH);
    }

    private JPanel card(String title, JLabel value) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 4));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 220, 230)),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        JLabel t = new JLabel(title);
        t.setForeground(UiUtil.NEUTRAL);
        value.setFont(value.getFont().deriveFont(Font.BOLD, 20f));
        value.setForeground(UiUtil.PRIMARY);
        p.add(t);
        p.add(value);
        return p;
    }

    public void setSummary(String members, String expenses, String total, String outstanding) {
        membersValue.setText(members);
        expensesValue.setText(expenses);
        totalValue.setText(total);
        outstandingValue.setText(outstanding);
    }

    public void setBalances(List<Object[]> rows) { UiUtil.fill(balanceModel, rows); }

    /** Opens a save dialog and returns the chosen .pdf path, or null if cancelled. */
    public String chooseSavePath() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save PDF Report");
        chooser.setFileFilter(new FileNameExtensionFilter("PDF files (*.pdf)", "pdf"));
        chooser.setSelectedFile(new File("BillSplit_Summary_Report.pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        String path = chooser.getSelectedFile().getAbsolutePath();
        return path.toLowerCase().endsWith(".pdf") ? path : path + ".pdf";
    }

    public JButton getRefreshButton() { return refreshButton; }
    public JButton getExportButton() { return exportButton; }

    /** Colours the Status column: green = to receive, red = to pay. */
    private static class StatusRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int col) {
            super.getTableCellRendererComponent(table, value, selected, focus, row, col);
            setHorizontalAlignment(SwingConstants.CENTER);
            if (!selected) {
                String s = String.valueOf(value);
                setForeground("To Receive".equals(s) ? UiUtil.SUCCESS : "To Pay".equals(s) ? UiUtil.DANGER : Color.DARK_GRAY);
            }
            return this;
        }
    }
}
