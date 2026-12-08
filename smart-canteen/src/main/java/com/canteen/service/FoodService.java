package com.canteen.service;

import com.canteen.dao.FoodDAO;
import com.canteen.model.Category;
import com.canteen.model.FoodItem;
import com.canteen.util.CanteenException;
import com.canteen.util.DbErrors;
import com.canteen.util.ValidationUtil;
import java.sql.SQLException;
import java.util.List;

public class FoodService {
    private final FoodDAO foodDAO = new FoodDAO();

    // ----- read operations (any logged-in user) -----

    public List<FoodItem> getMenu(String keyword, int categoryId) throws CanteenException {
        Session.requireLogin();
        try {
            return foodDAO.search(keyword, categoryId);
        } catch (SQLException e) {
            throw DbErrors.wrap(e);
        }
    }

    public List<Category> getCategories() throws CanteenException {
        Session.requireLogin();
        try {
            return foodDAO.findAllCategories();
        } catch (SQLException e) {
            throw DbErrors.wrap(e);
        }
    }

    // ----- write operations (admin only) -----

    public void addFood(String name, String description, String priceText, Category category,
                        boolean available, String imagePath, String stockText, String thresholdText)
            throws CanteenException {
        Session.requireAdmin();
        FoodItem item = build(0, name, description, priceText, category, available, imagePath,
                stockText, thresholdText);
        try {
            foodDAO.insert(item);
        } catch (SQLException e) {
            throw DbErrors.wrap(e);
        }
    }

    public void updateFood(int foodId, String name, String description, String priceText, Category category,
                           boolean available, String imagePath, String stockText, String thresholdText)
            throws CanteenException {
        Session.requireAdmin();
        FoodItem item = build(foodId, name, description, priceText, category, available, imagePath,
                stockText, thresholdText);
        try {
            foodDAO.update(item);
        } catch (SQLException e) {
            throw DbErrors.wrap(e);
        }
    }

    public void deleteFood(int foodId) throws CanteenException {
        Session.requireAdmin();
        try {
            foodDAO.delete(foodId);
        } catch (SQLException e) {
            if (DbErrors.isConstraintViolation(e)) {
                throw new CanteenException("This item is part of past orders and cannot be deleted. "
                        + "Disable its availability instead.", e);
            }
            throw DbErrors.wrap(e);
        }
    }

    public void setAvailability(int foodId, boolean available) throws CanteenException {
        Session.requireAdmin();
        try {
            foodDAO.setAvailability(foodId, available);
        } catch (SQLException e) {
            throw DbErrors.wrap(e);
        }
    }

    public void updateInventory(int foodId, int quantity, int lowStockThreshold) throws CanteenException {
        Session.requireAdmin();
        if (quantity < 0) throw new CanteenException("Stock quantity cannot be negative.");
        if (lowStockThreshold < 0) throw new CanteenException("Low-stock threshold cannot be negative.");
        try {
            foodDAO.updateInventory(foodId, quantity, lowStockThreshold);
        } catch (SQLException e) {
            throw DbErrors.wrap(e);
        }
    }

    public void addCategory(String name) throws CanteenException {
        Session.requireAdmin();
        ValidationUtil.requireNotBlank(name, "Category name");
        try {
            foodDAO.insertCategory(name.trim());
        } catch (SQLException e) {
            if (DbErrors.isConstraintViolation(e)) throw new CanteenException("That category already exists.", e);
            throw DbErrors.wrap(e);
        }
    }

    public void renameCategory(int id, String name) throws CanteenException {
        Session.requireAdmin();
        ValidationUtil.requireNotBlank(name, "Category name");
        try {
            foodDAO.renameCategory(id, name.trim());
        } catch (SQLException e) {
            if (DbErrors.isConstraintViolation(e)) throw new CanteenException("That category already exists.", e);
            throw DbErrors.wrap(e);
        }
    }

    public void deleteCategory(int id) throws CanteenException {
        Session.requireAdmin();
        try {
            foodDAO.deleteCategory(id);
        } catch (SQLException e) {
            if (DbErrors.isConstraintViolation(e)) {
                throw new CanteenException("This category still has food items. Move or delete them first.", e);
            }
            throw DbErrors.wrap(e);
        }
    }

    private FoodItem build(int id, String name, String description, String priceText, Category category,
                           boolean available, String imagePath, String stockText, String thresholdText)
            throws CanteenException {
        ValidationUtil.requireNotBlank(name, "Food name");
        if (name.trim().length() > 100) throw new CanteenException("Food name is too long (max 100 characters).");
        double price = ValidationUtil.parsePrice(priceText);
        if (category == null) throw new CanteenException("Please choose a category.");
        FoodItem item = new FoodItem(name.trim(), description == null ? "" : description.trim(), price,
                category.getCategoryId(), available, ValidationUtil.isBlank(imagePath) ? null : imagePath.trim());
        item.setStockQuantity(parseNonNegativeInt(stockText, "Stock quantity"));
        item.setLowStockThreshold(parseNonNegativeInt(thresholdText, "Low-stock threshold"));
        item.setFoodId(id);
        return item;
    }

    private int parseNonNegativeInt(String value, String label) throws CanteenException {
        try {
            int parsed = Integer.parseInt(value.trim());
            if (parsed < 0) throw new NumberFormatException();
            return parsed;
        } catch (NumberFormatException e) {
            throw new CanteenException(label + " must be a non-negative whole number.");
        }
    }
}
