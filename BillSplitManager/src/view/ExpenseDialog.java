package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import model.Expense;
import model.Member;
import util.SplitCalculator;

/**
 * Add / Edit expense form including the split table.
 * Equal mode: shares are calculated automatically with SplitCalculator.
 * Custom mode: user types each share; the "remaining" label updates live.
 */
public class ExpenseDialog extends JDialog {
    private static final long serialVersionUID = 1L;
    private static final String[] CATEGORIES =
            { "Meals", "Trips", "Groceries", "Utilities", "Rent", "Entertainment", "Others" };

    private final List<Member> members;

    private final JTextField titleField = new JTextField(20);
    private final JComboBox<String> categoryBox = new JComboBox<>(CATEGORIES);
    private final JTextField amountField = new JTextField(10);
    private final JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());
    private final JComboBox<Member> paidByBox = new JComboBox<>();
    private final JRadioButton equalRadio = new JRadioButton("Split equally", true);
    private final JRadioButton customRadio = new JRadioButton("Custom amounts");
    private final JLabel remainingLabel = new JLabel(" ");
    private final DefaultTableModel splitModel;
    private final JTable splitTable;

    private boolean updating = false;
    private boolean confirmed = false;

    // results (valid only when confirmed == true)
    private String resultTitle;
    private String resultCategory;
    private BigDecimal resultAmount;
    private java.sql.Date resultDate;
    private int resultPaidBy;
    private final Map<Integer, BigDecimal> resultShares = new LinkedHashMap<>();

    /**
     * @param existing       expense to edit, or null for a new expense
     * @param existingShares memberId -> share for the expense being edited, or null
     */
    public ExpenseDialog(java.awt.Window owner, List<Member> members, Expense existing,
                         Map<Integer, BigDecimal> existingShares) {
        super(owner, existing == null ? "Add Expense" : "Edit Expense", ModalityType.APPLICATION_MODAL);
        this.members = members;

        categoryBox.setEditable(true);
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));
        for (Member m : members) {
            paidByBox.addItem(m);
        }
        paidByBox.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                if (value instanceof Member) {
                    setText(((Member) value).getName());
                }
                return this;
            }
        });

        splitModel = new DefaultTableModel(new String[] { "Include", "Member", "Share (RM)" }, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public Class<?> getColumnClass(int c) {
                return c == 0 ? Boolean.class : String.class;
            }

            @Override
            public boolean isCellEditable(int row, int c) {
                if (c == 0) return true;
                return c == 2 && customRadio.isSelected() && Boolean.TRUE.equals(getValueAt(row, 0));
            }
        };
        splitTable = new JTable(splitModel);
        splitTable.setRowHeight(26);
        UiUtil.styleHeader(splitTable);
        splitTable.getColumnModel().getColumn(0).setMaxWidth(70);
        UiUtil.alignRight(splitTable, 2);
        for (Member m : members) {
            splitModel.addRow(new Object[] { Boolean.TRUE, m.getName(), "0.00" });
        }

        buildLayout();
        attachListeners();

        if (existing != null) {
            populate(existing, existingShares);
        } else {
            recalculateEqual();
        }

        setSize(580, 620);
        setLocationRelativeTo(owner);
    }

    private void buildLayout() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, c, 0, "Title *", titleField);
        addRow(form, c, 1, "Category *", categoryBox);
        addRow(form, c, 2, "Total Amount (RM) *", amountField);
        addRow(form, c, 3, "Date *", dateSpinner);
        addRow(form, c, 4, "Paid By *", paidByBox);

        ButtonGroup group = new ButtonGroup();
        group.add(equalRadio);
        group.add(customRadio);
        JPanel modePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        modePanel.add(equalRadio);
        modePanel.add(customRadio);
        addRow(form, c, 5, "Split Mode", modePanel);

        JPanel center = new JPanel(new BorderLayout(0, 6));
        center.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        center.add(UiUtil.sectionLabel("Who shares this expense?"), BorderLayout.NORTH);
        center.add(new JScrollPane(splitTable), BorderLayout.CENTER);
        center.add(remainingLabel, BorderLayout.SOUTH);

        JButton save = UiUtil.button("Save", UiUtil.SUCCESS);
        JButton cancel = UiUtil.button("Cancel", UiUtil.NEUTRAL);
        save.addActionListener(e -> onSave());
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttons.add(save);
        buttons.add(cancel);

        setLayout(new BorderLayout());
        add(form, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(save);
    }

    private void addRow(JPanel p, GridBagConstraints c, int row, String label, Component field) {
        c.gridy = row;
        c.gridx = 0; c.weightx = 0;
        p.add(new JLabel(label), c);
        c.gridx = 1; c.weightx = 1;
        p.add(field, c);
    }

    private void attachListeners() {
        amountField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { onAmountChanged(); }
            @Override public void removeUpdate(DocumentEvent e) { onAmountChanged(); }
            @Override public void changedUpdate(DocumentEvent e) { onAmountChanged(); }
        });
        equalRadio.addActionListener(e -> { recalculateEqual(); splitTable.repaint(); });
        customRadio.addActionListener(e -> { updateRemaining(); splitTable.repaint(); });

        splitModel.addTableModelListener(e -> {
            if (updating) return;
            int row = e.getFirstRow();
            int col = e.getColumn();
            if (row < 0) return;
            if (col == 0) {
                if (equalRadio.isSelected()) {
                    recalculateEqual();
                } else if (!Boolean.TRUE.equals(splitModel.getValueAt(row, 0))) {
                    setShare(row, "0.00");
                    updateRemaining();
                }
            } else if (col == 2) {
                updateRemaining();
            }
        });
    }

    private void onAmountChanged() {
        if (equalRadio.isSelected()) {
            recalculateEqual();
        } else {
            updateRemaining();
        }
    }

    private void populate(Expense e, Map<Integer, BigDecimal> shares) {
        titleField.setText(e.getTitle());
        categoryBox.setSelectedItem(e.getCategory());
        customRadio.setSelected(true);
        amountField.setText(e.getTotalAmount().toPlainString());
        if (e.getExpenseDate() != null) {
            dateSpinner.setValue(new java.util.Date(e.getExpenseDate().getTime()));
        }
        for (int i = 0; i < members.size(); i++) {
            if (members.get(i).getMemberId() == e.getPaidBy()) {
                paidByBox.setSelectedIndex(i);
            }
        }
        updating = true;
        for (int i = 0; i < members.size(); i++) {
            BigDecimal share = shares == null ? null : shares.get(members.get(i).getMemberId());
            splitModel.setValueAt(share != null, i, 0);
            splitModel.setValueAt(share == null ? "0.00" : share.toPlainString(), i, 2);
        }
        updating = false;
        updateRemaining();
    }

    // ---- calculations (delegated to SplitCalculator) ----
    private void recalculateEqual() {
        BigDecimal amount = parseMoney(amountField.getText());
        List<Integer> included = includedRows();
        updating = true;
        for (int i = 0; i < splitModel.getRowCount(); i++) {
            setShare(i, "0.00");
        }
        if (amount != null && !included.isEmpty()) {
            List<BigDecimal> shares = SplitCalculator.calculateEqualSplit(amount, included.size());
            for (int k = 0; k < included.size(); k++) {
                setShare(included.get(k), shares.get(k).toPlainString());
            }
        }
        updating = false;
        updateRemaining();
    }

    private void updateRemaining() {
        BigDecimal amount = parseMoney(amountField.getText());
        if (amount == null) {
            remainingLabel.setForeground(Color.GRAY);
            remainingLabel.setText("Enter a valid total amount to see the split.");
            return;
        }
        List<BigDecimal> shares = new ArrayList<>();
        for (int row : includedRows()) {
            BigDecimal s = parseMoney(String.valueOf(splitModel.getValueAt(row, 2)));
            if (s != null) shares.add(s);
        }
        BigDecimal remaining = SplitCalculator.getRemainingUnassigned(amount, shares);
        boolean ok = remaining.compareTo(BigDecimal.ZERO) == 0;
        remainingLabel.setForeground(ok ? UiUtil.SUCCESS : UiUtil.DANGER);
        remainingLabel.setText(ok ? "Fully assigned." : "Remaining to assign: RM " + remaining.toPlainString());
    }

    private void setShare(int row, String value) {
        boolean prev = updating;
        updating = true;
        splitModel.setValueAt(value, row, 2);
        updating = prev;
    }

    private List<Integer> includedRows() {
        List<Integer> rows = new ArrayList<>();
        for (int i = 0; i < splitModel.getRowCount(); i++) {
            if (Boolean.TRUE.equals(splitModel.getValueAt(i, 0))) rows.add(i);
        }
        return rows;
    }

    private static BigDecimal parseMoney(String text) {
        try {
            return new BigDecimal(text.trim()).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException | NullPointerException ex) {
            return null;
        }
    }

    // ---- save ----
    private void onSave() {
        if (splitTable.isEditing()) {
            splitTable.getCellEditor().stopCellEditing();
        }
        String title = titleField.getText().trim();
        Object cat = categoryBox.getEditor().getItem();
        String category = cat == null ? "" : cat.toString().trim();
        BigDecimal amount = parseMoney(amountField.getText());

        if (title.isEmpty()) { UiUtil.warn(this, "Please enter a title."); return; }
        if (category.isEmpty()) { UiUtil.warn(this, "Please enter a category."); return; }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            UiUtil.warn(this, "Total amount must be a number greater than 0.");
            return;
        }
        if (paidByBox.getSelectedItem() == null) { UiUtil.warn(this, "Please choose who paid."); return; }

        List<Integer> rows = includedRows();
        if (rows.isEmpty()) { UiUtil.warn(this, "Select at least one member to share this expense."); return; }

        List<BigDecimal> shares = new ArrayList<>();
        for (int row : rows) {
            BigDecimal s = parseMoney(String.valueOf(splitModel.getValueAt(row, 2)));
            if (s == null) {
                UiUtil.warn(this, "Invalid share amount for " + splitModel.getValueAt(row, 1) + ".");
                return;
            }
            shares.add(s);
        }
        if (!SplitCalculator.isCustomSplitValid(amount, shares)) {
            BigDecimal remaining = SplitCalculator.getRemainingUnassigned(amount, shares);
            UiUtil.warn(this, "The shares must add up to the total amount.\nRemaining: RM " + remaining.toPlainString());
            return;
        }

        resultTitle = title;
        resultCategory = category;
        resultAmount = amount;
        resultDate = new java.sql.Date(((java.util.Date) dateSpinner.getValue()).getTime());
        resultPaidBy = ((Member) paidByBox.getSelectedItem()).getMemberId();
        resultShares.clear();
        for (int k = 0; k < rows.size(); k++) {
            resultShares.put(members.get(rows.get(k)).getMemberId(), shares.get(k));
        }
        confirmed = true;
        dispose();
    }

    public boolean isConfirmed() { return confirmed; }
    public String getTitleText() { return resultTitle; }
    public String getCategory() { return resultCategory; }
    public BigDecimal getAmount() { return resultAmount; }
    public java.sql.Date getExpenseDate() { return resultDate; }
    public int getPaidBy() { return resultPaidBy; }
    public Map<Integer, BigDecimal> getShares() { return resultShares; }
}