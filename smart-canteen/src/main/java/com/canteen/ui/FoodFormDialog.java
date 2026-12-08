package com.canteen.ui;

import com.canteen.model.Category;
import com.canteen.model.FoodItem;
import com.canteen.service.FoodService;
import com.canteen.util.CanteenException;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/** Pop-up form used for both "Add item" and "Edit item". */
public class FoodFormDialog extends JDialog {
    private final FoodService foodService;
    private final FoodItem existing;
    private final JTextField nameField = Theme.field();
    private final JTextField descField = Theme.field();
    private final JTextField priceField = Theme.field();
    private final JTextField imageField = Theme.field();
    private final JTextField stockField = Theme.field();
    private final JTextField thresholdField = Theme.field();
    private final JComboBox<Category> categoryBox;
    private final JCheckBox availableBox = new JCheckBox("Available for ordering", true);
    private boolean saved;

    public FoodFormDialog(Window owner, FoodService foodService, List<Category> categories, FoodItem existing) {
        super(owner, existing == null ? "Add food item" : "Edit food item", ModalityType.APPLICATION_MODAL);
        this.foodService = foodService;
        this.existing = existing;
        categoryBox = new JComboBox<>(categories.toArray(new Category[0]));

        if (existing != null) {
            nameField.setText(existing.getFoodName());
            descField.setText(existing.getDescription());
            priceField.setText(String.valueOf(existing.getPrice()));
            imageField.setText(existing.getImagePath() == null ? "" : existing.getImagePath());
            stockField.setText(String.valueOf(existing.getStockQuantity()));
            thresholdField.setText(String.valueOf(existing.getLowStockThreshold()));
            availableBox.setSelected(existing.isAvailable());
            for (Category c : categories) {
                if (c.getCategoryId() == existing.getCategoryId()) categoryBox.setSelectedItem(c);
            }
            if (existing == null) {
                stockField.setText("0");
                thresholdField.setText("10");
            }
        }

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(22, 24, 12, 24));
        form.add(Theme.fieldGroup("Food name", nameField));
        form.add(Box.createVerticalStrut(10));
        form.add(Theme.fieldGroup("Description", descField));
        form.add(Box.createVerticalStrut(10));
        form.add(Theme.fieldGroup("Price (\u20B9)", priceField));
        form.add(Box.createVerticalStrut(10));
        form.add(Theme.fieldGroup("Category", categoryBox));
        form.add(Box.createVerticalStrut(10));
        form.add(Theme.fieldGroup("Image file name (optional, from resources/images)", imageField));
        form.add(Box.createVerticalStrut(10));
        form.add(Theme.fieldGroup("Stock quantity", stockField));
        form.add(Box.createVerticalStrut(10));
        form.add(Theme.fieldGroup("Low-stock alert threshold", thresholdField));
        form.add(Box.createVerticalStrut(10));
        availableBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(availableBox);

        RoundButton save = RoundButton.primary("Save");
        RoundButton cancel = RoundButton.light("Cancel");
        save.addActionListener(e -> save());
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttons.add(cancel);
        buttons.add(save);

        setLayout(new java.awt.BorderLayout());
        add(form, java.awt.BorderLayout.CENTER);
        add(buttons, java.awt.BorderLayout.SOUTH);
        getRootPane().setDefaultButton(save);
        setSize(new Dimension(440, 650));
        setLocationRelativeTo(owner);
    }

    private void save() {
        try {
            Category cat = (Category) categoryBox.getSelectedItem();
            if (existing == null) {
                foodService.addFood(nameField.getText(), descField.getText(), priceField.getText(), cat,
                        availableBox.isSelected(), imageField.getText(), stockField.getText(),
                        thresholdField.getText());
            } else {
                foodService.updateFood(existing.getFoodId(), nameField.getText(), descField.getText(),
                        priceField.getText(), cat, availableBox.isSelected(), imageField.getText(),
                        stockField.getText(), thresholdField.getText());
            }
            saved = true;
            dispose();
        } catch (CanteenException e) {
            Theme.error(this, e.getMessage());
        }
    }

    public boolean isSaved() { return saved; }
}
