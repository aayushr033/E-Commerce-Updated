package com.ecommerce.model;
import java.math.BigDecimal; import java.util.List;
public class Order implements com.ecommerce.interfaces.OrderProcessable {
    public enum Status { PENDING, ACCEPTED, PROCESSING, SHIPPED, DELIVERED, CANCELLED }
    private final int id, buyerId; private final List<OrderItem> items; private Status status = Status.PENDING;
    public Order(int id, int buyerId, List<OrderItem> items) { this.id = id; this.buyerId = buyerId; this.items = List.copyOf(items); }
    public int getId() { return id; }
    public int getBuyerId() { return buyerId; }
    public List<OrderItem> getItems() { return items; }
    public synchronized Status getStatus() { return status; }
    public BigDecimal total() { return items.stream().map(OrderItem::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add); }
    public synchronized boolean canMoveTo(Status next) {
        return switch (status) {
            case PENDING -> next == Status.ACCEPTED || next == Status.CANCELLED;
            case ACCEPTED -> next == Status.PROCESSING || next == Status.CANCELLED;
            case PROCESSING -> next == Status.SHIPPED;
            case SHIPPED -> next == Status.DELIVERED;
            default -> false;
        };
    }
    public synchronized void moveTo(Status next) {
        if (!canMoveTo(next)) throw new IllegalStateException(status + " cannot become " + next);
        status = next;
    }
}
