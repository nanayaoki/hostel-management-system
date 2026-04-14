package ui.warden;

import dao.AttendanceDAO;
import model.AttendanceStatus;
import ui.common.ModernUI;

import javax.swing.AbstractCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

public class AttendancePanel extends JPanel {

    private final JSpinner dateSpinner = new JSpinner(new SpinnerDateModel(new Date(), null, null, java.util.Calendar.DAY_OF_MONTH));
    private final JLabel infoLabel = new JLabel(" ");
    private final DefaultTableModel model;
    private final JTable table;
    private final JButton saveBtn;
    private boolean attendanceLocked;

    public AttendancePanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(ModernUI.BG);
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(ModernUI.header("Daily Attendance"), BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        controls.setOpaque(false);

        JButton loadBtn = ModernUI.primaryButton("Load");
        saveBtn = ModernUI.primaryButton("Save");

        controls.add(new JLabel("Date"));
        controls.add(dateSpinner);
        controls.add(loadBtn);
        controls.add(saveBtn);
        controls.add(infoLabel);

        north.add(controls, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        String[] columns = {"Student ID", "Name", "Status"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 2 && !attendanceLocked;
            }
        };
        table = new JTable(model);
        ModernUI.styleTable(table);

        JComboBox<String> statusBox = new JComboBox<>(new String[]{AttendanceStatus.PRESENT.name(), AttendanceStatus.ABSENT.name()});
        table.getColumnModel().getColumn(2).setCellEditor(new ComboEditor(statusBox));

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        ModernUI.card(center);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        loadBtn.addActionListener(e -> load());
        saveBtn.addActionListener(e -> save());

        load();
    }

    private LocalDate selectedDate() {
        Date date = (Date) dateSpinner.getValue();
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private void load() {
        model.setRowCount(0);
        LocalDate date = selectedDate();
        AttendanceDAO dao = new AttendanceDAO();
        attendanceLocked = dao.isAttendanceMarkedForDate(date);
        List<Object[]> rows = dao.getAttendanceRowsByDate(date);
        for (Object[] row : rows) model.addRow(row);
        saveBtn.setEnabled(!attendanceLocked);
        infoLabel.setText(attendanceLocked ? "Already marked for selected date" : " ");
    }

    private void save() {
        LocalDate date = selectedDate();
        AttendanceDAO dao = new AttendanceDAO();

        List<Object[]> rows = new java.util.ArrayList<>();
        for (int i = 0; i < model.getRowCount(); i++) {
            int studentId = (int) model.getValueAt(i, 0);
            String statusText = String.valueOf(model.getValueAt(i, 2));
            AttendanceStatus status = AttendanceStatus.valueOf(statusText);
            rows.add(new Object[]{studentId, status});
        }

        boolean saved = dao.saveAttendanceForDate(date, rows);
        JOptionPane.showMessageDialog(this, saved ? "Attendance saved for " + date : "Attendance already marked for this date");
        load();
    }

    private static class ComboEditor extends AbstractCellEditor implements TableCellEditor {
        private final JComboBox<String> combo;

        private ComboEditor(JComboBox<String> combo) {
            this.combo = combo;
        }

        @Override
        public Object getCellEditorValue() {
            return combo.getSelectedItem();
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            combo.setSelectedItem(value);
            return combo;
        }
    }
}
