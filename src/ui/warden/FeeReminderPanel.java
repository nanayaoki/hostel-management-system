package ui.warden;

import dao.FeeDAO;
import ui.common.ModernUI;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

public class FeeReminderPanel extends JPanel {

    private final JTextField searchField = new JTextField(18);
    private final DefaultTableModel model;
    private final JTable table;

    public FeeReminderPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(ModernUI.BG);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(ModernUI.header("Fee Reminders"), BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        controls.setOpaque(false);
        ModernUI.styleTextField(searchField);

        JButton searchBtn = ModernUI.primaryButton("Search");
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFocusPainted(false);
        JButton remindSelectedBtn = ModernUI.primaryButton("Remind Selected");
        JButton remindAllBtn = new JButton("Remind All Pending");
        remindAllBtn.setFocusPainted(false);

        controls.add(new JLabel("Search"));
        controls.add(searchField);
        controls.add(searchBtn);
        controls.add(refreshBtn);
        controls.add(remindSelectedBtn);
        controls.add(remindAllBtn);

        north.add(controls, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        String[] columns = {"Student ID", "Student", "Amount", "Status", "Date"};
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
        remindSelectedBtn.addActionListener(e -> onRemindSelected());
        remindAllBtn.addActionListener(e -> onRemindAll());

        load("");
    }

    private void load(String keyword) {
        model.setRowCount(0);
        List<Object[]> rows = new FeeDAO().getStudentsWithLatestFee(keyword, "Pending");
        for (Object[] row : rows) model.addRow(row);
    }

    private void onRemindSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a student");
            return;
        }

        int studentId = (int) model.getValueAt(row, 0);
        String name = String.valueOf(model.getValueAt(row, 1));
        Object amount = model.getValueAt(row, 2);

        FeeReminderDialog dialog = new FeeReminderDialog(SwingUtilities.getWindowAncestor(this),
                "Fee Reminder",
                "Reminder sent to " + name + " (ID " + studentId + "). Pending amount: " + amount);
        dialog.setVisible(true);
    }

    private void onRemindAll() {
        int count = model.getRowCount();
        FeeReminderDialog dialog = new FeeReminderDialog(SwingUtilities.getWindowAncestor(this),
                "Fee Reminders",
                "Reminder sent to all students with Pending fees (" + count + ").");
        dialog.setVisible(true);
    }
}
