package com.gatherly.exception;

/**
 * EXCEPTION HANDLING (custom, checked exception)
 * Thrown when a login attempt's email/password don't match a stored account.
 * Deliberately vague in its message (doesn't say which field was wrong) so a
 * caller can't use it to find out whether an email exists.
 */
public class InvalidCredentialsException extends Exception {
    public InvalidCredentialsException() {
        super("Email and password don't match any account.");
    }
}
