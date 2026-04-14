package ui.admin;

import dao.ComplaintDAO;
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

public class ManageComplaintsPanel extends JPanel {

    private final JTextField searchField = new JTextField(18);

    private final DefaultTableModel model;
    private final JTable table;

    public ManageComplaintsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(ModernUI.BG);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(ModernUI.header("Complaint Management"), BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        controls.setOpaque(false);
        ModernUI.styleTextField(searchField);

        JButton searchBtn = ModernUI.primaryButton("Search");
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFocusPainted(false);
        JButton deleteBtn = new JButton("Delete");
        deleteBtn.setFocusPainted(false);

        controls.add(new JLabel("Search"));
        controls.add(searchField);
        controls.add(searchBtn);
        controls.add(refreshBtn);
        controls.add(deleteBtn);

        north.add(controls, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        String[] columns = {"ID", "Student", "Description", "Date"};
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

        searchBtn.addActionListener(e -> load());
        refreshBtn.addActionListener(e -> {
            searchField.setText("");
            load();
        });
        deleteBtn.addActionListener(e -> onDelete());

        load();
    }

    private void load() {
        model.setRowCount(0);
        String keyword = searchField.getText();
        List<Object[]> rows = new ComplaintDAO().searchComplaints(keyword, "");
        for (Object[] row : rows) {
            model.addRow(new Object[]{row[0], row[1], row[2], row[4]});
        }
    }

    private void onDelete() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a complaint");
            return;
        }

        int complaintId = (int) model.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete complaint ID " + complaintId + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        boolean ok = new ComplaintDAO().deleteComplaint(complaintId);
        JOptionPane.showMessageDialog(this, ok ? "Deleted" : "Failed");
        if (ok) load();
    }
}
