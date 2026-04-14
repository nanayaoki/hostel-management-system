package ui.admin;

import dao.StudentDAO;
import model.Student;
import ui.common.ModernUI;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

public class ManageStudentsPanel extends JPanel {

    private final JTextField searchField = new JTextField(22);
    private final DefaultTableModel model;
    private final JTable table;

    public ManageStudentsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(ModernUI.BG);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(ModernUI.header("Student Management"), BorderLayout.WEST);
        north.add(header, BorderLayout.NORTH);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        top.setOpaque(false);

        ModernUI.styleTextField(searchField);
        JButton searchBtn = ModernUI.primaryButton("Search");
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFocusPainted(false);

        JButton addBtn = ModernUI.primaryButton("Add");
        JButton editBtn = new JButton("Edit");
        editBtn.setFocusPainted(false);
        JButton deleteBtn = new JButton("Delete");
        deleteBtn.setFocusPainted(false);

        top.add(new JLabel("Search"));
        top.add(searchField);
        top.add(searchBtn);
        top.add(refreshBtn);
        top.add(addBtn);
        top.add(editBtn);
        top.add(deleteBtn);

        north.add(top, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        String[] columns = {"ID", "Name", "Phone", "Email", "Room No", "College", "Year", "Department"};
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

        searchBtn.addActionListener(e -> load(searchField.getText()));
        refreshBtn.addActionListener(e -> {
            searchField.setText("");
            load("");
        });
        addBtn.addActionListener(e -> onAdd());
        editBtn.addActionListener(e -> onEdit());
        deleteBtn.addActionListener(e -> onDelete());

        load("");
    }

    private void load(String keyword) {
        model.setRowCount(0);
        StudentDAO dao = new StudentDAO();
        List<Object[]> rows = dao.searchStudentsWithRoom(keyword);
        for (Object[] row : rows) model.addRow(row);
    }

    private void onAdd() {
        StudentFormDialog dialog = new StudentFormDialog((JFrame) SwingUtilities.getWindowAncestor(this), "Add Student", null);
        dialog.setVisible(true);
        if (!dialog.isSaved()) return;

        try {
            Student student = dialog.toStudent(null);
            if (student.getName() == null || student.getName().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name is required");
                return;
            }
            boolean ok = new StudentDAO().addStudent(student);
            JOptionPane.showMessageDialog(this, ok ? "Student added" : "Failed to add student");
            if (ok) load(searchField.getText());
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void onEdit() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a student to edit");
            return;
        }

        int studentId = (int) model.getValueAt(row, 0);
        Student existing = new StudentDAO().getStudentById(studentId);
        if (existing == null) {
            JOptionPane.showMessageDialog(this, "Student not found");
            return;
        }

        StudentFormDialog dialog = new StudentFormDialog((JFrame) SwingUtilities.getWindowAncestor(this), "Edit Student", existing);
        dialog.setVisible(true);
        if (!dialog.isSaved()) return;

        try {
            Student updated = dialog.toStudent(studentId);
            boolean ok = new StudentDAO().updateStudent(updated);
            JOptionPane.showMessageDialog(this, ok ? "Student updated" : "Failed to update student");
            if (ok) load(searchField.getText());
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void onDelete() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a student to delete");
            return;
        }

        int studentId = (int) model.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete student ID " + studentId + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        boolean ok = new StudentDAO().deleteStudent(studentId);
        JOptionPane.showMessageDialog(this, ok ? "Student deleted" : "Failed to delete student");
        if (ok) load(searchField.getText());
    }
}
