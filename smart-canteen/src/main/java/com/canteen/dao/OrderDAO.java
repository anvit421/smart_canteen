package com.canteen.dao;

import com.canteen.database.DatabaseConnection;
import com.canteen.model.Cart;
import com.canteen.model.CartItem;
import com.canteen.model.Order;
import com.canteen.model.OrderItem;
import com.canteen.model.OrderStatus;
import com.canteen.model.Payment;
import com.canteen.model.PaymentMethod;
import com.canteen.util.CanteenException;
import com.canteen.util.AppConfig;
import com.canteen.util.MoneyUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** SQL for orders, order_items and payments. */
public class OrderDAO {

    // Small immutable result holders (Java records) used by dashboards and reports
    public record Stats(int totalOrders, int todayOrders, double todayRevenue, double totalRevenue, int pendingOrders) { }
    public record DailySales(LocalDate date, int orders, double revenue) { }
    public record MonthlySales(YearMonth month, int orders, double revenue) { }
    public record PeakHour(int hour, int orders, double revenue) { }
    public record TopItem(String foodName, int quantitySold, double revenue) { }

    private static final String ORDER_SELECT =
            "SELECT o.order_id, o.user_id, u.full_name, o.order_date, o.total_amount, o.order_status, "
          + "o.payment_method, (SELECT COUNT(*) FROM orders q WHERE DATE(q.order_date)=DATE(o.order_date) "
          + "AND q.order_id<o.order_id AND q.order_status IN "
          + "('PENDING','ACCEPTED','PREPARING','READY')) AS orders_ahead "
          + "FROM orders o JOIN users u ON o.user_id = u.user_id";

