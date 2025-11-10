package com.minishoppingbillingsystem.ui;

import com.minishoppingbillingsystem.dao.Userdao;
import com.minishoppingbillingsystem.model.User;

import javax.swing.*;
import java.awt.*;

public class RegisterDialog extends JDialog {
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JTextField shopField = new JTextField();
    private final JTextArea addressArea = new JTextArea();
    private final JTextField mobileField = new JTextField();
    private final JTextField gstField = new JTextField();
    private final JTextField ownerField = new JTextField();
    private final Userdao userdao = new Userdao();

    public RegisterDialog(JFrame parent) {
        super(parent, "Register Shop", true);
        setSize(520,580);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        initUI();
    }

    private void initUI() {
        Color accent = new Color(34,139,34);
        JPanel root = new JPanel(new BorderLayout(8,8));
        root.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));

        JLabel title = new JLabel("Register your Shop", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(accent);
        root.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(null);
        form.setPreferredSize(new Dimension(480,440));

        int y = 8;
        addLabelAndComp(form, "Username:", usernameField, 10, y); y+=50;
        addLabelAndComp(form, "Password:", passwordField, 10, y); y+=50;
        addLabelAndComp(form, "Shop Name:", shopField, 10, y); y+=50;

        JLabel addrL = new JLabel("Address:"); addrL.setBounds(10,y,100,22); form.add(addrL);
        addressArea.setLineWrap(true); addressArea.setWrapStyleWord(true);
        JScrollPane sp = new JScrollPane(addressArea);
        sp.setBounds(120,y,340,90); form.add(sp);
        y += 100 + 8;

        addLabelAndComp(form, "Mobile:", mobileField, 10, y); y+=50;
        addLabelAndComp(form, "GSTIN:", gstField, 10, y); y+=50;
        addLabelAndComp(form, "Owner Name:", ownerField, 10, y); y+=50;

        root.add(form, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton cancel = new JButton("Cancel");
        JButton register = new JButton("Register");
        register.setBackground(accent); register.setForeground(Color.black); register.setFont(new Font("Segoe UI", Font.BOLD, 13));
        cancel.addActionListener(e -> dispose());
        register.addActionListener(e -> doRegister());
        bottom.add(cancel); bottom.add(register);
        root.add(bottom, BorderLayout.SOUTH);

        add(root);
    }

    private void addLabelAndComp(JPanel p, String label, JComponent comp, int x, int y) {
        JLabel l = new JLabel(label); l.setBounds(x,y,100,22); p.add(l);
        comp.setBounds(120,y,340,28); comp.setFont(new Font("Segoe UI", Font.PLAIN, 14)); p.add(comp);
    }

    private void doRegister() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and password required", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            User u = new User();
            u.setUsername(username);
            u.setPassword(password);
            u.setShopName(shopField.getText().trim());
            u.setAddress(addressArea.getText().trim());
            u.setMobile(mobileField.getText().trim());
            u.setGstin(gstField.getText().trim());
            u.setOwnerName(ownerField.getText().trim());
            boolean ok = userdao.register(u);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Registered successfully. Please login.");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Registration failed (username may exist).", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
