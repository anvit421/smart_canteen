package com.canteen.ui;

import com.canteen.model.Cart;
import com.canteen.model.User;

/** Main window for a logged-in student. */
public class StudentDashboard extends BaseDashboard {
    private final Cart cart = new Cart();   // one cart shared by the Menu and Cart pages

    public StudentDashboard(User user) {
        super("Smart Canteen - Student", "Smart Canteen", "Student portal", user);

        addPage("home", "Dashboard", new StudentHomePanel(user, () -> goTo("menu"), () -> goTo("orders")));
        addPage("menu", "Food Menu", new MenuPanel(cart, this::updateCartBadge));
        addPage("cart", "My Cart", new CartPanel(cart, this::updateCartBadge, () -> goTo("orders")));
        addPage("orders", "My Orders", new OrderHistoryPanel());
        addPage("profile", "My Profile", new ProfilePanel(user));
        goTo("home");
    }

    private void updateCartBadge() {
        int n = cart.getTotalQuantity();
        setPageButtonText("cart", n == 0 ? "My Cart" : "My Cart (" + n + ")");
    }
}
