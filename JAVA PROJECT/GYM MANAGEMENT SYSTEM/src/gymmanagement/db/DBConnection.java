package gymmanagement.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * MySQL connection for the gym app. Configure via JVM system properties, environment variables, or defaults.
 * <p>
 * JVM: {@code -Dgym.db.url=... -Dgym.db.user=root -Dgym.db.password=secret}
 * <p>
 * Environment (override when not using IDE VM options): {@code GYM_DB_URL}, {@code GYM_DB_USER}, {@code GYM_DB_PASSWORD}
 */
public final class DBConnection {
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/gym_management_system"
                    + "?useSSL=false"
                    + "&allowPublicKeyRetrieval=true"
                    + "&serverTimezone=UTC"
                    + "&characterEncoding=utf8";

    private static final String URL = firstNonBlank(
            System.getenv("GYM_DB_URL"),
            System.getProperty("gym.db.url"),
            DEFAULT_URL
    );
    private static final String USER = firstNonBlank(
            System.getenv("GYM_DB_USER"),
            System.getProperty("gym.db.user"),
            "root"
    );
    private static final String PASSWORD = firstNonEmpty(
            System.getenv("GYM_DB_PASSWORD"),
            System.getProperty("gym.db.password"),
            ""
    );

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(
                    "MySQL JDBC driver not on classpath. Add mysql-connector-j (see project lib/ folder).");
        }
    }

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** Effective JDBC URL (password not included). Useful for status messages. */
    public static String getJdbcUrl() {
        return URL;
    }

    public static String getUser() {
        return USER;
    }

    private static String firstNonBlank(String a, String b, String fallback) {
        if (a != null && !a.isBlank()) {
            return a.trim();
        }
        if (b != null && !b.isBlank()) {
            return b.trim();
        }
        return fallback;
    }

    private static String firstNonEmpty(String a, String b, String fallback) {
        if (a != null) {
            return a;
        }
        if (b != null) {
            return b;
        }
        return fallback;
    }
}
