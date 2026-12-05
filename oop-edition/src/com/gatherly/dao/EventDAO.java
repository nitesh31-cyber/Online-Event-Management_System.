package com.gatherly.dao;

import com.gatherly.exception.RecordNotFoundException;
import com.gatherly.model.EventRecord;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** CLASSES FOR DATABASE OPERATIONS — every events/tickets-table query lives here. */
public class EventDAO extends AbstractDAO<EventRecord> {

    private static final String SELECT_BASE =
        "SELECT e.id, e.organizer_id, e.title, e.description, e.event_date, e.event_time, e.venue, e.status, " +
        "t.price, t.quantity, COALESCE((SELECT SUM(quantity) FROM ticket_purchases WHERE event_id = e.id), 0) AS sold " +
        "FROM events e JOIN tickets t ON t.event_id = e.id ";

    @Override
    protected EventRecord mapRow(ResultSet rs) throws SQLException {
        return new EventRecord(
            rs.getInt("id"), rs.getInt("organizer_id"), rs.getString("title"), rs.getString("description"),
            rs.getDate("event_date").toLocalDate(), rs.getTime("event_time").toLocalTime(), rs.getString("venue"),
            rs.getString("status"), rs.getBigDecimal("price"), rs.getInt("quantity"), rs.getInt("sold"));
    }

    @Override
    public EventRecord findById(int id) throws SQLException, RecordNotFoundException {
        List<EventRecord> rows = runQuery(SELECT_BASE + "WHERE e.id = ?", id);
        if (rows.isEmpty()) throw new RecordNotFoundException("Event", id);
        return rows.get(0);
    }

    @Override
    public List<EventRecord> findAll() throws SQLException {
        return runQuery(SELECT_BASE + "ORDER BY e.event_date");
    }

    public List<EventRecord> findApproved() throws SQLException {
        return runQuery(SELECT_BASE + "WHERE e.status = 'approved' ORDER BY e.event_date");
    }

    public List<EventRecord> findByOrganizer(int organizerId) throws SQLException {
        return runQuery(SELECT_BASE + "WHERE e.organizer_id = ? ORDER BY e.event_date", organizerId);
    }

    public int save(int organizerId, String title, String description, java.time.LocalDate date,
                     java.time.LocalTime time, String venue, BigDecimal price, int quantity, String status) throws SQLException {
        int eventId = runInsert(
            "INSERT INTO events(organizer_id, title, description, event_date, event_time, venue, status) VALUES (?,?,?,?,?,?,?)",
            organizerId, title, description, date, time, venue, status);
        runUpdate("INSERT INTO tickets(event_id, price, quantity) VALUES (?, ?, ?)", eventId, price, quantity);
        return eventId;
    }

    @Override
    public int save(EventRecord entity) throws SQLException {
        return save(entity.getOrganizerId(), entity.getTitle(), entity.getDescription(), entity.getDate(),
            entity.getTime(), entity.getVenue(), entity.getPrice(), entity.getQuantity(), entity.getStatus());
    }

    @Override
    public void update(EventRecord entity) throws SQLException {
        runUpdate("UPDATE events SET title=?, description=?, event_date=?, event_time=?, venue=? WHERE id=?",
            entity.getTitle(), entity.getDescription(), entity.getDate(), entity.getTime(), entity.getVenue(), entity.getId());
    }

    public void updateStatus(int eventId, String status) throws SQLException {
        runUpdate("UPDATE events SET status = ? WHERE id = ?", status, eventId);
    }

    @Override
    public void deleteById(int id) throws SQLException {
        runUpdate("DELETE FROM events WHERE id = ?", id);
    }
}
