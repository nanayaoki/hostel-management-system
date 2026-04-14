package ui.auth;

import dao.UserDAO;
import model.User;
import ui.common.DashboardFrame;
import ui.common.ModernUI;

// Import your panels (create if not exist)
import ui.admin.ManageStudentsPanel;
import ui.admin.ManageRoomsPanel;
import ui.admin.ManageFeesPanel;
import ui.admin.ManageComplaintsPanel;
import ui.admin.ManageStudentCredentialsPanel;

import ui.warden.WardenDashboard;

import ui.student.StudentDashboard;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;

    public LoginFrame() {

        ModernUI.applyGlobalFont();

        setTitle("Hostel Management System - Login");
        setSize(460, 320);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        ModernUI.styleFrame(this);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(ModernUI.BG);
        root.setBorder(ModernUI.padding(16, 16, 16, 16));

        JPanel card = new JPanel(new BorderLayout(10, 10));
        ModernUI.card(card);

        // ===== TITLE =====
        JLabel titleLabel = new JLabel("Sign in");
        titleLabel.setFont(ModernUI.TITLE_FONT);
        titleLabel.setBorder(ModernUI.padding(10, 12, 0, 12));
        card.add(titleLabel, BorderLayout.NORTH);

        // ===== FORM =====
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(ModernUI.padding(10, 12, 10, 12));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Username
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        form.add(new JLabel("Username"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        usernameField = new JTextField(18);
        ModernUI.styleTextField(usernameField);
        form.add(usernameField, gbc);

        // Password
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        form.add(new JLabel("Password"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        passwordField = new JPasswordField(18);
        ModernUI.styleTextField(passwordField);
        form.add(passwordField, gbc);

        card.add(form, BorderLayout.CENTER);

        // ===== BUTTON =====
        loginButton = ModernUI.primaryButton("Login");

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        actions.setOpaque(false);
        actions.add(loginButton);

        card.add(actions, BorderLayout.SOUTH);

        root.add(card, BorderLayout.CENTER);
        setContentPane(root);

        // ===== ACTION =====
        loginButton.addActionListener(e -> loginUser());
        getRootPane().setDefaultButton(loginButton);

        setVisible(true);
    }

    private void loginUser() {

        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter all fields");
            return;
        }

        UserDAO userDAO = new UserDAO();
        User user = userDAO.authenticate(username, password);

        if (user != null && user.getRole() != null) {

            String role = user.getRole().toUpperCase();

            JOptionPane.showMessageDialog(this, "Login Successful as " + role);

            dispose(); // close login

            // ================= ADMIN =================
            if (role.equals("ADMIN")) {

                DashboardFrame dashboard = new DashboardFrame("Admin Dashboard", "Admin Panel");

                dashboard.addNavItem("students", "Students", new ManageStudentsPanel());
                dashboard.addNavItem("rooms", "Rooms", new ManageRoomsPanel());
                dashboard.addNavItem("fees", "Fees", new ManageFeesPanel());
                dashboard.addNavItem("complaints", "Complaints", new ManageComplaintsPanel());
                dashboard.addNavItem("credentials", "Student Credentials", new ManageStudentCredentialsPanel());
                dashboard.addSidebarSpacer();

                JButton logout = ModernUI.primaryButton("Logout");
                logout.addActionListener(e -> {
                    dashboard.dispose();
                    SwingUtilities.invokeLater(LoginFrame::new);
                });
                dashboard.addSidebarAction(logout);

                dashboard.showDefault("students");
                dashboard.setVisible(true);

            }

            // ================= WARDEN =================
            else if (role.equals("WARDEN")) {
                new WardenDashboard();
            }

            // ================= STUDENT =================
            else if (role.equals("STUDENT")) {
                Integer verifiedStudentId = askStudentIdAndVerify(userDAO, user);
                if (verifiedStudentId == null) {
                    SwingUtilities.invokeLater(LoginFrame::new);
                    return;
                }
                new StudentDashboard(verifiedStudentId);
            }

            else {
                JOptionPane.showMessageDialog(this, "Unknown role: " + role);
                new LoginFrame();
            }

        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password");
        }
    }

    private Integer askStudentIdAndVerify(UserDAO userDAO, User user) {
        while (true) {
            String input = JOptionPane.showInputDialog(this, "Enter Student ID", "Student Verification", JOptionPane.QUESTION_MESSAGE);
            if (input == null) return null;

            input = input.trim();
            if (input.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Student ID is required");
                continue;
            }

            try {
                int studentId = Integer.parseInt(input);
                if (userDAO.verifyStudentForUser(user, studentId)) return studentId;
                JOptionPane.showMessageDialog(this, "Invalid Student ID for this account");
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Enter a valid numeric Student ID");
            }
        }
    }
}
