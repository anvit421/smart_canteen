---
title: "Smart Canteen Management System"
subtitle: "A Mini Project Report"
---

# 1. Cover Page

**SMART CANTEEN MANAGEMENT SYSTEM**

A Mini Project Report submitted in partial fulfilment of the requirements for the degree of
**Bachelor of Technology in Computer Science and Engineering**

Submitted by: **Ankit Raj**  (USN: ____________)

Under the guidance of: **Prof. ____________**, Department of CSE

**RNS Institute of Technology, Bengaluru**
Academic Year: 20__ - 20__

\newpage

# 2. Certificate

This is to certify that the mini project entitled **"Smart Canteen Management System"** is a bonafide work carried out by **Ankit Raj (USN: ____________)** in partial fulfilment for the award of the degree of Bachelor of Technology in Computer Science and Engineering during the academic year 20__ - 20__. The project report has been approved as it satisfies the academic requirements.

Signature of Guide: ____________  Signature of HOD: ____________  Signature of Principal: ____________

External Examiners: 1. ____________  2. ____________

# 3. Acknowledgement

I sincerely thank my project guide for the continuous guidance and encouragement during this work. I thank the Head of the Department and the Principal for providing the facilities, and my friends and family for their support.

# 4. Abstract

College canteens usually take orders manually, which causes long queues, wrong orders, and difficulty in tracking sales. The Smart Canteen Management System digitises this process. Students register, browse a categorised menu, add items to a cart, place an order and receive an automatically generated bill, then follow the order status (Pending, Accepted, Preparing, Ready, Completed, Cancelled) and estimated queue wait. The administrator manages food items, prices, stock quantities and low-stock thresholds, availability, categories, orders, students and sales reports. The system is built with Core Java, Swing for the user interface, JDBC for connectivity and SQLite for local storage, following a layered architecture (UI, Service, DAO, Database). Passwords are hashed with PBKDF2, all SQL uses PreparedStatement, and orders are saved inside database transactions. Payment is simulated; no real payment gateway is used.

# 5. Introduction

A canteen serves hundreds of students in a short break. Manual order taking is slow and error-prone. A desktop application with a central database lets students order quickly and lets the canteen staff see every order in one place. This project demonstrates object-oriented programming, GUI design, database design and secure coding in one complete application.

# 6. Problem Statement

Manual canteen operation leads to long waiting time, billing mistakes, no permanent order record, no sales analysis and no way for students to know when food is ready. A computerised, database-backed system is needed to remove these problems.

# 7. Objectives

1. Allow students to register, log in, browse food and place orders online.
2. Generate accurate bills automatically.
3. Let the admin manage menu, prices, availability, categories and orders.
4. Store all data permanently and consistently in a local SQLite database (transactions).
5. Let students track order status and estimated queue wait, and admins view daily/monthly and peak-hour reports.
6. Track stock, deduct inventory on successful checkout, and alert admins when items reach their low-stock threshold.
7. Apply OOP principles, secure password storage and input validation.

# 8. Existing System

Orders are taken verbally or on paper at the counter. Prices are remembered or written on a board. Bills are written by hand, records are kept in a notebook, and there is no tracking, no search, no reports, and students must stand in the queue to know if food is ready.

# 9. Proposed System

A Java Swing desktop application with two roles. Students use a card-based menu, cart and order history. The admin uses a dashboard, tables to manage items and orders, and reports. Data is stored in a local SQLite file; business rules live in a service layer; SQL lives only in DAO classes.

# 10. Hardware and Software Requirements

| Item | Requirement |
|------|-------------|
| Processor | Dual core 2 GHz or better |
| RAM | 4 GB minimum (8 GB recommended) |
| Disk | 500 MB free |
| OS | Windows 10/11, Linux or macOS |
| Language | Java 25 or above |
| GUI | Java Swing (+ FlatLaf look and feel) |
| Database | SQLite (embedded; no server required) |
| Connectivity | JDBC (Xerial SQLite JDBC) |
| Build tool | Maven 3.8+ |
| IDE | IntelliJ IDEA / Eclipse / VS Code |

# 11. System Architecture

The application uses a **layered architecture**:

