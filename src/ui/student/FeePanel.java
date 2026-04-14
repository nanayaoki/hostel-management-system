package ui.student;

import dao.FeeDAO;
import ui.common.ModernUI;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

public class FeePanel extends JPanel {

    private final int studentId;
    private final JLabel amountLabel = new JLabel("-");
    private final JLabel statusLabel = new JLabel("-");
    private final JLabel dateLabel = new JLabel("-");

    public FeePanel(int studentId) {
        this.studentId = studentId;

        setLayout(new BorderLayout(10, 10));
        setBackground(ModernUI.BG);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(ModernUI.header("My Fees"), BorderLayout.NORTH);

        JButton refresh = new JButton("Refresh");
        refresh.setFocusPainted(false);
        refresh.addActionListener(e -> load());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actions.setOpaque(false);
        actions.add(refresh);
        north.add(actions, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        JPanel card = new JPanel();
        card.setLayout(new java.awt.GridLayout(3, 2, 12, 12));
        ModernUI.card(card);

        card.add(new JLabel("Amount"));
        card.add(amountLabel);
        card.add(new JLabel("Status"));
        card.add(statusLabel);
        card.add(new JLabel("Last Updated"));
        card.add(dateLabel);

        add(card, BorderLayout.CENTER);
        load();
    }

    private void load() {
        Object[] fee = new FeeDAO().getLatestFeeForStudent(studentId);
        if (fee == null) {
            amountLabel.setText("-");
            statusLabel.setText("-");
            dateLabel.setText("-");
            return;
        }
        amountLabel.setText(String.valueOf(fee[1]));
        statusLabel.setText(String.valueOf(fee[2]));
        dateLabel.setText(String.valueOf(fee[3]));
    }
}
