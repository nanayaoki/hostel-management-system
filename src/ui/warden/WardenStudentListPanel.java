package ui.warden;

import dao.StudentDAO;
import ui.common.ModernUI;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

public class WardenStudentListPanel extends JPanel {

    private final JTextField searchField = new JTextField(22);
    private final DefaultTableModel model;
    private final JTable table;

    public WardenStudentListPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(ModernUI.BG);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(ModernUI.header("All Students"), BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        controls.setOpaque(false);
        ModernUI.styleTextField(searchField);

        JButton searchBtn = ModernUI.primaryButton("Search");
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFocusPainted(false);

        controls.add(new JLabel("Search"));
        controls.add(searchField);
        controls.add(searchBtn);
        controls.add(refreshBtn);

        north.add(controls, BorderLayout.SOUTH);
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

        load("");
    }

    private void load(String keyword) {
        model.setRowCount(0);
        List<Object[]> rows = new StudentDAO().searchStudentsWithRoom(keyword);
        for (Object[] row : rows) model.addRow(row);
    }
}

