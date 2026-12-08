package com.canteen.service;

import com.canteen.dao.OrderDAO;
import com.canteen.dao.UserDAO;
import com.canteen.model.Cart;
import com.canteen.model.Order;
import com.canteen.model.OrderItem;
import com.canteen.model.OrderStatus;
import com.canteen.model.PaymentMethod;
import com.canteen.model.User;
import com.canteen.util.AppConfig;
import com.canteen.util.CanteenException;
import com.canteen.util.DbErrors;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class OrderService {
    private final OrderDAO orderDAO = new OrderDAO();
    private final UserDAO userDAO = new UserDAO();

    /** Student places an order from the cart. Returns the new order id. */
    public int placeOrder(Cart cart, PaymentMethod method) throws CanteenException {
        User user = Session.requireLogin();
        if (Session.isAdmin()) throw new CanteenException("Administrators cannot place student orders.");
        if (cart == null || cart.isEmpty()) throw new CanteenException("Your cart is empty.");
        if (method == null) throw new CanteenException("Please choose a payment method.");
        try {
            return orderDAO.placeOrder(user.getUserId(), cart, method, AppConfig.taxRate());
        } catch (SQLException e) {
            throw DbErrors.wrap(e);
        }
    }

    public List<Order> getMyOrders() throws CanteenException {
        User user = Session.requireLogin();
        try {
            return orderDAO.findByUser(user.getUserId());
        } catch (SQLException e) {
            throw DbErrors.wrap(e);
        }
    }

    public int getEstimatedWaitMinutes(int orderId) throws CanteenException {
        User user = Session.requireLogin();
        try {
            Optional<Order> order = orderDAO.findById(orderId);
            if (order.isEmpty() || order.get().getUserId() != user.getUserId()) {
                throw new CanteenException("Order not found.");
            }
            return orderDAO.estimateWaitMinutes(order.get());
        } catch (SQLException e) {
            throw DbErrors.wrap(e);
        }
    }

    public boolean cancelMyOrder(int orderId) throws CanteenException {
        User user = Session.requireLogin();
        try {
            return orderDAO.cancelIfPending(orderId, user.getUserId());
        } catch (SQLException e) {
            throw DbErrors.wrap(e);
        }
    }

    public List<OrderItem> getItems(int orderId) throws CanteenException {
        Session.requireLogin();
        try {
            return orderDAO.findItems(orderId);
        } catch (SQLException e) {
            throw DbErrors.wrap(e);
        }
    }

    // ----------------- admin only -----------------

    public List<Order> getAllOrders(OrderStatus filter) throws CanteenException {
        Session.requireAdmin();
        try {
            return orderDAO.findAll(filter);
        } catch (SQLException e) {
            throw DbErrors.wrap(e);
        }
    }

    public void updateStatus(int orderId, OrderStatus status) throws CanteenException {
        Session.requireAdmin();
        try {
            Optional<Order> order = orderDAO.findById(orderId);
            if (order.isEmpty()) throw new CanteenException("Order not found.");
            OrderStatus current = order.get().getStatus();
            if (current == OrderStatus.COMPLETED || current == OrderStatus.CANCELLED)
                throw new CanteenException("This order is already " + current.getLabel().toLowerCase()
                        + " and can no longer be changed.");
            orderDAO.updateStatus(orderId, status);
        } catch (SQLException e) {
            throw DbErrors.wrap(e);
        }
    }

    public OrderDAO.Stats getStats() throws CanteenException {
        Session.requireAdmin();
        try {
            return orderDAO.getStats();
        } catch (SQLException e) {
            throw DbErrors.wrap(e);
        }
    }

    public int countStudents() throws CanteenException {
        Session.requireAdmin();
        try {
            return userDAO.countStudents();
        } catch (SQLException e) {
            throw DbErrors.wrap(e);
        }
    }

    public List<User> getAllStudents() throws CanteenException {
        Session.requireAdmin();
        try {
            return userDAO.findAllStudents();
        } catch (SQLException e) {
            throw DbErrors.wrap(e);
        }
    }

    public List<OrderDAO.DailySales> getSalesByDay(int days) throws CanteenException {
        Session.requireAdmin();
        try {
            return orderDAO.salesByDay(days);
        } catch (SQLException e) {
            throw DbErrors.wrap(e);
        }
    }

    public List<OrderDAO.TopItem> getTopItems(int limit) throws CanteenException {
        Session.requireAdmin();
        try {
            return orderDAO.topItems(limit);
        } catch (SQLException e) {
            throw DbErrors.wrap(e);
        }
    }

    public List<OrderDAO.MonthlySales> getSalesByMonth(int months) throws CanteenException {
        Session.requireAdmin();
        try {
            return orderDAO.salesByMonth(months);
        } catch (SQLException e) {
            throw DbErrors.wrap(e);
        }
    }

    public List<OrderDAO.PeakHour> getSalesByHour() throws CanteenException {
        Session.requireAdmin();
        try {
            return orderDAO.salesByHour();
        } catch (SQLException e) {
            throw DbErrors.wrap(e);
        }
    }
}
