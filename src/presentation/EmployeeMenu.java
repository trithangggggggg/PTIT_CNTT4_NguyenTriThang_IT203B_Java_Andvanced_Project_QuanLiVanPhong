package presentation;

import model.Booking;
import model.User;
import service.BookingService;

import java.sql.Date;
import java.sql.Time;
import java.util.List;
import java.util.Scanner;

public class EmployeeMenu {

    private final Scanner sc = new Scanner(System.in);
    private final BookingService bookingService = new BookingService();

    public void start(User user) {
        while (true) {
            System.out.println("\n===== EMPLOYEE MENU =====");
            System.out.println("1. Dat phong");
            System.out.println("2. Xem lich hop cua toi");
            System.out.println("3. Kiem tra phong da san sang chua");
            System.out.println("4. Huy booking cua toi");
            System.out.println("0. Logout");
            System.out.print("Choose: ");

            int choice;
            try {
                String input = sc.nextLine();
                if (input.isEmpty()) {
                    System.out.println("Loi - phai nhap du lieu!");
                    continue;
                }
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Loi - phai nhap so!");
                continue;
            }

            switch (choice) {
                case 1:
                    bookRoom(user);
                    break;
                case 2:
                    viewMyBookings(user);
                    break;
                case 3:
                    checkReadyStatus(user);
                    break;
                case 4:
                    cancelMyBooking(user);
                    break;
                case 0:
                    System.out.println("Logout!");
                    return;
                default:
                    System.out.println("Lua chon khong hop le!");
            }
        }
    }
    // dat phong hop
    private void bookRoom(User user) {
        try {
            System.out.println("\n===== DAT PHONG =====");

            System.out.print("Nhap id phong: ");
            String roomIdStr = sc.nextLine().trim();
            if (roomIdStr.isEmpty()) {
                System.out.println("Loi - phai nhap du lieu!");
                return;
            }
            int roomId = Integer.parseInt(roomIdStr);
            if (roomId <= 0) {
                System.out.println("Loi - phai nhap so duong!");
                return;
            }

            System.out.print("Nhap ten cuoc hop: ");
            String meetingTitle = sc.nextLine().trim();
            if (meetingTitle.isEmpty()) {
                System.out.println("Loi - phai nhap du lieu!");
                return;
            }

            System.out.print("Nhap ngay hop (yyyy-mm-dd): ");
            String dateStr = sc.nextLine().trim();
            if (dateStr.isEmpty()) {
                System.out.println("Loi - phai nhap du lieu!");
                return;
            }

            System.out.print("Nhap gio bat dau (hh:mm:ss): ");
            String startStr = sc.nextLine().trim();
            if (startStr.isEmpty()) {
                System.out.println("Loi - phai nhap du lieu!");
                return;
            }

            System.out.print("Nhap gio ket thuc (hh:mm:ss): ");
            String endStr = sc.nextLine().trim();
            if (endStr.isEmpty()) {
                System.out.println("Loi - phai nhap du lieu!");
                return;
            }

            System.out.print("Nhap so nguoi tham gia: ");
            String attendeeStr = sc.nextLine().trim();
            if (attendeeStr.isEmpty()) {
                System.out.println("Loi - phai nhap du lieu!");
                return;
            }
            int attendeeCount = Integer.parseInt(attendeeStr);
            if (attendeeCount <= 0) {
                System.out.println("Loi - phai nhap so duong!");
                return;
            }

            System.out.print("Nhap ghi chu: ");
            String note = sc.nextLine().trim();

            Booking booking = new Booking();
            booking.setEmployeeId(user.getUserId());
            booking.setRoomId(roomId);
            booking.setMeetingTitle(meetingTitle);
            booking.setMeetingDate(Date.valueOf(dateStr));
            booking.setStartTime(Time.valueOf(startStr));
            booking.setEndTime(Time.valueOf(endStr));
            booking.setAttendeeCount(attendeeCount);
            booking.setNote(note);

            boolean success = bookingService.createBooking(booking);

            if (success) {
                System.out.println("Dat phong thanh cong! Trang thai: PENDING");
            } else {
                System.out.println("Dat phong that bai!");
            }

        } catch (NumberFormatException e) {
            System.out.println("Loi - phai nhap so!");
        } catch (IllegalArgumentException e) {
            System.out.println("Loi - du lieu ngay/gio khong dung!");
        } catch (Exception e) {
            System.out.println("Co loi xay ra: " + e.getMessage());
        }
    }
    // xem lich hop cua minh
    private void viewMyBookings(User user) {
        List<Booking> list = bookingService.getMyBookings(user.getUserId());

        if (list == null || list.isEmpty()) {
            System.out.println("Ban chua co booking nao!");
            return;
        }

        System.out.println("\n===== LICH HOP CUA TOI =====");
        System.out.printf("%-5s %-7s %-20s %-12s %-10s %-10s %-10s %-18s %-10s%n",
                "ID", "Room", "Title", "Date", "Start", "End", "Status", "Preparation", "Support");

        for (Booking b : list) {
            System.out.printf("%-5d %-7d %-20s %-12s %-10s %-10s %-10s %-18s %-10s%n",
                    b.getBookingId(),
                    b.getRoomId(),
                    b.getMeetingTitle(),
                    b.getMeetingDate(),
                    b.getStartTime(),
                    b.getEndTime(),
                    b.getBookingStatus(),
                    b.getPreparationStatus(),
                    b.getSupportStaffId() == null ? "None" : b.getSupportStaffId());
        }
    }
    // kiem tra phong da san sang chua
    private void checkReadyStatus(User user) {
        viewMyBookings(user);

        try {
            System.out.print("Nhap booking id can kiem tra: ");
            String input = sc.nextLine().trim();

            if (input.isEmpty()) {
                System.out.println("Loi - phai nhap du lieu!");
                return;
            }

            int bookingId = Integer.parseInt(input);
            if (bookingId <= 0) {
                System.out.println("Loi - phai nhap so duong!");
                return;
            }

            Booking booking = bookingService.findById(bookingId);

            if (booking == null) {
                System.out.println("Khong tim thay booking!");
                return;
            }

            if (booking.getEmployeeId() != user.getUserId()) {
                System.out.println("Ban chi duoc xem booking cua minh!");
                return;
            }

            System.out.println("Booking status: " + booking.getBookingStatus());
            System.out.println("Preparation status: " + booking.getPreparationStatus());

            if ("READY".equalsIgnoreCase(booking.getPreparationStatus())) {
                System.out.println("Phong da READY, co the bat dau hop.");
            } else {
                System.out.println("Phong chua san sang.");
            }

        } catch (NumberFormatException e) {
            System.out.println("Loi - phai nhap so!");
        }
    }
    // huy booking cua minh
    private void cancelMyBooking(User user) {
        viewMyBookings(user);

        try {
            System.out.print("Nhap booking id can huy: ");
            String input = sc.nextLine().trim();

            if (input.isEmpty()) {
                System.out.println("Loi - phai nhap du lieu!");
                return;
            }

            int bookingId = Integer.parseInt(input);
            if (bookingId <= 0) {
                System.out.println("Loi - phai nhap so duong!");
                return;
            }

            boolean ok = bookingService.cancelMyBooking(bookingId, user.getUserId());
            System.out.println(ok ? "Huy booking thanh cong!" : "Huy booking that bai!");

        } catch (NumberFormatException e) {
            System.out.println("Loi - phai nhap so!");
        }
    }
}