package com.canteen.util;

public final class MoneyUtil {
    public static final String RUPEE = "\u20B9";

    private MoneyUtil() { }

    public static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    /** Formats like "₹210.00". */
    public static String format(double value) {
        return RUPEE + String.format("%.2f", value);
    }
}
