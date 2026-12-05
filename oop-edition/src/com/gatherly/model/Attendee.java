package com.gatherly.model;

/**
 * OOP — INHERITANCE / POLYMORPHISM
 * Third and final User subclass. Unlike Admin and Organizer, an Attendee's
 * notify() can suppress the message entirely based on its own state
 * (receiveUpdates) — showing that an override isn't just "different text,"
 * it can be entirely different logic.
 */
public class Attendee extends User {

    private boolean receiveUpdates;

    public Attendee(int id, String name, String email, boolean receiveUpdates) {
        super(id, name, email, "Attendee");
        this.receiveUpdates = receiveUpdates;
    }

    public boolean isReceiveUpdates() { return receiveUpdates; }
    public void setReceiveUpdates(boolean receiveUpdates) { this.receiveUpdates = receiveUpdates; }

    @Override
    public String describePermissions() {
        return "Browse events, register, buy tickets, view personal ticket history";
    }

    @Override
    public String defaultLandingView() {
        return "attendee/upcoming-events";
    }

    @Override
    public String notify(String message) {
        if (!receiveUpdates) {
            return null; // this attendee opted out — no message is produced at all
        }
        return "[Event update] " + message;
    }
}
