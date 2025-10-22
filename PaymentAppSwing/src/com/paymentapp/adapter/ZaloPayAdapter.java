/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.paymentapp.adapter;

/**
 *
 * @author nguye
 */
import com.paymentapp.adapter.sdk1.ZaloPaySdk;

public class ZaloPayAdapter implements PaymentGateway {
    private final ZaloPaySdk sdk = new ZaloPaySdk();

    @Override public boolean pay(double amountVnd) {
        int code = sdk.createOrder(Math.round((float) amountVnd));
        return code == 200;
    }
    @Override public String name() { return "ZaloPay"; }
}

