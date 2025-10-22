package com.paymentapp.ui;

import com.paymentapp.adapter.PayPalAdapter;
import com.paymentapp.adapter.ZaloPayAdapter;
import com.paymentapp.dao.Database;
import com.paymentapp.dao.PaymentDao;
import com.paymentapp.model.Payment;
import com.paymentapp.strategy.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.UUID;

public class MainFrame extends JFrame {

    // ====== Controls ======
    private final JComboBox<String> cbMethod = new JComboBox<>(
            new String[]{"Cash", "Credit Card", "PayPal (Adapter)", "ZaloPay (Adapter)"}
    );
    private final JTextField tfAmount = new JTextField(14);
    private final JTextField tfCard   = new JTextField(19);
    private final JButton    btnPay   = new JButton("Pay");

    private final JTextArea taLog = new JTextArea(12, 42);
    private final DefaultListModel<String> lm = new DefaultListModel<>();
    private final JList<String> lstHistory = new JList<>(lm);

    // ====== DB ======
    private final PaymentDao paymentDao = new PaymentDao();

    public MainFrame() {
        super("Payment App — Strategy • State • Adapter • SQLite");
        initLookAndFeel();
        initBaseStyles();
        buildUI();
        attachEvents();

        setMinimumSize(new Dimension(980, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        getRootPane().setDefaultButton(btnPay); // Enter = Pay
        loadHistory();
    }

    /* ---------------- UI ---------------- */

    private void buildUI() {
        // Header
        var header = new HeaderBar("Payment App", "Strategy • State • Adapter • SQLite");
        header.setBorder(new EmptyBorder(16, 20, 12, 20));

        // ========== Form ==========
        var form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        var g = new GridBagConstraints();
        g.insets = new Insets(10, 12, 10, 12);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;

        int y = 0;
        g.gridx = 0; g.gridy = y; form.add(label("Amount (VND)"), g);
        g.gridx = 1; form.add(tfAmount, g); y++;

        g.gridx = 0; g.gridy = y; form.add(label("Method"), g);
        g.gridx = 1; form.add(cbMethod, g); y++;

        g.gridx = 0; g.gridy = y; form.add(label("Card (if Credit Card)"), g);
        g.gridx = 1; form.add(tfCard, g); y++;

        btnPay.setPreferredSize(new Dimension(160, 42));
        btnPay.putClientProperty("JButton.buttonType", "roundRect");
        g.gridx = 1; g.gridy = y; g.anchor = GridBagConstraints.EAST; form.add(btnPay, g);

        var formCard = card("Make a payment", form);

        // ========== History + Logs ==========
        taLog.setEditable(false);
        taLog.setFont(new Font("Consolas", Font.PLAIN, 14));
        taLog.setLineWrap(true);
        taLog.setWrapStyleWord(true);
        taLog.setMargin(new Insets(10, 10, 10, 10));

        lstHistory.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lstHistory.setCellRenderer(new HistoryCell());

        var split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                scrolled(lstHistory), scrolled(taLog));
        // 👇 làm khu vực này to & dễ đọc hơn
        split.setResizeWeight(0.35);               // 35% - 65%
        split.setDividerLocation(340);             // vị trí mặc định
        split.setDividerSize(6);                   // thanh chia mảnh
        split.setPreferredSize(new Dimension(900, 360));
        split.setBorder(new LineBorder(new Color(230, 232, 240)));

        var historyCard = card("History & Logs", split);

        // ========== Root ==========
        var body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(new EmptyBorder(16, 16, 16, 16));
        body.add(formCard);
        body.add(Box.createVerticalStrut(14));
        body.add(historyCard);

        var root = new JPanel(new BorderLayout());
        root.add(header, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);

        // status bar
        var status = new JLabel(" Ready");
        status.setBorder(new EmptyBorder(6, 10, 6, 10));
        status.setForeground(new Color(110, 120, 140));
        root.add(status, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JScrollPane scrolled(JComponent c) {
        var sp = new JScrollPane(c);
        sp.setBorder(new LineBorder(new Color(235, 238, 243)));
        return sp;
    }

    private JPanel card(String title, JComponent content) {
        var shell = new JPanel(new BorderLayout());
        shell.setOpaque(false);

        var card = new RoundedPanel(18);
        card.setLayout(new BorderLayout(14, 14));
        card.setBorder(new EmptyBorder(16, 18, 18, 18));
        card.add(titleLabel(title), BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);

        shell.add(card, BorderLayout.CENTER);
        return shell;
    }

    private JLabel titleLabel(String s) {
        var lb = new JLabel(s);
        lb.setFont(lb.getFont().deriveFont(Font.BOLD, 16f));
        lb.setBorder(new EmptyBorder(0, 2, 6, 2));
        return lb;
    }

    private JLabel label(String s) {
        var lb = new JLabel("  " + s);
        lb.setFont(lb.getFont().deriveFont(Font.PLAIN, 14f));
        lb.setForeground(new Color(70, 75, 95));
        return lb;
    }

    private void initBaseStyles() {
        // Font hệ thống đồng nhất
        var base = new Font("Segoe UI", Font.PLAIN, 14);
        UIManager.getLookAndFeelDefaults().entrySet().forEach(e -> {
            if (e.getKey().toString().endsWith(".font")) UIManager.put(e.getKey(), base);
        });

        // Placeholder
        tfAmount.putClientProperty("JTextField.placeholderText", "vd: 150000");
        tfCard.putClientProperty("JTextField.placeholderText", "Số thẻ…");
        cbMethod.setMaximumRowCount(8);

        // Button style + hover
        var primary = new Color(80, 115, 255);
        btnPay.setBackground(primary);
        btnPay.setForeground(Color.WHITE);
        btnPay.setFocusPainted(false);
        btnPay.setBorder(new LineBorder(primary));
        btnPay.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnPay.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btnPay.setBackground(primary.darker()); }
            @Override public void mouseExited (MouseEvent e) { btnPay.setBackground(primary); }
        });
    }

