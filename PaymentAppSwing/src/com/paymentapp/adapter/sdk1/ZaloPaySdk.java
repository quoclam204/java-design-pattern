/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.paymentapp.adapter.sdk1;

/**
 *
 * @author nguye
 */
public class ZaloPaySdk {
    public int createOrder(long vnd) {
        System.out.println("[ZaloPaySdk] createOrder VND = " + vnd);
        return (vnd <= 50_000_000) ? 200 : 400; // 200 OK, 400 lỗi
    }
}