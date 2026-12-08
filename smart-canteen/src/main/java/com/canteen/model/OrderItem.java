package com.canteen.model;

import com.canteen.util.MoneyUtil;

public class OrderItem implements Billable {
    private final int orderItemId;
    private final int orderId;
    private final int foodId;
    private final String foodName;
    private final int quantity;
    private final double itemPrice;

    public OrderItem(int orderItemId, int orderId, int foodId, String foodName, int quantity, double itemPrice) {
        this.orderItemId = orderItemId;
        this.orderId = orderId;
        this.foodId = foodId;
        this.foodName = foodName;
        this.quantity = quantity;
        this.itemPrice = itemPrice;
    }

    public int getOrderItemId() { return orderItemId; }
    public int getOrderId() { return orderId; }
    public int getFoodId() { return foodId; }
    public String getFoodName() { return foodName; }
    public int getQuantity() { return quantity; }
    public double getItemPrice() { return itemPrice; }

    @Override public double getSubtotal() { return MoneyUtil.round2(itemPrice * quantity); }
}
