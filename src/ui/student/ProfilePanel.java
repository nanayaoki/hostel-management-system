package ui.student;

import dao.StudentDAO;
import model.Student;
import ui.common.ModernUI;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class ProfilePanel extends JPanel {

    private final int studentId;
    private final JPanel details = new JPanel(new GridBagLayout());

    public ProfilePanel(int studentId) {
        this.studentId = studentId;

        setLayout(new BorderLayout(10, 10));
        setBackground(ModernUI.BG);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(ModernUI.header("My Profile"), BorderLayout.NORTH);

        JButton refresh = new JButton("Refresh");
        refresh.setFocusPainted(false);
        refresh.addActionListener(e -> load());
        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.add(refresh);
        north.add(actions, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        details.setOpaque(false);
        JPanel card = new JPanel(new BorderLayout());
        card.setOpaque(false);
        ModernUI.card(card);
        card.add(details, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        load();
    }

    private void load() {
        details.removeAll();
        Student s = new StudentDAO().getStudentById(studentId);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(gbc, 0, "Student ID", s == null ? "-" : String.valueOf(s.getStudentId()));
        addRow(gbc, 1, "Name", s == null ? "-" : s.getName());
        addRow(gbc, 2, "Phone", s == null ? "-" : s.getPhoneNo());
        addRow(gbc, 3, "Email", s == null ? "-" : s.getEmail());
        addRow(gbc, 4, "Room ID", s == null ? "-" : (s.getRoomId() == null ? "-" : String.valueOf(s.getRoomId())));
        addRow(gbc, 5, "College", s == null ? "-" : s.getCollege());
        addRow(gbc, 6, "Year", s == null ? "-" : String.valueOf(s.getYear()));
        addRow(gbc, 7, "Department", s == null ? "-" : s.getDepartment());

        revalidate();
        repaint();
    }

    private void addRow(GridBagConstraints gbc, int row, String label, String value) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        details.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        JLabel v = new JLabel(value == null ? "-" : value);
        v.setFont(ModernUI.BODY_FONT);
        details.add(v, gbc);
    }
}

