# Smart Canteen Management System

A Java desktop app for students to order canteen food and for admins to manage the menu, inventory, and orders. It uses an embedded SQLite database, so no database server or manual database setup is needed.

## Features

### Student

- Create an account and sign in.
- Browse, search, and filter food by category.
- Add items to a cart; unavailable and out-of-stock items are rejected.
- Place orders, view a bill, and track order status.
- Cancel eligible pending orders.

### Admin

- View dashboard statistics and pending orders.
- Add, edit, categorize, disable, and manage food items.
- Update stock and low-stock thresholds.
- Review students and move orders through their preparation statuses.
- View sales reports by day, month, and popular items; export reports.

### What makes it useful

- **No SQL server required:** SQLite stores data in the local `smart_canteen.db` file. The app creates its schema and starter menu the first time it runs.
- **Stock-aware checkout:** prices, availability, and stock are checked again when ordering. Order, payment, and stock changes are saved in one transaction; cancelling a pending order restores stock.
- **Safer data handling:** passwords use PBKDF2 hashing; database operations use prepared statements, foreign-key constraints, and role-based access.
- **Desktop-first:** Swing provides the student and admin screens without needing a web server.
- **Payments are simulated:** UPI and card options only record a payment status; no real payment is processed.

## Technology stack

| Technology | Why it is used |
|---|---|
| Java 25 | Application language and runtime; provides a modern, long-term-support Java platform. |
| Java Swing + FlatLaf | Builds the desktop interface; FlatLaf gives Swing a modern look. |
| SQLite + Xerial SQLite JDBC | Stores persistent data in a local file; JDBC connects Java to SQLite without a separate server. |
| Maven | Downloads dependencies, compiles, runs tests, and packages the runnable JAR. |
| JUnit 5 | Tests core logic and SQLite database behavior. |

## Project folders

``` text
smart-canteen e/
|-- pom.xml                         Maven dependencies, Java version, build and run plugins
|-- .gitignore                      Excludes generated files and the local database
|-- sql/
|   |-- schema.sql                  SQLite tables, constraints, and indexes
|   `-- sample_data.sql             Starter admin, categories, and menu (loaded automatically)
|-- docs/
|   |-- PROJECT_REPORT.md           Project design and report
|   |-- TEST_CASES.md               Test scenarios and results
|   |-- VIVA_QUESTIONS.md           Project presentation/revision notes
|   `-- screenshots/                Application screenshots
|-- src/
|   |-- main/
|   |   |-- java/com/canteen/
|   |   |   |-- Main.java           Application entry point
|   |   |   |-- database/           SQLite connections and first-run initialization
|   |   |   |-- dao/                SQL queries and persistence operations
|   |   |   |-- model/              Users, food, carts, orders, and payments
|   |   |   |-- service/            Authentication and business rules
|   |   |   |-- ui/                 Login, student, and admin screens
|   |   |   `-- util/               Configuration, validation, billing, and helpers
|   |   `-- resources/              application.properties and food images
|   `-- test/java/com/canteen/      JUnit core-logic and SQLite integration tests
`-- target/                         Maven-generated classes and runnable JAR
```

## Run it on Windows

Requirements: JDK 25 and Maven. These commands use the JDK and Maven locations configured on this computer:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-25.0.5.10002-hotspot'
$env:Path = "$env:JAVA_HOME\bin;C:\Users\anvit\.maven\maven-3.9.15\bin;$env:Path"
Set-Location 'C:\Users\anvit\Downloads\smart-canteen\smart-canteen'
```

Run the tests:

```powershell
mvn clean test
```

Start the app:

```powershell
mvn clean compile exec:java
```

Or build and run the standalone JAR:

```powershell
mvn clean package
java -jar target\smart-canteen-1.0.0.jar
```

On first launch, the app creates `smart_canteen.db` in the current working directory and loads the starter menu and demo admin. Keep this file to preserve accounts, menu changes, and orders. To use another database location, change `db.url` in `src/main/resources/application.properties`.

**Demo admin:** `admin@canteen.com` / `admin123`. Students can register from the login screen.
