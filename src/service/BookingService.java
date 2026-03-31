package service;

import dao.BookingDAO;
import dao.RoomDAO;
import model.Booking;
import model.Room;

import java.sql.Date;
import java.util.List;

public class BookingService {

    private final BookingDAO bookingDAO = new BookingDAO();
    private final RoomDAO roomDAO = new RoomDAO();

    public boolean createBooking(Booking booking) {
        if (booking == null) {
            System.out.println("Du lieu booking khong hop le!");
            return false;
        }

        if (booking.getRoomId() <= 0) {
            System.out.println("Id phong phai la so duong!");
            return false;
        }

        if (booking.getMeetingTitle() == null || booking.getMeetingTitle().trim().isEmpty()) {
            System.out.println("Ban phai nhap ten cuoc hop!");
            return false;
        }

        if (booking.getAttendeeCount() <= 0) {
            System.out.println("So nguoi tham gia phai la so duong!");
            return false;
        }

        if (booking.getMeetingDate() == null || booking.getStartTime() == null || booking.getEndTime() == null) {
            System.out.println("Ngay gio hop khong hop le!");
            return false;
        }

        Date today = new Date(System.currentTimeMillis());
        if (booking.getMeetingDate().before(today)) {
            System.out.println("Khong duoc dat lich trong qua khu!");
            return false;
        }

        if (!booking.getStartTime().before(booking.getEndTime())) {
            System.out.println("Gio bat dau phai nho hon gio ket thuc!");
            return false;
        }

        Room room = roomDAO.findById(booking.getRoomId());
        if (room == null) {
            System.out.println("Khong tim thay phong!");
            return false;
        }

        if (!"AVAILABLE".equalsIgnoreCase(room.getStatus())) {
            System.out.println("Phong hien khong kha dung!");
            return false;
        }

        if (booking.getAttendeeCount() > room.getCapacity()) {
            System.out.println("So nguoi vuot qua suc chua cua phong!");
            return false;
        }

        boolean isConflict = bookingDAO.isRoomConflict(
                booking.getRoomId(),
                booking.getMeetingDate(),
                booking.getStartTime(),
                booking.getEndTime()
        );

        if (isConflict) {
            System.out.println("Phong da co lich trong khoang thoi gian nay !");
            return false;
        }

        booking.setBookingStatus("PENDING");
        booking.setPreparationStatus("NOT_STARTED");

        int bookingId = bookingDAO.insertBooking(booking);
        return bookingId > 0;
    }

    public List<Booking> getMyBookings(int employeeId) {
        return bookingDAO.getBookingsByEmployeeId(employeeId);
    }

    public List<Booking> getPendingBookings() {
        return bookingDAO.getPendingBookings();
    }

    public List<Booking> getApprovedBookingsWithoutSupport() {
        return bookingDAO.getApprovedBookingsWithoutSupport();
    }

    public List<Booking> getSupportTasks(int supportStaffId) {
        return bookingDAO.getBookingsBySupportStaffId(supportStaffId);
    }

    public Booking findById(int bookingId) {
        return bookingDAO.findById(bookingId);
    }

    public boolean approveBooking(int bookingId, String adminNote) {
        Booking booking = bookingDAO.findById(bookingId);

        if (booking == null) {
            System.out.println("Khong tim thay booking!");
            return false;
        }

        if (!"PENDING".equalsIgnoreCase(booking.getBookingStatus())) {
            System.out.println("Chi booking dang PENDING moi duoc duyet!");
            return false;
        }

        return bookingDAO.updateBookingApproval(bookingId, "APPROVED", adminNote);
    }

    public boolean rejectBooking(int bookingId, String adminNote) {
        Booking booking = bookingDAO.findById(bookingId);

        if (booking == null) {
            System.out.println("Khong tim thay booking!");
            return false;
        }

        if (!"PENDING".equalsIgnoreCase(booking.getBookingStatus())) {
            System.out.println("Chi booking dang PENDING moi bi tu choi!");
            return false;
        }

        return bookingDAO.updateBookingApproval(bookingId, "REJECTED", adminNote);
    }

    public boolean assignSupportStaff(int bookingId, int supportStaffId) {
        Booking booking = bookingDAO.findById(bookingId);

        if (booking == null) {
            System.out.println("Khong tim thay booking!");
            return false;
        }

        if (!"APPROVED".equalsIgnoreCase(booking.getBookingStatus())) {
            System.out.println("Chi booking da APPROVED moi duoc phan cong support!");
            return false;
        }

        return bookingDAO.assignSupportStaff(bookingId, supportStaffId);
    }

    public boolean updatePreparationStatus(int bookingId, int supportStaffId, String preparationStatus) {
        Booking booking = bookingDAO.findById(bookingId);

        if (booking == null) {
            System.out.println("Khong tim thay booking!");
            return false;
        }

        if (booking.getSupportStaffId() == null || booking.getSupportStaffId() != supportStaffId) {
            System.out.println("Ban khong duoc cap nhat booking nay!");
            return false;
        }

        if (!"APPROVED".equalsIgnoreCase(booking.getBookingStatus())) {
            System.out.println("Chi booking da APPROVED moi duoc cap nhat trang thai chuan bi!");
            return false;
        }

        if (!"PREPARING".equals(preparationStatus)
                && !"READY".equals(preparationStatus)
                && !"MISSING_EQUIPMENT".equals(preparationStatus)) {
            System.out.println("Preparation status khong hop le!");
            return false;
        }

        return bookingDAO.updatePreparationStatus(bookingId, preparationStatus);
    }

    public boolean cancelMyBooking(int bookingId, int employeeId) {
        Booking booking = bookingDAO.findById(bookingId);

        if (booking == null) {
            System.out.println("Khong tim thay booking!");
            return false;
        }

        if (booking.getEmployeeId() != employeeId) {
            System.out.println("Ban khong duoc huy booking cua nguoi khac!");
            return false;
        }

        if ("REJECTED".equalsIgnoreCase(booking.getBookingStatus())
                || "CANCELLED".equalsIgnoreCase(booking.getBookingStatus())
                || "COMPLETED".equalsIgnoreCase(booking.getBookingStatus())) {
            System.out.println("Booking nay khong the huy!");
            return false;
        }

        return bookingDAO.cancelBooking(bookingId);
    }
}