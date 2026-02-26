package com.mybank.exception;

public class UserNotFoundException extends BankException {

    public UserNotFoundException(Long userId) {
        super("User with ID " + userId + " not found");
    }

    public UserNotFoundException(String username) {
        super("User '" + username + "' not found");
    }
}
