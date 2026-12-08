package com.canteen.dao;

import com.canteen.database.DatabaseConnection;
import com.canteen.model.Category;
import com.canteen.model.FoodItem;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** SQL for food_items and categories. */
public class FoodDAO {
    private static final String BASE_SELECT =
            "SELECT f.food_id, f.food_name, f.description, f.price, f.category_id, c.category_name, "
          + "f.availability, f.image_path, f.stock_quantity, f.low_stock_threshold "
          + "FROM food_items f JOIN categories c ON f.category_id = c.category_id";

    /** keyword and categoryId are optional filters (null / 0 = no filter). */
    public List<FoodItem> search(String keyword, int categoryId) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (f.food_name LIKE ? OR f.description LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
        }
        if (categoryId > 0) {
            sql.append(" AND f.category_id = ?");
            params.add(categoryId);
        }
        sql.append(" ORDER BY c.category_id, f.food_name");

        List<FoodItem> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public Optional<FoodItem> findById(int foodId) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(BASE_SELECT + " WHERE f.food_id = ?")) {
            ps.setInt(1, foodId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public int insert(FoodItem f) throws SQLException {
        String sql = "INSERT INTO food_items (food_name, description, price, category_id, availability, image_path, "
                   + "stock_quantity, low_stock_threshold) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, f.getFoodName());
            ps.setString(2, f.getDescription());
            ps.setDouble(3, f.getPrice());
            ps.setInt(4, f.getCategoryId());
            ps.setBoolean(5, f.isAvailable());
            ps.setString(6, f.getImagePath());
            ps.setInt(7, f.getStockQuantity());
            ps.setInt(8, f.getLowStockThreshold());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }

    public void update(FoodItem f) throws SQLException {
        String sql = "UPDATE food_items SET food_name=?, description=?, price=?, category_id=?, "
                   + "availability=?, image_path=?, stock_quantity=?, low_stock_threshold=? WHERE food_id=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, f.getFoodName());
            ps.setString(2, f.getDescription());
            ps.setDouble(3, f.getPrice());
            ps.setInt(4, f.getCategoryId());
            ps.setBoolean(5, f.isAvailable());
            ps.setString(6, f.getImagePath());
            ps.setInt(7, f.getStockQuantity());
            ps.setInt(8, f.getLowStockThreshold());
            ps.setInt(9, f.getFoodId());
            ps.executeUpdate();
        }
    }

    public void setAvailability(int foodId, boolean available) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE food_items SET availability=? WHERE food_id=?")) {
            ps.setBoolean(1, available);
            ps.setInt(2, foodId);
            ps.executeUpdate();
        }
    }

    public void updateInventory(int foodId, int quantity, int lowStockThreshold) throws SQLException {
        String sql = "UPDATE food_items SET stock_quantity=?, low_stock_threshold=? WHERE food_id=?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setInt(2, lowStockThreshold);
            ps.setInt(3, foodId);
            if (ps.executeUpdate() != 1) throw new SQLException("Food item not found.");
        }
    }

    public void delete(int foodId) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM food_items WHERE food_id=?")) {
            ps.setInt(1, foodId);
            ps.executeUpdate();
        }
    }

    // ---------------- categories ----------------

    public List<Category> findAllCategories() throws SQLException {
        List<Category> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM categories ORDER BY category_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(new Category(rs.getInt("category_id"), rs.getString("category_name")));
        }
        return list;
    }

    public void insertCategory(String name) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("INSERT INTO categories (category_name) VALUES (?)")) {
            ps.setString(1, name);
            ps.executeUpdate();
        }
    }

    public void renameCategory(int id, String name) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE categories SET category_name=? WHERE category_id=?")) {
            ps.setString(1, name);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void deleteCategory(int id) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM categories WHERE category_id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private FoodItem map(ResultSet rs) throws SQLException {
        return new FoodItem(rs.getInt("food_id"), rs.getString("food_name"), rs.getString("description"),
                rs.getDouble("price"), rs.getInt("category_id"), rs.getString("category_name"),
                rs.getBoolean("availability"), rs.getString("image_path"), rs.getInt("stock_quantity"),
                rs.getInt("low_stock_threshold"));
    }
}
