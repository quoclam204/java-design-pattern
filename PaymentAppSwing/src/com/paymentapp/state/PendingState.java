/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.paymentapp.state;

/**
 *
 * @author nguye
 */
import com.paymentapp.model.Payment;

public class PendingState implements PaymentState {
    @Override public String name() { return "Pending"; }
    @Override public void handle(Payment p) {
        p.log("Đơn mới tạo → Processing");
        p.setState(new ProcessingState());
    }
}
