package com.canteen.ui;

import com.canteen.model.Order;
import com.canteen.model.OrderStatus;
import com.canteen.service.BillingService;
import com.canteen.service.OrderService;
import com.canteen.util.AppConfig;
import com.canteen.util.CanteenException;
import com.canteen.util.MoneyUtil;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Admin: see every order, view its bill/details and update its status. Auto-refreshes. */
public class AdminOrdersPanel extends JPanel implements Refreshable {
    private final OrderService orderService = new OrderService();
    private final BillingService billingService = new BillingService();
    private final DefaultTableModel model = Theme.model("Order ID", "Student", "Date", "Payment", "Total", "Status");
    private final JTable table = Theme.table(model);
    private final List<Order> orders = new ArrayList<>();
    private final JComboBox<String> filterBox = new JComboBox<>();
    private final JComboBox<OrderStatus> statusBox = new JComboBox<>(OrderStatus.values());

    public AdminOrdersPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        filterBox.addItem("All statuses");
        for (OrderStatus s : OrderStatus.values()) filterBox.addItem(s.getLabel());
        filterBox.setPreferredSize(new Dimension(160, 38));
        filterBox.addActionListener(e -> refresh());
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filter.setOpaque(false);
        filter.add(new JLabel("Show:"));
        filter.add(filterBox);
        add(Theme.pageHeader("Orders", "New orders appear here automatically", filter), BorderLayout.NORTH);
        add(Theme.scroll(table), BorderLayout.CENTER);

        statusBox.setPreferredSize(new Dimension(150, 38));
        RoundButton update = RoundButton.primary("Update status");
        RoundButton details = RoundButton.dark("View details / bill");
        RoundButton reload = RoundButton.light("Refresh");
        update.addActionListener(e -> updateStatus());
        details.addActionListener(e -> viewDetails());
        reload.addActionListener(e -> refresh());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(new JLabel("Set selected order to:"));
        buttons.add(statusBox);
        buttons.add(update);
        buttons.add(details);
        buttons.add(reload);
        add(buttons, BorderLayout.SOUTH);

        // when an order is selected, pre-pick the next logical status
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int r = table.getSelectedRow();
            if (r < 0 || r >= orders.size()) return;
            statusBox.setSelectedItem(switch (orders.get(r).getStatus()) {
                case PENDING -> OrderStatus.ACCEPTED;
                case ACCEPTED -> OrderStatus.PREPARING;
                case PREPARING -> OrderStatus.READY;
                case READY -> OrderStatus.COMPLETED;
                default -> orders.get(r).getStatus();
            });
        });

        int secs = Math.max(3, AppConfig.getInt("refresh.seconds", 10));
        new Timer(secs * 1000, e -> { if (isShowing()) refresh(); }).start();
    }

    @Override
    public void refresh() {
        int keepId = selectedOrderId();
        int idx = filterBox.getSelectedIndex();
        OrderStatus filter = idx <= 0 ? null : OrderStatus.values()[idx - 1];
        try {
            orders.clear();
            orders.addAll(orderService.getAllOrders(filter));
        } catch (CanteenException e) {
            Theme.error(this, e.getMessage());
            return;
        }
        model.setRowCount(0);
        int reselect = -1;
        for (int i = 0; i < orders.size(); i++) {
            Order o = orders.get(i);
            model.addRow(new Object[]{o.getDisplayId(), o.getStudentName(), o.getOrderDate().format(Theme.DATE_TIME),
                    o.getPaymentMethod().getLabel(), MoneyUtil.format(o.getTotalAmount()), o.getStatus()});
            if (o.getOrderId() == keepId) reselect = i;
        }
        if (reselect >= 0) table.setRowSelectionInterval(reselect, reselect);
    }

    private int selectedOrderId() {
        int r = table.getSelectedRow();
        return (r < 0 || r >= orders.size()) ? -1 : orders.get(r).getOrderId();
    }

    private void updateStatus() {
        int id = selectedOrderId();
        if (id < 0) { Theme.info(this, "Select an order first."); return; }
        try {
            orderService.updateStatus(id, (OrderStatus) statusBox.getSelectedItem());
            refresh();
        } catch (CanteenException e) {
            Theme.error(this, e.getMessage());
        }
    }

    private void viewDetails() {
        int id = selectedOrderId();
        if (id < 0) { Theme.info(this, "Select an order first."); return; }
        try {
            BillDialog.show(this, billingService.generateBill(id), "bill_" + Order.displayId(id) + ".txt");
        } catch (CanteenException e) {
            Theme.error(this, e.getMessage());
        }
    }
}
