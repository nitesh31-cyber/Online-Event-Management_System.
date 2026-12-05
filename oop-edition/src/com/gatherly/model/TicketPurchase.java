package com.gatherly.model;

import com.gatherly.service.Payable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * OOP — INTERFACES
 * Implements Payable: calculateTotal() is this class's own logic
 * (quantity × unit price), but any billing code written against the
 * Payable interface can call it without knowing it's a TicketPurchase.
 */
public class TicketPurchase implements Payable {
    private final int eventId;
    private final int userId;
    private final int quantity;
    private final BigDecimal unitPrice;
    private final LocalDateTime purchasedAt;

    public TicketPurchase(int eventId, int userId, int quantity, BigDecimal unitPrice) {
        this.eventId = eventId;
        this.userId = userId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.purchasedAt = LocalDateTime.now();
    }

    public int getEventId() { return eventId; }
    public int getUserId() { return userId; }
    public int getQuantity() { return quantity; }
    public LocalDateTime getPurchasedAt() { return purchasedAt; }

    @Override
    public BigDecimal calculateTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
