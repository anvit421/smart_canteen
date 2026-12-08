package com.canteen.util;

import com.canteen.model.Order;
import com.canteen.model.OrderItem;
import com.canteen.model.Payment;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Builds the printable bill text and saves it to a file (File Handling). */
public final class BillGenerator {
    private static final int WIDTH = 46;
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd-MMM-yyyy hh:mm a");

    private BillGenerator() { }

    public static String format(Order order, List<OrderItem> items, Payment payment) {
        StringBuilder sb = new StringBuilder();
        String line = "=".repeat(WIDTH);
        String thin = "-".repeat(WIDTH);

        sb.append(line).append('\n');
        sb.append(center(AppConfig.canteenName().toUpperCase())).append('\n');
        sb.append(center(AppConfig.get("canteen.address", ""))).append('\n');
        sb.append(center("CUSTOMER BILL")).append('\n');
        sb.append(line).append('\n');
        sb.append(String.format("Order ID : %s%n", order.getDisplayId()));
        sb.append(String.format("Student  : %s%n", order.getStudentName()));
        sb.append(String.format("Date     : %s%n", order.getOrderDate() == null ? "-" : DATE_FMT.format(order.getOrderDate())));
        sb.append(String.format("Payment  : %s%n", paymentLine(order, payment)));
        sb.append(String.format("Status   : %s%n", order.getStatus().getLabel()));
        sb.append(thin).append('\n');
        sb.append(String.format("%-20s %4s %9s %9s%n", "Item", "Qty", "Price", "Amount"));
        sb.append(thin).append('\n');

        double subtotal = 0;
        for (OrderItem it : items) {
            String name = it.getFoodName().length() > 20 ? it.getFoodName().substring(0, 19) + "." : it.getFoodName();
            sb.append(String.format("%-20s %4d %9s %9s%n", name, it.getQuantity(),
                    MoneyUtil.format(it.getItemPrice()), MoneyUtil.format(it.getSubtotal())));
            subtotal += it.getSubtotal();
        }
        subtotal = MoneyUtil.round2(subtotal);
        double tax = MoneyUtil.round2(order.getTotalAmount() - subtotal);

        sb.append(thin).append('\n');
        sb.append(right("Subtotal", MoneyUtil.format(subtotal))).append('\n');
        sb.append(right("Tax", MoneyUtil.format(tax))).append('\n');
        sb.append(right("GRAND TOTAL", MoneyUtil.format(order.getTotalAmount()))).append('\n');
        sb.append(line).append('\n');
        sb.append(center("Thank you! Visit again.")).append('\n');
        if (order.getPaymentMethod().isSimulated()) {
            sb.append(center("(Simulated payment - demo only)")).append('\n');
        }
        sb.append(line).append('\n');
        return sb.toString();
    }

    private static String paymentLine(Order order, Payment payment) {
        String status = payment == null ? "" : " - " + payment.getStatus();
        return order.getPaymentMethod().getLabel() + status;
    }

    private static String center(String text) {
        if (text.length() >= WIDTH) return text;
        return " ".repeat((WIDTH - text.length()) / 2) + text;
    }

    private static String right(String label, String value) {
        int gap = Math.max(1, WIDTH - label.length() - value.length());
        return label + " ".repeat(gap) + value;
    }

    /** Saves any text to a UTF-8 file. */
    public static void saveToFile(String text, Path file) throws CanteenException {
        try {
            Files.writeString(file, text, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new CanteenException("Could not save file: " + e.getMessage(), e);
        }
    }
}
