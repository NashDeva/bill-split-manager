package controller;

import java.util.ArrayList;
import java.util.List;
import view.MainFrame;

/** Builds the window, creates one controller per screen, and refreshes a screen when its tab opens. */
public class MainController {

    private final MainFrame frame = new MainFrame();
    private final List<Refreshable> controllers = new ArrayList<>(); // same order as the tabs

    public MainController() {
        controllers.add(new DashboardController(frame.getDashboardPanel()));
        controllers.add(new MemberController(frame.getMemberPanel()));
        controllers.add(new ExpenseController(frame.getExpensePanel()));
        controllers.add(new SettlementController(frame.getSettlementPanel()));

        frame.getTabbedPane().addChangeListener(e -> {
            int i = frame.getTabbedPane().getSelectedIndex();
            if (i >= 0 && i < controllers.size()) {
                controllers.get(i).refresh();
            }
        });
    }

    public void start() {
        frame.setVisible(true);
    }
}
