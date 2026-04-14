package ui.admin;

import dao.FeeDAO;
import ui.common.ModernUI;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

public class ManageFeesPanel extends JPanel {

    private final JTextField studentIdField = new JTextField(8);
    private final JTextField amountField = new JTextField(8);
    private final JTextField searchField = new JTextField(18);
    private final JComboBox<String> statusBox = new JComboBox<>(new String[]{"Pending", "Paid"});

    private final DefaultTableModel model;
    private final JTable table;

    public ManageFeesPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(ModernUI.BG);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(ModernUI.header("Fee Management"), BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        controls.setOpaque(false);

        ModernUI.styleTextField(studentIdField);
        ModernUI.styleTextField(amountField);
        ModernUI.styleTextField(searchField);

        JButton addBtn = ModernUI.primaryButton("Set Fee");
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFocusPainted(false);
        JButton searchBtn = ModernUI.primaryButton("Search");
        JButton updateStatusBtn = new JButton("Update Status");
        updateStatusBtn.setFocusPainted(false);

        controls.add(new JLabel("Student ID"));
        controls.add(studentIdField);
        controls.add(new JLabel("Amount"));
        controls.add(amountField);
        controls.add(addBtn);
        controls.add(new JLabel("Search"));
        controls.add(searchField);
        controls.add(searchBtn);
        controls.add(refreshBtn);
        controls.add(new JLabel("Status"));
        controls.add(statusBox);
        controls.add(updateStatusBtn);

        north.add(controls, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        String[] columns = {"Fee ID", "Student Name", "Amount", "Status", "Date"};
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

        addBtn.addActionListener(e -> onAdd());
        refreshBtn.addActionListener(e -> {
            searchField.setText("");
            load("");
        });
        searchBtn.addActionListener(e -> load(searchField.getText()));
        updateStatusBtn.addActionListener(e -> onUpdateStatus());

        load("");
    }

    private void load(String keyword) {
        model.setRowCount(0);
        List<Object[]> rows = new FeeDAO().searchFees(keyword);
        for (Object[] row : rows) model.addRow(row);
    }

    private void onAdd() {
        String studentIdText = studentIdField.getText().trim();
        String amountText = amountField.getText().trim();
        if (studentIdText.isEmpty() || amountText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter student id and amount");
            return;
        }

        try {
            int studentId = Integer.parseInt(studentIdText);
            double amount = Double.parseDouble(amountText);
            boolean ok = new FeeDAO().addFee(studentId, amount, "Pending");
            JOptionPane.showMessageDialog(this, ok ? "Fee saved" : "Failed to save fee");
            if (ok) {
                studentIdField.setText("");
                amountField.setText("");
                load(searchField.getText());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid input");
        }
    }

    private void onUpdateStatus() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a fee row");
            return;
        }

        int feeId = (int) model.getValueAt(row, 0);
        String status = (String) statusBox.getSelectedItem();

        boolean ok = new FeeDAO().updateFeeStatus(feeId, status);
        JOptionPane.showMessageDialog(this, ok ? "Updated" : "Failed to update");
        if (ok) load(searchField.getText());
    }
}
