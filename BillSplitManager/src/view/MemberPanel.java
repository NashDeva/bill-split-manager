package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.Member;

/** Members screen: search, table, add / update / soft delete form. */
public class MemberPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final JTextField searchField = new JTextField(20);
    private final JButton searchButton = UiUtil.button("Search", UiUtil.PRIMARY);
    private final JButton showAllButton = UiUtil.button("Show All", UiUtil.NEUTRAL);

    private final DefaultTableModel tableModel = UiUtil.readOnlyModel("ID", "Name", "Phone");
    private final JTable table = UiUtil.createTable(tableModel);

    private final JTextField nameField = new JTextField(18);
    private final JTextField phoneField = new JTextField(14);
    private final JButton addButton = UiUtil.button("Add", UiUtil.SUCCESS);
    private final JButton updateButton = UiUtil.button("Update", UiUtil.PRIMARY);
    private final JButton deleteButton = UiUtil.button("Delete", UiUtil.DANGER);
    private final JButton clearButton = UiUtil.button("Clear", UiUtil.NEUTRAL);

    public MemberPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setBackground(UiUtil.BACKGROUND);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.setOpaque(false);
        top.add(new JLabel("Search name / phone:"));
        top.add(searchField);
        top.add(searchButton);
        top.add(showAllButton);
        add(top, BorderLayout.NORTH);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Member Details"));
        form.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 6, 5, 6);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0; c.gridy = 0; form.add(new JLabel("Name *"), c);
        c.gridx = 1; form.add(nameField, c);
        c.gridx = 2; form.add(new JLabel("Phone"), c);
        c.gridx = 3; form.add(phoneField, c);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);
        c.gridx = 0; c.gridy = 1; c.gridwidth = 4;
        form.add(buttons, c);
        add(form, BorderLayout.SOUTH);
    }

    // ---- data in / out ----
    public void setMembers(List<Member> members) {
        List<Object[]> rows = new ArrayList<>();
        for (Member m : members) {
            rows.add(new Object[] { m.getMemberId(), m.getName(), m.getPhone() == null ? "" : m.getPhone() });
        }
        UiUtil.fill(tableModel, rows);
    }

    public int getSelectedMemberId() {
        int row = UiUtil.selectedModelRow(table);
        return row < 0 ? -1 : Integer.parseInt(tableModel.getValueAt(row, 0).toString());
    }

    public String getSearchText() { return searchField.getText().trim(); }
    public void clearSearch() { searchField.setText(""); }
    public String getNameText() { return nameField.getText().trim(); }
    public String getPhoneText() { return phoneField.getText().trim(); }

    public void fillFormFromSelection() {
        int row = UiUtil.selectedModelRow(table);
        if (row >= 0) {
            nameField.setText(tableModel.getValueAt(row, 1).toString());
            phoneField.setText(tableModel.getValueAt(row, 2).toString());
        }
    }

    public void clearForm() {
        nameField.setText("");
        phoneField.setText("");
        table.clearSelection();
    }

    // ---- components exposed for the controller ----
    public JTable getTable() { return table; }
    public JButton getSearchButton() { return searchButton; }
    public JButton getShowAllButton() { return showAllButton; }
    public JButton getAddButton() { return addButton; }
    public JButton getUpdateButton() { return updateButton; }
    public JButton getDeleteButton() { return deleteButton; }
    public JButton getClearButton() { return clearButton; }
    public JTextField getSearchField() { return searchField; }
}
