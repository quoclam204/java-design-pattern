/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.paymentapp.dao;

/*
 * SQLite Database cho PaymentApp
 * Tự động tạo thư mục và bảng nếu chưa có.
 * Lưu database tại: E:\MauThietKe\project-\database\payment.db
 */
import java.sql.*;
import java.nio.file.*;

public class Database {

    // ✅ Thư mục bạn muốn lưu DB
    private static final String BASE_DIR = "E:/MauThietKe/project-design-pattern";  // <-- chỉnh lại nếu cần
    private static final Path DB_DIR  = Paths.get(BASE_DIR, "database");
    private static final Path DB_FILE = DB_DIR.resolve("payment.db");
    private static final String URL   = "jdbc:sqlite:" + DB_FILE.toAbsolutePath();

    static {
        ensureDir(); // tạo thư mục nếu chưa có
        init();      // tạo bảng nếu chưa có
    }

    public static Connection get() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    /* Đảm bảo thư mục database tồn tại */
    private static void ensureDir() {
        try {
            Files.createDirectories(DB_DIR);
            System.out.println("[SQLite] Database path: " + DB_FILE.toAbsolutePath());
        } catch (Exception e) {
            throw new RuntimeException("Không thể tạo thư mục database: " + DB_DIR.toAbsolutePath(), e);
        }
    }

    /* Tạo bảng nếu chưa có */
    private static void init() {
        try (Connection c = get(); Statement st = c.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");

            st.execute("""
                CREATE TABLE IF NOT EXISTS Payments (
                  Id        INTEGER PRIMARY KEY AUTOINCREMENT,
                  PaymentId TEXT    NOT NULL,
                  Amount    REAL    NOT NULL,
                  Method    TEXT    NOT NULL,
                  Status    TEXT    NOT NULL,
                  CreatedAt TEXT    NOT NULL DEFAULT (datetime('now'))
                )
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS PaymentLogs (
                  Id        INTEGER PRIMARY KEY AUTOINCREMENT,
                  PaymentId TEXT NOT NULL,
                  Message   TEXT NOT NULL,
                  CreatedAt TEXT NOT NULL DEFAULT (datetime('now')),
                  FOREIGN KEY (PaymentId) REFERENCES Payments(PaymentId) ON DELETE CASCADE
                )
            """);

            System.out.println("[SQLite] Database initialized OK ✅");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

