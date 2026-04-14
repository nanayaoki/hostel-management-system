package ui.warden;

import dao.AttendanceDAO;
import ui.common.ModernUI;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

public class ViewAttendancePanel extends JPanel {

    private final JSpinner dateSpinner = new JSpinner(new SpinnerDateModel(new Date(), null, null, java.util.Calendar.DAY_OF_MONTH));
    private final DefaultTableModel model;

    public ViewAttendancePanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(ModernUI.BG);
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(ModernUI.header("View Attendance"), BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        controls.setOpaque(false);
        JButton loadBtn = ModernUI.primaryButton("Load");
        controls.add(new JLabel("Date"));
        controls.add(dateSpinner);
        controls.add(loadBtn);

        north.add(controls, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        String[] columns = {"Attendance ID", "Student ID", "Name", "Status"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        ModernUI.styleTable(table);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        ModernUI.card(center);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        loadBtn.addActionListener(e -> load());
        load();
    }

    private LocalDate selectedDate() {
        Date date = (Date) dateSpinner.getValue();
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private void load() {
        model.setRowCount(0);
        List<Object[]> rows = new AttendanceDAO().getMarkedAttendanceByDate(selectedDate());
        for (Object[] row : rows) model.addRow(row);
    }
}
