/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.paymentapp.db;

/**
 *
 * @author nguye
 */

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/*
 * DBConnection (Singleton)
 * Kết nối SQL Server (Windows Authentication hoặc SQL Login).
 */

public class DBConnection {
    private static volatile Connection conn;
    private static final String SERVER = "DESKTOP-E3V9138\\SQLEXPRESS";
    private static final String DATABASE = "PaymentDB";
    private static final boolean WINDOWS_AUTH = true;

    private static final String USER = "sa";  // nếu dùng SQL Login
    private static final String PASS = "YourStrong!Passw0rd";

    private DBConnection() {}

    public static Connection getConnection() throws SQLException {
        if (conn == null || conn.isClosed()) {
            synchronized (DBConnection.class) {
                if (conn == null || conn.isClosed()) {
                    String base = "jdbc:sqlserver://" + SERVER +
                                  ";databaseName=" + DATABASE +
                                  ";encrypt=true;trustServerCertificate=true";
                    if (WINDOWS_AUTH) {
                        base += ";integratedSecurity=true";
                        conn = DriverManager.getConnection(base);
                    } else {
                        conn = DriverManager.getConnection(base, USER, PASS);
                    }
                }
            }
        }
        return conn;
    }
}
