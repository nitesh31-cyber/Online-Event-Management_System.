package com.gatherly.model;

/**
 * OOP — INHERITANCE / POLYMORPHISM
 * Extends User. The staff title ("Administrator" up to "Senior Administrator")
 * is stored in the inherited `title` field; `level` adds the rank that's
 * specific to admin-tier accounts only, so it lives here, not in User.
 */
public class Admin extends User {

    private final int level; // 1 (Administrator) .. 6 (Senior Administrator)

    public Admin(int id, String name, String email, String title, int level) {
        super(id, name, email, title);
        this.level = level;
    }

    public int getLevel() { return level; }

    @Override
    public String describePermissions() {
        return "Manage users, review event submissions, edit system settings (level " + level + "/6)";
    }

    @Override
    public String defaultLandingView() {
        return "admin/user-management";
    }

    @Override
    public String notify(String message) {
        // Admins get an unmodified, full-detail message.
        return "[ADMIN ALERT] " + message;
    }
}
