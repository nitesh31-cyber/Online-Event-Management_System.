package com.gatherly.dao;

import com.gatherly.exception.DuplicateEmailException;
import com.gatherly.exception.RecordNotFoundException;
import com.gatherly.model.Admin;
import com.gatherly.model.Attendee;
import com.gatherly.model.Organizer;
import com.gatherly.model.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * CLASSES FOR DATABASE OPERATIONS
 * Every users-table operation lives here and nowhere else in the project —
 * calling code (services, the web layer) never writes SQL itself.
 */
public class UserDAO extends AbstractDAO<User> {

    // COLLECTIONS & GENERICS: a small in-memory cache, keyed by id, so repeated
    // lookups of the same user don't hit the database every time. A
    // ConcurrentHashMap is used (not a plain HashMap) because this DAO can be
    // called from several request-handling threads at once — see MULTITHREADING below.
    private final Map<Integer, User> cache = new ConcurrentHashMap<>();

    /**
     * POLYMORPHISM via a factory method: the same row shape produces three
     * different concrete classes depending on `role`. Everything that
     * consumes the result only ever sees the common `User` type.
     */
    @Override
    protected User mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String name = rs.getString("name");
        String email = rs.getString("email");
        String title = rs.getString("title");
        String role = rs.getString("role");

        switch (role) {
            case "Admin":
                int level = switch (title) {
                    case "Senior Administrator" -> 6;
                    case "Main Developer" -> 5;
                    case "Database Developer" -> 4;
                    case "Curator of the Project" -> 3;
                    case "Community Manager" -> 2;
                    default -> 1; // "Administrator"
                };
                return new Admin(id, name, email, title, level);
            case "Organizer":
                return new Organizer(id, name, email);
            default:
                boolean receiveUpdates = rs.getBoolean("receive_updates");
                return new Attendee(id, name, email, receiveUpdates);
        }
    }

    @Override
    public User findById(int id) throws SQLException, RecordNotFoundException {
        if (cache.containsKey(id)) {
            return cache.get(id);
        }
        List<User> rows = runQuery(
            "SELECT u.id, u.name, u.email, u.title, u.role, " +
            "COALESCE(p.receive_updates, TRUE) AS receive_updates " +
            "FROM users u LEFT JOIN user_profiles p ON p.user_id = u.id WHERE u.id = ?", id);
        if (rows.isEmpty()) {
            throw new RecordNotFoundException("User", id);
        }
        User user = rows.get(0);
        cache.put(id, user);
        return user;
    }

    /** Looks a user up by email for login — used with EXCEPTION HANDLING in AuthService. */
    public User findByEmail(String email) throws SQLException, RecordNotFoundException {
        List<User> rows = runQuery(
            "SELECT u.id, u.name, u.email, u.title, u.role, " +
            "COALESCE(p.receive_updates, TRUE) AS receive_updates " +
            "FROM users u LEFT JOIN user_profiles p ON p.user_id = u.id WHERE u.email = ? AND u.is_active = 1", email);
        if (rows.isEmpty()) {
            throw new RecordNotFoundException("User with that email", 0);
        }
        return rows.get(0);
    }

    /** Fetches the stored password hash separately — kept off the User model on purpose. */
    public String findPasswordHash(String email) throws SQLException, RecordNotFoundException {
        try (var conn = DatabaseConnection.getConnection();
             var ps = conn.prepareStatement("SELECT password_hash FROM users WHERE email = ? AND is_active = 1")) {
            ps.setString(1, email);
            try (var rs = ps.executeQuery()) {
                if (!rs.next()) throw new RecordNotFoundException("User with that email", 0);
                return rs.getString("password_hash");
            }
        }
    }

    @Override
    public List<User> findAll() throws SQLException {
        return runQuery(
            "SELECT u.id, u.name, u.email, u.title, u.role, " +
            "COALESCE(p.receive_updates, TRUE) AS receive_updates " +
            "FROM users u LEFT JOIN user_profiles p ON p.user_id = u.id ORDER BY u.id");
    }

    /**
     * EXCEPTION HANDLING: catches the low-level SQLIntegrityConstraintViolationException
     * (thrown by MySQL when the UNIQUE(email) constraint is violated) and translates
     * it into the project's own checked DuplicateEmailException — callers deal with
     * one clear, documented exception instead of a raw database error code.
     */
    public int save(String name, String email, String passwordHash, String title, String role)
            throws SQLException, DuplicateEmailException {
        try {
            return runInsert(
                "INSERT INTO users(name, email, password_hash, title, role) VALUES (?, ?, ?, ?, ?)",
                name, email, passwordHash, title, role);
        } catch (SQLIntegrityConstraintViolationException duplicate) {
            throw new DuplicateEmailException(email);
        }
    }

    @Override
    public int save(User entity) throws SQLException {
        throw new UnsupportedOperationException("Use save(name, email, passwordHash, title, role) instead.");
    }

    @Override
    public void update(User entity) throws SQLException {
        runUpdate("UPDATE users SET name = ?, email = ?, title = ? WHERE id = ?",
            entity.getName(), entity.getEmail(), entity.getTitle(), entity.getId());
        cache.remove(entity.getId());
    }

    @Override
    public void deleteById(int id) throws SQLException {
        runUpdate("DELETE FROM users WHERE id = ?", id);
        cache.remove(id);
    }
}
