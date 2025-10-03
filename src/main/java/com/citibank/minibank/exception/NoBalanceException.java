package com.citibank.minibank.exception;

import java.math.BigDecimal;

public class NoBalanceException extends RuntimeException {
    public NoBalanceException(String message) {
        super(message);
    }

    public NoBalanceException(BigDecimal available, BigDecimal requested) {
        super("Insufficient balance. Available: " + available + ", Requested: " + requested);
    }
}
