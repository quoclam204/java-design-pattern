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

public interface PaymentState {
    String name();
    void handle(Payment p);
    default boolean terminal() { return false; }
}
