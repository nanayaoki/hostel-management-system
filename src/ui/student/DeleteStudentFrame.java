package ui.student;

import dao.StudentDAO;

import javax.swing.*;
import java.awt.*;

public class DeleteStudentFrame extends JFrame {

    JTextField studentIdField;
    JButton deleteBtn;

    public DeleteStudentFrame() {

        setTitle("Delete Student");
        setSize(350,200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new GridLayout(3,1,10,10));

        JLabel label = new JLabel("Enter Student ID to Delete:", JLabel.CENTER);

        studentIdField = new JTextField();

        deleteBtn = new JButton("Delete Student");

        add(label);
        add(studentIdField);
        add(deleteBtn);

        deleteBtn.addActionListener(e -> deleteStudent());

        setVisible(true);
    }

    private void deleteStudent() {

        try {

            int studentId = Integer.parseInt(studentIdField.getText());

            StudentDAO dao = new StudentDAO();

            boolean deleted = dao.deleteStudent(studentId);

            if(deleted){

                JOptionPane.showMessageDialog(this,"Student deleted successfully");
                studentIdField.setText("");

            } else {

                JOptionPane.showMessageDialog(this,"Student not found");

            }

        } catch (Exception e){

            JOptionPane.showMessageDialog(this,"Enter valid Student ID");

        }

    }
}