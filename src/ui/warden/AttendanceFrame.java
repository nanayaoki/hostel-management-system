package ui.warden;

import ui.common.ModernUI;

import javax.swing.JFrame;

public class AttendanceFrame extends JFrame {

    public AttendanceFrame() {
        setTitle("Attendance");
        setSize(1000, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        ModernUI.applyGlobalFont();
        ModernUI.styleFrame(this);

        setContentPane(new AttendancePanel());
        setVisible(true);
    }
}

