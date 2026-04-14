package ui.room;

import dao.RoomDAO;

import javax.swing.*;
import java.awt.*;

public class AddRoomFrame extends JFrame {

    JTextField roomNoField, capacityField;

    public AddRoomFrame() {

        setTitle("Add Room");
        setSize(350,250);
        setLocationRelativeTo(null);

        setLayout(new GridLayout(3,2,10,10));

        add(new JLabel("Room No:"));
        roomNoField = new JTextField();
        add(roomNoField);

        add(new JLabel("Capacity:"));
        capacityField = new JTextField();
        add(capacityField);

        JButton addBtn = new JButton("Add Room");
        add(new JLabel());
        add(addBtn);

        addBtn.addActionListener(e -> addRoom());

        setVisible(true);
    }

    private void addRoom() {

        try {
            String roomNo = roomNoField.getText();
            int capacity = Integer.parseInt(capacityField.getText());

            RoomDAO dao = new RoomDAO();
            boolean result = dao.addRoom(roomNo, capacity);

            JOptionPane.showMessageDialog(this,
                    result ? "Room Added" : "Failed");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid Input");
        }
    }
}