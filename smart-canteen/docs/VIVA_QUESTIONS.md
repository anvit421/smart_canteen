# Viva Preparation - Smart Canteen Management System

## Part A - How the project works (explain this first)

**One-line summary:** "A Swing desktop app where students order food and the admin manages the canteen, with an embedded SQLite database accessed through JDBC."

**Layers:** `ui -> service -> dao -> SQLite`.
UI = screens. Service = rules (validation, who may do what). DAO = SQL only. Model = plain objects.

**Data flow: placing an order**
1. Student clicks *Add to cart* in `MenuPanel` -> `Cart.add()` (in memory only).
2. In `CartPanel`, `BillingService.preview()` shows subtotal, tax, total.
3. *Place order* -> `OrderService.placeOrder()` checks login, role, empty cart.
4. `OrderDAO.placeOrder()` opens one transaction: re-reads prices from DB, inserts `orders`, `order_items`, `payments`, then `commit()` (or `rollback()` on error).
5. `BillingService.generateBill()` -> `BillGenerator.format()` -> `BillDialog` (print / save).
6. Admin's *Orders* page auto-refreshes, admin sets status via `OrderService.updateStatus()` (admin only).
7. Student's *My Orders* auto-refreshes and shows the new status.

**Data flow: login**
`LoginFrame` -> `AuthenticationService.login()` -> `UserDAO.findByEmail()` -> `PasswordUtil.verify()` -> role check -> `Session.login()` -> Student or Admin dashboard.

**Major classes**
| Class | Job |
|-------|-----|
| `User` (abstract), `Student`, `Admin` | users; role decided by subclass |
| `FoodItem`, `Category` | menu data |
| `Cart`, `CartItem` | in-memory cart with validation |
| `Order`, `OrderItem`, `Payment` | saved order data |
| `DatabaseConnection` | creates JDBC connections using `application.properties` |
| `UserDAO`, `FoodDAO`, `OrderDAO` | all SQL |
| `AuthenticationService` | register/login |
| `FoodService` | menu rules, admin-only changes |
| `OrderService` | place order, status updates, reports |
| `BillingService` + `BillGenerator` | totals and bill text |
| `Session` | who is logged in; `requireAdmin()` |
| `PasswordUtil`, `ValidationUtil`, `AppConfig` | helpers |
| `BaseDashboard`, `Sidebar` | common window with CardLayout |

---

## Part B - Questions and answers

### Java fundamentals
1. **Why Java for this project?** It is platform independent, object oriented, has Swing and JDBC built in, and is widely used in industry.
2. **JDK vs JRE vs JVM?** JVM runs bytecode; JRE = JVM + libraries; JDK = JRE + compiler and tools.
3. **What is a checked exception? Example here?** One the compiler forces you to handle. `CanteenException` and `SQLException`.
4. **What is try-with-resources?** It automatically closes `Connection`, `PreparedStatement`, `ResultSet` at the end of the block, even on error.
5. **What is an enum? Where used?** A fixed set of constants: `OrderStatus`, `PaymentMethod`.
6. **What is a record?** A short immutable data class (Java 16+). Used for `OrderDAO.Stats`, `DailySales`.

### OOP
7. **Name the four pillars and give examples from the project.** Encapsulation (private fields + getters), Inheritance (`Student extends User`), Polymorphism (`getRole()` overridden), Abstraction (`abstract class User`, interface `Billable`).
8. **What is encapsulation?** Hiding data (private fields) and exposing it through methods so it can be validated and controlled.
9. **Why is `User` abstract?** A plain "user" never exists; it is always a Student or Admin. It holds common fields and forces subclasses to define `getRole()`.
10. **Overloading vs overriding?** Overloading: same name, different parameters, compile time (`Cart.add(food)` / `add(food, qty)`). Overriding: subclass redefines a parent method, run time (`getRole()`).
11. **Abstract class vs interface?** Abstract class can hold state and constructors and is for "is-a" families; an interface defines a capability a class can add (`Billable`, `Refreshable`); a class can implement many.
12. **Where is polymorphism used at runtime?** `UserDAO.map()` returns `User` that is really a `Student` or `Admin`; `user.getDashboardTitle()` gives different text. Also `page instanceof Refreshable`.
13. **What is a default method in an interface?** A method with a body (`Billable.getTax`). Implementing classes inherit it.
14. **What is `static`? Example?** Belongs to the class, not an object: `Session`, `PasswordUtil.hash()`.
15. **What does `final` do on a field?** The reference can be assigned only once (immutable fields in `Order`, `OrderItem`).

### Collections
16. **Which collections did you use and why?** `ArrayList` for lists of items/orders; `LinkedHashMap` for the cart (fast lookup by food id and keeps insertion order); `HashMap` for pages; `Optional` for "may not exist" results.
17. **Why a Map for the cart?** To find an item by `foodId` in O(1) and increase its quantity instead of adding a duplicate row.

