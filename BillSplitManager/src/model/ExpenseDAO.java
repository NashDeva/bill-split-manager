package model;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ExpenseDAO {

    public int addExpense(String title, String category, BigDecimal totalAmount,
                          int paidBy, Date expenseDate) throws SQLException {
        String sql = "INSERT INTO expenses (title, category, total_amount, paid_by, expense_date, is_deleted) " +
                     "VALUES (?, ?, ?, ?, ?, 0)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, title);
            pstmt.setString(2, category);
            pstmt.setBigDecimal(3, totalAmount);
            pstmt.setInt(4, paidBy);
            pstmt.setDate(5, expenseDate);
            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public List<Expense> getAllExpenses() throws SQLException {
        List<Expense> list = new ArrayList<>();
        String sql = "SELECT e.*, m.name AS paid_by_name " +
                     "FROM expenses e " +
                     "JOIN members m ON e.paid_by = m.member_id " +
                     "WHERE e.is_deleted = 0 " +
                     "ORDER BY e.expense_date DESC, e.expense_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Expense> searchExpenses(String keyword) throws SQLException {
        List<Expense> list = new ArrayList<>();
        String sql = "SELECT e.*, m.name AS paid_by_name " +
                     "FROM expenses e " +
                     "JOIN members m ON e.paid_by = m.member_id " +
                     "WHERE e.is_deleted = 0 AND (e.title LIKE ? OR e.category LIKE ?) " +
                     "ORDER BY e.expense_date DESC, e.expense_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword.trim() + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean updateExpense(int expenseId, String title, String category,
                                 BigDecimal totalAmount, int paidBy, Date expenseDate) throws SQLException {
        String sql = "UPDATE expenses SET title = ?, category = ?, total_amount = ?, " +
                     "paid_by = ?, expense_date = ? WHERE expense_id = ? AND is_deleted = 0";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, title);
            pstmt.setString(2, category);
            pstmt.setBigDecimal(3, totalAmount);
            pstmt.setInt(4, paidBy);
            pstmt.setDate(5, expenseDate);
            pstmt.setInt(6, expenseId);
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean softDeleteExpense(int expenseId) throws SQLException {
        String sql = "UPDATE expenses SET is_deleted = 1 WHERE expense_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, expenseId);
            return pstmt.executeUpdate() > 0;
        }
    }

    private Expense mapRow(ResultSet rs) throws SQLException {
        return new Expense(
            rs.getInt("expense_id"),
            rs.getString("title"),
            rs.getString("category"),
            rs.getBigDecimal("total_amount"),
            rs.getInt("paid_by"),
            rs.getString("paid_by_name"),
            rs.getDate("expense_date"),
            rs.getInt("is_deleted")
        );
    }

    public static void main(String[] args) {
        ExpenseDAO dao = new ExpenseDAO();
        try {
            List<Expense> expenses = dao.getAllExpenses();
            System.out.println("Total expenses: " + expenses.size());
            for (Expense e : expenses) {
                System.out.println(e.getExpenseId() + " | " + e.getTitle() + " | " +
                                   e.getCategory() + " | RM " + e.getTotalAmount() +
                                   " | Paid by: " + e.getPaidByName());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}