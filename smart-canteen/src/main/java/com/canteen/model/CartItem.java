package com.canteen.model;

import com.canteen.util.MoneyUtil;

public class CartItem implements Billable {
    private final FoodItem food;
    private int quantity;

    public CartItem(FoodItem food, int quantity) {
        this.food = food;
        this.quantity = quantity;
    }

    public FoodItem getFood() { return food; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    @Override public double getSubtotal() { return MoneyUtil.round2(food.getPrice() * quantity); }
}
