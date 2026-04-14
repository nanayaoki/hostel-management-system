package ui.dashboard;

import ui.auth.LoginFrame;
import ui.student.AddStudentFrame;
import ui.student.ViewStudentFrame;
import ui.student.DeleteStudentFrame;
import ui.student.UpdateStudentFrame;
import ui.room.AddRoomFrame;
import ui.room.ViewRoomFrame;
import ui.fee.FeeManagementFrame;
import ui.complaint.ComplaintFrame;

import javax.swing.*;
import java.awt.*;

public class AdminDashboard extends JFrame {

    public AdminDashboard() {

        setTitle("Admin Dashboard");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new BorderLayout());

        // Title
        JLabel title = new JLabel("Admin Dashboard", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        add(title, BorderLayout.NORTH);

        // Button Panel
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(4, 2, 20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JButton addStudentBtn = new JButton("Add Student");
        JButton viewStudentsBtn = new JButton("View Students");
        JButton updateStudentBtn = new JButton("Update Student");
        JButton deleteStudentBtn = new JButton("Delete Student");
        JButton addRoomBtn = new JButton("Add Room");
        JButton viewRoomBtn = new JButton("View Rooms");
        JButton feeBtn = new JButton("Fee Management");
        JButton complaintBtn = new JButton("Complaints");
        JButton logoutBtn = new JButton("Logout");

        // Add buttons to panel
        panel.add(addStudentBtn);
        panel.add(viewStudentsBtn);
        panel.add(updateStudentBtn);
        panel.add(deleteStudentBtn);
        panel.add(addRoomBtn);
        panel.add(viewRoomBtn);
        panel.add(feeBtn);
        panel.add(complaintBtn);

        add(panel, BorderLayout.CENTER);

        // Bottom Logout Panel
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(logoutBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        // Button Actions
        addStudentBtn.addActionListener(e -> new AddStudentFrame());

        viewStudentsBtn.addActionListener(e -> new ViewStudentFrame());

        updateStudentBtn.addActionListener(e -> new UpdateStudentFrame());

        deleteStudentBtn.addActionListener(e -> new DeleteStudentFrame());

        addRoomBtn.addActionListener(e -> new AddRoomFrame());

        viewRoomBtn.addActionListener(e -> new ViewRoomFrame());

        feeBtn.addActionListener(e -> new FeeManagementFrame());

        complaintBtn.addActionListener(e -> new ComplaintFrame());

        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        setVisible(true);
    }
}