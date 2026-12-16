package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO {

    // 1. 查看所有未删除的成员 (View/Display)
    public List<Member> getAllMembers() throws SQLException {
        List<Member> list = new ArrayList<>();
        String sql = "SELECT member_id, name, phone, is_deleted FROM members WHERE is_deleted = 0 ORDER BY member_id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    // 按 ID 查询单个成员
    public Member getMemberById(int memberId) throws SQLException {
        String sql = "SELECT member_id, name, phone, is_deleted FROM members WHERE member_id = ? AND is_deleted = 0";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, memberId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    // 2. 搜索成员（按姓名或电话模糊搜索）(Search)
    public List<Member> searchMembers(String keyword) throws SQLException {
        List<Member> list = new ArrayList<>();
        String sql = "SELECT member_id, name, phone, is_deleted FROM members " +
                     "WHERE is_deleted = 0 AND (name LIKE ? OR phone LIKE ?) ORDER BY member_id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword.trim() + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    // 新增成员
    public boolean addMember(Member member) throws SQLException {
        String sql = "INSERT INTO members (name, phone, is_deleted) VALUES (?, ?, 0)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, member.getName());
            stmt.setString(2, member.getPhone());
            return stmt.executeUpdate() > 0;
        }
    }

    // 3. 更新成员资料 (Update/Edit)
    public boolean updateMember(Member member) throws SQLException {
        String sql = "UPDATE members SET name = ?, phone = ? WHERE member_id = ? AND is_deleted = 0";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, member.getName());
            stmt.setString(2, member.getPhone());
            stmt.setInt(3, member.getMemberId());
            return stmt.executeUpdate() > 0;
        }
    }

    // 4. 软删除成员 (Soft Delete)
    public boolean softDeleteMember(int memberId) throws SQLException {
        String sql = "UPDATE members SET is_deleted = 1 WHERE member_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, memberId);
            return stmt.executeUpdate() > 0;
        }
    }

    private Member mapRow(ResultSet rs) throws SQLException {
        return new Member(
                rs.getInt("member_id"),
                rs.getString("name"),
                rs.getString("phone"),
                rs.getInt("is_deleted")
        );
    }

    // 本地快速测试用
    public static void main(String[] args) {
        MemberDAO dao = new MemberDAO();
        try {
            List<Member> members = dao.getAllMembers();
            System.out.println("Total active members: " + members.size());
            for (Member m : members) {
                System.out.println(m);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}