/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.paymentapp.model;

/**
 *
 * @author nguye
 */
import com.paymentapp.state.*;
import com.paymentapp.strategy.PaymentStrategy;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Payment {
    private final String id;
    private final double amount;
    private PaymentStrategy strategy;
    private PaymentState state = new PendingState();
    private final LocalDateTime createdAt = LocalDateTime.now();
    private final List<String> logs = new ArrayList<>();

    private static final DateTimeFormatter ISO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Payment(String id, double amount, PaymentStrategy strategy) {
        this.id = id;
        this.amount = amount;
        this.strategy = strategy;
        log("Tạo đơn #" + id + " : " + amount + " VND");
    }

    /** Chạy state machine: Pending -> Processing -> Success/Failed */
    public void process() {
        while (true) {
            log("State = " + state.name());
            state.handle(this);
            if (state.terminal()) {
                log("Kết thúc ở " + state.name());
                break;
            }
        }
    }

    // ======= Getters cho DAO =======

    public String getId() { return id; }
    public double getAmount() { return amount; }

    /* Tên phương thức (Strategy) để lưu vào cột Method */
    public String getMethod() { return strategy != null ? strategy.name() : "N/A"; }

    /* Trạng thái hiện tại (State) để lưu vào cột Status */
    public String getStatus() { return state != null ? state.name() : "Unknown"; }

    public PaymentStrategy getStrategy() { return strategy; }
    public void setStrategy(PaymentStrategy s) { strategy = s; }

    public PaymentState getState() { return state; }
    public void setState(PaymentState s) { state = s; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    /* Dùng khi cần lưu/hiển thị theo dạng chuỗi ISO */
    public String getCreatedAtIso() { return createdAt.format(ISO); }

    // ======= Log =======

    /* Thêm log có kèm timestamp cho dễ đọc & lưu DB */
    public void log(String msg) {
        logs.add("[" + LocalDateTime.now().format(ISO) + "] " + msg);
    }

    /* Trả về danh sách log (read-only) để DAO duyệt và insert batch */
    public List<String> getLogs() { return Collections.unmodifiableList(logs); }

    @Override
    public String toString() {
        return "#" + id + " | " + amount + " | " + getMethod() + " | " + getStatus();
    }
}
