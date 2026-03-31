package util;

public class ValidationUtil {

    public static boolean isEmpty(String input) {
        return input == null || input.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    public static boolean isValidPhone(String phone) {
        return phone.matches("^0\\d{9}$");
    }

    public static boolean isPositiveNumber(int number) {
        return number > 0;
    }
}