package com.canteen;

import static org.junit.jupiter.api.Assertions.*;

import com.canteen.model.*;
import com.canteen.util.*;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Pure-Java tests: they need no database. Run with: mvn test */
class CoreLogicTest {

    private FoodItem food(int id, String name, double price, boolean available) {
        return new FoodItem(id, name, "desc", price, 1, "Snacks", available, null, 100, 10);
    }

    @Test void passwordHashIsVerifiedAndSalted() {
        String h1 = PasswordUtil.hash("secret1");
        String h2 = PasswordUtil.hash("secret1");
        assertNotEquals(h1, h2);                       // different salts
        assertTrue(PasswordUtil.verify("secret1", h1));
        assertFalse(PasswordUtil.verify("wrong", h1));
        assertFalse(h1.contains("secret1"));
    }

    @Test void emailValidation() {
        assertTrue(ValidationUtil.isValidEmail("a.b@college.edu"));
        assertFalse(ValidationUtil.isValidEmail("a@b"));
        assertFalse(ValidationUtil.isValidEmail("no-at-sign.com"));
    }

    @Test void phoneAndPriceValidation() {
        assertTrue(ValidationUtil.isValidPhone("9876543210"));
        assertFalse(ValidationUtil.isValidPhone("12345"));
        assertThrows(CanteenException.class, () -> ValidationUtil.parsePrice("-5"));
        assertThrows(CanteenException.class, () -> ValidationUtil.parsePrice("abc"));
        assertDoesNotThrow(() -> ValidationUtil.parsePrice("45.50"));
    }

    @Test void cartBillCalculation() throws Exception {
        Cart cart = new Cart();
        cart.add(food(1, "Veg Burger", 60, true), 2);
        cart.add(food(2, "Cold Coffee", 50, true));
        cart.add(food(3, "French Fries", 40, true));
        assertEquals(210.0, cart.getSubtotal());
        assertEquals(0.0, cart.getTax(0.0));
        assertEquals(220.5, cart.getGrandTotal(0.05));
        assertEquals(4, cart.getTotalQuantity());
    }

    @Test void cartIncreaseDecreaseRemove() throws Exception {
        Cart cart = new Cart();
        FoodItem f = food(1, "Samosa", 25, true);
        cart.add(f);
        cart.increase(1);
        assertEquals(50.0, cart.getSubtotal());
        cart.decrease(1);
        cart.decrease(1);                              // reaches zero -> removed
        assertTrue(cart.isEmpty());
        cart.add(f);
        cart.remove(1);
        assertTrue(cart.isEmpty());
    }

    @Test void cartRejectsBadInput() {
        Cart cart = new Cart();
        assertThrows(CanteenException.class, () -> cart.add(food(1, "X", 10, true), 0));
        assertThrows(CanteenException.class, () -> cart.add(food(1, "X", 10, true), -3));
        assertThrows(CanteenException.class, () -> cart.add(food(1, "X", 10, true), 21));
        assertThrows(CanteenException.class, () -> cart.add(food(2, "Y", 10, false)));
    }

    @Test void polymorphismOfUsers() {
        User s = new Student("A B", "a@b.com", "h", "9876543210");
        User a = new Admin("C D", "c@d.com", "h", "9876543210");
        assertEquals("STUDENT", s.getRole());
        assertEquals("ADMIN", a.getRole());
        assertNotEquals(s.getDashboardTitle(), a.getDashboardTitle());
    }

    @Test void billTextContainsAllParts() {
        Order o = new Order(7, 1, "Ankit Raj", LocalDateTime.of(2026, 12, 6, 14, 30), 210.0,
                OrderStatus.PENDING, PaymentMethod.CASH);
        List<OrderItem> items = List.of(
                new OrderItem(1, 7, 1, "Veg Burger", 2, 60),
                new OrderItem(2, 7, 2, "Cold Coffee", 1, 50),
                new OrderItem(3, 7, 3, "French Fries", 1, 40));
        String bill = BillGenerator.format(o, items, null);
        assertTrue(bill.contains("ORD-0007"));
        assertTrue(bill.contains("Ankit Raj"));
        assertTrue(bill.contains("Veg Burger"));
        assertTrue(bill.contains("GRAND TOTAL"));
        assertTrue(bill.contains("210.00"));
    }
}
