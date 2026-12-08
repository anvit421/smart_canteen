package com.canteen.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Reads application.properties (File Handling).
 * 1) Loads the copy inside the jar/resources.
 * 2) If an application.properties exists in the working directory, it overrides the first one.
 */
public final class AppConfig {
    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = AppConfig.class.getResourceAsStream("/application.properties")) {
            if (in != null) PROPS.load(in);
        } catch (IOException e) {
            System.err.println("Could not read built-in application.properties: " + e.getMessage());
        }
        Path external = Path.of("application.properties");
        if (Files.exists(external)) {
            try (InputStream in = Files.newInputStream(external)) {
                PROPS.load(in);
            } catch (IOException e) {
                System.err.println("Could not read external application.properties: " + e.getMessage());
            }
        }
    }

    private AppConfig() { }

    public static String get(String key, String defaultValue) {
        return System.getProperty(key, PROPS.getProperty(key, defaultValue)).trim();
    }

    public static double getDouble(String key, double defaultValue) {
        try {
            return Double.parseDouble(get(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(get(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static String canteenName() { return get("canteen.name", "Smart Canteen"); }
    public static double taxRate()     { return getDouble("tax.rate", 0.0); }
}
