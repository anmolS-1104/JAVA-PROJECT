package com.complaint.system.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String DEFAULT_TIDB_URL =
            "jdbc:mysql://gateway01.ap-southeast-1.prod.aws.tidbcloud.com:4000/complaints_db?sslMode=VERIFY_IDENTITY&enabledTLSProtocols=TLSv1.2,TLSv1.3&serverTimezone=UTC";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL Driver not found: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        String envUrl = System.getenv("SPRING_DATASOURCE_URL");

        String finalUrl;
        if (envUrl != null && !envUrl.trim().isEmpty() && envUrl.contains("complaints_db")) {
            finalUrl = envUrl.trim();
        } else {
            finalUrl = DEFAULT_TIDB_URL;
        }

        String user = System.getenv("SPRING_DATASOURCE_USERNAME");
        if (user == null || user.trim().isEmpty()) {
            user = "3GGriV7gH1Piz1r.root";
        }

        String pass = System.getenv("SPRING_DATASOURCE_PASSWORD");
        if (pass == null || pass.trim().isEmpty()) {
            pass = "M9lLTeQ61j9VvdMJ";
        }

        return DriverManager.getConnection(finalUrl, user.trim(), pass.trim());
    }
}