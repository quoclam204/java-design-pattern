/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.paymentapp.strategy;

/**
 *
 * @author nguye
 */
public class CreditCardStrategy implements PaymentStrategy {
    private final String masked;
    public CreditCardStrategy(String card) {
        masked = (card != null && card.length() >= 4)
                ? "**** **** **** " + card.substring(card.length()-4) : "****";
    }
    @Override public String name() { return "CreditCard(" + masked + ")"; }
    @Override public boolean charge(double amount) {
        double fee = amount * 0.02;
        return amount + fee <= 20_000_000;
    }
}