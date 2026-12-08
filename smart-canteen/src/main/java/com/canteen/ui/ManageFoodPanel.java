package com.canteen.ui;

import com.canteen.model.Category;
import com.canteen.model.FoodItem;
import com.canteen.service.FoodService;
import com.canteen.util.CanteenException;
import com.canteen.util.MoneyUtil;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Admin: add, edit, delete food items, switch availability, manage categories. */
public class ManageFoodPanel extends JPanel implements Refreshable {
    private final FoodService foodService = new FoodService();
    private final DefaultTableModel model = Theme.model("ID", "Name", "Category", "Price", "Available", "Stock", "Description");
    private final JTable table = Theme.table(model);
    private final JTextField searchField = Theme.field();
    private final List<FoodItem> items = new ArrayList<>();

    public ManageFoodPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        searchField.setPreferredSize(new Dimension(220, 38));
        RoundButton searchBtn = RoundButton.dark("Search");
        searchBtn.addActionListener(e -> refresh());
        searchField.addActionListener(e -> refresh());
        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchBox.setOpaque(false);
        searchBox.add(searchField);
        searchBox.add(searchBtn);
        add(Theme.pageHeader("Menu Items", "Add, edit and control what students can order", searchBox),
                BorderLayout.NORTH);

        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(6).setPreferredWidth(320);
        add(Theme.scroll(table), BorderLayout.CENTER);

        RoundButton add = RoundButton.primary("+ Add item");
        RoundButton edit = RoundButton.dark("Edit");
        RoundButton toggle = RoundButton.dark("Enable / Disable");
        RoundButton delete = RoundButton.danger("Delete");
        RoundButton categories = RoundButton.light("Manage categories");
        add.addActionListener(e -> openForm(null));
        edit.addActionListener(e -> { FoodItem f = selected(); if (f != null) openForm(f); });
        toggle.addActionListener(e -> toggleAvailability());
        delete.addActionListener(e -> deleteSelected());
        categories.addActionListener(e -> {
            Window w = SwingUtilities.getWindowAncestor(this);
            new CategoryDialog(w, foodService).setVisible(true);
            refresh();
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(add);
        buttons.add(edit);
        buttons.add(toggle);
        buttons.add(delete);
        buttons.add(categories);
        add(buttons, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        try {
            items.clear();
            items.addAll(foodService.getMenu(searchField.getText(), 0));
        } catch (CanteenException e) {
            Theme.error(this, e.getMessage());
            return;
        }
        model.setRowCount(0);
        for (FoodItem f : items) {
            model.addRow(new Object[]{f.getFoodId(), f.getFoodName(), f.getCategoryName(),
                    MoneyUtil.format(f.getPrice()), f.isAvailable() ? "Yes" : "No",
                    f.getStockQuantity(), f.getDescription()});
        }
    }

    private FoodItem selected() {
        int r = table.getSelectedRow();
        if (r < 0 || r >= items.size()) {
            Theme.info(this, "Please select a food item first.");
            return null;
        }
        return items.get(r);
    }

    private void openForm(FoodItem existing) {
        try {
            List<Category> cats = foodService.getCategories();
            FoodFormDialog dialog = new FoodFormDialog(SwingUtilities.getWindowAncestor(this), foodService, cats, existing);
            dialog.setVisible(true);
            if (dialog.isSaved()) refresh();
        } catch (CanteenException e) {
            Theme.error(this, e.getMessage());
        }
    }

    private void toggleAvailability() {
        FoodItem f = selected();
        if (f == null) return;
        try {
            foodService.setAvailability(f.getFoodId(), !f.isAvailable());
            int row = table.getSelectedRow();
            refresh();
            if (row >= 0 && row < model.getRowCount()) table.setRowSelectionInterval(row, row);
        } catch (CanteenException e) {
            Theme.error(this, e.getMessage());
        }
    }

    private void deleteSelected() {
        FoodItem f = selected();
        if (f == null) return;
        if (!Theme.confirm(this, "Delete \"" + f.getFoodName() + "\"? This cannot be undone.")) return;
        try {
            foodService.deleteFood(f.getFoodId());
            refresh();
        } catch (CanteenException e) {
            Theme.error(this, e.getMessage());
        }
    }
}
