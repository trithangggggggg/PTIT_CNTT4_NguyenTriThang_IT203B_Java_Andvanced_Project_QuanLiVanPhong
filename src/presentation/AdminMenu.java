package presentation;

import model.Equipment;
import model.Room;
import model.User;
import service.AdminService;
import service.EquipmentService;
import service.RoomService;
import model.Booking;
import service.BookingService;

import java.util.List;
import java.util.Scanner;

public class AdminMenu {

    private final RoomService roomService = new RoomService();
    private final EquipmentService equipmentService = new EquipmentService();
    private final BookingService bookingService = new BookingService();
    private final Scanner sc = new Scanner(System.in);

    public void start() {
        while (true) {
            System.out.println("\n===== ADMIN MENU =====");
            System.out.println("1. Manage Rooms");
            System.out.println("2. Manage Equipments");
            System.out.println("3. Mmanage User Accounts");
            System.out.println("4. Approve / Reject Booking");
            System.out.println("5. Assign Support Staff");
            System.out.println("0. Logout");
            System.out.print("Choose: ");

            int choice;
            try {
                String input = sc.nextLine().trim();
                if (input.isEmpty()) {
                    System.out.println("Loi - phai nhap du lieu!");
                    continue;
                }
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Vui long nhap so!");
                continue;
            }

            switch (choice) {
                case 1:
                    manageRooms();
                    break;
                case 2:
                    equipmentMenu();
                    break;
                case 3:
//                    createSupport();
                    userManagement();
                    break;
                case 4:
                    bookingApprovalMenu();
                    break;
                case 5:
                    assignSupportForBooking();
                    break;
                case 0:
                    System.out.println("Logout!");
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // case 1: =================================================
    // quan lí phòng
    private void manageRooms() {
        while (true) {
            System.out.println("\n===== ROOM MANAGEMENT =====");
            System.out.println("1. View all rooms");
            System.out.println("2. Add room");
            System.out.println("3. Update room");
            System.out.println("4. Delete room");
            System.out.println("5. Search room");
            System.out.println("0. Back");
            System.out.print("Choose: ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number!");
                continue;
            }

            switch (choice) {
                case 1:
                    showRooms(roomService.getAllRooms());
                    break;
                case 2:
                    addRoom();
                    break;
                case 3:
                    updateRoom();
                    break;
                case 4:
                    deleteRoom();
                    break;
                case 5:
                    searchRoom();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
    // hiển thị danh sách phòng
    private void showRooms(List<Room> list) {
        if (list == null || list.isEmpty()) {
            System.out.println("No rooms found!");
            return;
        }

        System.out.printf("%-5s %-15s %-10s %-15s %-20s %-12s%n",
                "ID", "Name", "Capacity", "Location", "Equipment", "Status");

        for (Room r : list) {
            System.out.printf("%-5d %-15s %-10d %-15s %-20s %-12s%n",
                    r.getRoomId(),
                    r.getRoomName(),
                    r.getCapacity(),
                    r.getLocation(),
                    r.getFixedEquipment(),
                    r.getStatus());
        }
    }
    // thêm phòng mới
    private void addRoom() {
        try {
            Room r = new Room();

            System.out.print("Room name: ");
            r.setRoomName(sc.nextLine());

            System.out.print("Capacity: ");
            r.setCapacity(Integer.parseInt(sc.nextLine()));

            System.out.print("Location: ");
            r.setLocation(sc.nextLine());

            System.out.print("Equipment: ");
            r.setFixedEquipment(sc.nextLine());

            r.setStatus("AVAILABLE");

            if (roomService.addRoom(r)) {
                System.out.println("Add success!");
            } else {
                System.out.println("Add failed!");
            }
        } catch (NumberFormatException e) {
            System.out.println("Capacity must be a number!");
        }
    }
    // cập nhật thông tin phòng
    private void updateRoom() {
        try {
            System.out.print("Enter room ID: ");
            int id = Integer.parseInt(sc.nextLine());

            Room old = roomService.findById(id);
            if (old == null) {
                System.out.println("Room not found!");
                return;
            }

            System.out.println("Old info:");
            showRooms(List.of(old));

            System.out.print("New name: ");
            old.setRoomName(sc.nextLine());

            System.out.print("New capacity: ");
            old.setCapacity(Integer.parseInt(sc.nextLine()));

            System.out.print("New location: ");
            old.setLocation(sc.nextLine());

            System.out.print("New equipment: ");
            old.setFixedEquipment(sc.nextLine());

            if (roomService.updateRoom(old)) {
                System.out.println("Update success!");
            } else {
                System.out.println("Update failed!");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter valid number!");
        }
    }
    // xóa phòng
    private void deleteRoom() {
        try {
            System.out.print("Enter room ID: ");
            int id = Integer.parseInt(sc.nextLine());

            System.out.print("Are you sure? (y/n): ");
            String confirm = sc.nextLine();

            if (confirm.equalsIgnoreCase("y")) {
                if (roomService.deleteRoom(id)) {
                    System.out.println("Delete success!");
                } else {
                    System.out.println("Delete failed!");
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Room ID must be a number!");
        }
    }
    // tìm kiếm phòng theo tên hoặc thiết bị
    private void searchRoom() {
        System.out.print("Enter keyword: ");
        String key = sc.nextLine();
        showRooms(roomService.search(key));
    }


    // case 2: =================================================
    // quan lí thiết bị
    private void equipmentMenu() {
        while (true) {
            System.out.println("\n===== EQUIPMENT MANAGEMENT =====");
            System.out.println("1. View all equipments");
            System.out.println("2. Add equipment");
            System.out.println("3. Update equipment");
            System.out.println("4. Delete equipment");
            System.out.println("5. Search equipment");
            System.out.println("6. Update available quantity");
            System.out.println("0. Back");
            System.out.print("Choose: ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number!");
                continue;
            }

            switch (choice) {
                case 1:
                    showEquipments(equipmentService.getAll());
                    break;
                case 2:
                    addEquipment();
                    break;
                case 3:
                    updateEquipment();
                    break;
                case 4:
                    deleteEquipment();
                    break;
                case 5:
                    searchEquipment();
                    break;
                case 6:
                    updateAvailableQuantity();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
    // hiển thị danh sách thiết bị
    private void showEquipments(List<Equipment> list) {
        if (list == null || list.isEmpty()) {
            System.out.println("No equipments found!");
            return;
        }

        System.out.printf("%-5s %-20s %-10s %-12s %-15s %-25s%n",
                "ID", "Name", "Total", "Available", "Status", "Description");

        for (Equipment e : list) {
            System.out.printf("%-5d %-20s %-10d %-12d %-15s %-25s%n",
                    e.getEquipmentId(),
                    e.getEquipmentName(),
                    e.getTotalQuantity(),
                    e.getAvailableQuantity(),
                    e.getStatus(),
                    e.getDescription());
        }
    }
    // thêm thiết bị mới
    private void addEquipment() {
        try {
            Equipment e = new Equipment();

            System.out.print("Equipment name: ");
            e.setEquipmentName(sc.nextLine());

            System.out.print("Total quantity: ");
            e.setTotalQuantity(Integer.parseInt(sc.nextLine()));

            System.out.print("Available quantity: ");
            e.setAvailableQuantity(Integer.parseInt(sc.nextLine()));

            System.out.print("Status (ACTIVE / MAINTENANCE / BROKEN): ");
            e.setStatus(sc.nextLine().trim().toUpperCase());

            System.out.print("Description: ");
            e.setDescription(sc.nextLine());

            if (equipmentService.add(e)) {
                System.out.println("Add equipment success!");
            } else {
                System.out.println("Add equipment failed!");
            }
        } catch (NumberFormatException e) {
            System.out.println("Quantity must be a number!");
        }
    }
    // cập nhật thông tin thiết bị
    private void updateEquipment() {
        try {
            System.out.print("Enter equipment ID: ");
            int id = Integer.parseInt(sc.nextLine());

            Equipment old = equipmentService.find(id);
            if (old == null) {
                System.out.println("Equipment not found!");
                return;
            }

            System.out.println("Old info:");
            showEquipments(List.of(old));

            System.out.print("New equipment name: ");
            old.setEquipmentName(sc.nextLine());

            System.out.print("New total quantity: ");
            old.setTotalQuantity(Integer.parseInt(sc.nextLine()));

            System.out.print("New available quantity: ");
            old.setAvailableQuantity(Integer.parseInt(sc.nextLine()));

            System.out.print("New status (ACTIVE / MAINTENANCE / BROKEN): ");
            old.setStatus(sc.nextLine().trim().toUpperCase());

            System.out.print("New description: ");
            old.setDescription(sc.nextLine());

            if (equipmentService.update(old)) {
                System.out.println("Update equipment success!");
            } else {
                System.out.println("Update equipment failed!");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter valid numeric data!");
        }
    }
    // xóa thiết bị
    private void deleteEquipment() {
        try {
            System.out.print("Enter equipment ID: ");
            int id = Integer.parseInt(sc.nextLine());

            System.out.print("Are you sure? (y/n): ");
            String confirm = sc.nextLine();

            if (confirm.equalsIgnoreCase("y")) {
                if (equipmentService.delete(id)) {
                    System.out.println("Delete equipment success!");
                } else {
                    System.out.println("Delete equipment failed!");
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Equipment ID must be a number!");
        }
    }
    // tìm kiếm thiết bị theo tên hoặc mô tả
    private void searchEquipment() {
        System.out.print("Enter keyword: ");
        String key = sc.nextLine();
        showEquipments(equipmentService.search(key));
    }
    // cập nhật số lượng thiết bị có sẵn (khi có booking được duyệt hoặc bị hủy)
    private void updateAvailableQuantity() {
        try {
            System.out.print("Nhap id thiet bi: ");
            int id = Integer.parseInt(sc.nextLine());

            Equipment equipment = equipmentService.find(id);
            if (equipment == null) {
                System.out.println("Khong tim thay thiet bi!");
                return;
            }

            System.out.println("So luong dang co: " + equipment.getAvailableQuantity());
            System.out.println("Tong so luong: " + equipment.getTotalQuantity());

            System.out.print("Nhap so luong moi: ");
            int newQuantity = Integer.parseInt(sc.nextLine());

            equipment.setAvailableQuantity(newQuantity);

            if (equipmentService.update(equipment)) {
                System.out.println("Cap nhat thanh cong!");
            } else {
                System.out.println("Cap nhat that bai!");
            }
        } catch (NumberFormatException e) {
            System.out.println("Vui long nhap so hop le!");
        }
    }


    // case 3:  =================================================
    // menu
    private void userManagement() {
        while (true) {
            System.out.println("\n===== USER MANAGEMENT =====");
            System.out.println("1. Show user list");
            System.out.println("2. Create Support Staff");
            System.out.println("3. Create Admin");
            System.out.println("0. Back");
            System.out.print("Choose: ");

            int choice;
            try {
                String input = sc.nextLine().trim();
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
                    showUsers();
                    break;
                case 2:
                    createSupport();
                    break;
                case 3:
                    createAdmin();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Lua chon khong hop le!");
            }
        }
    }
    // hiển thị danh sách user
    private void showUsers() {
        List<User> list = new AdminService().getAllUsers();

        if (list == null || list.isEmpty()) {
            System.out.println("Khong co nguoi dung nao!");
            return;
        }

        System.out.printf("%-5s %-20s %-15s %-15s%n",
                "ID", "Username", "Role", "Status");

        for (User u : list) {
            System.out.printf("%-5d %-20s %-15s %-15s%n",
                    u.getUserId(),
                    u.getUsername(),
                    u.getRole(),
                    u.getStatus());
        }
    }
    // tạo tài khoản support
    private void createSupport() {
        System.out.println("=== Create Support Staff ===");

        System.out.print("Username: ");
        String username = sc.nextLine();

        System.out.print("Password: ");
        String password = sc.nextLine();

        System.out.print("Full Name: ");
        String name = sc.nextLine();

        System.out.print("Email: ");
        String email = sc.nextLine();

        System.out.print("Phone: ");
        String phone = sc.nextLine();

        System.out.print("Department: ");
        String dep = sc.nextLine();

        boolean ok = new AdminService().createSupport(username, password, name, email, phone, dep);

        System.out.println(ok ? "Created successfully!" : "Create failed!");
    }
    // tạo tài khoản admin
    private void createAdmin() {
        System.out.println("=== Create Admin ===");

        try {
            System.out.print("Username: ");
            String username = sc.nextLine().trim();
            if (username.isEmpty()) {
                System.out.println("Loi - phai nhap du lieu!");
                return;
            }

            System.out.print("Password: ");
            String password = sc.nextLine().trim();
            if (password.isEmpty()) {
                System.out.println("Loi - phai nhap du lieu!");
                return;
            }

            System.out.print("Full Name: ");
            String name = sc.nextLine().trim();
            if (name.isEmpty()) {
                System.out.println("Loi - phai nhap du lieu!");
                return;
            }

            System.out.print("Email: ");
            String email = sc.nextLine().trim();
            if (email.isEmpty()) {
                System.out.println("Loi - phai nhap du lieu!");
                return;
            }

            System.out.print("Phone: ");
            String phone = sc.nextLine().trim();
            if (phone.isEmpty()) {
                System.out.println("Loi - phai nhap du lieu!");
                return;
            }

            System.out.print("Department: ");
            String dep = sc.nextLine().trim();
            if (dep.isEmpty()) {
                System.out.println("Loi - phai nhap du lieu!");
                return;
            }

            boolean ok = new AdminService().createAdmin(username, password, name, email, phone, dep);

            if (ok) {
                System.out.println("Tao admin thanh cong!");
            } else {
                System.out.println("Tao admin that bai!");
            }

        } catch (Exception e) {
            System.out.println("Co loi xay ra: " + e.getMessage());
        }
    }

    // case 4 :=================================================
    //  duyệt hoặc từ chối booking
    private void bookingApprovalMenu() {
        while (true) {
            System.out.println("\n===== BOOKING APPROVAL =====");
            System.out.println("1. View pending bookings");
            System.out.println("2. Approve booking");
            System.out.println("3. Reject booking");
            System.out.println("0. Back");
            System.out.print("Choose: ");

            int choice;
            try {
                String input = sc.nextLine().trim();
                if (input.isEmpty()) {
                    System.out.println("Loi - phai nhap du lieu!");
                    continue;
                }
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Vui long nhap so!");
                continue;
            }

            switch (choice) {
                case 1:
                    showBookings(bookingService.getPendingBookings());
                    break;
                case 2:
                    approveBooking();
                    break;
                case 3:
                    rejectBooking();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Lua chon khong hop le!");
            }
        }
    }
    // duyệt booking
    private void approveBooking() {
        List<Booking> list = bookingService.getPendingBookings();
        showBookings(list);

        if(list == null || list.isEmpty()) {
            return;
        }

        try {
            System.out.print("Nhap booking id can duyet: ");
            String idStr = sc.nextLine().trim();
            if (idStr.isEmpty()) {
                System.out.println("Loi - phai nhap du lieu!");
                return;
            }

            int bookingId = Integer.parseInt(idStr);
            if (bookingId <= 0) {
                System.out.println("Loi - phai nhap so duong!");
                return;
            }

            System.out.print("Nhap admin note: ");
            String adminNote = sc.nextLine().trim();

            boolean ok = bookingService.approveBooking(bookingId, adminNote);
            System.out.println(ok ? "Duyet booking thanh cong!" : "Duyet booking that bai!");

        } catch (NumberFormatException e) {
            System.out.println("Loi - phai nhap so!");
        }
    }
    // từ chối booking
    private void rejectBooking() {
        List<Booking> list = bookingService.getPendingBookings();
        showBookings(list);

        if(list == null || list.isEmpty()) {
            return;
        }

        try {
            System.out.print("Nhap booking id can tu choi: ");
            String idStr = sc.nextLine().trim();
            if (idStr.isEmpty()) {
                System.out.println("Loi - phai nhap du lieu!");
                return;
            }

            int bookingId = Integer.parseInt(idStr);
            if (bookingId <= 0) {
                System.out.println("Loi - phai nhap so duong!");
                return;
            }

            System.out.print("Nhap ly do/Admin note: ");
            String adminNote = sc.nextLine().trim();

            boolean ok = bookingService.rejectBooking(bookingId, adminNote);
            System.out.println(ok ? "Tu choi booking thanh cong!" : "Tu choi booking that bai!");

        } catch (NumberFormatException e) {
            System.out.println("Loi - phai nhap so!");
        }
    }
    // hiển thị danh sách booking
    private void showBookings(List<Booking> list) {
        if (list == null || list.isEmpty()) {
            System.out.println("Khong co booking nao!");
            return;
        }

        System.out.printf("%-5s %-7s %-7s %-20s %-12s %-10s %-10s %-12s %-18s %-10s%n",
                "ID", "Emp", "Room", "Title", "Date", "Start", "End", "Status", "Preparation", "Support");

        for (Booking b : list) {
            System.out.printf("%-5d %-7d %-7d %-20s %-12s %-10s %-10s %-12s %-18s %-10s%n",
                    b.getBookingId(),
                    b.getEmployeeId(),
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


    // case 5: =================================================
    // phân công support cho booking đã được duyệt nhưng chưa có support
    private void assignSupportForBooking() {
        List<Booking> list = bookingService.getApprovedBookingsWithoutSupport();
        showBookings(list);

        if (list == null || list.isEmpty()) {
            return;
        }

        try {
            System.out.print("Nhap booking id can phan cong support: ");
            String bookingIdStr = sc.nextLine().trim();
            if (bookingIdStr.isEmpty()) {
                System.out.println("Loi - phai nhap du lieu!");
                return;
            }
            int bookingId = Integer.parseInt(bookingIdStr);
            if (bookingId <= 0) {
                System.out.println("Loi - phai nhap so duong!");
                return;
            }

            System.out.print("Nhap support staff id: ");
            String supportIdStr = sc.nextLine().trim();
            if (supportIdStr.isEmpty()) {
                System.out.println("Loi - phai nhap du lieu!");
                return;
            }
            int supportStaffId = Integer.parseInt(supportIdStr);
            if (supportStaffId <= 0) {
                System.out.println("Loi - phai nhap so duong!");
                return;
            }

            boolean ok = bookingService.assignSupportStaff(bookingId, supportStaffId);
            System.out.println(ok ? "Phan cong support thanh cong!" : "Phan cong support that bai!");

        } catch (NumberFormatException e) {
            System.out.println("Loi - phai nhap so!");
        }
    }
}