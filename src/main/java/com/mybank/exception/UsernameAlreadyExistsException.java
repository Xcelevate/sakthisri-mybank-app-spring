package com.mybank.exception;

public class UsernameAlreadyExistsException extends BankException {

    public UsernameAlreadyExistsException(String username) {
        super("Username '" + username + "' already exists");
    }
}