```
+--------------------------------------------------------+
|  UI layer (Swing)   LoginFrame, dashboards, panels      |
+--------------------------------------------------------+
|  Service layer      AuthenticationService, FoodService, |
|                     OrderService, BillingService,       |
|                     Session (role-based access)         |
+--------------------------------------------------------+
|  DAO layer          UserDAO, FoodDAO, OrderDAO          |
|                     (PreparedStatement, transactions)   |
+--------------------------------------------------------+
|  Database layer     DatabaseConnection -> SQLite        |
+--------------------------------------------------------+
   Model (User, Student, Admin, FoodItem, Cart, Order...)
   is shared by all layers. Util: PasswordUtil,
   ValidationUtil, BillGenerator, AppConfig.
```

Rule: a layer only talks to the layer directly below it. The UI never contains SQL.

# 12. Use Case Diagram

```
                +-------------------------------------+
   Student ---> | Register / Login / Logout           |
      |         | Browse and search menu              |
      |         | Add / update / remove cart items    |
      |         | Place order, view bill              |
      |         | Track order status, order history   |
      |         | View profile, cancel pending order  |
      |         +-------------------------------------+
      |
      |         +-------------------------------------+
   Admin ---->  | Login / Logout                      |
                | View dashboard statistics           |
                | Add / edit / delete food items      |
                | Enable or disable availability      |
                | Manage categories                   |
                | View orders, update order status    |
                | View students, view sales reports   |
                +-------------------------------------+
```

# 13. Data Flow Diagrams

**DFD Level 0 (context diagram)**

```
 Student --(login, order, cart)--->  +------------------+ --(menu, bill, status)--> Student
                                     |  Smart Canteen   |
 Admin ---(menu, status updates)-->  |  Management      | --(orders, reports)-----> Admin
                                     |  System          |
                                     +--------+---------+
                                              |
                                          [ SQLite ]
```

**DFD Level 1**

```
 1.0 Authentication  <-> users
 2.0 Menu management <-> food_items, categories   (Admin writes, Student reads)
 3.0 Cart & Billing  --> bill (in memory)
 4.0 Order processing --> orders, order_items, payments  (one transaction)
 5.0 Order tracking  <-> orders  (Admin updates, Student reads)
 6.0 Reports         <-- orders, order_items
```

# 14. ER Diagram

```
 users 1 ----< orders 1 ----< order_items >---- 1 food_items >---- 1 categories
                  |
                  1
                  |
                  +----< payments
```

Relationships: one user places many orders; one order has many order items and (here) one payment;
one food item appears in many order items; one category has many food items.

# 15. Database Schema

**Database:** `smart_canteen_db`

| Table | Columns |
|-------|---------|
| users | user_id PK, full_name, email UNIQUE, password_hash, phone, role (STUDENT/ADMIN), created_at |
| categories | category_id PK, category_name UNIQUE |
| food_items | food_id PK, food_name, description, price (CHECK > 0), category_id FK, availability, image_path |
| orders | order_id PK (also the queue number), user_id FK, order_date, total_amount, order_status, payment_method |
| order_items | order_item_id PK, order_id FK (CASCADE), food_id FK, quantity (CHECK > 0), item_price, subtotal |
| payments | payment_id PK, order_id FK (CASCADE), amount, payment_method, payment_status, payment_date |

Foreign keys use `ON DELETE RESTRICT` where history must be kept (a food item that was ordered cannot be deleted; it is disabled instead). Full SQL is in `sql/schema.sql`.

# 16. Module Descriptions

1. **Authentication module** - registration with validation, PBKDF2 hashing, login with role check, session.
2. **Menu module** - categories, search, card view; admin CRUD and availability switch.
3. **Cart module** - add, increase, decrease, remove; limit of 20 per item; live subtotal.
4. **Billing module** - subtotal, configurable tax, grand total; text bill; print; save to file.
5. **Order module** - transactional order placement, generated queue number, estimated wait, status workflow, cancellation of pending orders.
6. **Admin dashboard module** - counts, today's orders and revenue, latest orders.
7. **Inventory module** - stock counts, threshold alerts, admin restocking and transactional stock deduction/restoration.
8. **Reports module** - daily/monthly sales, peak-hour demand, top-selling items, CSV export.

