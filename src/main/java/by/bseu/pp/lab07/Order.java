package by.bseu.pp.lab07;

import java.time.LocalDate;
/** Готовый объект результата; SQL выполняется в DAO. */
public final class Order {
    private final long id;
    private final long customerId;
    private final LocalDate orderDate;
    private final String description;
    private final double totalAmount;
    public Order(long id, long customerId, LocalDate orderDate, String description, double totalAmount) {
        this.id = id; this.customerId = customerId; this.orderDate = orderDate;
        this.description = description; this.totalAmount = totalAmount;
    }
    public long getId() { return id; }
    public long getCustomerId() { return customerId; }
    public LocalDate getOrderDate() { return orderDate; }
    public String getDescription() { return description; }
    public double getTotalAmount() { return totalAmount; }
}
