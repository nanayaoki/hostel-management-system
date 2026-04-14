package ui.common;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class DashboardFrame extends JFrame {

    private final JPanel cards = new JPanel(new CardLayout());
    private final JPanel sidebar = new JPanel();
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    public DashboardFrame(String title, String sidebarTitle) {
        setTitle(title);
        setMinimumSize(new Dimension(950, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        ModernUI.applyGlobalFont();
        ModernUI.styleFrame(this);

        setLayout(new BorderLayout());

        // ===== SIDEBAR =====
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(ModernUI.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(220, 0));

        sidebar.add(ModernUI.sidebarTitle(sidebarTitle));
        sidebar.add(Box.createVerticalStrut(10));

        JScrollPane scrollPane = new JScrollPane(sidebar);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        // ===== CARDS =====
        cards.setBackground(ModernUI.BG);

        add(scrollPane, BorderLayout.WEST);
        add(cards, BorderLayout.CENTER);
    }

    public void addNavItem(String key, String label, JComponent view) {
        JButton button = ModernUI.sidebarButton(label);

        button.addActionListener(e -> {
            highlightButton(button);
            showCard(key);
        });

        navButtons.put(key, button);

        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(4));

        cards.add(view, key);
    }

    public void showCard(String key) {
        CardLayout cl = (CardLayout) cards.getLayout();
        cl.show(cards, key);
    }

    public void showDefault(String key) {
        showCard(key);
        JButton btn = navButtons.get(key);
        if (btn != null) {
            highlightButton(btn);
        }
    }

    private void highlightButton(JButton selected) {
        for (JButton btn : navButtons.values()) {
            btn.setBackground(ModernUI.SIDEBAR);
        }
        selected.setBackground(ModernUI.SIDEBAR_ACTIVE);
    }

    public void addSidebarSpacer() {
        sidebar.add(Box.createVerticalGlue());
    }

    public void addSidebarAction(JButton button) {
        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(10));
    }
}