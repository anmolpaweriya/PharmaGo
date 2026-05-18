package com.pharmago.database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * JDBC connection factory. Reads settings from config/db.properties.
 */
public final class DBConnection {

    private static final String CONFIG_FILE = "config/db.properties";
    private static String url;
    private static String user;
    private static String password;

    static {
        loadConfig();
    }

    private DBConnection() {
    }

    private static void loadConfig() {
        Properties props = new Properties();
        Path configPath = Path.of(CONFIG_FILE);

        try (InputStream in = openConfigStream(configPath)) {
            if (in == null) {
                throw new IOException("Could not find " + CONFIG_FILE);
            }
            props.load(in);
            url = props.getProperty("db.url");
            user = props.getProperty("db.user");
            password = props.getProperty("db.password", "");
        } catch (IOException e) {
            throw new ExceptionInInitializerError(
                    "Failed to load database config: " + e.getMessage());
        }
    }

    private static InputStream openConfigStream(Path configPath) throws IOException {
        if (Files.exists(configPath)) {
            return Files.newInputStream(configPath);
        }
        return DBConnection.class.getClassLoader().getResourceAsStream("db.properties");
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /** Test connection at startup (optional). */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
