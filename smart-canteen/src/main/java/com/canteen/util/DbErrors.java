package com.canteen.util;

import java.sql.SQLException;

/** Turns raw SQLExceptions into friendly CanteenExceptions. */
public final class DbErrors {
    private DbErrors() { }

    public static CanteenException wrap(SQLException e) {
        String state = e.getSQLState();
        if (state != null && state.startsWith("08")) {
            return new CanteenException("Cannot open the local database. Check db.url in application.properties "
                    + "and ensure its parent folder is writable.", e);
        }
        return new CanteenException("Database error: " + e.getMessage(), e);
    }

    /** True for constraint problems such as duplicate email or deleting a row that is still referenced. */
    public static boolean isConstraintViolation(SQLException e) {
        String state = e.getSQLState();
        int errorCode = e.getErrorCode();
        return (state != null && state.startsWith("23"))
                || (errorCode & 0xff) == 19
                || (e.getMessage() != null && e.getMessage().contains("constraint failed"));
    }
}
