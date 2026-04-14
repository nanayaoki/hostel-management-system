package ui.complaint;

import dao.ComplaintDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ComplaintFrame extends JFrame {

    JTextField studentIdField;
    JTextArea messageArea;
    JTable table;
    DefaultTableModel model;

    public ComplaintFrame() {

        setTitle("Complaint Management");
        setSize(700,400);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        JPanel top = new JPanel();

        studentIdField = new JTextField(10);
        messageArea = new JTextArea(2,20);

        JButton submitBtn = new JButton("Submit");

        top.add(new JLabel("Student ID"));
        top.add(studentIdField);
        top.add(new JLabel("Message"));
        top.add(messageArea);
        top.add(submitBtn);

        add(top, BorderLayout.NORTH);

        String cols[] = {"ID","Student Name","Message","Status","Date"};
        model = new DefaultTableModel(cols,0);
        table = new JTable(model);

        add(new JScrollPane(table), BorderLayout.CENTER);

        submitBtn.addActionListener(e -> addComplaint());

        loadComplaints();

        setVisible(true);
    }

    private void addComplaint() {

        try {
            int studentId = Integer.parseInt(studentIdField.getText());
            String msg = messageArea.getText();

            ComplaintDAO dao = new ComplaintDAO();
            dao.addComplaint(studentId, msg);

            JOptionPane.showMessageDialog(this, "Complaint Added");
            refresh();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error");
        }
    }

    private void loadComplaints() {

        ComplaintDAO dao = new ComplaintDAO();
        List<Object[]> list = dao.getAllComplaints();

        for(Object[] row : list){
            model.addRow(row);
        }
    }

    private void refresh() {
        model.setRowCount(0);
        loadComplaints();
    }
}