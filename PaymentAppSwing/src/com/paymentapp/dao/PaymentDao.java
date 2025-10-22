/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.paymentapp.dao;

/**
 *
 * @author nguye
 */
import com.paymentapp.model.Payment;
import java.sql.*;

public class PaymentDao {

    public void insert(Payment p) {
        String status = p.getState().name();
        String method = p.getStrategy().name();

        try (Connection c = Database.get()) {
            c.setAutoCommit(false);

            try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO Payments(PaymentId,Amount,Method,Status) VALUES (?,?,?,?)")) {
                ps.setString(1, p.getId());
                ps.setDouble(2, p.getAmount());
                ps.setString(3, method);
                ps.setString(4, status);
                ps.executeUpdate();
            }

            try (PreparedStatement ps2 = c.prepareStatement(
                "INSERT INTO PaymentLogs(PaymentId,Message) VALUES (?,?)")) {
                for (String log : p.getLogs()) {
                    ps2.setString(1, p.getId());
                    ps2.setString(2, log);
                    ps2.addBatch();
                }
                ps2.executeBatch();
            }

            c.commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
