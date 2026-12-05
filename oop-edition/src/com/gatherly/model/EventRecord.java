package com.gatherly.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/** Plain data holder mapped to a row in `events` joined with its `tickets` row. */
public class EventRecord {
    private int id;
    private int organizerId;
    private String title;
    private String description;
    private LocalDate date;
    private LocalTime time;
    private String venue;
    private String status; // pending | approved | rejected | reschedule
    private BigDecimal price;
    private int quantity;
    private int sold;

    public EventRecord() { }

    public EventRecord(int id, int organizerId, String title, String description, LocalDate date,
                        LocalTime time, String venue, String status, BigDecimal price, int quantity, int sold) {
        this.id = id; this.organizerId = organizerId; this.title = title; this.description = description;
        this.date = date; this.time = time; this.venue = venue; this.status = status;
        this.price = price; this.quantity = quantity; this.sold = sold;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getOrganizerId() { return organizerId; }
    public void setOrganizerId(int organizerId) { this.organizerId = organizerId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = time; }
    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public int getSold() { return sold; }
    public void setSold(int sold) { this.sold = sold; }
    public int getRemaining() { return quantity - sold; }

    @Override
    public String toString() {
        return String.format("#%d %s — %s at %s (%d/%d sold, %s)", id, title, date, venue, sold, quantity, status);
    }
}
