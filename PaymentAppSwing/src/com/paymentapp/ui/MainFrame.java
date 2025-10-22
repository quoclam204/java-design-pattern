package com.paymentapp.ui;

import com.paymentapp.adapter.PayPalAdapter;
import com.paymentapp.adapter.ZaloPayAdapter;
import com.paymentapp.dao.Database;     // ✅ new
import com.paymentapp.dao.PaymentDao;   // ✅ new
import com.paymentapp.model.Payment;
import com.paymentapp.strategy.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.sql.Connection;             // ✅ new
import java.sql.PreparedStatement;      // ✅ new
import java.sql.ResultSet;              // ✅ new
import java.util.UUID;

public class MainFrame extends JFrame {

    // ====== Controls ======
    private final JComboBox<String> cbMethod = new JComboBox<>(
            new String[]{"Cash", "Credit Card", "PayPal (Adapter)", "ZaloPay (Adapter)"}
    );
    private final JTextField tfAmount = new JTextField(12);
    private final JTextField tfCard   = new JTextField(16);
    private final JTextArea  taLog    = new JTextArea(12, 42);
    private final DefaultListModel<String> lm = new DefaultListModel<>();
    private final JList<String> lstHistory    = new JList<>(lm);
    private final JButton btnPay = new JButton("Pay");

    // ====== DB DAO ======
    private final PaymentDao paymentDao = new PaymentDao(); // ✅ new

    public MainFrame() {
        super("Payment App — Strategy • State • Adapter • SQLite");
        initLookAndFeel();
        initBaseStyles();
        buildUI();
        attachEvents();
        setSize(920, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        loadHistory(); // ✅ tải lịch sử khi mở app
    }

    /* ---------------- UI ---------------- */

    private void buildUI() {
        // Header gradient
        var header = new GradientHeader("Payment App", "Strategy • State • Adapter • SQLite");
        header.setBorder(new EmptyBorder(18, 22, 18, 22));

        // Card: Payment form
        var form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        var g = new GridBagConstraints();
        g.insets = new Insets(8, 10, 8, 10);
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

        btnPay.putClientProperty("JButton.buttonType", "roundRect");
        btnPay.setPreferredSize(new Dimension(140, 40));
        g.gridx = 1; g.gridy = y; g.anchor = GridBagConstraints.EAST; form.add(btnPay, g);

        var formCard = card("Make a payment", form);

        // Card: History + Logs (split)
        taLog.setEditable(false);
        taLog.setLineWrap(true);
        taLog.setWrapStyleWord(true);

        lstHistory.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                var c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBorder(new EmptyBorder(6, 10, 6, 10));
                return c;
            }
        });

        var split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(lstHistory), new JScrollPane(taLog));
        split.setResizeWeight(0.4);
        split.setBorder(null);

        var historyCard = card("History & Logs", split);

        // Root content
        var body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(new EmptyBorder(16, 16, 16, 16));
        body.add(formCard);
        body.add(Box.createVerticalStrut(14));
        body.add(historyCard);

        // Frame content
        var root = new JPanel(new BorderLayout());
        root.add(header, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel card(String title, JComponent content) {
        var wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        var card = new RoundedPanel(18);
        card.setLayout(new BorderLayout(14, 14));
        card.setBorder(new EmptyBorder(16, 18, 18, 18));
        card.add(titleLabel(title), BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        wrapper.add(card, BorderLayout.CENTER);
        return wrapper;
    }

    private JLabel titleLabel(String s) {
        var lb = new JLabel(s);
        lb.setFont(lb.getFont().deriveFont(Font.BOLD, 16f));
        return lb;
    }

    private JLabel label(String s) {
        var lb = new JLabel(s);
        lb.setFont(lb.getFont().deriveFont(Font.PLAIN, 14f));
        return lb;
    }

    private void initBaseStyles() {
        var base = new Font("Segoe UI", Font.PLAIN, 14);
        UIManager.getLookAndFeelDefaults().entrySet().forEach(e -> {
            if (e.getKey().toString().endsWith(".font")) {
                UIManager.put(e.getKey(), base);
            }
        });

        tfAmount.putClientProperty("JTextField.placeholderText", "e.g. 150000");
        tfCard.putClientProperty("JTextField.placeholderText", "Card number…");
        cbMethod.setMaximumRowCount(8);

        btnPay.setBackground(new Color(77, 112, 245));
        btnPay.setForeground(Color.WHITE);
        btnPay.setFocusPainted(false);
        btnPay.setBorder(new LineBorder(new Color(77, 112, 245)));
        btnPay.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /* ------------- Events ------------- */

    private void attachEvents() {
        btnPay.addActionListener(e -> onPay());
    }

    private void onPay() {
        double amount;
        try {
            amount = Double.parseDouble(tfAmount.getText().trim());
            if (amount <= 0) throw new IllegalArgumentException();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Số tiền không hợp lệ", "Warning", JOptionPane.WARNING_MESSAGE);
            tfAmount.requestFocus(); return;
        }

        PaymentStrategy strategy;
        switch (String.valueOf(cbMethod.getSelectedItem())) {
            case "Credit Card" -> strategy = new CreditCardStrategy(tfCard.getText().trim());
            case "PayPal (Adapter)" -> strategy = new GatewayStrategy(new PayPalAdapter(usdRate()));
            case "ZaloPay (Adapter)" -> strategy = new GatewayStrategy(new ZaloPayAdapter());
            default -> strategy = new CashStrategy();
        }

        Payment p = new Payment(UUID.randomUUID().toString().substring(0, 8), amount, strategy);
        p.process();

        // ✅ Lưu DB
        paymentDao.insert(p);

        // ✅ Refresh lịch sử & log
        loadHistory();
        taLog.setText(String.join("\n", p.getLogs()));
    }

    /* Đọc 50 giao dịch gần nhất từ SQLite và hiển thị ở list */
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
                        + " | " + rs.getDouble("Amount")
                        + " | " + rs.getString("Method")
                        + " | " + rs.getString("Status")
                        + " | " + rs.getString("CreatedAt");
                lm.addElement(line);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private double usdRate() { return 25_000.0; }

    /* --------- Look & Feel helpers --------- */

    private void initLookAndFeel() {
        // Chạy đẹp nhất với FlatLaf (nếu có). Không có cũng OK.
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
        } catch (Throwable ignore) {
            // fallback
        }
    }

    /* --------- Small UI helpers --------- */

    static class RoundedPanel extends JPanel {
        private final int arc;
        public RoundedPanel(int arc) {
            super();
            this.arc = arc;
            setOpaque(false);
        }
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

    static class GradientHeader extends JPanel {
        private final String title;
        private final String subtitle;
        public GradientHeader(String title, String subtitle) {
            this.title = title; this.subtitle = subtitle;
            setOpaque(false);
            setPreferredSize(new Dimension(0, 84));
        }
        @Override protected void paintComponent(Graphics g) {
            var g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            var paint = new GradientPaint(0, 0, new Color(240, 245, 255),
                    getWidth(), getHeight(), new Color(250, 252, 255));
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

    // (Tuỳ chọn) chạy thẳng
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