### Swing
18. **What is Swing? How is it different from AWT?** Swing is a lightweight Java GUI toolkit drawn by Java itself (look and feel can change); AWT uses native components.
19. **What is CardLayout and where used?** Shows one panel at a time. `BaseDashboard` uses it to switch between pages.
20. **Which layout managers did you use?** BorderLayout, GridLayout (cards), BoxLayout (forms), GridBagLayout (centering), FlowLayout (button rows), CardLayout.
21. **What is the Event Dispatch Thread?** The single thread that handles all Swing painting and events. UI is created with `SwingUtilities.invokeLater`.
22. **How is the menu responsive?** `MenuPanel` calculates the number of columns from the window width and rebuilds a `GridLayout` when it changes.
23. **How does live status tracking work?** A `javax.swing.Timer` reloads the orders every 10 seconds.
24. **What is a Look and Feel? Which did you use?** The visual theme of components. FlatLaf for a modern look; it falls back to the default if not available.
25. **What is a `JTable` model?** `DefaultTableModel` holds the data; `JTable` displays it. I made it non-editable.

### JDBC and SQLite
26. **What is JDBC?** Java API to connect to databases and run SQL.
27. **Steps to connect?** Load the SQLite JDBC driver (automatic), open the local file with `DriverManager.getConnection(url)`, create `PreparedStatement`, execute, read `ResultSet`, close.
28. **Statement vs PreparedStatement?** PreparedStatement is precompiled, takes parameters (`?`), is faster for repeated use and prevents SQL injection.
29. **What is SQL injection and how did you prevent it?** Attacker input changing the SQL, e.g. `' OR '1'='1`. All queries use `?` placeholders, so input is data, never SQL.
30. **What is a transaction? ACID?** A group of statements that succeed or fail together. Atomicity, Consistency, Isolation, Durability.
31. **Where did you use a transaction?** In `OrderDAO.placeOrder`: `setAutoCommit(false)`, insert order, items, payment, then `commit()`; `rollback()` on any exception.
32. **Why re-read prices from the database at checkout?** So nobody can change prices in memory, and to detect items that became unavailable.
33. **Primary key vs foreign key?** PK uniquely identifies a row (`order_id`). FK points to a PK in another table (`orders.user_id -> users.user_id`) and keeps data consistent.
34. **How are new row IDs generated?** SQLite uses `INTEGER PRIMARY KEY AUTOINCREMENT`; JDBC retrieves generated IDs with `Statement.RETURN_GENERATED_KEYS` and `getGeneratedKeys()`.
35. **Which SQL joins did you use?** `INNER JOIN`: orders with users, order_items with food_items, food_items with categories.
36. **What do `ON DELETE RESTRICT` and `CASCADE` mean?** RESTRICT blocks deleting a parent that has children (food in past orders). CASCADE deletes children automatically (order_items when an order is deleted).
37. **What is a constraint? Which ones used?** Rules in the DB: PRIMARY KEY, FOREIGN KEY, UNIQUE (email), NOT NULL, and CHECK constraints for valid prices, roles, statuses, and quantities.
38. **Normalization: how is your schema normalised?** Each fact is stored once: categories separate from food; order lines separate from orders (no repeating groups). Price is copied into `order_items.item_price` on purpose so old bills never change.
39. **Why store `item_price` in `order_items`?** If the admin changes the menu price later, old orders and bills must stay the same.
40. **Give a `GROUP BY` example.** Sales report: `SELECT DATE(order_date), COUNT(*), SUM(total_amount) FROM orders ... GROUP BY DATE(order_date)`.

### Security
41. **How are passwords stored?** As PBKDF2-HMAC-SHA256 hash with a random 16-byte salt and 65,536 iterations: `iterations:salt:hash`. Plain text is never stored.
42. **Why hash and not encrypt?** Hashing is one-way; even the admin or an attacker with the DB cannot read the password. Salt makes equal passwords look different.
43. **Why the same message for wrong email and wrong password?** So attackers cannot find which emails are registered.
44. **How do you stop a student from using admin features?** Services call `Session.requireAdmin()`; `AdminDashboard` throws `SecurityException` for non-admins; students can only read their own bills and cancel their own pending orders.
45. **Where is the database stored?** In the local `smart_canteen.db` file by default; `db.url` in `application.properties` can change its location.

### Project / design
46. **Why separate DAO and service?** DAO = how to talk to the DB; Service = business rules. Changing the DB or the UI does not break the other parts (separation of concerns).
47. **Is the payment real?** No. UPI/Card are simulated and only store "PAID"; cash is "PENDING" until the order is completed. A real gateway would be future work.
48. **How is a unique order ID generated?** SQLite `INTEGER PRIMARY KEY AUTOINCREMENT`; shown to the user as `ORD-0001`.
49. **How can the admin disable a dish without deleting it?** `availability` flag; the Add button is disabled and the checkout re-checks it.
50. **What are the limitations and future scope?** Simulated payment, desktop only, no stock count; future: web/mobile app, real gateway, notifications, stock management.
51. **How did you test it?** JUnit tests for logic, integration tests against a database, and manual test cases (see `TEST_CASES.md`).
52. **What is Maven and why use it?** A build tool that downloads dependencies (SQLite driver, FlatLaf), compiles, tests and packages with a standard folder layout and `pom.xml`.
53. **What happens if the local database cannot be opened?** `Main` shows a dialog with a checklist and Retry/Exit instead of crashing; services convert database errors to friendly messages (`DbErrors`).
