package com.canteen.database;

import com.canteen.util.AppConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Opens a connection to the local SQLite database. */
public final class DatabaseConnection {
    private DatabaseConnection() { }

    /** Callers use try-with-resources so the connection is always closed. */
    public static Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(
                AppConfig.get("db.url", "jdbc:sqlite:smart_canteen.db"));
        boolean configured = false;
        try {
            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
                statement.execute("PRAGMA busy_timeout = 5000");
            }
            configured = true;
            return connection;
        } finally {
            if (!configured) connection.close();
        }
    }

    /** Returns null when OK, otherwise the error message. */
    public static String testConnection() {
        try (Connection c = getConnection()) {
            try (Statement statement = c.createStatement()) {
                try (var result = statement.executeQuery("SELECT 1")) {
                    if (!result.next()) return "Database health check returned no result.";
                }
                return null;
            }
        } catch (SQLException e) {
            return e.getMessage() == null ? "Could not open the SQLite database." : e.getMessage();
        }
    }
}
