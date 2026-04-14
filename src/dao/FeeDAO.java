package dao;

import connection.DBconnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FeeDAO {

    // ADD FEE
    public boolean addFee(int studentId, double amount, String status) {

        boolean statusFlag = false;

        try (Connection conn = DBconnection.getConnection()) {

            String query = "INSERT INTO fees (student_id, amount, status) VALUES (?, ?, ?)";

            PreparedStatement ps = conn.prepareStatement(query);

            ps.setInt(1, studentId);
            ps.setDouble(2, amount);
            ps.setString(3, normalizeStatus(status));

            int rows = ps.executeUpdate();
            statusFlag = rows > 0;

            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return statusFlag;
    }

    // VIEW FEES
    public List<Object[]> getAllFees() {

        List<Object[]> list = new ArrayList<>();

        try (Connection conn = DBconnection.getConnection()) {

            String query =
                    "SELECT f.fees_id AS fee_id, s.name, f.amount, f.status, '-' AS date " +
                            "FROM fees f JOIN students s ON f.student_id = s.student_id";

            PreparedStatement ps = conn.prepareStatement(query);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Object[] row = {
                        rs.getInt("fee_id"),
                        rs.getString("name"),
                        rs.getDouble("amount"),
                        rs.getString("status"),
                        rs.getString("date")
                };

                list.add(row);
            }

            rs.close();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public List<Object[]> searchFees(String keyword) {

        List<Object[]> list = new ArrayList<>();
        String search = keyword == null ? "" : keyword.trim();
        String like = "%" + search + "%";

        try (Connection conn = DBconnection.getConnection()) {

            String query =
                    "SELECT f.fees_id AS fee_id, s.name, f.amount, f.status, '-' AS date " +
                            "FROM fees f JOIN students s ON f.student_id = s.student_id " +
                            "WHERE (? = '' OR s.name LIKE ? OR CAST(f.fees_id AS CHAR) LIKE ? OR CAST(s.student_id AS CHAR) LIKE ?) " +
                            "ORDER BY f.fees_id DESC";

            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, search);
            ps.setString(2, like);
            ps.setString(3, like);
            ps.setString(4, like);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new Object[]{
                        rs.getInt("fee_id"),
                        rs.getString("name"),
                        rs.getDouble("amount"),
                        rs.getString("status"),
                        rs.getString("date")
                });
            }

            rs.close();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // UPDATE FEE STATUS
    public boolean updateFeeStatus(int feeId, String status) {

        boolean result = false;

        try (Connection conn = DBconnection.getConnection()) {

            String query = "UPDATE fees SET status=? WHERE fees_id=?";
            PreparedStatement ps = conn.prepareStatement(query);

            ps.setString(1, normalizeStatus(status));
            ps.setInt(2, feeId);

            int rows = ps.executeUpdate();
            result = rows > 0;

            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }

    public boolean updateLatestFeeStatusForStudent(int studentId, String status) {

        boolean result = false;

        try (Connection conn = DBconnection.getConnection()) {

            String query =
                    "UPDATE fees SET status=? " +
                            "WHERE student_id=? " +
                            "ORDER BY fees_id DESC " +
                            "LIMIT 1";

            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, normalizeStatus(status));
            ps.setInt(2, studentId);

            int rows = ps.executeUpdate();
            result = rows > 0;

            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }

    public Object[] getLatestFeeForStudent(int studentId) {
        try (Connection conn = DBconnection.getConnection()) {
            String query =
                    "SELECT f.fees_id AS fee_id, f.amount, f.status, '-' AS date " +
                            "FROM fees f " +
                            "WHERE f.student_id = ? " +
                            "ORDER BY f.fees_id DESC LIMIT 1";

            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, studentId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Object[] row = new Object[]{
                        rs.getInt("fee_id"),
                        rs.getDouble("amount"),
                        rs.getString("status"),
                        rs.getString("date")
                };
                rs.close();
                ps.close();
                return row;
            }

            rs.close();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    // For reminders / student dashboard lists (latest fee per student)
    public List<Object[]> getStudentsWithLatestFee(String keyword, String statusFilter) {
        List<Object[]> list = new ArrayList<>();

        String search = keyword == null ? "" : keyword.trim();
        String like = "%" + search + "%";
        String status = statusFilter == null ? "" : statusFilter.trim();

        try (Connection conn = DBconnection.getConnection()) {
            String query =
                    "SELECT s.student_id, s.name, f.amount, f.status, '-' AS date " +
                            "FROM students s " +
                            "LEFT JOIN fees f ON f.fees_id = (" +
                            "   SELECT fees_id FROM fees " +
                            "   WHERE student_id = s.student_id " +
                            "   ORDER BY fees_id DESC LIMIT 1" +
                            ") " +
                            "WHERE (? = '' OR s.name LIKE ? OR CAST(s.student_id AS CHAR) LIKE ?) " +
                            "  AND (? = '' OR LOWER(f.status) = LOWER(?)) " +
                            "ORDER BY s.student_id";

            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, search);
            ps.setString(2, like);
            ps.setString(3, like);
            ps.setString(4, status);
            ps.setString(5, status);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Object[]{
                        rs.getInt("student_id"),
                        rs.getString("name"),
                        rs.getObject("amount"),
                        rs.getObject("status"),
                        rs.getObject("date")
                });
            }

            rs.close();
            ps.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    private String normalizeStatus(String status) {
        if (status == null) return "PENDING";
        String value = status.trim();
        if (value.equalsIgnoreCase("PENDING")) return "PENDING";
        if (value.equalsIgnoreCase("PAID")) return "PAID";
        return value.toUpperCase();
    }
}
