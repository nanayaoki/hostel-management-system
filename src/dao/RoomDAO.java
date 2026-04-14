package dao;

import connection.DBconnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomDAO {

    // ADD ROOM
    public boolean addRoom(String roomNo, int capacity) {

        boolean status = false;

        try (Connection conn = DBconnection.getConnection()) {

            String query = "INSERT INTO rooms (room_number, capacity) VALUES (?, ?)";

            PreparedStatement ps = conn.prepareStatement(query);

            ps.setString(1, roomNo);
            ps.setInt(2, capacity);

            int rows = ps.executeUpdate();
            status = rows > 0;

            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return status;
    }

    // VIEW ROOMS (for JTable)
    public List<Object[]> getAllRooms() {

        List<Object[]> list = new ArrayList<>();

        try (Connection conn = DBconnection.getConnection()) {

            String query = "SELECT room_id, room_number AS room_no, capacity FROM rooms";
            PreparedStatement ps = conn.prepareStatement(query);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Object[] row = {
                        rs.getInt("room_id"),
                        rs.getString("room_no"),
                        rs.getInt("capacity")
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

    // VIEW ROOMS WITH OCCUPANCY + STUDENTS (for Admin)
    public List<Object[]> getRoomsWithOccupancy() {

        List<Object[]> list = new ArrayList<>();

        try (Connection conn = DBconnection.getConnection()) {

            String query =
                    "SELECT r.room_id, r.room_number AS room_no, r.capacity, " +
                            "COUNT(s.student_id) AS occupied_count, " +
                            "GROUP_CONCAT(s.name ORDER BY s.name SEPARATOR ', ') AS students " +
                            "FROM rooms r " +
                            "LEFT JOIN students s ON s.room_id = r.room_id " +
                            "GROUP BY r.room_id, r.room_number, r.capacity " +
                            "ORDER BY r.room_number";

            PreparedStatement ps = conn.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new Object[]{
                        rs.getInt("room_id"),
                        rs.getString("room_no"),
                        rs.getInt("capacity"),
                        rs.getInt("occupied_count"),
                        rs.getString("students")
                });
            }

            rs.close();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // DELETE ROOM
    public boolean deleteRoom(int roomId) {

        boolean status = false;

        try (Connection conn = DBconnection.getConnection()) {

            String query = "DELETE FROM rooms WHERE room_id=?";
            PreparedStatement ps = conn.prepareStatement(query);

            ps.setInt(1, roomId);

            int rows = ps.executeUpdate();
            status = rows > 0;

            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return status;
    }
}
