package com.canteen.util;

import java.util.regex.Pattern;

/** All input validation lives here so every screen validates the same way. */
public final class ValidationUtil {
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE = Pattern.compile("^\\d{10}$");
    private static final Pattern NAME = Pattern.compile("^[A-Za-z][A-Za-z .'-]{1,99}$");

    public static final double MAX_PRICE = 10_000;
    public static final int MAX_QTY_PER_ITEM = 20;

    private ValidationUtil() { }

    public static boolean isBlank(String s)        { return s == null || s.trim().isEmpty(); }
    public static boolean isValidEmail(String s)   { return s != null && EMAIL.matcher(s.trim()).matches(); }
    public static boolean isValidPhone(String s)   { return s != null && PHONE.matcher(s.trim()).matches(); }
    public static boolean isValidName(String s)    { return s != null && NAME.matcher(s.trim()).matches(); }
    public static boolean isValidPassword(String s){ return s != null && s.length() >= 6 && s.length() <= 64; }
    public static boolean isValidPrice(double p)   { return p > 0 && p <= MAX_PRICE && !Double.isNaN(p); }
    public static boolean isValidQuantity(int q)   { return q > 0 && q <= MAX_QTY_PER_ITEM; }

    /** Parses a price typed by the user. Throws CanteenException with a friendly message. */
    public static double parsePrice(String text) throws CanteenException {
        double p;
        try {
            p = Double.parseDouble(text.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new CanteenException("Price must be a number, for example 45 or 45.50.");
        }
        if (!isValidPrice(p)) {
            throw new CanteenException("Price must be greater than 0 and at most " + (int) MAX_PRICE + ".");
        }
        return p;
    }

    public static void requireNotBlank(String value, String fieldName) throws CanteenException {
        if (isBlank(value)) throw new CanteenException(fieldName + " cannot be empty.");
    }
}
