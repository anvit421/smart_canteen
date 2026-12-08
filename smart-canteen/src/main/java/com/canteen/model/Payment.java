package com.canteen.model;

import java.time.LocalDateTime;

/** Payment record. Payments are SIMULATED - no real gateway is called. */
public class Payment {
    private final int paymentId;
    private final int orderId;
    private final double amount;
    private final PaymentMethod method;
    private final String status;
    private final LocalDateTime paymentDate;

    public Payment(int paymentId, int orderId, double amount, PaymentMethod method,
                   String status, LocalDateTime paymentDate) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.amount = amount;
        this.method = method;
        this.status = status;
        this.paymentDate = paymentDate;
    }

    public int getPaymentId() { return paymentId; }
    public int getOrderId() { return orderId; }
    public double getAmount() { return amount; }
    public PaymentMethod getMethod() { return method; }
    public String getStatus() { return status; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
}
