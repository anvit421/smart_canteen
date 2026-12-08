package com.canteen.service;

import com.canteen.dao.OrderDAO;
import com.canteen.model.Billable;
import com.canteen.model.Order;
import com.canteen.model.OrderItem;
import com.canteen.model.Payment;
import com.canteen.util.AppConfig;
import com.canteen.util.BillGenerator;
import com.canteen.util.CanteenException;
import com.canteen.util.DbErrors;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class BillingService {
    private final OrderDAO orderDAO = new OrderDAO();

    /** Subtotal / tax / total shown on the cart screen before the order is placed. */
    public record Totals(double subtotal, double tax, double total) { }

    public double getTaxRate() { return AppConfig.taxRate(); }

    public Totals preview(Billable cart) {
        double rate = getTaxRate();
        return new Totals(cart.getSubtotal(), cart.getTax(rate), cart.getGrandTotal(rate));
    }

    /** Builds the bill text for a saved order. Students may only see their own bills. */
    public String generateBill(int orderId) throws CanteenException {
        try {
            Optional<Order> order = orderDAO.findById(orderId);
            if (order.isEmpty()) throw new CanteenException("Order not found.");
            var user = Session.requireLogin();
            if (!Session.isAdmin() && order.get().getUserId() != user.getUserId())
                throw new CanteenException("Access denied: this order belongs to another student.");
            List<OrderItem> items = orderDAO.findItems(orderId);
            Payment payment = orderDAO.findPayment(orderId).orElse(null);
            return BillGenerator.format(order.get(), items, payment);
        } catch (SQLException e) {
            throw DbErrors.wrap(e);
        }
    }

    public void exportBill(int orderId, Path file) throws CanteenException {
        BillGenerator.saveToFile(generateBill(orderId), file);
    }
}
