package com.minishoppingbillingsystem.ui;

import com.minishoppingbillingsystem.dao.Userdao;
import com.minishoppingbillingsystem.model.User;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    public static User loggedInUser; // ✅ this will store the currently logged-in user

    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final Userdao userdao = new Userdao();

    public LoginFrame() {
        setTitle("Login - ZBilling");
        setSize(460,400);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        initUI();
    }

    private void initUI() {
        Color headerColor = new Color(0, 153, 76); // green
        Color bg = Color.WHITE;

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(bg);
        root.setBorder(BorderFactory.createLineBorder(new Color(200,200,200)));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(headerColor);
        header.setPreferredSize(new Dimension(460,70));
        JLabel title = new JLabel("Welcome To ZBilling", SwingConstants.CENTER);
        title.setForeground(Color.BLACK);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.add(title, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        JPanel card = new JPanel(null);
        card.setBackground(bg);
        card.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));

        JLabel userLbl = new JLabel("Username");
        userLbl.setBounds(40,18,200,22);
        userLbl.setForeground(Color.BLACK);
        card.add(userLbl);

        usernameField.setBounds(40,40,360,34);
        card.add(usernameField);

        JLabel passLbl = new JLabel("Password");
        passLbl.setBounds(40,86,200,22);
        passLbl.setForeground(Color.BLACK);
        card.add(passLbl);

        passwordField.setBounds(40,108,360,34);
        card.add(passwordField);

        JCheckBox show = new JCheckBox("Show password");
        show.setBounds(40,148,140,22);
        show.setBackground(bg);
        show.addActionListener(e -> passwordField.setEchoChar(show.isSelected() ? (char)0 : '•'));
        card.add(show);

        JButton loginBtn = UIUtils.createButton("Login");
        loginBtn.setBackground(Color.GREEN);
        loginBtn.setForeground(Color.BLACK);
        loginBtn.setBounds(40,190,170,38);
        loginBtn.addActionListener(e -> doLogin());
        card.add(loginBtn);

        JButton registerBtn = UIUtils.createButton("Register Shop");
        registerBtn.setBackground(Color.GREEN);
        registerBtn.setForeground(Color.BLACK);
        registerBtn.setBounds(230,190,170,38);
        registerBtn.addActionListener(e -> {
            RegisterDialog dlg = new RegisterDialog(this);
            dlg.setVisible(true);
        });
        card.add(registerBtn);

        root.add(card, BorderLayout.CENTER);

        JLabel footer = new JLabel("© 2025 ZBilling - All rights reserved", SwingConstants.CENTER);
        footer.setPreferredSize(new Dimension(460,26));
        footer.setForeground(Color.DARK_GRAY);
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        root.add(footer, BorderLayout.SOUTH);

        add(root);
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User u = userdao.login(username, password);
            if (u != null) {
                loggedInUser = u; // ✅ store current user globally
                MainDashboard md = new MainDashboard(u);
                md.setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials", "Login failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Login error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
