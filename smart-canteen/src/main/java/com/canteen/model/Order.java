package com.canteen.model;

import java.time.LocalDateTime;

public class Order {
    private final int orderId;
    private final int userId;
    private final String studentName;
    private final LocalDateTime orderDate;
    private final double totalAmount;
    private final OrderStatus status;
    private final PaymentMethod paymentMethod;
    private final int ordersAhead;

    public Order(int orderId, int userId, String studentName, LocalDateTime orderDate,
                 double totalAmount, OrderStatus status, PaymentMethod paymentMethod) {
        this(orderId, userId, studentName, orderDate, totalAmount, status, paymentMethod, 0);
    }

    public Order(int orderId, int userId, String studentName, LocalDateTime orderDate,
                 double totalAmount, OrderStatus status, PaymentMethod paymentMethod, int ordersAhead) {
        this.orderId = orderId;
        this.userId = userId;
        this.studentName = studentName;
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
        this.status = status;
        this.paymentMethod = paymentMethod;
        this.ordersAhead = ordersAhead;
    }

    public int getOrderId() { return orderId; }
    public int getUserId() { return userId; }
    public String getStudentName() { return studentName; }
    public LocalDateTime getOrderDate() { return orderDate; }
    public double getTotalAmount() { return totalAmount; }
    public OrderStatus getStatus() { return status; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public int getQueueNumber() { return orderId; }
    public int getOrdersAhead() { return ordersAhead; }

    /** Human friendly order id, e.g. ORD-0042 */
    public String getDisplayId() { return displayId(orderId); }

    public static String displayId(int orderId) { return String.format("ORD-%04d", orderId); }
}
