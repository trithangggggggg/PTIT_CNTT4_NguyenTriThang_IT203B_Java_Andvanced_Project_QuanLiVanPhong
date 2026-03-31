package presentation;

import model.User;
import service.AdminService;
import service.AuthService;

import java.util.Scanner;

public class AuthMenu {

    private AuthService authService = new AuthService();
    private Scanner scanner = new Scanner(System.in);

    public void start() {
        while (true) {
            System.out.println("\n===== LOGIN SYSTEM =====");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("0. Exit");
            System.out.print("Choose: ");

            int choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {
                case 1:
                    login();
                    break;
                case 2:
                    register();
                    break;
                case 0:
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println(" Lưaj chọn không hợp lệ !");
            }
        }
    }

    private void login() {
        System.out.print("Username: ");
        String username = scanner.nextLine();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        User user = authService.login(username, password);

        if (user != null) {
            System.out.println("Login success!");

            // phân quyền
            switch (user.getRole()) {
                case "ADMIN":
                    System.out.println("Welcome Admin!");
                    new AdminMenu().start();
                    break;
                case "SUPPORT":
                    System.out.println("Welcome Support Staff!");
                    // gọi SupportMenu
                    break;
                case "EMPLOYEE":
                    System.out.println("Welcome Employee!");
                    new EmployeeMenu().start(user);
                    break;
            }

        } else {
            System.out.println("Login that bai !");
        }
    }

    private void register() {
        System.out.println("=== Register ===");

        System.out.print("Username: ");
        String username = scanner.nextLine();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        System.out.print("Full Name: ");
        String fullName = scanner.nextLine();

        System.out.print("Email: ");
        String email = scanner.nextLine();

        System.out.print("Phone: ");
        String phone = scanner.nextLine();

        System.out.print("Department: ");
        String department = scanner.nextLine();

        boolean success = authService.register(
                username, password, fullName, email, phone, department
        );

        if (success) {
            System.out.println("Register success!");
        } else {
            System.out.println("Register failed!");
        }
    }
}