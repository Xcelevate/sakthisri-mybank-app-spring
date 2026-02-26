package com.mybank.exception;

import java.math.BigDecimal;

public class InsufficientFundsException extends BankException {

    public InsufficientFundsException(BigDecimal available, BigDecimal required) {
        super("Insufficient funds. Available: " + available + ", Required: " + required);
    }
}
