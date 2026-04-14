package ui.student;

import dao.ComplaintDAO;
import ui.common.ModernUI;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

public class ComplaintPanel extends JPanel {

    private final int studentId;
    private final JTextArea messageArea = new JTextArea(4, 28);
    private final DefaultTableModel model;
    private final JTable table;

    public ComplaintPanel(int studentId) {
        this.studentId = studentId;

        setLayout(new BorderLayout(10, 10));
        setBackground(ModernUI.BG);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(ModernUI.header("My Complaints"), BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        controls.setOpaque(false);

        JButton submitBtn = ModernUI.primaryButton("Raise Complaint");
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFocusPainted(false);

        controls.add(new JLabel("Description"));
        controls.add(new JScrollPane(messageArea));
        controls.add(submitBtn);
        controls.add(refreshBtn);

        north.add(controls, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        String[] columns = {"ID", "Student", "Description", "Date"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        ModernUI.styleTable(table);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        ModernUI.card(center);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        submitBtn.addActionListener(e -> submit());
        refreshBtn.addActionListener(e -> load());

        load();
    }

    private void submit() {
        String msg = messageArea.getText().trim();
        if (msg.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Message is required");
            return;
        }

        boolean ok = new ComplaintDAO().addComplaint(studentId, msg);
        JOptionPane.showMessageDialog(this, ok ? "Complaint submitted" : "Failed to submit complaint");
        if (ok) {
            messageArea.setText("");
            load();
        }
    }

    private void load() {
        model.setRowCount(0);
        List<Object[]> rows = new ComplaintDAO().getComplaintsByStudent(studentId);
        for (Object[] row : rows) model.addRow(new Object[]{row[0], row[1], row[2], row[4]});
    }
}
