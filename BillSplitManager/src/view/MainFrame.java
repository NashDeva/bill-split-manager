package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;

/** Main window; tab order must match the controller list in MainController. */
public class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private final JTabbedPane tabs = new JTabbedPane();
    private final DashboardPanel dashboardPanel = new DashboardPanel();
    private final MemberPanel memberPanel = new MemberPanel();
    private final ExpensePanel expensePanel = new ExpensePanel();
    private final SettlementPanel settlementPanel = new SettlementPanel();

    public MainFrame() {
        super("Shared Expense & Bill Split Manager");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        tabs.addTab("Dashboard", dashboardPanel);
        tabs.addTab("Members", memberPanel);
        tabs.addTab("Expenses", expensePanel);
        tabs.addTab("Settlements", settlementPanel);
        setLayout(new BorderLayout());
        add(tabs, BorderLayout.CENTER);
        setMinimumSize(new Dimension(900, 600));
        setSize(1000, 680);
        setLocationRelativeTo(null);
    }

    public JTabbedPane getTabbedPane() { return tabs; }
    public DashboardPanel getDashboardPanel() { return dashboardPanel; }
    public MemberPanel getMemberPanel() { return memberPanel; }
    public ExpensePanel getExpensePanel() { return expensePanel; }
    public SettlementPanel getSettlementPanel() { return settlementPanel; }
}