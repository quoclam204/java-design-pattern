/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.paymentapp.strategy;

/**
 *
 * @author nguye
 */
public class CashStrategy implements PaymentStrategy {
    @Override public String name() { return "Cash"; }
    @Override public boolean charge(double amount) {
        System.out.println("[Cash] charge " + amount);
        return amount >= 0;
    }
}
