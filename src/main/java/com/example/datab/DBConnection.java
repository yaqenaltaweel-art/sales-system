

package com.example.datab;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/ZainFactory?useSSL=false&serverTimezone=UTC  ";
    private static final String USER = "root";
    private static final String PASS = "0000";

    public static Connection getConnection() {
        try {
            return java.sql.DriverManager.getConnection(URL, USER, PASS);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Database connection failed. Check URL/USER/PASS and driver.", e);
        }
    }
}



