package util;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.DBConnection;

public class SettlementCalculator {

    // Represents each member's payment, share, and net balance summary
    public static class MemberBalance {
        private int memberId;
        private String memberName;
        private BigDecimal totalPaid;
        private BigDecimal totalShare;
        private BigDecimal netBalance; // Positive = to receive; Negative = to pay

        public MemberBalance(int memberId, String memberName) {
            this.memberId = memberId;
            this.memberName = memberName;
            this.totalPaid = BigDecimal.ZERO;
            this.totalShare = BigDecimal.ZERO;
            this.netBalance = BigDecimal.ZERO;
        }

        public int getMemberId() { return memberId; }
        public String getMemberName() { return memberName; }
        public BigDecimal getTotalPaid() { return totalPaid; }
        public BigDecimal getTotalShare() { return totalShare; }
        public BigDecimal getNetBalance() { return netBalance; }
    }

    // Represents a simplified transfer recommendation (payer -> receiver -> amount)
    public static class SettlementSuggestion {
        private int payerId;
        private String payerName;
        private int receiverId;
        private String receiverName;
        private BigDecimal amount;

        public SettlementSuggestion(int payerId, String payerName, int receiverId, String receiverName, BigDecimal amount) {
            this.payerId = payerId;
            this.payerName = payerName;
            this.receiverId = receiverId;
            this.receiverName = receiverName;
            this.amount = amount;
        }

        public int getPayerId() { return payerId; }
        public String getPayerName() { return payerName; }
        public int getReceiverId() { return receiverId; }
        public String getReceiverName() { return receiverName; }
        public BigDecimal getAmount() { return amount; }

        @Override
        public String toString() {
            return payerName + " pays " + receiverName + " : RM " + String.format("%.2f", amount);
        }
    }

    /**
     * Retrieves active records (is_deleted = 0) from members, expenses, expense_splits,
     * and settlements to compute each member's current net balance.
     */
    public static List<MemberBalance> calculateMemberBalances() throws SQLException {
        Map<Integer, MemberBalance> balanceMap = new LinkedHashMap<>();

        try (Connection conn = DBConnection.getConnection()) {
            // 1. Load all active members
            String memberSql = "SELECT member_id, name FROM members WHERE is_deleted = 0 ORDER BY member_id";
            try (PreparedStatement ps = conn.prepareStatement(memberSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("member_id");
                    String name = rs.getString("name");
                    balanceMap.put(id, new MemberBalance(id, name));
                }
            }

            // 2. Sum total expenses paid by each member
            String paidSql = "SELECT paid_by, COALESCE(SUM(total_amount), 0) AS paid_sum " +
                             "FROM expenses WHERE is_deleted = 0 GROUP BY paid_by";
            try (PreparedStatement ps = conn.prepareStatement(paidSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MemberBalance mb = balanceMap.get(rs.getInt("paid_by"));
                    if (mb != null) {
                        mb.totalPaid = rs.getBigDecimal("paid_sum");
                    }
                }
            }

            // 3. Sum total expense shares assigned to each member
            String shareSql = "SELECT es.member_id, COALESCE(SUM(es.share_amount), 0) AS share_sum " +
                              "FROM expense_splits es " +
                              "JOIN expenses e ON es.expense_id = e.expense_id " +
                              "WHERE es.is_deleted = 0 AND e.is_deleted = 0 " +
                              "GROUP BY es.member_id";
            try (PreparedStatement ps = conn.prepareStatement(shareSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MemberBalance mb = balanceMap.get(rs.getInt("member_id"));
                    if (mb != null) {
                        mb.totalShare = rs.getBigDecimal("share_sum");
                    }
                }
            }

            // Base net balance = Total Paid - Total Share
            for (MemberBalance mb : balanceMap.values()) {
                mb.netBalance = mb.totalPaid.subtract(mb.totalShare);
            }

            // 4. Adjust balances with completed settlement records
            String settleSql = "SELECT payer_id, receiver_id, amount FROM settlements WHERE is_deleted = 0";
            try (PreparedStatement ps = conn.prepareStatement(settleSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int payerId = rs.getInt("payer_id");
                    int receiverId = rs.getInt("receiver_id");
                    BigDecimal amt = rs.getBigDecimal("amount");

                    if (balanceMap.containsKey(payerId)) {
                        MemberBalance payer = balanceMap.get(payerId);
                        payer.netBalance = payer.netBalance.add(amt);
                    }
                    if (balanceMap.containsKey(receiverId)) {
                        MemberBalance receiver = balanceMap.get(receiverId);
                        receiver.netBalance = receiver.netBalance.subtract(amt);
                    }
                }
            }
        }

        return new ArrayList<>(balanceMap.values());
    }

    /**
     * Simplifies debts using a greedy two-pointer algorithm to match debtors
     * and creditors, minimizing the total number of settlement transactions.
     */
    public static List<SettlementSuggestion> generateOptimalSettlements(List<MemberBalance> balances) {
        List<SettlementSuggestion> suggestions = new ArrayList<>();

        List<MemberBalance> debtors = new ArrayList<>();
        List<BigDecimal> debtAmounts = new ArrayList<>();

        List<MemberBalance> creditors = new ArrayList<>();
        List<BigDecimal> creditAmounts = new ArrayList<>();

        for (MemberBalance mb : balances) {
            if (mb.getNetBalance().compareTo(BigDecimal.ZERO) < 0) {
                debtors.add(mb);
                debtAmounts.add(mb.getNetBalance().abs());
            } else if (mb.getNetBalance().compareTo(BigDecimal.ZERO) > 0) {
                creditors.add(mb);
                creditAmounts.add(mb.getNetBalance());
            }
        }

        int i = 0;
        int j = 0;
        while (i < debtors.size() && j < creditors.size()) {
            BigDecimal debt = debtAmounts.get(i);
            BigDecimal credit = creditAmounts.get(j);
            BigDecimal transfer = debt.min(credit);

            if (transfer.compareTo(BigDecimal.ZERO) > 0) {
                suggestions.add(new SettlementSuggestion(
                        debtors.get(i).getMemberId(),
                        debtors.get(i).getMemberName(),
                        creditors.get(j).getMemberId(),
                        creditors.get(j).getMemberName(),
                        transfer
                ));
            }

            debtAmounts.set(i, debt.subtract(transfer));
            creditAmounts.set(j, credit.subtract(transfer));

            if (debtAmounts.get(i).compareTo(BigDecimal.ZERO) == 0) {
                i++;
            }
            if (creditAmounts.get(j).compareTo(BigDecimal.ZERO) == 0) {
                j++;
            }
        }

        return suggestions;
    }

    // Main method for standalone testing
    public static void main(String[] args) {
        try {
            List<MemberBalance> balances = calculateMemberBalances();
            System.out.println("=== Member Net Balances ===");
            for (MemberBalance mb : balances) {
                System.out.printf("%s | Paid: RM %.2f | Share: RM %.2f | Net: RM %.2f%n",
                        mb.getMemberName(), mb.getTotalPaid(), mb.getTotalShare(), mb.getNetBalance());
            }

            System.out.println("\n=== Suggested Optimal Settlements ===");
            List<SettlementSuggestion> plan = generateOptimalSettlements(balances);
            if (plan.isEmpty()) {
                System.out.println("All expenses are settled!");
            } else {
                for (SettlementSuggestion s : plan) {
                    System.out.println(s);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}