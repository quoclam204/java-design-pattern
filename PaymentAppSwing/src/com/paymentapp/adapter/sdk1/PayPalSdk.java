/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.paymentapp.adapter.sdk1;

/**
 *
 * @author nguye
 */
public class PayPalSdk {
    public boolean sendPayment(double usdAmount) {
        System.out.println("[PayPalSdk] sendPayment USD = " + usdAmount);
        return usdAmount <= 2_000; // demo: tối đa 2000 USD
    }
}
