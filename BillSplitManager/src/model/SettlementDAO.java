package model;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SettlementDAO {

    // 1. 查看所有未删除的还款结算记录 (View/Display)
    public List<Settlement> getAllSettlements() throws SQLException {
        List<Settlement> list = new ArrayList<>();
        String sql = "SELECT settlement_id, payer_id, receiver_id, amount, settlement_date, is_deleted " +
                     "FROM settlements WHERE is_deleted = 0 ORDER BY settlement_date DESC, settlement_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    // 2. 搜索/查询结算记录（按参与成员 ID 查询其付款或收款记录）(Search)
    public List<Settlement> getSettlementsByMemberId(int memberId) throws SQLException {
        List<Settlement> list = new ArrayList<>();
        String sql = "SELECT settlement_id, payer_id, receiver_id, amount, settlement_date, is_deleted " +
                     "FROM settlements WHERE is_deleted = 0 AND (payer_id = ? OR receiver_id = ?) " +
                     "ORDER BY settlement_date DESC, settlement_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, memberId);
            stmt.setInt(2, memberId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    // 按日期查询结算记录
    public List<Settlement> getSettlementsByDate(Date date) throws SQLException {
        List<Settlement> list = new ArrayList<>();
        String sql = "SELECT settlement_id, payer_id, receiver_id, amount, settlement_date, is_deleted " +
                     "FROM settlements WHERE is_deleted = 0 AND settlement_date = ? ORDER BY settlement_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, date);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    // 新增还款结算记录
    public boolean addSettlement(Settlement settlement) throws SQLException {
        String sql = "INSERT INTO settlements (payer_id, receiver_id, amount, settlement_date, is_deleted) " +
                     "VALUES (?, ?, ?, ?, 0)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, settlement.getPayerId());
            stmt.setInt(2, settlement.getReceiverId());
            stmt.setBigDecimal(3, settlement.getAmount());
            stmt.setDate(4, settlement.getSettlementDate());
            return stmt.executeUpdate() > 0;
        }
    }

    // 3. 更新还款结算记录 (Update/Edit)
    public boolean updateSettlement(Settlement settlement) throws SQLException {
        String sql = "UPDATE settlements SET payer_id = ?, receiver_id = ?, amount = ?, settlement_date = ? " +
                     "WHERE settlement_id = ? AND is_deleted = 0";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, settlement.getPayerId());
            stmt.setInt(2, settlement.getReceiverId());
            stmt.setBigDecimal(3, settlement.getAmount());
            stmt.setDate(4, settlement.getSettlementDate());
            stmt.setInt(5, settlement.getSettlementId());
            return stmt.executeUpdate() > 0;
        }
    }

    // 4. 软删除还款结算记录 (Soft Delete)
    public boolean softDeleteSettlement(int settlementId) throws SQLException {
        String sql = "UPDATE settlements SET is_deleted = 1 WHERE settlement_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, settlementId);
            return stmt.executeUpdate() > 0;
        }
    }

    private Settlement mapRow(ResultSet rs) throws SQLException {
        BigDecimal amount = rs.getBigDecimal("amount");
        return new Settlement(
                rs.getInt("settlement_id"),
                rs.getInt("payer_id"),
                rs.getInt("receiver_id"),
                amount != null ? amount : BigDecimal.ZERO,
                rs.getDate("settlement_date"),
                rs.getInt("is_deleted")
        );
    }

    public static void main(String[] args) {
        SettlementDAO dao = new SettlementDAO();
        try {
            List<Settlement> settlements = dao.getAllSettlements();
            System.out.println("Total active settlements: " + settlements.size());
            for (Settlement s : settlements) {
                System.out.println(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}