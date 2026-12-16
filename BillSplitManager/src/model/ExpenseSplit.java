package model;

import java.math.BigDecimal;

public class ExpenseSplit {
    private int splitId;
    private int expenseId;
    private int memberId;
    private BigDecimal shareAmount;
    private int isDeleted;

    public ExpenseSplit() {
    }

    public ExpenseSplit(int splitId, int expenseId, int memberId, BigDecimal shareAmount, int isDeleted) {
        this.splitId = splitId;
        this.expenseId = expenseId;
        this.memberId = memberId;
        this.shareAmount = shareAmount;
        this.isDeleted = isDeleted;
    }

    public ExpenseSplit(int expenseId, int memberId, BigDecimal shareAmount) {
        this.expenseId = expenseId;
        this.memberId = memberId;
        this.shareAmount = shareAmount;
        this.isDeleted = 0;
    }

    public int getSplitId() {
        return splitId;
    }

    public void setSplitId(int splitId) {
        this.splitId = splitId;
    }

    public int getExpenseId() {
        return expenseId;
    }

    public void setExpenseId(int expenseId) {
        this.expenseId = expenseId;
    }

    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    public BigDecimal getShareAmount() {
        return shareAmount;
    }

    public void setShareAmount(BigDecimal shareAmount) {
        this.shareAmount = shareAmount;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(int isDeleted) {
        this.isDeleted = isDeleted;
    }

    @Override
    public String toString() {
        return "Split #" + splitId + " | Expense: " + expenseId + " | Member: " + memberId + " | Share: " + shareAmount;
    }
}