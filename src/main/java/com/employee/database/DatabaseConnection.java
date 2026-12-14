package com.employee.database;

import com.employee.exception.DatabaseException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Utility class responsible for loading PostgreSQL configuration
 * from db.properties and creating JDBC Connection instances.
 */
public final class DatabaseConnection {

    private static final String PROPERTIES_FILE = "db.properties";

    private DatabaseConnection() {
        // Prevent instantiation of utility class
    }

    /**
     * Opens and returns a new JDBC Connection using settings from db.properties.
     *
     * @return an active PostgreSQL Connection
     * @throws DatabaseException if db.properties is missing, invalid, or connection fails
     */
    public static Connection getConnection() {
        Properties props = loadProperties(PROPERTIES_FILE);
        String url = props.getProperty("db.url");
        String username = props.getProperty("db.username");
        String password = props.getProperty("db.password");

        if (isBlank(url) || isBlank(username) || password == null) {
            throw new DatabaseException(
                "Incomplete database configuration in " + PROPERTIES_FILE
                + ". Required keys: db.url, db.username, db.password."
            );
        }

        return getConnection(url.trim(), username.trim(), password);
    }

    /**
     * Opens a JDBC Connection with explicit parameters.
     * Useful for testing invalid credentials or unreachable hosts.
     */
    public static Connection getConnection(String url, String username, String password) {
        try {
            return DriverManager.getConnection(url, username, password);
        } catch (SQLException e) {
            throw new DatabaseException(
                "Failed to connect to PostgreSQL database at '" + url + "': " + e.getMessage(),
                e
            );
        }
    }

    private static Properties loadProperties(String resourceName) {
        Properties props = new Properties();
        try (InputStream input = DatabaseConnection.class
                .getClassLoader()
                .getResourceAsStream(resourceName)) {

            if (input == null) {
                throw new DatabaseException(
                    "Configuration file '" + resourceName + "' not found on classpath. "
                    + "Copy 'src/main/resources/db.properties.example' to "
                    + "'src/main/resources/db.properties' and update your credentials."
                );
            }

            props.load(input);
            return props;
        } catch (IOException e) {
            throw new DatabaseException(
                "Error reading database configuration file '" + resourceName + "'.",
                e
            );
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
