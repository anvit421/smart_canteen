package com.canteen.database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Creates the local schema and seeds demo data the first time the app is opened. */
public final class DatabaseInitializer {
    private DatabaseInitializer() { }

    public static void initialize() throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                executeScript(connection, "/db/schema.sql");
                if (isEmpty(connection, "users")) {
                    executeScript(connection, "/db/sample_data.sql");
                }
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    private static boolean isEmpty(Connection connection, String table) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM " + table)) {
            return result.next() && result.getInt(1) == 0;
        }
    }

    private static void executeScript(Connection connection, String resource) throws SQLException {
        try (InputStream stream = DatabaseInitializer.class.getResourceAsStream(resource)) {
            if (stream == null) throw new SQLException("Required database resource is missing: " + resource);
            String script = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            try (Statement statement = connection.createStatement()) {
                for (String command : script.split(";")) {
                    if (!command.isBlank()) statement.execute(command);
                }
            }
        } catch (IOException e) {
            throw new SQLException("Could not read database resource: " + resource, e);
        }
    }
}
