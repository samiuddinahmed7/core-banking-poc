package com.bank.system2.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public class ProcessRequest {

    @NotBlank(message = "cardNumber is required")
    @Pattern(regexp = "\\d{13,19}", message = "cardNumber must be 13-19 digits")
    private String cardNumber;

    @NotBlank(message = "pin is required")
    @Pattern(regexp = "\\d{4,6}", message = "pin must be 4-6 digits")
    private String pin;

    @NotNull(message = "amount is required")
    @DecimalMin(value = "0.01", message = "amount must be > 0")
    private BigDecimal amount;

    @NotBlank(message = "type is required")
    @Pattern(regexp = "withdraw|topup", message = "type must be 'withdraw' or 'topup'")
    private String type;

    @JsonProperty("referenceId")
    private String referenceId;

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }
    public String getPin() { return pin; }
    public void setPin(String pin) { this.pin = pin; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getReferenceId() { return referenceId; }
    public void setReferenceId(String referenceId) { this.referenceId = referenceId; }
}
