package com.gatherly.model;

/**
 * OOP — INHERITANCE / POLYMORPHISM
 * Extends User, same as Admin and Attendee, but its overrides return
 * completely different results — that's the point: one abstract contract,
 * three distinct implementations.
 */
public class Organizer extends User {

    public Organizer(int id, String name, String email) {
        super(id, name, email, "Organizer");
    }

    @Override
    public String describePermissions() {
        return "Create and edit events, manage tickets, message registered attendees";
    }

    @Override
    public String defaultLandingView() {
        return "organizer/my-events";
    }

    @Override
    public String notify(String message) {
        return "[Organizer update] " + message;
    }
}
