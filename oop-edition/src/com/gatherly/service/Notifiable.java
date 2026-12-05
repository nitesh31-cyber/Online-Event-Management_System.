package com.gatherly.service;

/**
 * OOP — INTERFACES
 * Any class that can receive a Gatherly notification implements this.
 * User implements it, and Admin/Organizer/Attendee each override notify()
 * with their own behavior — the same method call produces different
 * results depending on the real object's class (POLYMORPHISM).
 */
public interface Notifiable {
    /** Returns the message the account actually sees, after applying its own formatting/rules. */
    String notify(String message);
}
