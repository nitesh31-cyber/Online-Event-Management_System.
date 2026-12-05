package com.gatherly.service;

import java.math.BigDecimal;

/**
 * OOP — INTERFACES
 * Anything that results in a charge implements this. Only TicketPurchase
 * implements it today, but the contract is independent of any one class —
 * a future Refund or Subscription class could implement it too and be
 * handled by the same billing code without that code changing.
 */
public interface Payable {
    BigDecimal calculateTotal();
}
