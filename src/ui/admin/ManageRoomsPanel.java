package ui.admin;

import dao.RoomDAO;
import ui.common.ModernUI;

import javax.swing.JButton;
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

public class ManageRoomsPanel extends JPanel {

    private final JTextField roomNoField = new JTextField(10);
    private final JTextField capacityField = new JTextField(6);
    private final DefaultTableModel model;
    private final JTable table;

    public ManageRoomsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(ModernUI.BG);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(ModernUI.header("Room Management"), BorderLayout.NORTH);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        form.setOpaque(false);

        ModernUI.styleTextField(roomNoField);
        ModernUI.styleTextField(capacityField);

        JButton addBtn = ModernUI.primaryButton("Add Room");
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFocusPainted(false);
        JButton deleteBtn = new JButton("Delete Room");
        deleteBtn.setFocusPainted(false);

        form.add(new JLabel("Room No"));
        form.add(roomNoField);
        form.add(new JLabel("Capacity"));
        form.add(capacityField);
        form.add(addBtn);
        form.add(refreshBtn);
        form.add(deleteBtn);

        north.add(form, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        String[] columns = {"ID", "Room No", "Capacity", "Occupied", "Students"};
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
        refreshBtn.addActionListener(e -> load());
        deleteBtn.addActionListener(e -> onDelete());

        load();
    }

    private void load() {
        model.setRowCount(0);
        List<Object[]> rows = new RoomDAO().getRoomsWithOccupancy();
        for (Object[] row : rows) model.addRow(row);
    }

    private void onAdd() {
        String roomNo = roomNoField.getText().trim();
        String capText = capacityField.getText().trim();
        if (roomNo.isEmpty() || capText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter room no and capacity");
            return;
        }
        try {
            int capacity = Integer.parseInt(capText);
            boolean ok = new RoomDAO().addRoom(roomNo, capacity);
            JOptionPane.showMessageDialog(this, ok ? "Room added" : "Failed to add room");
            if (ok) {
                roomNoField.setText("");
                capacityField.setText("");
                load();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid capacity");
        }
    }

    private void onDelete() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a room to delete");
            return;
        }

        int roomId = (int) model.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete room ID " + roomId + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        boolean ok = new RoomDAO().deleteRoom(roomId);
        JOptionPane.showMessageDialog(this, ok ? "Room deleted" : "Failed to delete room");
        if (ok) load();
    }
}

