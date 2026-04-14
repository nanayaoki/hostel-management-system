package dao;

import connection.DBconnection;
import model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public User authenticate(String username, String password) {
        try (Connection conn = DBconnection.getConnection()) {
            if (conn == null) return null;

            String query = "SELECT * FROM users WHERE username = ? AND password = ?";
            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setString(1, username);
                ps.setString(2, password);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return null;

                    String role = getStringIfExists(rs, "role");
                    int userId = getIntIfExists(rs, "user_id", 0);
                    Integer studentId = getIntegerIfExists(rs, "student_id");

                    return new User(userId, username, role, studentId);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public String login(String username, String password) {
        User user = authenticate(username, password);
        return user == null ? null : user.getRole();
    }

    public boolean verifyStudentForUser(User user, int enteredStudentId) {
        if (user == null || enteredStudentId <= 0) return false;
        if (user.getStudentId() != null) return user.getStudentId() == enteredStudentId;

        try (Connection conn = DBconnection.getConnection()) {
            if (conn == null) return false;

            String query =
                    "SELECT 1 FROM students " +
                            "WHERE student_id = ? " +
                            "LIMIT 1";
            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setInt(1, enteredStudentId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean saveStudentCredentials(int studentId, String username, String password) {
        if (studentId <= 0 || username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return false;
        }

        try (Connection conn = DBconnection.getConnection()) {
            if (conn == null) return false;
            if (!studentExists(conn, studentId)) return false;

            Integer userId = getStudentUserId(conn, studentId);
            if (userId == null) {
                String insert = "INSERT INTO users (username, password, role, student_id) VALUES (?, ?, 'STUDENT', ?)";
                try (PreparedStatement ps = conn.prepareStatement(insert)) {
                    ps.setString(1, username.trim());
                    ps.setString(2, password.trim());
                    ps.setInt(3, studentId);
                    return ps.executeUpdate() > 0;
                }
            }

            String update = "UPDATE users SET username=?, password=?, role='STUDENT' WHERE user_id=?";
            try (PreparedStatement ps = conn.prepareStatement(update)) {
                ps.setString(1, username.trim());
                ps.setString(2, password.trim());
                ps.setInt(3, userId);
                return ps.executeUpdate() > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean createStudentCredentials(int studentId, String username, String password) {
        if (studentId <= 0 || username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return false;
        }

        try (Connection conn = DBconnection.getConnection()) {
            if (conn == null) return false;
            if (!studentExists(conn, studentId)) return false;
            if (getStudentUserId(conn, studentId) != null) return false;

            String insert = "INSERT INTO users (username, password, role, student_id) VALUES (?, ?, 'STUDENT', ?)";
            try (PreparedStatement ps = conn.prepareStatement(insert)) {
                ps.setString(1, username.trim());
                ps.setString(2, password.trim());
                ps.setInt(3, studentId);
                return ps.executeUpdate() > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateStudentCredentials(int studentId, String username, String password) {
        if (studentId <= 0 || username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return false;
        }

        try (Connection conn = DBconnection.getConnection()) {
            if (conn == null) return false;
            if (!studentExists(conn, studentId)) return false;

            Integer userId = getStudentUserId(conn, studentId);
            if (userId == null) return false;

            String update = "UPDATE users SET username=?, password=?, role='STUDENT' WHERE user_id=?";
            try (PreparedStatement ps = conn.prepareStatement(update)) {
                ps.setString(1, username.trim());
                ps.setString(2, password.trim());
                ps.setInt(3, userId);
                return ps.executeUpdate() > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Object[]> getStudentCredentialRows(String keyword) {
        List<Object[]> list = new ArrayList<>();
        String search = keyword == null ? "" : keyword.trim();
        String like = "%" + search + "%";

        try (Connection conn = DBconnection.getConnection()) {
            if (conn == null) return list;

            String query =
                    "SELECT s.student_id, s.name, u.username, " +
                            "CASE WHEN u.user_id IS NULL THEN 'NO' ELSE 'YES' END AS has_account " +
                            "FROM students s " +
                            "LEFT JOIN users u ON u.student_id = s.student_id AND u.role = 'STUDENT' " +
                            "WHERE (? = '' OR CAST(s.student_id AS CHAR) LIKE ? OR s.name LIKE ? OR u.username LIKE ?) " +
                            "ORDER BY s.student_id";

            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setString(1, search);
                ps.setString(2, like);
                ps.setString(3, like);
                ps.setString(4, like);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(new Object[]{
                                rs.getInt("student_id"),
                                rs.getString("name"),
                                rs.getString("username"),
                                rs.getString("has_account")
                        });
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    private static String getStringIfExists(ResultSet rs, String column) throws Exception {
        if (!hasColumn(rs, column)) return null;
        return rs.getString(column);
    }

    private static int getIntIfExists(ResultSet rs, String column, int defaultValue) throws Exception {
        if (!hasColumn(rs, column)) return defaultValue;
        return rs.getInt(column);
    }

    private static Integer getIntegerIfExists(ResultSet rs, String column) throws Exception {
        if (!hasColumn(rs, column)) return null;
        Object value = rs.getObject(column);
        return value == null ? null : ((Number) value).intValue();
    }

    private static boolean hasColumn(ResultSet rs, String column) throws Exception {
        ResultSetMetaData meta = rs.getMetaData();
        for (int i = 1; i <= meta.getColumnCount(); i++) {
            String label = meta.getColumnLabel(i);
            String name = meta.getColumnName(i);
            if (column.equalsIgnoreCase(label) || column.equalsIgnoreCase(name)) return true;
        }
        return false;
    }

    private boolean studentExists(Connection conn, int studentId) throws Exception {
        String query = "SELECT 1 FROM students WHERE student_id = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Integer getStudentUserId(Connection conn, int studentId) throws Exception {
        String query = "SELECT user_id FROM users WHERE student_id = ? AND role = 'STUDENT' LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("user_id");
            }
        }
        return null;
    }

}
