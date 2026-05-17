package com.bank.system2.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * Journal entry submitted by System 1 when it declines a transaction
 * at the gateway (e.g. unsupported card range) before any card lookup.
 * The entry is recorded with card=null so admin reporting has full
 * visibility into every attempt across both systems.
 */
public class GatewayDeclineRequest {

    @NotBlank private String referenceId;
    @NotBlank @Pattern(regexp = "\\d{4}", message = "cardLastFour must be 4 digits") private String cardLastFour;
    @NotNull @DecimalMin("0.01") private BigDecimal amount;
    @NotBlank @Pattern(regexp = "withdraw|topup") private String type;
    @NotBlank private String reason;

    public String getReferenceId() { return referenceId; }
    public void setReferenceId(String referenceId) { this.referenceId = referenceId; }
    public String getCardLastFour() { return cardLastFour; }
    public void setCardLastFour(String cardLastFour) { this.cardLastFour = cardLastFour; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
