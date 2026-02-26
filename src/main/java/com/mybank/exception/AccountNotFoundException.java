package com.mybank.exception;

public class AccountNotFoundException extends BankException {

    public AccountNotFoundException(Long accountId) {
        super("Account with ID " + accountId + " not found");
    }

    public AccountNotFoundException(String accountHolderName) {
        super("Account for holder '" + accountHolderName + "' not found");
    }
}
