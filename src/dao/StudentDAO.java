package dao;

import connection.DBconnection;
import model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    // ADD STUDENT
    public boolean addStudent(Student student) {

        boolean status = false;

        try (Connection conn = DBconnection.getConnection()) {
            if (conn == null) return false;
            if (!hasRoomCapacity(conn, student.getRoomId(), null)) return false;

            String query = "INSERT INTO students " +
                    "(name, phone_no, email, room_id, college, year, department) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement ps = conn.prepareStatement(query);

            ps.setString(1, student.getName());
            ps.setString(2, student.getPhoneNo());
            ps.setString(3, student.getEmail());

            if (student.getRoomId() != null) {
                ps.setInt(4, student.getRoomId());
            } else {
                ps.setNull(4, Types.INTEGER);
            }

            ps.setString(5, student.getCollege());
            ps.setInt(6, student.getYear());
            ps.setString(7, student.getDepartment());

            int rows = ps.executeUpdate();
            status = rows > 0;

            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return status;
    }

    // GET ALL STUDENTS (for backend use)
    public List<Student> getAllStudents() {

        List<Student> list = new ArrayList<>();

        try (Connection conn = DBconnection.getConnection()) {

            String query = "SELECT * FROM students";
            PreparedStatement ps = conn.prepareStatement(query);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Integer roomId = (Integer) rs.getObject("room_id");

                Student student = new Student(
                        rs.getInt("student_id"),
                        rs.getString("name"),
                        rs.getString("phone_no"),
                        rs.getString("email"),
                        roomId,
                        rs.getString("college"),
                        rs.getInt("year"),
                        rs.getString("department")
                );

                list.add(student);
            }

            rs.close();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // GET STUDENTS WITH ROOM NUMBER (for JTable)
    public List<Object[]> getAllStudentsWithRoom() {

        List<Object[]> list = new ArrayList<>();

        try (Connection conn = DBconnection.getConnection()) {

            String query =
                    "SELECT s.student_id, s.name, s.phone_no, s.email, " +
                            "r.room_number AS room_no, s.college, s.year, s.department " +
                            "FROM students s " +
                            "LEFT JOIN rooms r ON s.room_id = r.room_id";

            PreparedStatement ps = conn.prepareStatement(query);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Object[] row = new Object[]{
                        rs.getInt("student_id"),
                        rs.getString("name"),
                        rs.getString("phone_no"),
                        rs.getString("email"),
                        rs.getString("room_no"),
                        rs.getString("college"),
                        rs.getInt("year"),
                        rs.getString("department")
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

    // SEARCH STUDENTS (for JTable)
    public List<Object[]> searchStudentsWithRoom(String keyword) {

        List<Object[]> list = new ArrayList<>();
        String search = keyword == null ? "" : keyword.trim();
        String like = "%" + search + "%";

        try (Connection conn = DBconnection.getConnection()) {

            String query =
                    "SELECT s.student_id, s.name, s.phone_no, s.email, " +
                            "r.room_number AS room_no, s.college, s.year, s.department " +
                            "FROM students s " +
                            "LEFT JOIN rooms r ON s.room_id = r.room_id " +
                            "WHERE (? = '' " +
                            "   OR s.name LIKE ? " +
                            "   OR s.phone_no LIKE ? " +
                            "   OR s.email LIKE ? " +
                            "   OR r.room_number LIKE ? " +
                            "   OR CAST(s.student_id AS CHAR) LIKE ?)" +
                            "ORDER BY s.student_id";

            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, search);
            ps.setString(2, like);
            ps.setString(3, like);
            ps.setString(4, like);
            ps.setString(5, like);
            ps.setString(6, like);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Object[] row = new Object[]{
                        rs.getInt("student_id"),
                        rs.getString("name"),
                        rs.getString("phone_no"),
                        rs.getString("email"),
                        rs.getString("room_no"),
                        rs.getString("college"),
                        rs.getInt("year"),
                        rs.getString("department")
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

    public Student getStudentById(int studentId) {
        try (Connection conn = DBconnection.getConnection()) {
            String query = "SELECT * FROM students WHERE student_id = ?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Integer roomId = (Integer) rs.getObject("room_id");
                Student student = new Student(
                        rs.getInt("student_id"),
                        rs.getString("name"),
                        rs.getString("phone_no"),
                        rs.getString("email"),
                        roomId,
                        rs.getString("college"),
                        rs.getInt("year"),
                        rs.getString("department")
                );
                rs.close();
                ps.close();
                return student;
            }

            rs.close();
            ps.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    // DELETE STUDENT
    public boolean deleteStudent(int studentId) {

        boolean status = false;

        try (Connection conn = DBconnection.getConnection()) {

            String query = "DELETE FROM students WHERE student_id = ?";
            PreparedStatement ps = conn.prepareStatement(query);

            ps.setInt(1, studentId);

            int rows = ps.executeUpdate();
            status = rows > 0;

            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return status;
    }

    // UPDATE STUDENT
    public boolean updateStudent(Student student) {

        boolean status = false;

        try (Connection conn = DBconnection.getConnection()) {
            if (conn == null) return false;
            if (!hasRoomCapacity(conn, student.getRoomId(), student.getStudentId())) return false;

            String query =
                    "UPDATE students SET name=?, phone_no=?, email=?, room_id=?, college=?, year=?, department=? WHERE student_id=?";

            PreparedStatement ps = conn.prepareStatement(query);

            ps.setString(1, student.getName());
            ps.setString(2, student.getPhoneNo());
            ps.setString(3, student.getEmail());

            if (student.getRoomId() != null) {
                ps.setInt(4, student.getRoomId());
            } else {
                ps.setNull(4, Types.INTEGER);
            }

            ps.setString(5, student.getCollege());
            ps.setInt(6, student.getYear());
            ps.setString(7, student.getDepartment());
            ps.setInt(8, student.getStudentId());

            int rows = ps.executeUpdate();
            status = rows > 0;

            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return status;
    }

    // UPDATE BASIC DETAILS (keeps other fields unchanged)
    public boolean updateStudentBasic(int studentId, String name, String phoneNo) {

        boolean status = false;

        try (Connection conn = DBconnection.getConnection()) {

            String query = "UPDATE students SET name=?, phone_no=? WHERE student_id=?";
            PreparedStatement ps = conn.prepareStatement(query);

            ps.setString(1, name);
            ps.setString(2, phoneNo);
            ps.setInt(3, studentId);

            int rows = ps.executeUpdate();
            status = rows > 0;

            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return status;
    }

    private boolean hasRoomCapacity(Connection conn, Integer roomId, Integer excludeStudentId) throws Exception {
        if (roomId == null) return true;

        String query =
                "SELECT r.capacity, COUNT(s.student_id) AS occupied " +
                        "FROM rooms r " +
                        "LEFT JOIN students s ON s.room_id = r.room_id " +
                        (excludeStudentId != null ? "AND s.student_id <> ? " : "") +
                        "WHERE r.room_id = ? " +
                        "GROUP BY r.capacity";

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            int idx = 1;
            if (excludeStudentId != null) {
                ps.setInt(idx++, excludeStudentId);
            }
            ps.setInt(idx, roomId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false; // room does not exist
                int capacity = rs.getInt("capacity");
                int occupied = rs.getInt("occupied");
                return occupied < capacity;
            }
        }
    }
}
