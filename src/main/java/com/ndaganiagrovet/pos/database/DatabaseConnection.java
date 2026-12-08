package com.ndaganiagrovet.pos.database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Provides JDBC connections to the MySQL database using settings loaded from db.properties.
 */
public final class DatabaseConnection {

    private static final String PROPERTIES_RESOURCE = "/db.properties";
    private static final Path FALLBACK_PATH = Path.of("src", "main", "resources", "db.properties");

    private static final Properties PROPERTIES = loadProperties();

    private DatabaseConnection() {
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream in = DatabaseConnection.class.getResourceAsStream(PROPERTIES_RESOURCE)) {
            if (in != null) {
                props.load(in);
                loadDriver(props.getProperty("db.driver"));
                return props;
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read db.properties from classpath.", e);
        }

        if (Files.exists(FALLBACK_PATH)) {
            try (InputStream in = Files.newInputStream(FALLBACK_PATH)) {
                props.load(in);
                loadDriver(props.getProperty("db.driver"));
                return props;
            } catch (IOException e) {
                throw new IllegalStateException("Failed to read " + FALLBACK_PATH, e);
            }
        }

        throw new IllegalStateException(
                "Database configuration file db.properties not found. "
                        + "Copy src/main/resources/db.properties.example to src/main/resources/db.properties.");
    }

    private static void loadDriver(String driverClass) {
        if (driverClass != null && !driverClass.isBlank()) {
            try {
                Class.forName(driverClass.trim());
            } catch (ClassNotFoundException e) {
                throw new IllegalStateException("MySQL JDBC driver not found: " + driverClass, e);
            }
        }
    }

    /**
     * Opens and returns a new JDBC connection to the configured MySQL database.
     * Callers must close the connection (preferably using try-with-resources).
     *
     * @return an active JDBC Connection
     * @throws SQLException if the database cannot be reached or credentials are invalid
     */
    public static Connection getConnection() throws SQLException {
        String url = PROPERTIES.getProperty("db.url");
        String username = PROPERTIES.getProperty("db.username");
        String password = PROPERTIES.getProperty("db.password");

        if (url == null || url.isBlank() || username == null) {
            throw new SQLException("Incomplete database settings in db.properties.");
        }

        try {
            return DriverManager.getConnection(url.trim(), username.trim(), password == null ? "" : password);
        } catch (SQLException e) {
            throw new SQLException(
                    "Unable to connect to MySQL database at " + url
                            + " (" + e.getMessage() + "). Ensure MySQL Server is running and db.properties is configured.",
                    e.getSQLState(),
                    e.getErrorCode(),
                    e);
        }
    }
}
