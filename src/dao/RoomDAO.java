package dao;

import model.Room;
import util.JDBCConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomDAO {

    // Thêm phòng
    public boolean insertRoom(Room room) {
        String sql = "INSERT INTO rooms (room_name, capacity, location, fixed_equipment, status) VALUES (?, ?, ?, ?, ?)";

        try (
                Connection conn = JDBCConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setString(1, room.getRoomName());
            ps.setInt(2, room.getCapacity());
            ps.setString(3, room.getLocation());
            ps.setString(4, room.getFixedEquipment());
            ps.setString(5, room.getStatus());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Loi insert room: " + e.getMessage());
            return false;
        }
    }

    // Lấy tất cả phòng
    public List<Room> getAllRooms() {
        List<Room> list = new ArrayList<>();
        String sql = "SELECT * FROM rooms";

        try (
                Connection conn = JDBCConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                Room room = new Room();
                room.setRoomId(rs.getInt("room_id"));
                room.setRoomName(rs.getString("room_name"));
                room.setCapacity(rs.getInt("capacity"));
                room.setLocation(rs.getString("location"));
                room.setFixedEquipment(rs.getString("fixed_equipment"));
                room.setStatus(rs.getString("status"));

                list.add(room);
            }

        } catch (SQLException e) {
            System.out.println("Loi get rooms: " + e.getMessage());
        }

        return list;
    }

    // Cập nhật phòng
    public boolean updateRoom(Room room) {
        String sql = "UPDATE rooms SET room_name=?, capacity=?, location=?, fixed_equipment=?, status=? WHERE room_id=?";

        try (
                Connection conn = JDBCConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setString(1, room.getRoomName());
            ps.setInt(2, room.getCapacity());
            ps.setString(3, room.getLocation());
            ps.setString(4, room.getFixedEquipment());
            ps.setString(5, room.getStatus());
            ps.setInt(6, room.getRoomId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Loi update room: " + e.getMessage());
            return false;
        }
    }

    // Xóa phòng
    public boolean deleteRoom(int roomId) {
        String sql = "DELETE FROM rooms WHERE room_id=?";

        try (
                Connection conn = JDBCConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setInt(1, roomId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Loi xoa room: " + e.getMessage());
            return false;
        }
    }

    // tim kiem theo id
    public Room findById(int id) {
        String sql = "SELECT * FROM rooms WHERE room_id = ?";

        try (
                Connection conn = JDBCConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Room room = new Room();
                room.setRoomId(rs.getInt("room_id"));
                room.setRoomName(rs.getString("room_name"));
                room.setCapacity(rs.getInt("capacity"));
                room.setLocation(rs.getString("location"));
                room.setFixedEquipment(rs.getString("fixed_equipment"));
                room.setStatus(rs.getString("status"));
                return room;
            }

        } catch (SQLException e) {
            System.out.println("Loi find room: " + e.getMessage());
        }

        return null;
    }

    // tim theo ten
    public List<Room> searchByName(String keyword) {
        List<Room> list = new ArrayList<>();
        String sql = "SELECT * FROM rooms WHERE room_name LIKE ?";

        try (
                Connection conn = JDBCConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setString(1, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Room room = new Room();
                room.setRoomId(rs.getInt("room_id"));
                room.setRoomName(rs.getString("room_name"));
                room.setCapacity(rs.getInt("capacity"));
                room.setLocation(rs.getString("location"));
                room.setFixedEquipment(rs.getString("fixed_equipment"));
                room.setStatus(rs.getString("status"));

                list.add(room);
            }

        } catch (SQLException e) {
            System.out.println("Loi search room: " + e.getMessage());
        }
        return list;
    }
}