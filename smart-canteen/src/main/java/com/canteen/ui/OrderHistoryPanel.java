package com.canteen.ui;

import com.canteen.model.Order;
import com.canteen.service.BillingService;
import com.canteen.service.OrderService;
import com.canteen.util.AppConfig;
import com.canteen.util.CanteenException;
import com.canteen.util.MoneyUtil;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Student's order history. Status column refreshes automatically, so students can track orders live. */
public class OrderHistoryPanel extends JPanel implements Refreshable {
    private final OrderService orderService = new OrderService();
    private final BillingService billingService = new BillingService();
    private final DefaultTableModel model = Theme.model("Order ID", "Queue #", "Est. wait", "Date", "Payment", "Total", "Status");
    private final JTable table = Theme.table(model);
    private final List<Order> orders = new ArrayList<>();

    public OrderHistoryPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        int secs = Math.max(3, AppConfig.getInt("refresh.seconds", 10));
        add(Theme.pageHeader("My Orders", "Status updates automatically every " + secs + " seconds", null),
                BorderLayout.NORTH);
        add(Theme.scroll(table), BorderLayout.CENTER);

        RoundButton view = RoundButton.dark("View bill");
        RoundButton cancel = RoundButton.danger("Cancel order");
        RoundButton reload = RoundButton.light("Refresh");
        view.addActionListener(e -> viewBill());
        cancel.addActionListener(e -> cancelOrder());
        reload.addActionListener(e -> refresh());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(view);
        buttons.add(cancel);
        buttons.add(reload);
        buttons.add(new JLabel("   Only 'Pending' orders can be cancelled."));
        add(buttons, BorderLayout.SOUTH);

        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) viewBill(); }
        });
        Timer timer = new Timer(secs * 1000, e -> { if (isShowing()) refresh(); });
        timer.start();
    }

    @Override
    public void refresh() {
        int keepId = selectedOrderId();
        try {
            orders.clear();
            orders.addAll(orderService.getMyOrders());
        } catch (CanteenException e) {
            Theme.error(this, e.getMessage());
            return;
        }
        model.setRowCount(0);
        int reselect = -1;
        for (int i = 0; i < orders.size(); i++) {
            Order o = orders.get(i);
            int wait = 0;
            try {
                wait = orderService.getEstimatedWaitMinutes(o.getOrderId());
            } catch (CanteenException e) {
                Theme.error(this, e.getMessage());
                return;
            }
            model.addRow(new Object[]{o.getDisplayId(), o.getQueueNumber(),
                    o.getStatus().isActive() ? wait + " min" : "—",
                    o.getOrderDate().format(Theme.DATE_TIME), o.getPaymentMethod().getLabel(),
                    MoneyUtil.format(o.getTotalAmount()), o.getStatus()});
            if (o.getOrderId() == keepId) reselect = i;
        }
        if (reselect >= 0) table.setRowSelectionInterval(reselect, reselect);
    }

    private int selectedOrderId() {
        int r = table.getSelectedRow();
        return (r < 0 || r >= orders.size()) ? -1 : orders.get(r).getOrderId();
    }

    private void viewBill() {
        int id = selectedOrderId();
        if (id < 0) { Theme.info(this, "Select an order first."); return; }
        try {
            BillDialog.show(this, billingService.generateBill(id), "bill_" + Order.displayId(id) + ".txt");
        } catch (CanteenException e) {
            Theme.error(this, e.getMessage());
        }
    }

    private void cancelOrder() {
        int id = selectedOrderId();
        if (id < 0) { Theme.info(this, "Select an order first."); return; }
        if (!Theme.confirm(this, "Cancel order " + Order.displayId(id) + "?")) return;
        try {
            if (orderService.cancelMyOrder(id)) Theme.info(this, "Order cancelled.");
            else Theme.error(this, "Only orders that are still 'Pending' can be cancelled.");
            refresh();
        } catch (CanteenException e) {
            Theme.error(this, e.getMessage());
        }
    }
}
