package com.canteen.ui;

import com.canteen.model.User;
import com.canteen.service.Session;

/** Main window for the administrator. Refuses to open for anyone who is not an admin. */
public class AdminDashboard extends BaseDashboard {

    public AdminDashboard(User user) {
        super("Smart Canteen - Admin", "Smart Canteen", "Admin console", requireAdmin(user));

        addPage("home", "Dashboard", new AdminHomePanel());
        addPage("food", "Menu Items", new ManageFoodPanel());
        addPage("inventory", "Inventory", new InventoryPanel());
        addPage("orders", "Orders", new AdminOrdersPanel());
        addPage("students", "Students", new StudentsPanel());
        addPage("reports", "Sales Reports", new ReportsPanel());
        goTo("home");
    }

    /** Role-based access: stops non-admin users from ever creating this window. */
    private static User requireAdmin(User user) {
        if (user == null || !Session.isAdmin() || !"ADMIN".equals(user.getRole())) {
            throw new SecurityException("Unauthorized: administrator login required.");
        }
        return user;
    }
}
