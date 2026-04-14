package ui.fee;

import dao.FeeDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class FeeManagementFrame extends JFrame {

    JTextField studentIdField, amountField;
    JTable table;
    DefaultTableModel model;

    public FeeManagementFrame() {

        setTitle("Fee Management");
        setSize(700,400);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        JPanel top = new JPanel();

        studentIdField = new JTextField(10);
        amountField = new JTextField(10);

        JButton addBtn = new JButton("Add Fee");

        top.add(new JLabel("Student ID"));
        top.add(studentIdField);
        top.add(new JLabel("Amount"));
        top.add(amountField);
        top.add(addBtn);

        add(top, BorderLayout.NORTH);

        String cols[] = {"Fee ID","Student Name","Amount","Status","Date"};
        model = new DefaultTableModel(cols,0);
        table = new JTable(model);

        add(new JScrollPane(table), BorderLayout.CENTER);

        addBtn.addActionListener(e -> addFee());

        loadFees();

        setVisible(true);
    }

    private void addFee() {

        try {
            int studentId = Integer.parseInt(studentIdField.getText());
            double amount = Double.parseDouble(amountField.getText());

            FeeDAO dao = new FeeDAO();
            dao.addFee(studentId, amount, "Pending");

            JOptionPane.showMessageDialog(this, "Fee Added");
            refresh();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid Input");
        }
    }

    private void loadFees() {

        FeeDAO dao = new FeeDAO();
        List<Object[]> list = dao.getAllFees();

        for(Object[] row : list){
            model.addRow(row);
        }
    }

    private void refresh() {
        model.setRowCount(0);
        loadFees();
    }
}