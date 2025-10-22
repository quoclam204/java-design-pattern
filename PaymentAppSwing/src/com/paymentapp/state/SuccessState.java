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

public class SuccessState implements PaymentState {
    @Override public String name() { return "Success"; }
    @Override public boolean terminal() { return true; }
    @Override public void handle(Payment p) { p.log("✅ Thanh toán thành công"); }
}
