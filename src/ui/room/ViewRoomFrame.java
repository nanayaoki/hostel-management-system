package ui.room;

import dao.RoomDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ViewRoomFrame extends JFrame {

    JTable table;
    DefaultTableModel model;

    public ViewRoomFrame() {

        setTitle("View Rooms");
        setSize(500,300);
        setLocationRelativeTo(null);

        String cols[] = {"ID","Room No","Capacity"};

        model = new DefaultTableModel(cols,0);
        table = new JTable(model);

        add(new JScrollPane(table));

        loadRooms();

        setVisible(true);
    }

    private void loadRooms() {

        RoomDAO dao = new RoomDAO();
        List<Object[]> rooms = dao.getAllRooms();

        for(Object[] row : rooms){
            model.addRow(row);
        }
    }
}