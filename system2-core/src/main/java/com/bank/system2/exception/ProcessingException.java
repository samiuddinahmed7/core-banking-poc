package com.bank.system2.exception;

public class ProcessingException extends RuntimeException {
    private final String reason;

    public ProcessingException(String reason) {
        super(reason);
        this.reason = reason;
    }

    public String getReason() { return reason; }
}
