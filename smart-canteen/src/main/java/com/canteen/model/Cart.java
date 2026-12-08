package com.canteen.model;

import com.canteen.util.CanteenException;
import com.canteen.util.MoneyUtil;
import com.canteen.util.ValidationUtil;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Shopping cart kept in memory. Uses a LinkedHashMap (Collections) so items keep insertion order. */
public class Cart implements Billable {
    private final Map<Integer, CartItem> items = new LinkedHashMap<>();

    /** Adds one unit. */
    public void add(FoodItem food) throws CanteenException {
        add(food, 1);   // method overloading: same name, different parameters
    }

    public void add(FoodItem food, int quantity) throws CanteenException {
        if (food == null) throw new CanteenException("No food item selected.");
        if (!food.isAvailable()) throw new CanteenException(food.getFoodName() + " is currently unavailable.");
        if (quantity <= 0) throw new CanteenException("Quantity must be at least 1.");
        CartItem existing = items.get(food.getFoodId());
        int newQty = (existing == null ? 0 : existing.getQuantity()) + quantity;
        if (food.getStockQuantity() > 0 && newQty > food.getStockQuantity()) {
            throw new CanteenException("Only " + food.getStockQuantity() + " unit(s) of "
                    + food.getFoodName() + " are currently in stock.");
        }
        if (food.getStockQuantity() == 0) {
            throw new CanteenException(food.getFoodName() + " is out of stock.");
        }
        if (!ValidationUtil.isValidQuantity(newQty)) {
            throw new CanteenException("You can order at most " + ValidationUtil.MAX_QTY_PER_ITEM
                    + " units of one item.");
        }
        if (existing == null) items.put(food.getFoodId(), new CartItem(food, newQty));
        else existing.setQuantity(newQty);
    }

    public void increase(int foodId) throws CanteenException {
        CartItem ci = items.get(foodId);
        if (ci != null) add(ci.getFood(), 1);
    }

    /** Decreases by one; removes the item when it reaches zero. */
    public void decrease(int foodId) {
        CartItem ci = items.get(foodId);
        if (ci == null) return;
        if (ci.getQuantity() <= 1) items.remove(foodId);
        else ci.setQuantity(ci.getQuantity() - 1);
    }

    public void remove(int foodId) { items.remove(foodId); }
    public void clear() { items.clear(); }
    public boolean isEmpty() { return items.isEmpty(); }
    public List<CartItem> getItems() { return new ArrayList<>(items.values()); }

    public int getTotalQuantity() {
        int n = 0;
        for (CartItem ci : items.values()) n += ci.getQuantity();
        return n;
    }

    @Override
    public double getSubtotal() {
        double sum = 0;
        for (CartItem ci : items.values()) sum += ci.getSubtotal();
        return MoneyUtil.round2(sum);
    }
}
