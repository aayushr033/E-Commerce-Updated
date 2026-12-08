package com.ecommerce.config;
import java.io.*; import java.sql.*; import java.util.Properties;
public final class DatabaseConnection {
    private DatabaseConnection() {}
    public static Connection open() throws SQLException {
        Properties p = new Properties();
        try (InputStream in = DatabaseConnection.class.getResourceAsStream("/application.properties")) {
            if (in != null) p.load(in);
        } catch (IOException e) { throw new SQLException("Cannot read configuration", e); }
        return DriverManager.getConnection(env("DB_URL", p.getProperty("db.url")),
                env("DB_USER", p.getProperty("root")), env("Abhishek@12", ""));
    }
    private static String env(String key, String fallback) {
        String v = System.getenv(key); return v == null ? fallback : v;
    }
}
