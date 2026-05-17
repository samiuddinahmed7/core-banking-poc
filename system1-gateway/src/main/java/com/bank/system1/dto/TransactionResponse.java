package com.bank.system1.dto;

import java.math.BigDecimal;

public class TransactionResponse {

    private boolean success;
    private String status;
    private String message;
    private String referenceId;
    private BigDecimal balanceAfter;
    private String cardLastFour;

    public TransactionResponse() {}

    public static TransactionResponse declined(String referenceId, String reason) {
        TransactionResponse r = new TransactionResponse();
        r.success = false;
        r.status = "DECLINED";
        r.message = reason;
        r.referenceId = referenceId;
        return r;
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getReferenceId() { return referenceId; }
    public void setReferenceId(String referenceId) { this.referenceId = referenceId; }
    public BigDecimal getBalanceAfter() { return balanceAfter; }
    public void setBalanceAfter(BigDecimal balanceAfter) { this.balanceAfter = balanceAfter; }
    public String getCardLastFour() { return cardLastFour; }
    public void setCardLastFour(String cardLastFour) { this.cardLastFour = cardLastFour; }
}
