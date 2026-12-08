package com.canteen.ui;

import com.canteen.model.Order;
import com.canteen.model.OrderStatus;
import com.canteen.model.User;
import com.canteen.service.OrderService;
import com.canteen.util.CanteenException;
import com.canteen.util.MoneyUtil;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** Student dashboard home: welcome message, quick numbers and the latest order status. */
public class StudentHomePanel extends JPanel implements Refreshable {
    private final OrderService orderService = new OrderService();
    private final StatCard totalOrders = new StatCard("Total orders", Theme.NAVY);
    private final StatCard activeOrders = new StatCard("Active orders", Theme.BLUE);
    private final StatCard totalSpent = new StatCard("Total spent", Theme.ORANGE_DARK);
    private final JLabel latestTitle = Theme.label("No orders yet", Theme.H2, Theme.NAVY);
    private final JLabel latestMessage = Theme.label("Browse the menu and place your first order.", Theme.BODY, Theme.MUTED);

    public StudentHomePanel(User user, Runnable goMenu, Runnable goOrders) {
        setLayout(new BorderLayout());
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        String firstName = user.getFullName().trim().split("\\s+")[0];
        add(Theme.pageHeader("Hello, " + firstName + "!", "What would you like to eat today?", null), BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JPanel stats = new JPanel(new GridLayout(1, 3, 16, 0));
        stats.setOpaque(false);
        stats.add(totalOrders);
        stats.add(activeOrders);
        stats.add(totalSpent);
        stats.setAlignmentX(Component.LEFT_ALIGNMENT);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        RoundedPanel latest = new RoundedPanel(16, java.awt.Color.WHITE);
        latest.setLayout(new BoxLayout(latest, BoxLayout.Y_AXIS));
        latest.setBorder(new EmptyBorder(18, 22, 18, 22));
        latest.add(Theme.label("LATEST ORDER", Theme.SMALL, Theme.MUTED));
        latest.add(Box.createVerticalStrut(6));
        latest.add(latestTitle);
        latest.add(Box.createVerticalStrut(4));
        latest.add(latestMessage);
        latest.setAlignmentX(Component.LEFT_ALIGNMENT);
        latest.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        RoundButton menuBtn = RoundButton.primary("Browse menu");
        RoundButton ordersBtn = RoundButton.dark("View my orders");
        menuBtn.addActionListener(e -> goMenu.run());
        ordersBtn.addActionListener(e -> goOrders.run());
        JPanel buttons = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
        buttons.setOpaque(false);
        buttons.add(menuBtn);
        buttons.add(Box.createHorizontalStrut(12));
        buttons.add(ordersBtn);
        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttons.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        body.add(stats);
        body.add(Box.createVerticalStrut(18));
        body.add(latest);
        body.add(Box.createVerticalStrut(18));
        body.add(buttons);
        add(body, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        try {
            List<Order> orders = orderService.getMyOrders();
            int active = 0;
            double spent = 0;
            for (Order o : orders) {
                if (o.getStatus().isActive()) active++;
                if (o.getStatus() != OrderStatus.CANCELLED) spent += o.getTotalAmount();
            }
            totalOrders.setValue(String.valueOf(orders.size()));
            activeOrders.setValue(String.valueOf(active));
            totalSpent.setValue(MoneyUtil.format(spent));
            if (orders.isEmpty()) {
                latestTitle.setText("No orders yet");
                latestMessage.setText("Browse the menu and place your first order.");
            } else {
                Order o = orders.get(0);
                latestTitle.setText(o.getDisplayId() + "  -  " + o.getStatus().getLabel());
                latestMessage.setText(switch (o.getStatus()) {
                    case PENDING -> "Waiting for the canteen to accept your order.";
                    case ACCEPTED -> "Accepted - queue #" + o.getQueueNumber() + ", estimated wait "
                            + new OrderService().getEstimatedWaitMinutes(o.getOrderId()) + " min.";
                    case PREPARING -> "Your food is being prepared.";
                    case READY -> "Your order is ready! Please collect it from the counter.";
                    case COMPLETED -> "Collected. Enjoy your meal!";
                    case CANCELLED -> "This order was cancelled.";
                });
            }
        } catch (CanteenException e) {
            Theme.error(this, e.getMessage());
        }
    }
}
