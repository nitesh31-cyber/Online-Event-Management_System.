package com.gatherly.model;

import com.gatherly.service.Notifiable;

/**
 * OOP — INHERITANCE
 * Abstract base class for every account type in Gatherly. Admin, Organizer
 * and Attendee all extend this class and inherit its fields and concrete
 * methods, so common data (id, name, email...) and common behavior
 * (getters, toString) are written once here, not duplicated in each subclass.
 *
 * OOP — POLYMORPHISM
 * describePermissions() and defaultLandingView() are abstract: each subclass
 * is forced to supply its own version. Code that holds a plain `User`
 * reference and calls user.describePermissions() automatically runs the
 * correct subclass's version at runtime without needing to know which
 * subclass it actually is — see Main.printAccountSummary(User) for a
 * concrete demonstration of this.
 *
 * OOP — INTERFACES
 * User implements Notifiable, so every account type can receive a
 * notification, but (as shown in Admin/Organizer/Attendee) each one reacts
 * to it differently — another angle on polymorphism, this time through an
 * interface rather than an abstract class.
 */
public abstract class User implements Notifiable {

    protected final int id;
    protected final String name;
    protected final String email;
    protected final String title;   // e.g. "Senior Administrator", "Organizer", "Attendee"

    protected User(int id, String name, String email, String title) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.title = title;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getTitle() { return title; }

    /** Abstract — every subclass must describe what it's allowed to do. (POLYMORPHISM) */
    public abstract String describePermissions();

    /** Abstract — every subclass must say which dashboard view it opens to. (POLYMORPHISM) */
    public abstract String defaultLandingView();

    @Override
    public String toString() {
        return String.format("%s (%s) <%s>", name, title, email);
    }
}
