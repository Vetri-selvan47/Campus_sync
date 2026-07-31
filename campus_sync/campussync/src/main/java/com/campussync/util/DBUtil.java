package com.campussync.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * DBUtil — manages a HikariCP connection pool backed by MySQL via JDBC.
 *
 * Configure DB_URL, DB_USER, DB_PASS to match your environment,
 * or supply them as JVM system properties:
 *   -Ddb.url=... -Ddb.user=... -Ddb.password=...
 */
public final class DBUtil {

    private static final HikariDataSource DATA_SOURCE;

    /* ── Connection settings ── */
    private static final String DB_URL  = System.getProperty("db.url",
            "jdbc:mysql://localhost:3306/campussync" +
            "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata");
    private static final String DB_USER = System.getProperty("db.user",     "root");
    private static final String DB_PASS = System.getProperty("db.password", "your_password_here");

    static {
        HikariConfig cfg = new HikariConfig();
        cfg.setDriverClassName("com.mysql.cj.jdbc.Driver");
        cfg.setJdbcUrl(DB_URL);
        cfg.setUsername(DB_USER);
        cfg.setPassword(DB_PASS);

        // Pool sizing
        cfg.setMaximumPoolSize(15);
        cfg.setMinimumIdle(3);
        cfg.setIdleTimeout(30_000);
        cfg.setConnectionTimeout(20_000);
        cfg.setMaxLifetime(1_800_000);

        // Health check
        cfg.setConnectionTestQuery("SELECT 1");
        cfg.setPoolName("CampusSyncPool");

        DATA_SOURCE = new HikariDataSource(cfg);
    }

    private DBUtil() {}

    /** Returns a JDBC Connection from the pool. Always close() after use. */
    public static Connection getConnection() throws SQLException {
        return DATA_SOURCE.getConnection();
    }

    /** Silently close a connection back to the pool. */
    public static void close(Connection conn) {
        if (conn != null) {
            try { conn.close(); } catch (SQLException ignored) {}
        }
    }
}