# 17. OOP Concepts Used

| Concept | Where |
|---------|-------|
| Encapsulation | Private fields with getters/setters in every model class |
| Abstraction | `abstract class User` with abstract `getRole()` |
| Inheritance | `Student` and `Admin` extend `User`; dashboards extend `BaseDashboard` |
| Polymorphism | `getRole()` / `getDashboardTitle()` overridden; `UserDAO` returns `Student` or `Admin` as `User` |
| Interfaces | `Billable` (Cart, CartItem, OrderItem), `Refreshable` (all pages) |
| Constructors | Overloaded constructors in `User`, `FoodItem` |
| Method overloading | `Cart.add(food)` and `Cart.add(food, qty)` |
| Method overriding | `toString()`, `getRole()`, `paintComponent()` |
| Exception handling | Custom `CanteenException`; `SQLException` wrapped by `DbErrors`; try-with-resources |
| Collections | `ArrayList`, `LinkedHashMap` (cart), `HashMap` (pages), `Optional` |
| JDBC | DAO classes with `PreparedStatement`, transactions |
| File handling | `application.properties` loading, bill export, CSV export |
| Records, enums, switch expressions | `OrderDAO.Stats`, `OrderStatus`, `PaymentMethod` (Java 17) |

# 18. Screenshots Checklist

Take these screenshots for the report (tick when done):

- [ ] Login screen (Student tab) and Admin tab
- [ ] Registration screen with a validation error
- [ ] Student dashboard
- [ ] Food menu cards, search result, category filter
- [ ] Cart with items and order summary
- [ ] Bill dialog after placing the order
- [ ] My Orders with status
- [ ] Profile page
- [ ] Admin dashboard with summary cards
- [ ] Menu Items table and Add/Edit dialog
- [ ] Manage categories dialog
- [ ] Orders table with status update
- [ ] Students list
- [ ] Sales reports
- [ ] Local `smart_canteen.db` showing tables, and `users` with hashed passwords

# 19. Testing and Results

Unit tests (JUnit 5): password hashing, validation, cart calculations, bill text, polymorphism - 8 of 8 passed.
Integration tests against a real database: 54 baseline checks (registration, login rules, access control, cart, order placement, cancellation, status workflow, menu CRUD, constraints, transaction rollback, statistics, reports, bill export) - all passed. New inventory and analytics flows are listed as manual validation cases in `TEST_CASES.md`.
GUI: every screen was opened and inspected. The detailed list of 34 test cases with expected outputs is in `TEST_CASES.md`.

# 20. Advantages

- Removes manual billing errors and reduces queue time.
- Permanent, searchable order history.
- Secure: hashed passwords, SQL-injection safe, transactional, role-based.
- Clean layered code that is easy to maintain and extend.
- Runs on any computer with Java; SQLite is embedded.

# 21. Limitations

- Payments are simulated (no real gateway).
- Desktop application only; no mobile or web version.
- Database calls run on the UI thread (acceptable for small data).
- No password reset, no password change screen, single canteen.

# 22. Future Scope

- Real payment gateway (e.g. UPI/Razorpay) with server-side verification.
- Web or Android app and push notification when the order is ready.
- Pre-booking time slots, coupons, ratings and feedback.
- PDF bills, charts in reports, multiple canteens.

# 23. Conclusion

The Smart Canteen Management System meets the objectives: students can order and track food, and the admin can run the canteen digitally. The project applies core Java, OOP, Swing, JDBC, SQLite, security and testing practices in one complete application, and provides a base for real-world extensions.

# 24. References

1. Herbert Schildt, *Java: The Complete Reference*, McGraw-Hill.
2. Oracle, *The Java Tutorials* - Swing and JDBC: https://docs.oracle.com/javase/tutorial/
3. SQLite Documentation: https://www.sqlite.org/docs.html
4. Xerial SQLite JDBC: https://github.com/xerial/sqlite-jdbc
5. Apache Maven documentation: https://maven.apache.org/guides/
6. OWASP Password Storage Cheat Sheet: https://cheatsheetseries.owasp.org/
7. FlatLaf documentation: https://www.formdev.com/flatlaf/
