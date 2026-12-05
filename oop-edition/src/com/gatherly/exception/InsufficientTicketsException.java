package com.gatherly.exception;

/**
 * EXCEPTION HANDLING (custom, checked exception)
 * Thrown when a ticket purchase requests more tickets than are left for an event.
 * Carries the remaining count so the caller can show a precise message.
 */
public class InsufficientTicketsException extends Exception {
    private final int remaining;

    public InsufficientTicketsException(int requested, int remaining) {
        super("Requested " + requested + " ticket(s) but only " + remaining + " remain.");
        this.remaining = remaining;
    }

    public int getRemaining() {
        return remaining;
    }
}
