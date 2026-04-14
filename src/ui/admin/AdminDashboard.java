package ui.admin;

import ui.auth.LoginFrame;
import ui.common.DashboardFrame;
import ui.common.ModernUI;

import javax.swing.JButton;
import javax.swing.SwingUtilities;

public class AdminDashboard extends DashboardFrame {

    public AdminDashboard() {
        super("Hostel Management System - Admin", "ADMIN");

        addNavItem("students", "Students", new ManageStudentsPanel());
        addNavItem("rooms", "Rooms", new ManageRoomsPanel());
        addNavItem("fees", "Fees", new ManageFeesPanel());
        addNavItem("complaints", "Complaints", new ManageComplaintsPanel());

        addSidebarSpacer();

        JButton logout = ModernUI.primaryButton("Logout");
        logout.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(LoginFrame::new);
        });
        addSidebarAction(logout);

        showCard("students");
        setVisible(true);
    }
}

