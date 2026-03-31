package dao;

import model.User;
import util.JDBCConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    // Đăng ký
    public boolean insertUser(User user) {
        String sql = "INSERT INTO users (username, password_hash, full_name, email, phone, department, role) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (
                Connection conn = JDBCConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getEmail());
            ps.setString(5, user.getPhone());
            ps.setString(6, user.getDepartment());
            ps.setString(7, user.getRole());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Loi insert user: " + e.getMessage());
            return false;
        }
    }

    // Tìm theo username (login)
    public User findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = JDBCConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return mapResultSetToUser(rs);
            }

        } catch (SQLException e) {
            System.out.println("Loi find user: " + e.getMessage());
        }

        return null;
    }

    // Map dữ liệu
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();

        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setDepartment(rs.getString("department"));
        user.setRole(rs.getString("role"));
        user.setStatus(rs.getString("status"));
        user.setCreatedAt(rs.getTimestamp("created_at"));

        return user;
    }

    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY user_id";

        try (
                Connection conn = JDBCConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                list.add(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            System.out.println("Loi lay danh sach user: " + e.getMessage());
        }

        return list;
    }

    public boolean insertAdmin(String username, String passwordHash, String fullName,
                               String email, String phone, String department) {
        String sql = "INSERT INTO users (username, password_hash, full_name, email, phone, department, role) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (
                Connection conn = JDBCConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            ps.setString(3, fullName);
            ps.setString(4, email);
            ps.setString(5, phone);
            ps.setString(6, department);
            ps.setString(7, "ADMIN");

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Loi insert admin: " + e.getMessage());
            return false;
        }
    }
}