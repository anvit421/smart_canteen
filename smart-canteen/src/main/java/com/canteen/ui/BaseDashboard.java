package com.canteen.ui;

import com.canteen.model.User;
import com.canteen.service.Session;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * Common window for Student and Admin dashboards: sidebar on the left,
 * CardLayout on the right (one "card" per page).
 */
public abstract class BaseDashboard extends JFrame {
    protected final Sidebar sidebar;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, Component> pages = new HashMap<>();
    private final List<String> keys = new ArrayList<>();

    protected BaseDashboard(String windowTitle, String brand, String tagline, User user) {
        super(windowTitle);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(980, 640));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout());

        sidebar = new Sidebar(brand, tagline, user.getFullName(), user.getDashboardTitle(), this::logout);
        content.setBackground(Theme.BG);
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
    }

    /** Registers a page and a sidebar button for it. */
    protected void addPage(String key, String menuText, JPanel page) {
        pages.put(key, page);
        keys.add(key);
        content.add(page, key);
        sidebar.addItem(menuText, () -> showPage(key));
    }

    protected void setPageButtonText(String key, String text) {
        sidebar.setItemText(keys.indexOf(key), text);
    }

    /** Click the sidebar item for this page (highlights it and shows the page). */
    public void goTo(String key) { sidebar.select(keys.indexOf(key)); }

    private void showPage(String key) {
        cards.show(content, key);
        Component page = pages.get(key);
        if (page instanceof Refreshable r) r.refresh();
    }

    protected void logout() {
        if (!Theme.confirm(this, "Do you want to log out?")) return;
        Session.logout();
        dispose();
        new LoginFrame().setVisible(true);
    }
}
