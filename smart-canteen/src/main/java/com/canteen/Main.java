package com.canteen;

import com.canteen.database.DatabaseConnection;
import com.canteen.database.DatabaseInitializer;
import com.canteen.ui.LoginFrame;
import com.canteen.ui.Theme;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/** Program entry point. */
public class Main {
    public static void main(String[] args) {
        Theme.installLookAndFeel();
        SwingUtilities.invokeLater(() -> {
            // Check the database first so the user sees a clear message instead of a crash later
            while (true) {
                String error;
                try {
                    DatabaseInitializer.initialize();
                    error = DatabaseConnection.testConnection();
                } catch (SQLException e) {
                    error = e.getMessage() == null ? "Database initialization failed." : e.getMessage();
                }
                if (error == null) break;
                Object[] options = {"Retry", "Exit"};
                int choice = JOptionPane.showOptionDialog(null,
                        "Could not open the local SQLite database.\n\n" + error + "\n\n"
                        + "Checklist:\n"
                        + " 1. Is the application folder writable?\n"
                        + " 2. Is db.url in application.properties a valid SQLite file path?\n"
                        + " 3. If an external application.properties exists, does it use jdbc:sqlite:?",
                        "Database connection failed", JOptionPane.DEFAULT_OPTION, JOptionPane.ERROR_MESSAGE,
                        null, options, options[0]);
                if (choice != 0) System.exit(1);
            }
            new LoginFrame().setVisible(true);
        });
    }
}
