package com.canteen.ui;

import com.canteen.model.Category;
import com.canteen.service.FoodService;
import com.canteen.util.CanteenException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Admin: add / rename / delete food categories. */
public class CategoryDialog extends JDialog {
    private final FoodService foodService;
    private final DefaultTableModel model = Theme.model("ID", "Category name");
    private final JTable table = Theme.table(model);
    private final List<Category> categories = new ArrayList<>();

    public CategoryDialog(Window owner, FoodService foodService) {
        super(owner, "Manage categories", ModalityType.APPLICATION_MODAL);
        this.foodService = foodService;

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBorder(new EmptyBorder(18, 20, 14, 20));
        root.add(Theme.scroll(table), BorderLayout.CENTER);

        RoundButton add = RoundButton.primary("Add");
        RoundButton rename = RoundButton.dark("Rename");
        RoundButton delete = RoundButton.danger("Delete");
        RoundButton close = RoundButton.light("Close");
        add.addActionListener(e -> addCategory());
        rename.addActionListener(e -> renameCategory());
        delete.addActionListener(e -> deleteCategory());
        close.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(add);
        buttons.add(rename);
        buttons.add(delete);
        buttons.add(close);
        root.add(buttons, BorderLayout.SOUTH);

        setContentPane(root);
        setSize(460, 420);
        setLocationRelativeTo(owner);
        reload();
    }

    private void reload() {
        try {
            categories.clear();
            categories.addAll(foodService.getCategories());
            model.setRowCount(0);
            for (Category c : categories) model.addRow(new Object[]{c.getCategoryId(), c.getCategoryName()});
        } catch (CanteenException e) {
            Theme.error(this, e.getMessage());
        }
    }

    private Category selected() {
        int r = table.getSelectedRow();
        if (r < 0 || r >= categories.size()) {
            Theme.info(this, "Select a category first.");
            return null;
        }
        return categories.get(r);
    }

    private void addCategory() {
        String name = JOptionPane.showInputDialog(this, "New category name:");
        if (name == null) return;
        try {
            foodService.addCategory(name);
            reload();
        } catch (CanteenException e) {
            Theme.error(this, e.getMessage());
        }
    }

    private void renameCategory() {
        Category c = selected();
        if (c == null) return;
        String name = JOptionPane.showInputDialog(this, "New name for \"" + c.getCategoryName() + "\":", c.getCategoryName());
        if (name == null) return;
        try {
            foodService.renameCategory(c.getCategoryId(), name);
            reload();
        } catch (CanteenException e) {
            Theme.error(this, e.getMessage());
        }
    }

    private void deleteCategory() {
        Category c = selected();
        if (c == null) return;
        if (!Theme.confirm(this, "Delete category \"" + c.getCategoryName() + "\"?")) return;
        try {
            foodService.deleteCategory(c.getCategoryId());
            reload();
        } catch (CanteenException e) {
            Theme.error(this, e.getMessage());
        }
    }
}
