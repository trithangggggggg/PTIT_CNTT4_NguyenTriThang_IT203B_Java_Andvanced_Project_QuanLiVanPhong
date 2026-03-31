package dao;

import model.Equipment;
import util.JDBCConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EquipmentDAO {

    // thêm thiết bị
    public boolean insert(Equipment e) {
        String sql = "INSERT INTO equipments (equipment_name, total_quantity, available_quantity, status, description) VALUES (?, ?, ?, ?, ?)";

        try (
                Connection conn = JDBCConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setString(1, e.getEquipmentName());
            ps.setInt(2, e.getTotalQuantity());
            ps.setInt(3, e.getAvailableQuantity());
            ps.setString(4, e.getStatus());
            ps.setString(5, e.getDescription());

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {
            System.out.println("Loi insert equipment: " + ex.getMessage());
            return false;
        }
    }

    // lấy tất cả
    public List<Equipment> getAll() {
        List<Equipment> list = new ArrayList<>();
        String sql = "SELECT * FROM equipments";

        try (
                Connection conn = JDBCConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                Equipment e = new Equipment();
                e.setEquipmentId(rs.getInt("equipment_id"));
                e.setEquipmentName(rs.getString("equipment_name"));
                e.setTotalQuantity(rs.getInt("total_quantity"));
                e.setAvailableQuantity(rs.getInt("available_quantity"));
                e.setStatus(rs.getString("status"));
                e.setDescription(rs.getString("description"));

                list.add(e);
            }
        } catch (SQLException e) {
            System.out.println("Loi get equipment: " + e.getMessage());
        }

        return list;
    }

    public Equipment findById(int id) {
        String sql = "SELECT * FROM equipments WHERE equipment_id = ?";

        try (
                Connection conn = JDBCConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Equipment e = new Equipment();
                e.setEquipmentId(rs.getInt("equipment_id"));
                e.setEquipmentName(rs.getString("equipment_name"));
                e.setTotalQuantity(rs.getInt("total_quantity"));
                e.setAvailableQuantity(rs.getInt("available_quantity"));
                e.setStatus(rs.getString("status"));
                e.setDescription(rs.getString("description"));
                return e;
            }

        } catch (SQLException e) {
            System.out.println("Loi find equipment: " + e.getMessage());
        }

        return null;
    }

    public boolean update(Equipment e) {
        String sql = "UPDATE equipments SET equipment_name=?, total_quantity=?, available_quantity=?, status=?, description=? WHERE equipment_id=?";

        try (
                Connection conn = JDBCConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setString(1, e.getEquipmentName());
            ps.setInt(2, e.getTotalQuantity());
            ps.setInt(3, e.getAvailableQuantity());
            ps.setString(4, e.getStatus());
            ps.setString(5, e.getDescription());
            ps.setInt(6, e.getEquipmentId());

            return ps.executeUpdate() > 0;

        } catch (SQLException ex) {
            System.out.println("Loi update equipment: " + ex.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM equipments WHERE equipment_id=?";

        try (
                Connection conn = JDBCConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Loi delete equipment: " + e.getMessage());
            return false;
        }
    }

    public List<Equipment> search(String key) {
        List<Equipment> list = new ArrayList<>();
        String sql = "SELECT * FROM equipments WHERE equipment_name LIKE ?";

        try (
                Connection conn = JDBCConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setString(1, "%" + key + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Equipment e = new Equipment();
                e.setEquipmentId(rs.getInt("equipment_id"));
                e.setEquipmentName(rs.getString("equipment_name"));
                e.setTotalQuantity(rs.getInt("total_quantity"));
                e.setAvailableQuantity(rs.getInt("available_quantity"));
                e.setStatus(rs.getString("status"));
                e.setDescription(rs.getString("description"));

                list.add(e);
            }
        } catch (SQLException e) {
            System.out.println("Loi search equipment: " + e.getMessage());
        }

        return list;
    }
}