    /**
     * Places an order inside ONE database transaction:
     * orders + order_items + payments are all saved, or nothing is saved (rollback).
     * Prices are re-read from the database, so a tampered cart can never change the price.
     * @return the new order id
     */
    public int placeOrder(int userId, Cart cart, PaymentMethod method, double taxRate)
            throws SQLException, CanteenException {
        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);                       // start transaction
            try {
                List<OrderItem> lines = new ArrayList<>();
                double subtotal = 0;
                String priceSql = "SELECT food_name, price, availability, stock_quantity "
                                 + "FROM food_items WHERE food_id = ?";
                try (PreparedStatement ps = con.prepareStatement(priceSql)) {
                    for (CartItem ci : cart.getItems()) {
                        ps.setInt(1, ci.getFood().getFoodId());
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                throw new CanteenException(ci.getFood().getFoodName() + " no longer exists.");
                            }
                            if (!rs.getBoolean("availability")) {
                                throw new CanteenException(rs.getString("food_name") + " is no longer available. "
                                        + "Please remove it from your cart.");
                            }
                            int stock = rs.getInt("stock_quantity");
                            if (stock < ci.getQuantity()) {
                                throw new CanteenException(rs.getString("food_name") + " has only " + stock
                                        + " unit(s) left. Please update your cart.");
                            }
                            double price = rs.getDouble("price");
                            OrderItem line = new OrderItem(0, 0, ci.getFood().getFoodId(),
                                    rs.getString("food_name"), ci.getQuantity(), price);
                            subtotal += line.getSubtotal();
                            lines.add(line);
                        }
                    }
                }
                double total = MoneyUtil.round2(subtotal + subtotal * taxRate);

                String stockSql = "UPDATE food_items SET stock_quantity=stock_quantity-? "
                                + "WHERE food_id=? AND availability=TRUE AND stock_quantity>=?";
                try (PreparedStatement ps = con.prepareStatement(stockSql)) {
                    for (OrderItem line : lines) {
                        ps.setInt(1, line.getQuantity());
                        ps.setInt(2, line.getFoodId());
                        ps.setInt(3, line.getQuantity());
                        if (ps.executeUpdate() != 1) {
                            throw new CanteenException(line.getFoodName()
                                    + " stock changed during checkout. Please refresh your menu.");
                        }
                    }
                }

                int orderId;
                String orderSql = "INSERT INTO orders (user_id, total_amount, order_status, payment_method) "
                                + "VALUES (?, ?, 'PENDING', ?)";
                try (PreparedStatement ps = con.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, userId);
                    ps.setDouble(2, total);
                    ps.setString(3, method.name());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("Could not create order id.");
                        orderId = keys.getInt(1);
                    }
                }

                String itemSql = "INSERT INTO order_items (order_id, food_id, quantity, item_price, subtotal) "
                               + "VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(itemSql)) {
                    for (OrderItem line : lines) {
                        ps.setInt(1, orderId);
                        ps.setInt(2, line.getFoodId());
                        ps.setInt(3, line.getQuantity());
                        ps.setDouble(4, line.getItemPrice());
                        ps.setDouble(5, line.getSubtotal());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                // Simulated payment: UPI/Card are marked PAID instantly; cash stays PENDING until counter payment.
                String paySql = "INSERT INTO payments (order_id, amount, payment_method, payment_status) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = con.prepareStatement(paySql)) {
                    ps.setInt(1, orderId);
                    ps.setDouble(2, total);
                    ps.setString(3, method.name());
                    ps.setString(4, method.isSimulated() ? "PAID" : "PENDING");
                    ps.executeUpdate();
                }

                con.commit();                               // everything succeeded
                return orderId;
            } catch (SQLException | CanteenException | RuntimeException e) {
                con.rollback();                             // something failed: undo everything
                throw e;
            }
        }
    }

    public List<Order> findByUser(int userId) throws SQLException {
        return queryOrders(ORDER_SELECT + " WHERE o.user_id = ? ORDER BY o.order_date DESC, o.order_id DESC", userId);
    }

    /** status == null returns all orders. */
    public List<Order> findAll(OrderStatus status) throws SQLException {
        if (status == null) return queryOrders(ORDER_SELECT + " ORDER BY o.order_date DESC, o.order_id DESC");
        return queryOrders(ORDER_SELECT + " WHERE o.order_status = ? ORDER BY o.order_date DESC, o.order_id DESC",
                status.name());
    }

    public Optional<Order> findById(int orderId) throws SQLException {
        List<Order> list = queryOrders(ORDER_SELECT + " WHERE o.order_id = ?", orderId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public List<OrderItem> findItems(int orderId) throws SQLException {
        String sql = "SELECT oi.order_item_id, oi.order_id, oi.food_id, f.food_name, oi.quantity, oi.item_price "
                   + "FROM order_items oi JOIN food_items f ON oi.food_id = f.food_id "
                   + "WHERE oi.order_id = ? ORDER BY oi.order_item_id";
        List<OrderItem> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new OrderItem(rs.getInt(1), rs.getInt(2), rs.getInt(3), rs.getString(4),
                            rs.getInt(5), rs.getDouble(6)));
                }
            }
        }
        return list;
    }

    public Optional<Payment> findPayment(int orderId) throws SQLException {
        String sql = "SELECT * FROM payments WHERE order_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                return Optional.of(new Payment(rs.getInt("payment_id"), rs.getInt("order_id"),
                        rs.getDouble("amount"), PaymentMethod.valueOf(rs.getString("payment_method")),
                        rs.getString("payment_status"), rs.getTimestamp("payment_date").toLocalDateTime()));
            }
        }
    }

    public void updateStatus(int orderId, OrderStatus status) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE orders SET order_status=? WHERE order_id=? "
                                + "AND order_status NOT IN ('COMPLETED','CANCELLED')")) {
                    ps.setString(1, status.name());
                    ps.setInt(2, orderId);
                    if (ps.executeUpdate() != 1) throw new SQLException("Order was already completed or cancelled.");
                }
                if (status == OrderStatus.CANCELLED) {
                    restoreStock(con, orderId);
                } else if (status == OrderStatus.COMPLETED) {
                    // Cash is collected when the student picks up the food.
                    try (PreparedStatement p2 = con.prepareStatement(
                            "UPDATE payments SET payment_status='PAID' WHERE order_id=?")) {
                        p2.setInt(1, orderId);
                        p2.executeUpdate();
                    }
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /** Student cancel: allowed only for the student's own order and only while it is still PENDING. */
    public boolean cancelIfPending(int orderId, int userId) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int updated;
                String sql = "UPDATE orders SET order_status='CANCELLED' "
                           + "WHERE order_id=? AND user_id=? AND order_status='PENDING'";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, orderId);
                    ps.setInt(2, userId);
                    updated = ps.executeUpdate();
                }
                if (updated == 1) restoreStock(con, orderId);
                con.commit();
                return updated == 1;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private void restoreStock(Connection con, int orderId) throws SQLException {
        String sql = "UPDATE food_items SET stock_quantity=stock_quantity + "
                   + "(SELECT COALESCE(SUM(quantity), 0) FROM order_items "
                   + "WHERE order_id=? AND food_id=food_items.food_id) "
                   + "WHERE food_id IN (SELECT food_id FROM order_items WHERE order_id=?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setInt(2, orderId);
            ps.executeUpdate();
        }
    }

    // ---------------- statistics & reports (cancelled orders are not revenue) ----------------

    public Stats getStats() throws SQLException {
        String sql = "SELECT COUNT(*), "
                   + "COALESCE(SUM(CASE WHEN DATE(order_date)=? THEN 1 ELSE 0 END),0), "
                   + "COALESCE(SUM(CASE WHEN DATE(order_date)=? AND order_status<>'CANCELLED' THEN total_amount ELSE 0 END),0), "
                   + "COALESCE(SUM(CASE WHEN order_status<>'CANCELLED' THEN total_amount ELSE 0 END),0), "
                   + "COALESCE(SUM(CASE WHEN order_status='PENDING' THEN 1 ELSE 0 END),0) FROM orders";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String today = LocalDate.now().toString();
            ps.setString(1, today);
            ps.setString(2, today);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return new Stats(rs.getInt(1), rs.getInt(2), rs.getDouble(3), rs.getDouble(4), rs.getInt(5));
            }
        }
    }

    public List<DailySales> salesByDay(int days) throws SQLException {
        String sql = "SELECT DATE(order_date) d, COUNT(*), SUM(total_amount) FROM orders "
                   + "WHERE order_status<>'CANCELLED' AND order_date >= ? "
                   + "GROUP BY DATE(order_date) ORDER BY d DESC";
        List<DailySales> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, LocalDate.now().minusDays(days).toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new DailySales(LocalDate.parse(rs.getString(1)), rs.getInt(2), rs.getDouble(3)));
                }
            }
        }
        return list;
    }

    public List<TopItem> topItems(int limit) throws SQLException {
        String sql = "SELECT f.food_name, SUM(oi.quantity), SUM(oi.subtotal) "
                   + "FROM order_items oi JOIN orders o ON oi.order_id = o.order_id "
                   + "JOIN food_items f ON oi.food_id = f.food_id "
                   + "WHERE o.order_status<>'CANCELLED' "
                   + "GROUP BY f.food_id, f.food_name ORDER BY SUM(oi.quantity) DESC LIMIT ?";
        List<TopItem> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(new TopItem(rs.getString(1), rs.getInt(2), rs.getDouble(3)));
            }
        }
        return list;
    }

    public List<MonthlySales> salesByMonth(int months) throws SQLException {
        String sql = "SELECT CAST(strftime('%Y', order_date) AS INTEGER) y, "
                   + "CAST(strftime('%m', order_date) AS INTEGER) m, COUNT(*), SUM(total_amount) "
                   + "FROM orders WHERE order_status<>'CANCELLED' "
                   + "AND order_date >= ? "
                   + "GROUP BY strftime('%Y', order_date), strftime('%m', order_date) ORDER BY y DESC, m DESC";
        List<MonthlySales> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, LocalDate.now().minusMonths(months).toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new MonthlySales(YearMonth.of(rs.getInt(1), rs.getInt(2)),
                            rs.getInt(3), rs.getDouble(4)));
                }
            }
        }
        return list;
    }

    public List<PeakHour> salesByHour() throws SQLException {
        String sql = "SELECT CAST(strftime('%H', order_date) AS INTEGER), COUNT(*), SUM(total_amount) FROM orders "
                   + "WHERE order_status<>'CANCELLED' GROUP BY strftime('%H', order_date) "
                   + "ORDER BY COUNT(*) DESC, strftime('%H', order_date)";
        List<PeakHour> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(new PeakHour(rs.getInt(1), rs.getInt(2), rs.getDouble(3)));
        }
        return list;
    }

    // ---------------- helpers ----------------

    private List<Order> queryOrders(String sql, Object... params) throws SQLException {
        List<Order> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("order_date");
                    LocalDateTime date = ts == null ? null : ts.toLocalDateTime();
                    list.add(new Order(rs.getInt("order_id"), rs.getInt("user_id"), rs.getString("full_name"),
                            date, rs.getDouble("total_amount"), OrderStatus.valueOf(rs.getString("order_status")),
                            PaymentMethod.valueOf(rs.getString("payment_method")), rs.getInt("orders_ahead")));
                }
            }
        }
        return list;
    }

    public int estimateWaitMinutes(Order order) {
        if (!order.getStatus().isActive()) return 0;
        int minutesPerOrder = Math.max(1, AppConfig.getInt("prep.minutes.per.order", 5));
        return (order.getOrdersAhead() + 1) * minutesPerOrder;
    }
}
