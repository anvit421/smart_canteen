package com.canteen;

import static org.junit.jupiter.api.Assertions.*;

import com.canteen.dao.FoodDAO;
import com.canteen.dao.OrderDAO;
import com.canteen.dao.UserDAO;
import com.canteen.database.DatabaseConnection;
import com.canteen.database.DatabaseInitializer;
import com.canteen.model.Cart;
import com.canteen.model.FoodItem;
import com.canteen.model.OrderStatus;
import com.canteen.model.PaymentMethod;
import com.canteen.model.Student;
import com.canteen.model.User;
import com.canteen.service.AuthenticationService;
import com.canteen.util.DbErrors;
import com.canteen.util.PasswordUtil;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SQLiteIntegrationTest {
    @TempDir
    Path tempDirectory;

    @Test
    void initializesDatabaseAndSupportsOrderLifecycleAndReports() throws Exception {
        String previousUrl = System.getProperty("db.url");
        System.setProperty("db.url", "jdbc:sqlite:" + tempDirectory.resolve("canteen.db"));
        AuthenticationService authentication = new AuthenticationService();
        try {
            DatabaseInitializer.initialize();

            assertNull(DatabaseConnection.testConnection());
            try (Connection connection = DatabaseConnection.getConnection();
                 Statement statement = connection.createStatement();
                 ResultSet result = statement.executeQuery("PRAGMA foreign_keys")) {
                assertTrue(result.next());
                assertEquals(1, result.getInt(1));
            }
            FoodDAO foodDAO = new FoodDAO();
            assertEquals(16, foodDAO.search(null, 0).size());
            assertEquals(4, foodDAO.findAllCategories().size());

            DatabaseInitializer.initialize();
            assertEquals(16, foodDAO.search(null, 0).size());

            User admin = authentication.login("admin@canteen.com", "admin123", "ADMIN");
            assertEquals("ADMIN", admin.getRole());
            authentication.logout();

            authentication.register("Student One", "student@example.com", "9876543210",
                    "secret1", "secret1");
            User student = new UserDAO().findByEmail("student@example.com").orElseThrow();
            authentication.login(student.getEmail(), "secret1", "STUDENT");
            SQLException duplicateEmail = assertThrows(SQLException.class,
                    () -> new UserDAO().insert(new Student("Another Student", student.getEmail(),
                            PasswordUtil.hash("secret2"), "9876543211")));
            assertTrue(DbErrors.isConstraintViolation(duplicateEmail));

            FoodItem dosa = foodDAO.search("Masala Dosa", 0).get(0);
            Cart cart = new Cart();
            cart.add(dosa, 2);

            OrderDAO orderDAO = new OrderDAO();
            int orderId = orderDAO.placeOrder(student.getUserId(), cart, PaymentMethod.UPI_SIMULATED, 0.0);
            assertTrue(orderId > 0);
            assertEquals(OrderStatus.PENDING, orderDAO.findById(orderId).orElseThrow().getStatus());
            assertEquals("PAID", orderDAO.findPayment(orderId).orElseThrow().getStatus());
            assertEquals(48, foodDAO.findById(dosa.getFoodId()).orElseThrow().getStockQuantity());

            assertEquals(1, orderDAO.getStats().todayOrders());
            assertEquals(90.0, orderDAO.getStats().todayRevenue());
            assertEquals(1, orderDAO.salesByDay(7).size());
            assertEquals(1, orderDAO.salesByMonth(1).size());
            assertEquals(YearMonth.now(), orderDAO.salesByMonth(1).get(0).month());
            assertEquals(1, orderDAO.salesByHour().size());
            assertEquals(List.of("Masala Dosa"),
                    orderDAO.topItems(5).stream().map(OrderDAO.TopItem::foodName).toList());

            assertTrue(orderDAO.cancelIfPending(orderId, student.getUserId()));
            assertFalse(orderDAO.cancelIfPending(orderId, student.getUserId()));
            assertEquals(OrderStatus.CANCELLED, orderDAO.findById(orderId).orElseThrow().getStatus());
            assertEquals(50, foodDAO.findById(dosa.getFoodId()).orElseThrow().getStockQuantity());
            assertEquals(0.0, orderDAO.getStats().todayRevenue());
            assertTrue(orderDAO.salesByDay(7).isEmpty());
        } finally {
            authentication.logout();
            if (previousUrl == null) System.clearProperty("db.url");
            else System.setProperty("db.url", previousUrl);
        }
    }
}
