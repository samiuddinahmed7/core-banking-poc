package com.bank.system2.dto;

import com.bank.system2.entity.Transaction;

import java.math.BigDecimal;
import java.time.Instant;

public class TransactionView {

    private Long id;
    private String referenceId;
    private String cardLastFour;
    private String customerName;
    private String type;
    private BigDecimal amount;
    private String status;
    private String message;
    private BigDecimal balanceAfter;
    private Instant createdAt;

    public static TransactionView from(Transaction t) {
        TransactionView v = new TransactionView();
        v.id = t.getId();
        v.referenceId = t.getReferenceId();
        v.cardLastFour = t.getCardLastFour();
        v.customerName = (t.getCard() != null && t.getCard().getCustomer() != null)
                ? t.getCard().getCustomer().getFullName() : null;
        v.type = t.getType().name();
        v.amount = t.getAmount();
        v.status = t.getStatus().name();
        v.message = t.getMessage();
        v.balanceAfter = t.getBalanceAfter();
        v.createdAt = t.getCreatedAt();
        return v;
    }

    public Long getId() { return id; }
    public String getReferenceId() { return referenceId; }
    public String getCardLastFour() { return cardLastFour; }
    public String getCustomerName() { return customerName; }
    public String getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public String getStatus() { return status; }
    public String getMessage() { return message; }
    public BigDecimal getBalanceAfter() { return balanceAfter; }
    public Instant getCreatedAt() { return createdAt; }
}
