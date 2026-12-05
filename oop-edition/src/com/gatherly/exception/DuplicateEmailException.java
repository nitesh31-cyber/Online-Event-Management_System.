package com.gatherly.exception;

/**
 * EXCEPTION HANDLING (custom, checked exception)
 * Thrown when a sign-up or profile update tries to use an email address
 * that already belongs to another account.
 */
public class DuplicateEmailException extends Exception {
    public DuplicateEmailException(String email) {
        super("An account with the email \"" + email + "\" already exists.");
    }
}
