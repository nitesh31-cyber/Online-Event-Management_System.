package com.gatherly.service;

import com.gatherly.dao.EventDAO;
import com.gatherly.exception.InsufficientTicketsException;
import com.gatherly.exception.RecordNotFoundException;
import com.gatherly.model.EventRecord;
import com.gatherly.model.TicketPurchase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MULTITHREADING & SYNCHRONIZATION
 *
 * The web server handles each HTTP request on its own thread, so two
 * attendees buying the last ticket for the same event can genuinely run
 * purchase() at the same moment on two different threads. Without
 * synchronization both could pass the "is there enough left?" check before
 * either has recorded their purchase — classic lost-update race condition,
 * and the event gets oversold.
 *
 * The fix here is a lock object PER EVENT (not one lock for the whole
 * service): buying tickets for event #1 and event #2 at the same time
 * doesn't block each other, only two purchases for the SAME event do.
 * `eventLocks` itself is a ConcurrentHashMap because multiple threads read
 * and insert into it concurrently too.
 */
public class TicketService {

    private final EventDAO eventDAO;
    private final Map<Integer, Object> eventLocks = new ConcurrentHashMap<>();

    public TicketService(EventDAO eventDAO) {
        this.eventDAO = eventDAO;
    }

    private Object lockFor(int eventId) {
        return eventLocks.computeIfAbsent(eventId, id -> new Object());
    }

    /**
     * Buys `quantity` tickets for `eventId`, on behalf of `userId`.
     *
     * The synchronized block below is the whole reason this method is safe
     * under concurrent load: "read remaining capacity" and "record the
     * purchase" happen as one atomic unit as far as other threads are
     * concerned. A thread waiting on the lock only proceeds after the
     * previous purchase has already been committed to the database, so it
     * always sees the up-to-date remaining count.
     */
    public TicketPurchase purchase(int eventId, int userId, int quantity)
            throws SQLException, RecordNotFoundException, InsufficientTicketsException {

        synchronized (lockFor(eventId)) {
            EventRecord event = eventDAO.findById(eventId); // fresh read, inside the lock
            int remaining = event.getRemaining();
            if (quantity < 1 || quantity > remaining) {
                throw new InsufficientTicketsException(quantity, remaining);
            }

            try (Connection conn = com.gatherly.dao.DatabaseConnection.getConnection()) {
                conn.setAutoCommit(false);
                try (PreparedStatement regStmt = conn.prepareStatement(
                        "INSERT INTO registrations(event_id, user_id) VALUES (?, ?) " +
                        "ON DUPLICATE KEY UPDATE status = 'Registered'")) {
                    regStmt.setInt(1, eventId);
                    regStmt.setInt(2, userId);
                    regStmt.executeUpdate();
                }
                try (PreparedStatement buyStmt = conn.prepareStatement(
                        "INSERT INTO ticket_purchases(event_id, user_id, quantity, total_amount) VALUES (?,?,?,?)")) {
                    buyStmt.setInt(1, eventId);
                    buyStmt.setInt(2, userId);
                    buyStmt.setInt(3, quantity);
                    buyStmt.setBigDecimal(4, event.getPrice().multiply(java.math.BigDecimal.valueOf(quantity)));
                    buyStmt.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                throw e; // let the caller's try/catch (EXCEPTION HANDLING) decide how to report it
            }

            return new TicketPurchase(eventId, userId, quantity, event.getPrice());
        }
    }
}
