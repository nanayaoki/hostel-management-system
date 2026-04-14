package ui.student;

import dao.StudentDAO;
import model.Student;

import javax.swing.*;
import java.awt.*;

public class UpdateStudentFrame extends JFrame {

    JTextField idField, nameField, phoneField;

    public UpdateStudentFrame() {

        setTitle("Update Student");
        setSize(300,250);
        setLocationRelativeTo(null);

        setLayout(new GridLayout(4,2,10,10));

        add(new JLabel("Student ID"));
        idField = new JTextField();
        add(idField);

        add(new JLabel("Name"));
        nameField = new JTextField();
        add(nameField);

        add(new JLabel("Phone"));
        phoneField = new JTextField();
        add(phoneField);

        JButton updateBtn = new JButton("Update");
        add(new JLabel());
        add(updateBtn);

        updateBtn.addActionListener(e -> updateStudent());

        setVisible(true);
    }

    private void updateStudent() {

        try {
            int id = Integer.parseInt(idField.getText());
            String name = nameField.getText();
            String phone = phoneField.getText();

            // create object using constructor
            Student student = new Student(
                    id,
                    name,
                    phone,
                    null,   // email
                    null,   // roomId
                    null,   // college
                    0,      // year
                    null    // department
            );

            StudentDAO dao = new StudentDAO();
            boolean result = dao.updateStudent(student);

            JOptionPane.showMessageDialog(this,
                    result ? "Updated Successfully" : "Update Failed");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error");
        }
    }
}