package com.minishoppingbillingsystem.ui;

import javax.swing.*;
import java.awt.*;

/**
 * Small utility to create consistent buttons and small UI helpers.
 * All buttons created by createButton have green background and black text.
 */
public final class UIUtils {

    private static final Color BUTTON_BG = new Color(144, 238, 144); // light green
    private static final Color BUTTON_BORDER = new Color(34,139,34); // darker green
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 13);

    private UIUtils() {}

    /**
     * Create a styled button with default sizing (preferred height).
     */
    public static JButton createButton(String text) {
        JButton b = new JButton(text);
        styleButton(b);
        return b;
    }

    /**
     * Create a styled button and set a preferred size (useful for big action buttons).
     */
    public static JButton createButton(String text, Dimension preferredSize) {
        JButton b = new JButton(text);
        styleButton(b);
        if (preferredSize != null) b.setPreferredSize(preferredSize);
        return b;
    }

    private static void styleButton(AbstractButton b) {
        b.setBackground(BUTTON_BG);
        b.setForeground(Color.BLACK);          // requested: black text on green
        b.setFont(BUTTON_FONT);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createLineBorder(BUTTON_BORDER, 2));
        b.setOpaque(true);
    }

    /**
     * Convenience for large primary action buttons used on dashboard, etc.
     */
    public static JButton createPrimary(String text) {
        JButton b = createButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 16));
        b.setPreferredSize(new Dimension(360, 72));
        return b;
    }
}
