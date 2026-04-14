package dao;

import connection.DBconnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ComplaintDAO {

    // ADD COMPLAINT
    public boolean addComplaint(int studentId, String message) {

        boolean status = false;

        try (Connection conn = DBconnection.getConnection()) {

            String query = "INSERT INTO complaints (student_id, description, date) VALUES (?, ?, CURDATE())";

            PreparedStatement ps = conn.prepareStatement(query);

            ps.setInt(1, studentId);
            ps.setString(2, message);

            int rows = ps.executeUpdate();
            status = rows > 0;

            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return status;
    }

    // VIEW COMPLAINTS
    public List<Object[]> getAllComplaints() {

        List<Object[]> list = new ArrayList<>();

        try (Connection conn = DBconnection.getConnection()) {

            String query =
                    "SELECT c.complaint_id, s.name, c.description AS message, '-' AS status, c.date " +
                            "FROM complaints c JOIN students s ON c.student_id = s.student_id";

            PreparedStatement ps = conn.prepareStatement(query);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Object[] row = {
                        rs.getInt("complaint_id"),
                        rs.getString("name"),
                        rs.getString("message"),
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

    public List<Object[]> getComplaintsByStudent(int studentId) {
        List<Object[]> list = new ArrayList<>();

        try (Connection conn = DBconnection.getConnection()) {

            String query =
                    "SELECT c.complaint_id, s.name, c.description AS message, '-' AS status, c.date " +
                            "FROM complaints c JOIN students s ON c.student_id = s.student_id " +
                            "WHERE c.student_id = ? " +
                            "ORDER BY c.complaint_id DESC";

            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, studentId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new Object[]{
                        rs.getInt("complaint_id"),
                        rs.getString("name"),
                        rs.getString("message"),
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

    public List<Object[]> searchComplaints(String keyword, String statusFilter) {
        List<Object[]> list = new ArrayList<>();

        String search = keyword == null ? "" : keyword.trim();
        String like = "%" + search + "%";

        try (Connection conn = DBconnection.getConnection()) {

            String query =
                    "SELECT c.complaint_id, s.name, c.description AS message, '-' AS status, c.date " +
                            "FROM complaints c JOIN students s ON c.student_id = s.student_id " +
                            "WHERE (? = '' OR s.name LIKE ? OR c.description LIKE ? OR CAST(c.complaint_id AS CHAR) LIKE ?) " +
                            "ORDER BY c.complaint_id DESC";

            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, search);
            ps.setString(2, like);
            ps.setString(3, like);
            ps.setString(4, like);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new Object[]{
                        rs.getInt("complaint_id"),
                        rs.getString("name"),
                        rs.getString("message"),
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

    // UPDATE STATUS
    public boolean updateComplaintStatus(int complaintId, String status) {
        return false;
    }

    public boolean deleteComplaint(int complaintId) {

        boolean result = false;

        try (Connection conn = DBconnection.getConnection()) {

            String query = "DELETE FROM complaints WHERE complaint_id=?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, complaintId);

            int rows = ps.executeUpdate();
            result = rows > 0;

            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }
}
