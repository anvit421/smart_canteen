package com.canteen.model;

import com.canteen.util.MoneyUtil;

/** Interface: anything that can produce a bill amount (Cart, CartItem, OrderItem). */
public interface Billable {
    double getSubtotal();

    /** Default method: shared behaviour that implementing classes inherit. */
    default double getTax(double rate) {
        return MoneyUtil.round2(getSubtotal() * rate);
    }

    default double getGrandTotal(double rate) {
        return MoneyUtil.round2(getSubtotal() + getTax(rate));
    }
}
