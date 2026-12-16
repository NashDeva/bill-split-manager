package model;

import java.math.BigDecimal;
import java.sql.Date;

public class Expense {
    private int expenseId;
    private String title;
    private String category;
    private BigDecimal totalAmount;
    private int paidBy;
    private String paidByName;
    private Date expenseDate;
    private int isDeleted;

    public Expense() {}

    public Expense(int expenseId, String title, String category, BigDecimal totalAmount,
                   int paidBy, String paidByName, Date expenseDate, int isDeleted) {
        this.expenseId = expenseId;
        this.title = title;
        this.category = category;
        this.totalAmount = totalAmount;
        this.paidBy = paidBy;
        this.paidByName = paidByName;
        this.expenseDate = expenseDate;
        this.isDeleted = isDeleted;
    }

    public int getExpenseId() { return expenseId; }
    public void setExpenseId(int expenseId) { this.expenseId = expenseId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public int getPaidBy() { return paidBy; }
    public void setPaidBy(int paidBy) { this.paidBy = paidBy; }

    public String getPaidByName() { return paidByName; }
    public void setPaidByName(String paidByName) { this.paidByName = paidByName; }

    public Date getExpenseDate() { return expenseDate; }
    public void setExpenseDate(Date expenseDate) { this.expenseDate = expenseDate; }

    public int getIsDeleted() { return isDeleted; }
    public void setIsDeleted(int isDeleted) { this.isDeleted = isDeleted; }
}