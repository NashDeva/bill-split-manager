package model;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ExpenseSplitDAO {

    // 1. 查看所有未删除的分摊记录 (View/Display)
    public List<ExpenseSplit> getAllExpenseSplits() throws SQLException {
        List<ExpenseSplit> list = new ArrayList<>();
        String sql = "SELECT split_id, expense_id, member_id, share_amount, is_deleted " +
                     "FROM expense_splits WHERE is_deleted = 0 ORDER BY split_id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    // 2. 搜索/查询分摊记录（按 expense_id 查询某笔账单的所有分摊）(Search)
    public List<ExpenseSplit> getSplitsByExpenseId(int expenseId) throws SQLException {
        List<ExpenseSplit> list = new ArrayList<>();
        String sql = "SELECT split_id, expense_id, member_id, share_amount, is_deleted " +
                     "FROM expense_splits WHERE expense_id = ? AND is_deleted = 0 ORDER BY split_id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, expenseId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    // 按 member_id 查询某成员的分摊记录
    public List<ExpenseSplit> getSplitsByMemberId(int memberId) throws SQLException {
        List<ExpenseSplit> list = new ArrayList<>();
        String sql = "SELECT split_id, expense_id, member_id, share_amount, is_deleted " +
                     "FROM expense_splits WHERE member_id = ? AND is_deleted = 0 ORDER BY split_id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, memberId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    // 新增分摊记录
    public boolean addExpenseSplit(ExpenseSplit split) throws SQLException {
        String sql = "INSERT INTO expense_splits (expense_id, member_id, share_amount, is_deleted) VALUES (?, ?, ?, 0)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, split.getExpenseId());
            stmt.setInt(2, split.getMemberId());
            stmt.setBigDecimal(3, split.getShareAmount());
            return stmt.executeUpdate() > 0;
        }
    }

    // 3. 更新分摊金额 (Update/Edit)
    public boolean updateExpenseSplit(ExpenseSplit split) throws SQLException {
        String sql = "UPDATE expense_splits SET expense_id = ?, member_id = ?, share_amount = ? " +
                     "WHERE split_id = ? AND is_deleted = 0";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, split.getExpenseId());
            stmt.setInt(2, split.getMemberId());
            stmt.setBigDecimal(3, split.getShareAmount());
            stmt.setInt(4, split.getSplitId());
            return stmt.executeUpdate() > 0;
        }
    }

    // 4. 软删除单条分摊记录 (Soft Delete)
    public boolean softDeleteSplit(int splitId) throws SQLException {
        String sql = "UPDATE expense_splits SET is_deleted = 1 WHERE split_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, splitId);
            return stmt.executeUpdate() > 0;
        }
    }

    // 软删除某笔账单下的所有分摊记录
    public boolean softDeleteSplitsByExpenseId(int expenseId) throws SQLException {
        String sql = "UPDATE expense_splits SET is_deleted = 1 WHERE expense_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, expenseId);
            return stmt.executeUpdate() > 0;
        }
    }

    private ExpenseSplit mapRow(ResultSet rs) throws SQLException {
        BigDecimal amount = rs.getBigDecimal("share_amount");
        return new ExpenseSplit(
                rs.getInt("split_id"),
                rs.getInt("expense_id"),
                rs.getInt("member_id"),
                amount != null ? amount : BigDecimal.ZERO,
                rs.getInt("is_deleted")
        );
    }

    public static void main(String[] args) {
        ExpenseSplitDAO dao = new ExpenseSplitDAO();
        try {
            List<ExpenseSplit> splits = dao.getAllExpenseSplits();
            System.out.println("Total active splits: " + splits.size());
            for (ExpenseSplit s : splits) {
                System.out.println(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}