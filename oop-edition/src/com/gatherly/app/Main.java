package com.gatherly.app;

import com.gatherly.dao.DatabaseConnection;
import com.gatherly.dao.EventDAO;
import com.gatherly.dao.UserDAO;
import com.gatherly.exception.*;
import com.gatherly.model.*;
import com.gatherly.service.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Run this class to see every rubric item demonstrated, labeled, in order.
 * Sections 1-2 run with no database at all. Sections 3-6 need a live MySQL
 * instance loaded from event_management.sql (see README.md) — if one isn't
 * reachable, the program says so and stops cleanly instead of crashing.
 */
public class Main {

    public static void main(String[] args) throws Exception {
        section("1. OOP — Inheritance & Polymorphism");
        demoInheritanceAndPolymorphism();

        section("2. OOP — Interfaces (Notifiable, Payable)");
        demoInterfaces();

        section("3. Database Connectivity (JDBC)");
        boolean dbAvailable = DatabaseConnection.canConnect();
        System.out.println(dbAvailable
            ? "Connected to MySQL successfully."
            : "No MySQL reachable (set DB_URL / DB_USER / DB_PASS and load event_management.sql to run sections 4-6).");
        if (!dbAvailable) return;

        section("4. Classes for database operations (DAO) + Collections & Generics");
        UserDAO userDAO = new UserDAO();
        demoDaoAndCollections(userDAO);

        section("5. Exception Handling (custom checked exceptions)");
        AuthService authService = new AuthService(userDAO);
        demoExceptionHandling(authService);

        section("6. Multithreading & Synchronization");
        EventDAO eventDAO = new EventDAO();
        demoMultithreading(eventDAO, userDAO);
    }

    private static void section(String title) {
        System.out.println("\n=== " + title + " ===");
    }

    // ---------- 1. Inheritance & polymorphism ----------
    private static void demoInheritanceAndPolymorphism() {
        // COLLECTIONS & GENERICS: a List<User> holding three different concrete subclasses.
        List<User> staff = List.of(
            new Admin(1, "Nitesh", "nitesh@gatherly.io", "Senior Administrator", 6),
            new Organizer(2, "Atul", "atul@gatherly.io"),
            new Attendee(3, "Aman", "aman@gatherly.io", true)
        );
        for (User u : staff) {
            // Same two method calls, three different results — resolved at runtime (POLYMORPHISM).
            System.out.println(u + " -> " + u.describePermissions());
            System.out.println("    lands on: " + u.defaultLandingView());
        }
    }

    // ---------- 2. Interfaces ----------
    private static void demoInterfaces() {
        Attendee subscribed = new Attendee(4, "Tom Berg", "tom@mail.com", true);
        Attendee optedOut = new Attendee(5, "Nina Roy", "nina@mail.com", false);
        System.out.println("Subscribed attendee notify(): " + subscribed.notify("Doors open at 9:30 AM."));
        System.out.println("Opted-out attendee notify():  " + optedOut.notify("Doors open at 9:30 AM."));

        Payable purchase = new TicketPurchase(1, 4, 3, new BigDecimal("1500"));
        System.out.println("TicketPurchase.calculateTotal() via Payable interface: " + purchase.calculateTotal());
    }

    // ---------- 4. DAO + Collections & Generics ----------
    private static void demoDaoAndCollections(UserDAO userDAO) throws SQLException {
        List<User> allUsers = userDAO.findAll(); // generic, typed List<User> straight from JDBC
        System.out.println("Loaded " + allUsers.size() + " user(s) from the database via UserDAO:");
        for (User u : allUsers) {
            System.out.println("  " + u);
        }
    }

    // ---------- 5. Exception handling ----------
    private static void demoExceptionHandling(AuthService authService) {
        try {
            authService.login("nitesh@gatherly.io", "totally-wrong-password");
        } catch (InvalidCredentialsException expected) {
            System.out.println("Caught InvalidCredentialsException as expected: " + expected.getMessage());
        } catch (SQLException e) {
            System.out.println("Database error during login attempt: " + e.getMessage());
        }

        try {
            authService.signUp("Nitesh", "nitesh@gatherly.io", "somepassword", "Administrator", "Admin");
        } catch (DuplicateEmailException expected) {
            System.out.println("Caught DuplicateEmailException as expected: " + expected.getMessage());
        } catch (SQLException e) {
            System.out.println("Database error during sign-up: " + e.getMessage());
        }
    }

    // ---------- 6. Multithreading & synchronization ----------
    private static void demoMultithreading(EventDAO eventDAO, UserDAO userDAO) throws Exception {
        List<EventRecord> approved = eventDAO.findApproved();
        if (approved.isEmpty()) {
            System.out.println("No approved events to demo ticket purchasing against.");
            return;
        }
        EventRecord target = approved.get(0);
        int before = target.getRemaining();
        System.out.println("Target event: " + target + " (remaining before: " + before + ")");

        TicketService ticketService = new TicketService(eventDAO);
        int attempts = Math.min(before + 5, 10); // deliberately try to over-buy
        AtomicInteger succeeded = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();

        // Fire several purchase attempts at once, on separate threads, for the SAME event.
        ExecutorService pool = Executors.newFixedThreadPool(5);
        CountDownLatch done = new CountDownLatch(attempts);
        for (int i = 0; i < attempts; i++) {
            pool.submit(() -> {
                try {
                    ticketService.purchase(target.getId(), 3 /* Aisha */, 1);
                    succeeded.incrementAndGet();
                } catch (InsufficientTicketsException notEnough) {
                    rejected.incrementAndGet();
                } catch (Exception e) {
                    System.out.println("Unexpected error in purchase thread: " + e.getMessage());
                } finally {
                    done.countDown();
                }
            });
        }
        done.await(10, TimeUnit.SECONDS);
        pool.shutdown();

        System.out.println(attempts + " concurrent purchase attempts -> " + succeeded.get() + " succeeded, " + rejected.get() + " correctly rejected.");
        System.out.println("(succeeded should equal the original remaining count, " + before + " \u2014 proving the lock prevented overselling.)");

        // Second multithreading example: broadcast a notification to several users at once.
        NotificationService notifier = new NotificationService();
        List<User> everyone = userDAO.findAll();
        int delivered = notifier.broadcast(everyone, "Thanks for being part of Gatherly!");
        System.out.println("Broadcast notification delivered to " + delivered + "/" + everyone.size() + " users (some may have opted out).");
        notifier.shutdown();
    }
}
