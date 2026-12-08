package com.canteen.ui;

import com.canteen.model.FoodItem;
import com.canteen.service.FoodService;
import com.canteen.util.CanteenException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Admin view for stock quantities and low-stock alerts. */
public class InventoryPanel extends JPanel implements Refreshable {
    private final FoodService foodService = new FoodService();
    private final DefaultTableModel model = Theme.model("ID", "Food item", "Stock", "Alert threshold", "Inventory status");
    private final JTable table = Theme.table(model);
    private final JLabel alertLabel = Theme.label(" ", Theme.BOLD, Theme.RED);
    private final List<FoodItem> items = new ArrayList<>();

    public InventoryPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(Theme.pageHeader("Inventory", "Track stock and replenish low items", null), BorderLayout.NORTH);
        alertLabel.setBorder(new EmptyBorder(0, 0, 6, 0));
        header.add(alertLabel, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);
        add(Theme.scroll(table), BorderLayout.CENTER);

        RoundButton update = RoundButton.primary("Update stock");
        RoundButton reload = RoundButton.light("Refresh");
        update.addActionListener(e -> updateSelected());
        reload.addActionListener(e -> refresh());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(update);
        buttons.add(reload);
        add(buttons, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        try {
            items.clear();
            items.addAll(foodService.getMenu("", 0));
        } catch (CanteenException e) {
            Theme.error(this, e.getMessage());
            return;
        }
        model.setRowCount(0);
        int lowStockCount = 0;
        for (FoodItem item : items) {
            boolean low = item.getStockQuantity() <= item.getLowStockThreshold();
            if (low) lowStockCount++;
            model.addRow(new Object[]{item.getFoodId(), item.getFoodName(), item.getStockQuantity(),
                    item.getLowStockThreshold(), low ? "LOW STOCK" : "In stock"});
        }
        alertLabel.setText(lowStockCount == 0 ? "All items are above their low-stock threshold."
                : lowStockCount + " item(s) need restocking.");
    }

    private void updateSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= items.size()) {
            Theme.info(this, "Select a food item first.");
            return;
        }
        FoodItem item = items.get(row);
        JSpinner quantity = new JSpinner(new SpinnerNumberModel(item.getStockQuantity(), 0, 1_000_000, 1));
        JSpinner threshold = new JSpinner(new SpinnerNumberModel(item.getLowStockThreshold(), 0, 1_000_000, 1));
        JPanel form = new JPanel(new java.awt.GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Current stock"));
        form.add(quantity);
        form.add(new JLabel("Low-stock threshold"));
        form.add(threshold);
        if (JOptionPane.showConfirmDialog(this, form, "Update " + item.getFoodName(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            foodService.updateInventory(item.getFoodId(), (Integer) quantity.getValue(),
                    (Integer) threshold.getValue());
            refresh();
        } catch (CanteenException e) {
            Theme.error(this, e.getMessage());
        }
    }
}
