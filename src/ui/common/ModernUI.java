package ui.common;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class ModernUI {
    private ModernUI() {}

    // ===== COLORS =====
    public static final Color BG = new Color(245, 247, 250);
    public static final Color CARD = Color.WHITE;
    public static final Color SIDEBAR = new Color(28, 31, 38);
    public static final Color SIDEBAR_TEXT = new Color(232, 236, 243);
    public static final Color SIDEBAR_HOVER = new Color(35, 39, 48);
    public static final Color SIDEBAR_ACTIVE = new Color(45, 50, 60);
    public static final Color ACCENT = new Color(88, 101, 242);
    public static final Color ACCENT_HOVER = new Color(72, 84, 219);
    public static final Color BORDER = new Color(225, 229, 236);

    // ===== FONTS ===== (Safe fallback)
    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 20);
    public static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 13);

    // ===== GLOBAL FONT =====
    public static void applyGlobalFont() {
        UIManager.put("Label.font", BODY_FONT);
        UIManager.put("Button.font", BODY_FONT);
        UIManager.put("Table.font", BODY_FONT);
        UIManager.put("TableHeader.font", BODY_FONT);
        UIManager.put("TextField.font", BODY_FONT);
        UIManager.put("PasswordField.font", BODY_FONT);
        UIManager.put("TextArea.font", BODY_FONT);
        UIManager.put("ComboBox.font", BODY_FONT);
    }

    public static void styleFrame(JFrame frame) {
        frame.getContentPane().setBackground(BG);
    }

    // ===== LABELS =====
    public static JLabel header(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE_FONT);
        label.setBorder(padding(12, 16, 12, 16));
        return label;
    }

    public static JLabel sidebarTitle(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 16));
        label.setForeground(SIDEBAR_TEXT);
        label.setBorder(padding(14, 10, 14, 10));
        return label;
    }

    // ===== SIDEBAR BUTTON =====
    public static JButton sidebarButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setForeground(SIDEBAR_TEXT);
        button.setBackground(SIDEBAR);
        button.setBorder(padding(10, 14, 10, 14));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!button.getBackground().equals(SIDEBAR_ACTIVE)) {
                    button.setBackground(SIDEBAR_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!button.getBackground().equals(SIDEBAR_ACTIVE)) {
                    button.setBackground(SIDEBAR);
                }
            }
        });

        return button;
    }

    // ===== PRIMARY BUTTON =====
    public static JButton primaryButton(String text) {
        JButton button = new JButton(text);
        stylePrimaryButton(button);
        return button;
    }

    public static void stylePrimaryButton(JButton button) {
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setForeground(Color.WHITE);
        button.setBackground(ACCENT);
        button.setBorder(padding(8, 12, 8, 12));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(ACCENT_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(ACCENT);
            }
        });
    }

    // ===== UTIL =====
    public static Border padding(int t, int l, int b, int r) {
        return BorderFactory.createEmptyBorder(t, l, b, r);
    }

    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                padding(12, 12, 12, 12)
        );
    }

    public static void card(JComponent c) {
        c.setOpaque(true);
        c.setBackground(CARD);
        c.setBorder(cardBorder());
    }

    public static void styleTextField(JTextField field) {
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                padding(6, 8, 6, 8)
        ));
    }

    // ===== TABLE =====
    public static void styleTable(JTable table) {
        table.setRowHeight(26);
        table.setGridColor(BORDER);
        table.getTableHeader().setFont(BODY_FONT);
        table.getTableHeader().setReorderingAllowed(false);

        if (table.getColumnCount() > 0) {
            DefaultTableCellRenderer center = new DefaultTableCellRenderer();
            center.setHorizontalAlignment(SwingConstants.CENTER);
            table.getColumnModel().getColumn(0).setCellRenderer(center);
        }
    }
}