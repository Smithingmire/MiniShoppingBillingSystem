package com.minishoppingbillingsystem.ui;

import com.minishoppingbillingsystem.dao.Billdao;
import com.minishoppingbillingsystem.dao.Productdao;
import com.minishoppingbillingsystem.model.BillSummary;
import com.minishoppingbillingsystem.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class MainDashboard extends JFrame {
    private final User currentUser;
    private final JLabel clockLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel todayTotalLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel lowStockLabel = new JLabel("", SwingConstants.CENTER);
    private final Billdao billdao = new Billdao();
    private final Productdao productdao = new Productdao();

    private final DefaultTableModel historyModel = new DefaultTableModel(new Object[]{"ID","Bill No","Date","Customer","Amount"},0);
    private final JTable historyTable = new JTable(historyModel);
    private final JLabel historyEmptyLabel = new JLabel("No recent bills", SwingConstants.CENTER);

    public MainDashboard(User user) {
        this.currentUser = user;
        setTitle(user.getShopName() + " — Dashboard");
        setSize(1100,720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initUI();
        startClock();
        refreshStats();
        loadHistory();
    }

    private void initUI() {
        Color bg = Color.WHITE;
        JPanel root = new JPanel(new BorderLayout(12,12));
        root.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        root.setBackground(bg);

        // ========== Header + Welcome ==========
        JPanel centerTop = new JPanel(new BorderLayout());
        centerTop.setBackground(bg);

        JPanel welcomePanel = new JPanel(new GridLayout(3,1));
        welcomePanel.setOpaque(false);
        JLabel welcomeLabel = new JLabel("Welcome to", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        welcomeLabel.setForeground(Color.BLACK);
        JLabel nameLabel = new JLabel(currentUser.getShopName(), SwingConstants.CENTER);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 35));
        nameLabel.setForeground(Color.DARK_GRAY);
        JLabel usernameLine = new JLabel("Username: " + currentUser.getUsername(), SwingConstants.CENTER);
        usernameLine.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        usernameLine.setForeground(Color.GRAY);

        welcomePanel.add(welcomeLabel);
        welcomePanel.add(nameLabel);
        welcomePanel.add(usernameLine);

        centerTop.add(welcomePanel, BorderLayout.CENTER);

        // ===== Clock + Logout Button =====
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setBackground(bg);
        clockLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        clockLabel.setForeground(Color.BLACK);

        JButton logoutBtn = UIUtils.createButton("Logout");
        logoutBtn.setForeground(Color.BLACK);
        logoutBtn.setPreferredSize(new Dimension(100, 30));
        logoutBtn.addActionListener(e -> {
            int c = JOptionPane.showConfirmDialog(this, "Logout and return to login?", "Confirm logout", JOptionPane.YES_NO_OPTION);
            if (c == JOptionPane.YES_OPTION) {
                dispose();
                new LoginFrame().setVisible(true);
            }
        });

        headerRow.add(clockLabel, BorderLayout.WEST);
        headerRow.add(logoutBtn, BorderLayout.EAST);
        centerTop.add(headerRow, BorderLayout.NORTH);

        root.add(centerTop, BorderLayout.NORTH);

        // ========== Center Layout ==========
        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(bg);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(12,12,12,12);
        g.fill = GridBagConstraints.BOTH;

        // ---- Left: Stats & Buttons ----
        JPanel left = new JPanel(new BorderLayout(12,12));
        left.setBackground(bg);

        JPanel stats = new JPanel(new GridLayout(1,2,16,0));
        todayTotalLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        todayTotalLabel.setForeground(Color.BLACK);
        lowStockLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lowStockLabel.setForeground(Color.BLACK);
        stats.add(card("Today's Total", todayTotalLabel));
        stats.add(card("Low Stock", lowStockLabel));
        left.add(stats, BorderLayout.NORTH);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        btnRow.setBackground(bg);
        JButton productsBtn = UIUtils.createButton("Manage Products"); 
        productsBtn.setForeground(Color.BLACK);
        JButton billingBtn = UIUtils.createButton("Billing Portal"); 
        billingBtn.setForeground(Color.BLACK);
        JButton refreshBtn = UIUtils.createButton("Refresh Stats"); 
        refreshBtn.setForeground(Color.BLACK);
        btnRow.add(productsBtn); btnRow.add(billingBtn); btnRow.add(refreshBtn);
        left.add(btnRow, BorderLayout.CENTER);

        // ---- Right: Recent Bills ----
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(bg);
        right.setPreferredSize(new Dimension(420, 0));
        right.setBorder(BorderFactory.createTitledBorder("Recent Bills"));

        historyTable.setRowHeight(22);
        right.add(new JScrollPane(historyTable), BorderLayout.CENTER);

        historyEmptyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        historyEmptyLabel.setForeground(Color.GRAY);
        right.add(historyEmptyLabel, BorderLayout.SOUTH);

        g.gridx = 0; g.gridy = 0; g.weightx = 0.65; g.weighty = 1.0;
        center.add(left, g);
        g.gridx = 1; g.gridy = 0; g.weightx = 0.35;
        center.add(right, g);

        root.add(center, BorderLayout.CENTER);

        // ===== Footer =====
        JLabel copyright = new JLabel(
                "© " + currentUser.getShopName() + " " + new SimpleDateFormat("yyyy").format(new Date()), 
                SwingConstants.CENTER);
        copyright.setForeground(Color.DARK_GRAY);
        root.add(copyright, BorderLayout.SOUTH);

        add(root);

        // ===== Actions =====
        productsBtn.addActionListener(e -> {
            ProductManagerFrame pm = new ProductManagerFrame(currentUser, this);
            pm.setVisible(true);
            this.setVisible(false);
        });
        billingBtn.addActionListener(e -> {
            BillingFrame bf = new BillingFrame(currentUser, this);
            bf.setVisible(true);
            this.setVisible(false);
        });
        refreshBtn.addActionListener(e -> { refreshStats(); loadHistory(); });
    }

    private JPanel card(String title, JComponent big) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220,220,220)),
                BorderFactory.createEmptyBorder(12,12,12,12)
        ));
        JLabel t = new JLabel(title, SwingConstants.CENTER);
        t.setForeground(Color.BLACK);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        p.add(t, BorderLayout.NORTH);
        p.add(big, BorderLayout.CENTER);
        return p;
    }

    private void startClock() {
        Timer t = new Timer(1000, e -> clockLabel.setText(
                new SimpleDateFormat("EEEE, dd MMM yyyy  hh:mm:ss a").format(new Date())
        ));
        t.setInitialDelay(0);
        t.start();
    }

    private void refreshStats() {
        try {
            BigDecimal todayTotal = billdao.getTodayTotalAmount(currentUser.getId());
            int lowStock = productdao.countLowStock(currentUser.getId());
            todayTotalLabel.setText("₹ " + String.format("%.2f", todayTotal));
            lowStockLabel.setText(lowStock + " items");
        } catch (Exception ex) {
            todayTotalLabel.setText("—");
            lowStockLabel.setText("—");
            ex.printStackTrace();
        }
    }

    private void loadHistory() {
        try {
            List<BillSummary> list = billdao.listRecentBills(currentUser.getId(), 10);
            historyModel.setRowCount(0);
            SimpleDateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");

            if (list == null || list.isEmpty()) {
                historyEmptyLabel.setText("No recent bills for this user.");
                historyEmptyLabel.setVisible(true);
            } else {
                historyEmptyLabel.setVisible(false);
                for (BillSummary s : list) {
                    historyModel.addRow(new Object[]{
                            s.getId(),
                            s.getBillNo(),
                            df.format(s.getCreatedAt()),
                            s.getCustomerName(),
                            "₹ " + String.format("%.2f", s.getTotalAmount())
                    });
                }
            }
        } catch (Exception ex) {
            historyEmptyLabel.setText("Error loading bills.");
            historyEmptyLabel.setVisible(true);
            ex.printStackTrace();
        }
    }

    public void refreshStatsIfAvailable() {
        try {
            refreshStats();
            loadHistory();
        } catch (Exception ignored) {}
    }
    
    public User getCurrentUser() {
    return currentUser;
}

}
