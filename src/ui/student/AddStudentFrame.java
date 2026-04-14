package ui.student;

import dao.StudentDAO;
import model.Student;
import ui.common.ModernUI;

import javax.swing.*;
import java.awt.*;

public class AddStudentFrame extends JFrame {

    private JTextField nameField, phoneField, emailField,
            roomField, collegeField, yearField, deptField;

    public AddStudentFrame() {

        ModernUI.applyGlobalFont();

        setTitle("Add Student");
        setSize(760, 760);
        setMinimumSize(new Dimension(680, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        ModernUI.styleFrame(this);
        setLayout(new BorderLayout());

        // ===== TITLE =====
        JLabel title = ModernUI.header("Add Student");
        add(title, BorderLayout.NORTH);

        // ===== WRAPPER (IMPORTANT FIX) =====
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(ModernUI.BG);
        wrapper.setBorder(ModernUI.padding(20, 0, 20, 0));

        // ===== FORM PANEL =====
        JPanel formPanel = new JPanel(new GridBagLayout());
        ModernUI.card(formPanel);
        JPanel centered = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        centered.setOpaque(false);
        centered.add(formPanel);
        wrapper.add(centered, BorderLayout.NORTH);

        // ===== SCROLL =====
        JScrollPane scrollPane = new JScrollPane(wrapper);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(12);
        scrollPane.getViewport().setBackground(ModernUI.BG);

        add(scrollPane, BorderLayout.CENTER);

        // ===== FIELDS =====
        nameField = createField();
        phoneField = createField();
        emailField = createField();
        roomField = createField();
        collegeField = createField();
        yearField = createField();
        deptField = createField();

        addRow(formPanel, 0, "Name", nameField);
        addRow(formPanel, 1, "Phone", phoneField);
        addRow(formPanel, 2, "Email", emailField);
        addRow(formPanel, 3, "Room ID", roomField);
        addRow(formPanel, 4, "College", collegeField);
        addRow(formPanel, 5, "Year", yearField);
        addRow(formPanel, 6, "Department", deptField);

        // ===== BUTTONS =====
        JButton cancelBtn = new JButton("Cancel");
        JButton saveBtn = ModernUI.primaryButton("Add Student");

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(cancelBtn);
        btnPanel.add(saveBtn);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 10, 10, 10);
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        formPanel.add(btnPanel, gbc);

        // ===== ACTIONS =====
        cancelBtn.addActionListener(e -> dispose());
        saveBtn.addActionListener(e -> saveStudent());

        setVisible(true);
        SwingUtilities.invokeLater(() -> scrollPane.getVerticalScrollBar().setValue(0));
    }

    private JTextField createField() {
        JTextField field = new JTextField(24);
        ModernUI.styleTextField(field);
        field.setPreferredSize(new Dimension(320, 36));
        field.setMinimumSize(new Dimension(320, 36));
        return field;
    }

    private void addRow(JPanel panel, int row, String labelText, JTextField field) {

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.weighty = 0; // 🔥 IMPORTANT FIX

        // Label
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.EAST;

        JLabel label = new JLabel(labelText + ":");
        label.setPreferredSize(new Dimension(130, 28));
        panel.add(label, gbc);

        // Field
        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        panel.add(field, gbc);
    }

    private void saveStudent() {
        try {
            String name = nameField.getText();
            String phone = phoneField.getText();
            String email = emailField.getText();
            String college = collegeField.getText();
            String department = deptField.getText();

            int year = Integer.parseInt(yearField.getText());

            Integer roomId = null;
            if (!roomField.getText().isEmpty()) {
                roomId = Integer.parseInt(roomField.getText());
            }

            Student student = new Student(
                    name, phone, email, roomId,
                    college, year, department
            );

            StudentDAO dao = new StudentDAO();
            boolean result = dao.addStudent(student);

            if (result) {
                JOptionPane.showMessageDialog(this, "Student Added Successfully!");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to Add Student");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
