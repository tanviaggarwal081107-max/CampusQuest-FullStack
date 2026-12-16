package CampusQuestBackend.db;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DBConnection {
    private static final String CONFIGURATION_FILE = "application.properties";

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        Properties properties = new Properties();

        try (InputStream input = DBConnection.class.getClassLoader()
                .getResourceAsStream(CONFIGURATION_FILE)) {
            if (input == null) {
                throw new SQLException("Database configuration was not found.");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new SQLException("Could not read database configuration.", e);
        }

        String url = setting("DB_URL", properties.getProperty("db.url"));
        String username = setting(
                "DB_USERNAME", properties.getProperty("db.username"));
        String password = setting(
                "DB_PASSWORD", properties.getProperty("db.password"));
        String driver = properties.getProperty("db.driver");

        if (isBlank(url) || isBlank(username) || password == null || driver == null) {
            throw new SQLException(
                    "Set DB_URL, DB_USERNAME, and DB_PASSWORD and configure db.driver.");
        }

        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new SQLException("The configured JDBC driver was not found.", e);
        }

        return DriverManager.getConnection(url, username, password);
    }

    private static String setting(String environmentName, String propertyValue) {
        String environmentValue = System.getenv(environmentName);
        return environmentValue == null || environmentValue.isEmpty()
                ? propertyValue : environmentValue;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
