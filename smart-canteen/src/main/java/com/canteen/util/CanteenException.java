package com.canteen.util;

/** Checked exception used for every "expected" problem (bad input, access denied, DB failure). */
public class CanteenException extends Exception {
    public CanteenException(String message) { super(message); }
    public CanteenException(String message, Throwable cause) { super(message, cause); }
}
