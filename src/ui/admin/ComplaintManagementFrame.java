package ui.admin;

import ui.common.ModernUI;

import javax.swing.JFrame;

public class ComplaintManagementFrame extends JFrame {

    public ComplaintManagementFrame() {
        setTitle("Complaint Management");
        setSize(1000, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        ModernUI.applyGlobalFont();
        ModernUI.styleFrame(this);

        setContentPane(new ManageComplaintsPanel());
        setVisible(true);
    }
}

