package ui.admin;

import model.Student;
import ui.common.ModernUI;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class StudentFormDialog extends JDialog {

    private final JTextField nameField = new JTextField(22);
    private final JTextField phoneField = new JTextField(22);
    private final JTextField emailField = new JTextField(22);
    private final JTextField roomIdField = new JTextField(10);
    private final JTextField collegeField = new JTextField(22);
    private final JTextField yearField = new JTextField(10);
    private final JTextField deptField = new JTextField(22);

    private boolean saved;

    public StudentFormDialog(JFrame owner, String title, Student existing) {
        super(owner, title, true);
        setSize(520, 360);
        setLocationRelativeTo(owner);

        ModernUI.card(getRootPane());

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(ModernUI.padding(12, 14, 12, 14));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "Name", nameField);
        addRow(form, gbc, 1, "Phone", phoneField);
        addRow(form, gbc, 2, "Email", emailField);
        addRow(form, gbc, 3, "Room ID (optional)", roomIdField);
        addRow(form, gbc, 4, "College", collegeField);
        addRow(form, gbc, 5, "Year", yearField);
        addRow(form, gbc, 6, "Department", deptField);

        ModernUI.styleTextField(nameField);
        ModernUI.styleTextField(phoneField);
        ModernUI.styleTextField(emailField);
        ModernUI.styleTextField(roomIdField);
        ModernUI.styleTextField(collegeField);
        ModernUI.styleTextField(yearField);
        ModernUI.styleTextField(deptField);

        if (existing != null) {
            nameField.setText(existing.getName());
            phoneField.setText(existing.getPhoneNo());
            emailField.setText(existing.getEmail());
            roomIdField.setText(existing.getRoomId() == null ? "" : String.valueOf(existing.getRoomId()));
            collegeField.setText(existing.getCollege());
            yearField.setText(String.valueOf(existing.getYear()));
            deptField.setText(existing.getDepartment());
        }

        JButton save = ModernUI.primaryButton(existing == null ? "Add Student" : "Save Changes");
        JButton cancel = new JButton("Cancel");
        cancel.setFocusPainted(false);
        cancel.addActionListener(e -> dispose());
        save.addActionListener(e -> {
            saved = true;
            dispose();
        });

        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.add(cancel);
        actions.add(save);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
    }

    public boolean isSaved() {
        return saved;
    }

    public Student toStudent(Integer studentIdIfAny) {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String college = collegeField.getText().trim();
        String dept = deptField.getText().trim();

        Integer roomId = null;
        String roomText = roomIdField.getText().trim();
        if (!roomText.isEmpty()) roomId = Integer.parseInt(roomText);

        int year = 0;
        String yearText = yearField.getText().trim();
        if (!yearText.isEmpty()) year = Integer.parseInt(yearText);

        if (studentIdIfAny == null) {
            return new Student(name, phone, email, roomId, college, year, dept);
        }
        return new Student(studentIdIfAny, name, phone, email, roomId, college, year, dept);
    }

    private static void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }
}

