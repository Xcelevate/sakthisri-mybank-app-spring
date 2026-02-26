package com.mybank.exception;

public class SameAccountTransferException extends BankException {

    public SameAccountTransferException() {
        super("Cannot transfer money to the same account");
    }
}
