package com.gatherly.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DATABASE CONNECTIVITY (JDBC)
 * The one place in the whole project that knows the JDBC URL, driver and
 * credentials. Every DAO asks this class for a Connection rather than
 * calling DriverManager directly — if the database ever moves (different
 * host, a connection pool, a different vendor), this is the only class
 * that needs to change.
 *
 * Settings come from environment variables so credentials are never
 * hard-coded into source control:
 *   DB_URL   (default: jdbc:mysql://localhost:3306/event_mgmt)
 *   DB_USER  (default: root)
 *   DB_PASS  (default: empty)
 */
public final class DatabaseConnection {

    private static final String URL =
        env("DB_URL", "jdbc:mysql://localhost:3306/event_mgmt?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    private static final String USER = env("DB_USER", "root");
    private static final String PASSWORD = env("DB_PASS", "");

    private DatabaseConnection() { } // utility class — never instantiated

    private static String env(String key, String fallback) {
        String v = System.getenv(key);
        return (v == null || v.isBlank()) ? fallback : v;
    }

    /**
     * Opens a brand-new JDBC connection. Callers use try-with-resources so the
     * connection is always closed, even if an exception is thrown — this is
     * also where EXCEPTION HANDLING is enforced: SQLException is a checked
     * exception, so every caller is compiler-forced to either catch it or
     * declare `throws SQLException` and let its own caller decide.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** Quick connectivity check used at startup (see Main.java). */
    public static boolean canConnect() {
        try (Connection c = getConnection()) {
            return c.isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }
}
