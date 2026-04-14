package ui.warden;

import ui.auth.LoginFrame;
import ui.common.DashboardFrame;
import ui.common.ModernUI;

import javax.swing.JButton;
import javax.swing.SwingUtilities;

public class WardenDashboard extends DashboardFrame {

    public WardenDashboard() {
        super("Hostel Management System - Warden", "WARDEN");

        addNavItem("students", "Students", new WardenStudentListPanel());
        addNavItem("attendance", "Attendance", new AttendancePanel());
        addNavItem("viewAttendance", "View Attendance", new ViewAttendancePanel());
        addNavItem("complaints", "Complaints", new ComplaintViewPanel());
        addNavItem("reminders", "Fee Reminders", new FeeReminderPanel());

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
