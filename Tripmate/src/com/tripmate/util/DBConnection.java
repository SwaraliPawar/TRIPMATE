package com.tripmate.util;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    private static final String DEFAULT_URL = "jdbc:oracle:thin:@localhost:1521:XE";
    private static final String DEFAULT_USER = "TRIPMATE";
    private static final String DEFAULT_PASSWORD = "swara";
    private static final String LEGACY_USER = "TRIPMATE";
    private static final String LEGACY_PASSWORD = "swara";
    private static volatile String lastError = "";

    static {
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    public static Connection getConnection() {
        String url = firstNonBlank(
                System.getenv("TRIPMATE_DB_URL"),
                System.getProperty("tripmate.db.url"),
                DEFAULT_URL
        );
        String configuredUser = firstNonBlank(
                System.getenv("TRIPMATE_DB_USER"),
                System.getProperty("tripmate.db.user"),
                null
        );
        String configuredPass = firstNonBlank(
                System.getenv("TRIPMATE_DB_PASS"),
                System.getProperty("tripmate.db.pass"),
                null
        );

        String[][] candidates = (configuredUser != null && configuredPass != null)
                ? new String[][] { { configuredUser, configuredPass }, { DEFAULT_USER, DEFAULT_PASSWORD }, { LEGACY_USER, LEGACY_PASSWORD } }
                : new String[][] { { DEFAULT_USER, DEFAULT_PASSWORD }, { LEGACY_USER, LEGACY_PASSWORD } };

        StringBuilder errors = new StringBuilder();
        for (String[] candidate : candidates) {
            String user = candidate[0];
            String pass = candidate[1];
            try {
                Connection con = DriverManager.getConnection(url, user, pass);
                lastError = "";
                return con;
            } catch (Exception e) {
                if (errors.length() > 0) errors.append(" | ");
                String err = e.getMessage() == null ? "Database connection failed." : e.getMessage();
                errors.append(user).append(": ").append(err);
            }
        }
        lastError = errors.toString();
        return null;
    }

    public static String getLastError() {
        return lastError == null ? "" : lastError;
    }

    private static String firstNonBlank(String... values) {
        if (values == null) return null;
        for (String value : values) {
            if (value != null && !value.trim().isEmpty()) {
                return value.trim();
            }
        }
        return null;
    }
}
