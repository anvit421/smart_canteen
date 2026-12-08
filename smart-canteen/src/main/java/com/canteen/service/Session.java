package com.canteen.service;

import com.canteen.model.User;
import com.canteen.util.CanteenException;

/** Remembers who is logged in. Services use it for role-based access control. */
public final class Session {
    private static User currentUser;

    private Session() { }

    public static synchronized void login(User user) { currentUser = user; }
    public static synchronized void logout() { currentUser = null; }
    public static synchronized User getCurrentUser() { return currentUser; }
    public static synchronized boolean isLoggedIn() { return currentUser != null; }
    public static synchronized boolean isAdmin() { return currentUser != null && "ADMIN".equals(currentUser.getRole()); }

    public static User requireLogin() throws CanteenException {
        User u = getCurrentUser();
        if (u == null) throw new CanteenException("Please log in first.");
        return u;
    }

    public static void requireAdmin() throws CanteenException {
        if (!isAdmin()) throw new CanteenException("Access denied: administrator login required.");
    }
}
