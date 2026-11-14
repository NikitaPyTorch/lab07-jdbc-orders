package by.bseu.pp.lab07;

import java.time.LocalDate;
/** Готовое представление JOIN: данные заказа и имя связанного клиента. */
public final class OrderDetails {
    private final long id;
    private final String customerName;
    private final LocalDate orderDate;
    private final String description;
    private final double totalAmount;
    public OrderDetails(long id, String customerName, LocalDate orderDate,
                        String description, double totalAmount) {
        this.id=id;this.customerName=customerName;this.orderDate=orderDate;
        this.description=description;this.totalAmount=totalAmount;
    }
    public long getId() { return id; }
    public String getCustomerName() { return customerName; }
    public LocalDate getOrderDate() { return orderDate; }
    public String getDescription() { return description; }
    public double getTotalAmount() { return totalAmount; }
}
