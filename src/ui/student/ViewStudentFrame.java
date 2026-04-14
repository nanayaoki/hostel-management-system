package ui.student;

import dao.StudentDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ViewStudentFrame extends JFrame {

    JTable table;
    DefaultTableModel model;
    JButton refreshBtn, deleteBtn;

    public ViewStudentFrame() {

        setTitle("View Students");
        setSize(900, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout());

        // Table Columns
        String columns[] = {
                "ID", "Name", "Phone", "Email", "Room No",
                "College", "Year", "Department"
        };

        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom Buttons
        JPanel buttonPanel = new JPanel();

        refreshBtn = new JButton("Refresh");
        deleteBtn = new JButton("Delete Student");

        buttonPanel.add(refreshBtn);
        buttonPanel.add(deleteBtn);

        add(buttonPanel, BorderLayout.SOUTH);

        // Load Students
        loadStudents();

        // Button Actions
        refreshBtn.addActionListener(e -> refreshTable());
        deleteBtn.addActionListener(e -> deleteStudent());

        setVisible(true);
    }

    private void loadStudents() {

        StudentDAO dao = new StudentDAO();

        List<Object[]> students = dao.getAllStudentsWithRoom();

        for (Object[] row : students) {
            model.addRow(row);
        }
    }

    private void refreshTable() {

        model.setRowCount(0); // clear table
        loadStudents();
    }

    private void deleteStudent() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student first.");
            return;
        }

        int studentId = (int) model.getValueAt(selectedRow, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this student?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            StudentDAO dao = new StudentDAO();

            boolean deleted = dao.deleteStudent(studentId);

            if (deleted) {

                JOptionPane.showMessageDialog(this, "Student deleted successfully!");
                refreshTable();

            } else {

                JOptionPane.showMessageDialog(this, "Failed to delete student.");
            }
        }
    }
}