/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.paymentapp.strategy;

/**
 *
 * @author nguye
 */
import com.paymentapp.adapter.PaymentGateway;

public class GatewayStrategy implements PaymentStrategy {
    private final PaymentGateway gateway;
    public GatewayStrategy(PaymentGateway gateway) { this.gateway = gateway; }
    @Override public String name() { return gateway.name() + " (Adapter)"; }
    @Override public boolean charge(double amount) { return gateway.pay(amount); }
}