    /* ------------- Events ------------- */

    private void attachEvents() {
        // Enable/disable card field theo method
        cbMethod.addActionListener(e -> {
            boolean cc = "Credit Card".equals(cbMethod.getSelectedItem());
            tfCard.setEnabled(cc);
            if (!cc) tfCard.setText("");
        });
        cbMethod.setSelectedIndex(0); // disable card by default

        // nhấn Pay
        btnPay.addActionListener(e -> onPay());

        // chọn lịch sử thì load log cũ
        lstHistory.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String line = lstHistory.getSelectedValue();
                if (line != null && line.startsWith("#")) {
                    String id = line.substring(1, Math.max(1, line.indexOf(" "))).trim();
                    showLogsFor(id);
                }
            }
        });

        // Enter trong amount => Pay
        tfAmount.addActionListener(e -> onPay());
    }

    private void onPay() {
        double amount;
        try {
            amount = Double.parseDouble(tfAmount.getText().trim().replace(",", ""));
            if (amount <= 0) throw new IllegalArgumentException();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Số tiền không hợp lệ", "Warning", JOptionPane.WARNING_MESSAGE);
            tfAmount.requestFocus(); return;
        }

        PaymentStrategy strategy;
        // ❌ Sửa lỗi dấu ngoặc thừa ở phiên bản trước
        switch (String.valueOf(cbMethod.getSelectedItem())) {
            case "Credit Card" -> strategy = new CreditCardStrategy(tfCard.getText().trim());
            case "PayPal (Adapter)" -> strategy = new GatewayStrategy(new PayPalAdapter(usdRate()));
            case "ZaloPay (Adapter)" -> strategy = new GatewayStrategy(new ZaloPayAdapter());
            default -> strategy = new CashStrategy();
        }

        var p = new Payment(UUID.randomUUID().toString().substring(0, 8), amount, strategy);
        p.process();

        // Lưu & refresh
        paymentDao.insert(p);
        loadHistory();
        taLog.setText(String.join("\n", p.getLogs()));

        // Clear form nhỏ
        tfAmount.requestFocus();
        tfAmount.selectAll();
    }

    /** Đọc 50 giao dịch gần nhất */
    private void loadHistory() {
        lm.clear();
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement("""
                 SELECT PaymentId, Amount, Method, Status, CreatedAt
                 FROM Payments
                 ORDER BY Id DESC
                 LIMIT 50
             """);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String line = "#" + rs.getString("PaymentId")
                        + " | " + String.format("%,.0f", rs.getDouble("Amount"))
                        + " | " + rs.getString("Method")
                        + " | " + rs.getString("Status")
                        + " | " + rs.getString("CreatedAt");
                lm.addElement(line);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /** Hiển thị log theo PaymentId đã chọn */
    private void showLogsFor(String paymentId) {
        var b = new StringBuilder();
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement("""
                 SELECT Message, CreatedAt
                 FROM PaymentLogs
                 WHERE PaymentId = ?
                 ORDER BY Id
             """)) {
            ps.setString(1, paymentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    b.append(rs.getString("Message")).append('\n');
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        taLog.setText(b.toString());
        taLog.setCaretPosition(0);
    }

    private double usdRate() { return 25_000.0; }

    /* --------- Look & Feel helpers --------- */

    private void initLookAndFeel() {
        // Ưu tiên FlatLaf nếu có; fallback hệ thống
        try {
            Class<?> laf = Class.forName("com.formdev.flatlaf.themes.FlatMacLightLaf");
            javax.swing.LookAndFeel flat = (javax.swing.LookAndFeel) laf.getDeclaredConstructor().newInstance();
            UIManager.put("TitlePane.useWindowDecorations", Boolean.TRUE);
            UIManager.put("Component.arc", 14);
            UIManager.put("Button.arc", 14);
            UIManager.put("TextComponent.arc", 12);
            UIManager.put("Component.focusWidth", 1);
            UIManager.setLookAndFeel(flat);
            SwingUtilities.updateComponentTreeUI(this);
        } catch (Throwable ignore) { /* default L&F */ }
    }

    /* --------- Small UI helpers --------- */

    static class RoundedPanel extends JPanel {
        private final int arc;
        public RoundedPanel(int arc) { this.arc = arc; setOpaque(false); }
        @Override protected void paintComponent(Graphics g) {
            var g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(250, 250, 252));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
            g2.setColor(new Color(230, 232, 240));
            g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /* Header tối giản, gradient nhẹ */
    static class HeaderBar extends JPanel {
        private final String title, subtitle;
        public HeaderBar(String title, String subtitle) {
            this.title = title; this.subtitle = subtitle;
            setOpaque(false);
        }
        @Override protected void paintComponent(Graphics g) {
            var g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            var paint = new GradientPaint(0, 0, new Color(242, 247, 255),
                    getWidth(), getHeight(), new Color(252, 253, 255));
            g2.setPaint(paint);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
        @Override public void addNotify() {
            super.addNotify();
            setLayout(new BorderLayout());
            var box = new JPanel();
            box.setOpaque(false);
            box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
            var t = new JLabel(title);
            t.setFont(t.getFont().deriveFont(Font.BOLD, 22f));
            var s = new JLabel(subtitle);
            s.setFont(s.getFont().deriveFont(Font.PLAIN, 13f));
            s.setForeground(new Color(90, 100, 120));
            box.add(t);
            box.add(Box.createVerticalStrut(4));
            box.add(s);
            add(box, BorderLayout.WEST);
        }
    }

    /* Renderer cho list lịch sử */
    static class HistoryCell extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            var c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            setBorder(new EmptyBorder(8, 12, 8, 12));
            setFont(getFont().deriveFont(Font.PLAIN, 13f));
            if (!isSelected) setForeground(new Color(45, 50, 70));
            return c;
        }
    }

    // (Tuỳ chọn) chạy độc lập
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
