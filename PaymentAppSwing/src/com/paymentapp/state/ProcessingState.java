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

public class ProcessingState implements PaymentState {
    @Override public String name() { return "Processing"; }
    @Override public void handle(Payment p) {
        p.log("Xử lý qua strategy: " + p.getStrategy().name());
        boolean ok = p.getStrategy().charge(p.getAmount());
        p.setState(ok ? new SuccessState() : new FailedState("Gateway từ chối/giới hạn"));
    }
}
