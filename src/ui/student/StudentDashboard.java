package ui.student;

import ui.auth.LoginFrame;
import ui.common.DashboardFrame;
import ui.common.ModernUI;

import javax.swing.JButton;
import javax.swing.SwingUtilities;

public class StudentDashboard extends DashboardFrame {

    private final int studentId;

    public StudentDashboard(Integer studentId) {
        super("Hostel Management System - Student", "STUDENT");

        this.studentId = resolveStudentId(studentId);

        addNavItem("profile", "Profile", new ProfilePanel(this.studentId));
        addNavItem("fees", "Fees", new FeePanel(this.studentId));
        addNavItem("complaints", "Complaints", new ComplaintPanel(this.studentId));

        addSidebarSpacer();

        JButton logout = ModernUI.primaryButton("Logout");
        logout.addActionListener(e -> {
            dispose();
            SwingUtilities.invokeLater(LoginFrame::new);
        });
        addSidebarAction(logout);

        showCard("profile");
        setVisible(true);
    }

    private int resolveStudentId(Integer studentId) {
        if (studentId == null) throw new IllegalStateException("Student account is not linked to a student record");
        return studentId;
    }
}
