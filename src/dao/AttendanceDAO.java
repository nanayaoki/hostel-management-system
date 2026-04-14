package dao;

import connection.DBconnection;
import model.AttendanceStatus;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AttendanceDAO {

    public boolean isAttendanceMarkedForDate(LocalDate date) {
        try (Connection conn = DBconnection.getConnection()) {
            if (conn == null) return false;
            return existsAttendanceForDate(conn, date);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public Map<Integer, AttendanceStatus> getAttendanceStatusByDate(LocalDate date) {
        Map<Integer, AttendanceStatus> map = new HashMap<>();

        try (Connection conn = DBconnection.getConnection()) {
            if (conn == null) return map;

            String query = "SELECT student_id, status FROM attendance WHERE date = ?";
            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setDate(1, Date.valueOf(date));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int studentId = rs.getInt("student_id");
                        String status = rs.getString("status");
                        map.put(studentId, AttendanceStatus.valueOf(status));
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return map;
    }

    public List<Object[]> getAttendanceRowsByDate(LocalDate date) {
        List<Object[]> list = new ArrayList<>();

        try (Connection conn = DBconnection.getConnection()) {
            if (conn == null) return list;

            String query =
                    "SELECT s.student_id, s.name, a.status " +
                    "FROM students s " +
                    "LEFT JOIN attendance a ON a.student_id = s.student_id AND a.date = ? " +
                    "ORDER BY s.student_id";

            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setDate(1, Date.valueOf(date));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Object status = rs.getString("status");
                        list.add(new Object[]{
                                rs.getInt("student_id"),
                                rs.getString("name"),
                                status == null ? AttendanceStatus.ABSENT.name() : status
                        });
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public boolean saveAttendanceForDate(LocalDate date, List<Object[]> rows) {
        if (date == null) throw new IllegalArgumentException("date must not be null");
        if (rows == null || rows.isEmpty()) return false;

        try (Connection conn = DBconnection.getConnection()) {
            if (conn == null) return false;

            conn.setAutoCommit(false);
            try {
                if (existsAttendanceForDate(conn, date)) {
                    conn.rollback();
                    return false;
                }

                String insert = "INSERT INTO attendance (student_id, date, status) VALUES (?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insert)) {
                    for (Object[] row : rows) {
                        int studentId = ((Number) row[0]).intValue();
                        AttendanceStatus status = (AttendanceStatus) row[1];
                        ps.setInt(1, studentId);
                        ps.setDate(2, Date.valueOf(date));
                        ps.setString(3, status.name());
                        ps.addBatch();
                    }
                    int[] results = ps.executeBatch();
                    conn.commit();
                    return results.length == rows.size();
                }
            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Object[]> getMarkedAttendanceByDate(LocalDate date) {
        List<Object[]> list = new ArrayList<>();

        try (Connection conn = DBconnection.getConnection()) {
            if (conn == null) return list;

            String query =
                    "SELECT a.attendance_id, s.student_id, s.name, a.status " +
                            "FROM attendance a " +
                            "JOIN students s ON a.student_id = s.student_id " +
                            "WHERE a.date = ? " +
                            "ORDER BY s.student_id";

            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setDate(1, Date.valueOf(date));
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(new Object[]{
                                rs.getInt("attendance_id"),
                                rs.getInt("student_id"),
                                rs.getString("name"),
                                rs.getString("status")
                        });
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    private boolean existsAttendanceForDate(Connection conn, LocalDate date) throws Exception {
        String query = "SELECT 1 FROM attendance WHERE date = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
