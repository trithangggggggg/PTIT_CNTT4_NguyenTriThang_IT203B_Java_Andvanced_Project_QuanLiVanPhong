package dao;

import model.Booking;
import util.JDBCConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    // kiểm tra có booking nào bị giao thời gian ko
    public boolean isRoomConflict(int roomId, Date meetingDate, Time startTime, Time endTime) {
        String sql = "SELECT COUNT(*) " +
                "FROM bookings " +
                "WHERE room_id = ? " +
                "AND meeting_date = ? " +
                "AND booking_status IN ('PENDING', 'APPROVED') " +
                "AND (? < end_time AND ? > start_time)";

        try (
                Connection conn = JDBCConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setInt(1, roomId);
            ps.setDate(2, meetingDate);
            ps.setTime(3, startTime);
            ps.setTime(4, endTime);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.out.println("Loi kiem tra trung lich: " + e.getMessage());
        }

        return true;
    }

    // lưu booking mới
    public int insertBooking(Booking booking) {
        String sql = "INSERT INTO bookings " +
                "(employee_id, room_id, meeting_title, meeting_date, start_time, end_time, attendee_count, booking_status, preparation_status, note) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (
                Connection conn = JDBCConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)
        ) {
            ps.setInt(1, booking.getEmployeeId());
            ps.setInt(2, booking.getRoomId());
            ps.setString(3, booking.getMeetingTitle());
            ps.setDate(4, booking.getMeetingDate());
            ps.setTime(5, booking.getStartTime());
            ps.setTime(6, booking.getEndTime());
            ps.setInt(7, booking.getAttendeeCount());
            ps.setString(8, booking.getBookingStatus());
            ps.setString(9, booking.getPreparationStatus());
            ps.setString(10, booking.getNote());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.out.println("Loi them booking: " + e.getMessage());
        }

        return -1;
    }

    public List<Booking> getBookingsByEmployeeId(int employeeId) {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE employee_id = ? ORDER BY meeting_date DESC, start_time DESC";

        try (
                Connection conn = JDBCConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setInt(1, employeeId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(mapBooking(rs));
            }
        } catch (SQLException e) {
            System.out.println("Loi lay booking theo employee: " + e.getMessage());
        }

        return list;
    }

    public List<Booking> getPendingBookings() {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE booking_status = 'PENDING' ORDER BY meeting_date, start_time";

        try (
                Connection conn = JDBCConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                list.add(mapBooking(rs));
            }
        } catch (SQLException e) {
            System.out.println("Loi lay danh sach pending: " + e.getMessage());
        }

        return list;
    }

    public List<Booking> getApprovedBookingsWithoutSupport() {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings " +
                "WHERE booking_status = 'APPROVED' AND support_staff_id IS NULL " +
                "ORDER BY meeting_date, start_time";

        try (
                Connection conn = JDBCConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                list.add(mapBooking(rs));
            }
        } catch (SQLException e) {
            System.out.println("Loi lay booking da duyet chua phan cong: " + e.getMessage());
        }

        return list;
    }

    public List<Booking> getBookingsBySupportStaffId(int supportStaffId) {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE support_staff_id = ? ORDER BY meeting_date, start_time";

        try (
                Connection conn = JDBCConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setInt(1, supportStaffId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(mapBooking(rs));
            }
        } catch (SQLException e) {
            System.out.println("Loi lay booking theo support: " + e.getMessage());
        }

        return list;
    }

    public Booking findById(int bookingId) {
        String sql = "SELECT * FROM bookings WHERE booking_id = ?";

        try (
                Connection conn = JDBCConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return mapBooking(rs);
            }
        } catch (SQLException e) {
            System.out.println("Loi tim booking theo id: " + e.getMessage());
        }

        return null;
    }

    public boolean updateBookingApproval(int bookingId, String bookingStatus, String adminNote) {
        String sql = "UPDATE bookings SET booking_status = ?, admin_note = ? WHERE booking_id = ?";

        try (
                Connection conn = JDBCConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setString(1, bookingStatus);
            ps.setString(2, adminNote);
            ps.setInt(3, bookingId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Loi cap nhat phe duyet booking: " + e.getMessage());
        }

        return false;
    }

    public boolean assignSupportStaff(int bookingId, int supportStaffId) {
        String sql = "UPDATE bookings SET support_staff_id = ? WHERE booking_id = ?";

        try (
                Connection conn = JDBCConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setInt(1, supportStaffId);
            ps.setInt(2, bookingId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Loi phan cong support: " + e.getMessage());
        }

        return false;
    }

    public boolean updatePreparationStatus(int bookingId, String preparationStatus) {
        String sql = "UPDATE bookings SET preparation_status = ? WHERE booking_id = ?";

        try (
                Connection conn = JDBCConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setString(1, preparationStatus);
            ps.setInt(2, bookingId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Loi cap nhat preparation status: " + e.getMessage());
        }

        return false;
    }

    public boolean cancelBooking(int bookingId) {
        String sql = "UPDATE bookings SET booking_status = 'CANCELLED' WHERE booking_id = ?";

        try (
                Connection conn = JDBCConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setInt(1, bookingId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Loi huy booking: " + e.getMessage());
        }

        return false;
    }

    private Booking mapBooking(ResultSet rs) throws SQLException {
        Booking booking = new Booking();
        booking.setBookingId(rs.getInt("booking_id"));
        booking.setEmployeeId(rs.getInt("employee_id"));
        booking.setRoomId(rs.getInt("room_id"));
        booking.setMeetingTitle(rs.getString("meeting_title"));
        booking.setMeetingDate(rs.getDate("meeting_date"));
        booking.setStartTime(rs.getTime("start_time"));
        booking.setEndTime(rs.getTime("end_time"));
        booking.setAttendeeCount(rs.getInt("attendee_count"));
        booking.setBookingStatus(rs.getString("booking_status"));
        booking.setPreparationStatus(rs.getString("preparation_status"));

        int supportStaffId = rs.getInt("support_staff_id");
        if (rs.wasNull()) {
            booking.setSupportStaffId(null);
        } else {
            booking.setSupportStaffId(supportStaffId);
        }

        booking.setNote(rs.getString("note"));
        booking.setAdminNote(rs.getString("admin_note"));
        booking.setCreatedAt(rs.getTimestamp("created_at"));

        return booking;
    }
}