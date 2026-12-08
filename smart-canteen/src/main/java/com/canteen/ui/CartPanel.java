package com.canteen.ui;

import com.canteen.model.Cart;
import com.canteen.model.CartItem;
import com.canteen.model.PaymentMethod;
import com.canteen.service.BillingService;
import com.canteen.service.OrderService;
import com.canteen.util.CanteenException;
import com.canteen.util.MoneyUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Cart table (+ / - / remove), live bill summary and the checkout button. */
public class CartPanel extends JPanel implements Refreshable {
    private final Cart cart;
    private final Runnable onCartChanged;
    private final Runnable onOrderPlaced;
    private final OrderService orderService = new OrderService();
    private final BillingService billingService = new BillingService();

    private final DefaultTableModel model = Theme.model("Item", "Price", "Qty", "Subtotal");
    private final JTable table = Theme.table(model);
    private final List<CartItem> rows = new ArrayList<>();

    private final JLabel subtotalVal = Theme.label("", Theme.BODY, Theme.TEXT);
    private final JLabel taxLabel = Theme.label("Tax", Theme.BODY, Theme.MUTED);
    private final JLabel taxVal = Theme.label("", Theme.BODY, Theme.TEXT);
    private final JLabel totalVal = Theme.label("", Theme.TITLE, Theme.ORANGE_DARK);
    private final JComboBox<PaymentMethod> payBox = new JComboBox<>(PaymentMethod.values());
    private final RoundButton placeBtn = RoundButton.primary("Place order");

    public CartPanel(Cart cart, Runnable onCartChanged, Runnable onOrderPlaced) {
        this.cart = cart;
        this.onCartChanged = onCartChanged;
        this.onOrderPlaced = onOrderPlaced;
        setLayout(new BorderLayout(16, 0));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(Theme.pageHeader("My Cart", "Change quantities, then check out", null), BorderLayout.NORTH);

        // ---- left: table + buttons ----
        table.getColumnModel().getColumn(0).setPreferredWidth(240);
        JPanel left = new JPanel(new BorderLayout(0, 12));
        left.setOpaque(false);
        left.add(Theme.scroll(table), BorderLayout.CENTER);

        RoundButton plus = RoundButton.dark("+  Add one");
        RoundButton minus = RoundButton.dark("-  Remove one");
        RoundButton remove = RoundButton.light("Remove item");
        RoundButton clear = RoundButton.light("Clear cart");
        plus.addActionListener(e -> changeSelected(true));
        minus.addActionListener(e -> changeSelected(false));
        remove.addActionListener(e -> removeSelected());
        clear.addActionListener(e -> {
            if (!cart.isEmpty() && Theme.confirm(this, "Remove everything from your cart?")) {
                cart.clear();
                cartChanged(-1);
            }
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(plus);
        buttons.add(minus);
        buttons.add(remove);
        buttons.add(clear);
        left.add(buttons, BorderLayout.SOUTH);

        JPanel center = new JPanel(new BorderLayout(16, 0));
        center.setOpaque(false);
        center.add(left, BorderLayout.CENTER);
        center.add(buildSummary(), BorderLayout.EAST);
        add(center, BorderLayout.CENTER);
    }

    private JPanel buildSummary() {
        RoundedPanel card = new RoundedPanel(16, Color.WHITE);
        card.setPreferredSize(new Dimension(330, 100));
        card.setBorder(new EmptyBorder(22, 22, 22, 22));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel title = Theme.label("Order summary", Theme.H2, Theme.NAVY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(title);
        card.add(Box.createVerticalStrut(16));
        card.add(row(Theme.label("Subtotal", Theme.BODY, Theme.MUTED), subtotalVal));
        card.add(Box.createVerticalStrut(8));
        card.add(row(taxLabel, taxVal));
        card.add(Box.createVerticalStrut(12));
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(sep);
        card.add(Box.createVerticalStrut(12));
        card.add(row(Theme.label("Total", Theme.H2, Theme.NAVY), totalVal));
        card.add(Box.createVerticalStrut(20));

        JPanel pay = Theme.fieldGroup("Payment method", payBox);
        card.add(pay);
        card.add(Box.createVerticalStrut(8));
        JLabel note = Theme.label(Theme.wrap("Demo note: UPI and Card are simulated - no real money is charged. "
                + "Cash is paid at the counter.", 235), Theme.SMALL, Theme.MUTED);
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(note);
        card.add(Box.createVerticalGlue());
        card.add(Box.createVerticalStrut(16));

        placeBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        placeBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        placeBtn.addActionListener(e -> placeOrder());
        card.add(placeBtn);
        return card;
    }

    private JPanel row(JLabel left, JLabel right) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(left, BorderLayout.WEST);
        p.add(right, BorderLayout.EAST);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return p;
    }

    @Override
    public void refresh() {
        rows.clear();
        rows.addAll(cart.getItems());
        model.setRowCount(0);
        for (CartItem ci : rows) {
            model.addRow(new Object[]{ci.getFood().getFoodName(), MoneyUtil.format(ci.getFood().getPrice()),
                    ci.getQuantity(), MoneyUtil.format(ci.getSubtotal())});
        }
        BillingService.Totals t = billingService.preview(cart);
        subtotalVal.setText(MoneyUtil.format(t.subtotal()));
        taxLabel.setText("Tax (" + Math.round(billingService.getTaxRate() * 100) + "%)");
        taxVal.setText(MoneyUtil.format(t.tax()));
        totalVal.setText(MoneyUtil.format(t.total()));
        placeBtn.setEnabled(!cart.isEmpty());
    }

    private CartItem selected() {
        int r = table.getSelectedRow();
        if (r < 0 || r >= rows.size()) {
            Theme.info(this, "Please select an item in the table first.");
            return null;
        }
        return rows.get(r);
    }

    private void changeSelected(boolean increase) {
        CartItem ci = selected();
        if (ci == null) return;
        int row = table.getSelectedRow();
        try {
            if (increase) cart.increase(ci.getFood().getFoodId());
            else cart.decrease(ci.getFood().getFoodId());
        } catch (CanteenException ex) {
            Theme.error(this, ex.getMessage());
        }
        cartChanged(row);
    }

    private void removeSelected() {
        CartItem ci = selected();
        if (ci == null) return;
        int row = table.getSelectedRow();
        cart.remove(ci.getFood().getFoodId());
        cartChanged(row);
    }

    /** Refresh and keep the same row selected so +/- can be clicked repeatedly. */
    private void cartChanged(int keepRow) {
        refresh();
        onCartChanged.run();
        if (keepRow >= 0 && model.getRowCount() > 0) {
            int r = Math.min(keepRow, model.getRowCount() - 1);
            table.setRowSelectionInterval(r, r);
        }
    }

    private void placeOrder() {
        PaymentMethod method = (PaymentMethod) payBox.getSelectedItem();
        BillingService.Totals t = billingService.preview(cart);
        if (!Theme.confirm(this, "Place this order for " + MoneyUtil.format(t.total()) + " using "
                + method.getLabel() + "?")) return;
        try {
            int orderId = orderService.placeOrder(cart, method);
            String bill = billingService.generateBill(orderId);
            cart.clear();
            refresh();
            onCartChanged.run();
            BillDialog.show(this, bill, "bill_" + com.canteen.model.Order.displayId(orderId) + ".txt");
            onOrderPlaced.run();
        } catch (CanteenException ex) {
            Theme.error(this, ex.getMessage());
        }
    }
}
