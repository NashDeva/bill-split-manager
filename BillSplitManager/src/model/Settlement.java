package model;

import java.math.BigDecimal;
import java.sql.Date;

public class Settlement {
    private int settlementId;
    private int payerId;
    private int receiverId;
    private BigDecimal amount;
    private Date settlementDate;
    private int isDeleted;

    public Settlement() {
    }

    public Settlement(int settlementId, int payerId, int receiverId, BigDecimal amount, Date settlementDate, int isDeleted) {
        this.settlementId = settlementId;
        this.payerId = payerId;
        this.receiverId = receiverId;
        this.amount = amount;
        this.settlementDate = settlementDate;
        this.isDeleted = isDeleted;
    }

    public Settlement(int payerId, int receiverId, BigDecimal amount, Date settlementDate) {
        this.payerId = payerId;
        this.receiverId = receiverId;
        this.amount = amount;
        this.settlementDate = settlementDate;
        this.isDeleted = 0;
    }

    public int getSettlementId() {
        return settlementId;
    }

    public void setSettlementId(int settlementId) {
        this.settlementId = settlementId;
    }

    public int getPayerId() {
        return payerId;
    }

    public void setPayerId(int payerId) {
        this.payerId = payerId;
    }

    public int getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(int receiverId) {
        this.receiverId = receiverId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Date getSettlementDate() {
        return settlementDate;
    }

    public void setSettlementDate(Date settlementDate) {
        this.settlementDate = settlementDate;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(int isDeleted) {
        this.isDeleted = isDeleted;
    }

    @Override
    public String toString() {
        return "Settlement #" + settlementId + " | Payer: " + payerId + " -> Receiver: " + receiverId
                + " | Amount: " + amount + " | Date: " + settlementDate;
    }
}