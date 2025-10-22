/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.paymentapp.adapter;

/**
 *
 * @author nguye
 */
import com.paymentapp.adapter.sdk1.PayPalSdk;

public class PayPalAdapter implements PaymentGateway {
    private final PayPalSdk sdk = new PayPalSdk();
    private final double usdRate; // VND -> USD
    public PayPalAdapter(double usdRate) { this.usdRate = usdRate; }

    @Override public boolean pay(double amountVnd) {
        double usd = amountVnd / usdRate;
        return sdk.sendPayment(usd);
    }
    @Override public String name() { return "PayPal"; }
}
