package com.canteen.ui;

import com.canteen.dao.OrderDAO;
import com.canteen.model.Order;
import com.canteen.service.OrderService;
import com.canteen.util.CanteenException;
import com.canteen.util.MoneyUtil;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Admin dashboard: summary cards + the latest orders. */
public class AdminHomePanel extends JPanel implements Refreshable {
    private final OrderService orderService = new OrderService();
    private final StatCard students = new StatCard("Registered students", Theme.NAVY);
    private final StatCard totalOrders = new StatCard("Total orders", Theme.BLUE);
    private final StatCard todayOrders = new StatCard("Today's orders", Theme.AMBER);
    private final StatCard todayRevenue = new StatCard("Today's revenue", Theme.GREEN);
    private final StatCard pending = new StatCard("Pending orders", Theme.RED);
    private final StatCard totalRevenue = new StatCard("Total revenue", Theme.ORANGE_DARK);
    private final DefaultTableModel model = Theme.model("Order ID", "Student", "Date", "Total", "Status");
    private final JTable table = Theme.table(model);

    public AdminHomePanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));
        add(Theme.pageHeader("Dashboard", "Today at a glance", null), BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(2, 3, 16, 16));
        cards.setOpaque(false);
        cards.setPreferredSize(new Dimension(100, 220));
        cards.add(students);
        cards.add(totalOrders);
        cards.add(todayOrders);
        cards.add(todayRevenue);
        cards.add(pending);
        cards.add(totalRevenue);

        JPanel recent = new JPanel(new BorderLayout(0, 8));
        recent.setOpaque(false);
        recent.add(Theme.label("Latest orders", Theme.H2, Theme.NAVY), BorderLayout.NORTH);
        recent.add(Theme.scroll(table), BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 18));
        center.setOpaque(false);
        center.add(cards, BorderLayout.NORTH);
        center.add(recent, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        new Timer(Math.max(3, com.canteen.util.AppConfig.getInt("refresh.seconds", 10)) * 1000,
                e -> { if (isShowing()) refresh(); }).start();
    }

    @Override
    public void refresh() {
        try {
            OrderDAO.Stats s = orderService.getStats();
            students.setValue(String.valueOf(orderService.countStudents()));
            totalOrders.setValue(String.valueOf(s.totalOrders()));
            todayOrders.setValue(String.valueOf(s.todayOrders()));
            todayRevenue.setValue(MoneyUtil.format(s.todayRevenue()));
            pending.setValue(String.valueOf(s.pendingOrders()));
            totalRevenue.setValue(MoneyUtil.format(s.totalRevenue()));

            List<Order> all = orderService.getAllOrders(null);
            model.setRowCount(0);
            for (Order o : all.subList(0, Math.min(8, all.size()))) {
                model.addRow(new Object[]{o.getDisplayId(), o.getStudentName(), o.getOrderDate().format(Theme.DATE_TIME),
                        MoneyUtil.format(o.getTotalAmount()), o.getStatus()});
            }
        } catch (CanteenException e) {
            Theme.error(this, e.getMessage());
        }
    }
}
