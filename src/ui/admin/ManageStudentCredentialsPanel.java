package ui.admin;

import dao.UserDAO;
import ui.common.ModernUI;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

public class ManageStudentCredentialsPanel extends JPanel {

    private final JTextField studentIdField = new JTextField(8);
    private final JTextField usernameField = new JTextField(14);
    private final JTextField passwordField = new JTextField(14);
    private final JTextField searchField = new JTextField(16);
    private final DefaultTableModel model;
    private final JTable table;

    public ManageStudentCredentialsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(ModernUI.BG);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(ModernUI.header("Student Credentials"), BorderLayout.NORTH);

        JPanel controls = new JPanel(new BorderLayout(8, 8));
        controls.setOpaque(false);
        JPanel formRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        formRow.setOpaque(false);
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionRow.setOpaque(false);

        ModernUI.styleTextField(studentIdField);
        ModernUI.styleTextField(usernameField);
        ModernUI.styleTextField(passwordField);
        ModernUI.styleTextField(searchField);

        JButton createBtn = ModernUI.primaryButton("Create");
        JButton updateBtn = new JButton("Update");
        updateBtn.setFocusPainted(false);
        JButton searchBtn = ModernUI.primaryButton("Search");
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFocusPainted(false);

        formRow.add(new JLabel("Student ID"));
        formRow.add(studentIdField);
        formRow.add(new JLabel("Username"));
        formRow.add(usernameField);
        formRow.add(new JLabel("Password"));
        formRow.add(passwordField);
        formRow.add(new JLabel("Search"));
        formRow.add(searchField);
        formRow.add(searchBtn);
        formRow.add(refreshBtn);

        actionRow.add(createBtn);
        actionRow.add(updateBtn);

        controls.add(formRow, BorderLayout.NORTH);
        controls.add(actionRow, BorderLayout.SOUTH);

        north.add(controls, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        String[] columns = {"Student ID", "Name", "Username", "Account"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        ModernUI.styleTable(table);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = table.getSelectedRow();
            if (row < 0) return;
            studentIdField.setText(String.valueOf(model.getValueAt(row, 0)));
            Object username = model.getValueAt(row, 2);
            usernameField.setText(username == null ? "" : username.toString());
            passwordField.setText("");
        });

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        ModernUI.card(center);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        createBtn.addActionListener(e -> onCreate());
        updateBtn.addActionListener(e -> onUpdate());
        searchBtn.addActionListener(e -> load(searchField.getText()));
        refreshBtn.addActionListener(e -> {
            searchField.setText("");
            load("");
        });

        load("");
    }

    private void onCreate() {
        String studentIdText = studentIdField.getText().trim();
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (studentIdText.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Student ID, username and password are required");
            return;
        }

        try {
            int studentId = Integer.parseInt(studentIdText);
            boolean ok = new UserDAO().createStudentCredentials(studentId, username, password);
            JOptionPane.showMessageDialog(this, ok ? "Credentials created" : "Failed to create (account may already exist)");
            if (ok) {
                passwordField.setText("");
                load(searchField.getText());
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid numeric Student ID");
        }
    }

    private void onUpdate() {
        String studentIdText = studentIdField.getText().trim();
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (studentIdText.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Student ID, username and password are required");
            return;
        }

        try {
            int studentId = Integer.parseInt(studentIdText);
            boolean ok = new UserDAO().updateStudentCredentials(studentId, username, password);
            JOptionPane.showMessageDialog(this, ok ? "Credentials updated" : "Failed to update (create account first)");
            if (ok) {
                passwordField.setText("");
                load(searchField.getText());
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid numeric Student ID");
        }
    }

    private void load(String keyword) {
        model.setRowCount(0);
        List<Object[]> rows = new UserDAO().getStudentCredentialRows(keyword);
        for (Object[] row : rows) model.addRow(row);
    }
}
