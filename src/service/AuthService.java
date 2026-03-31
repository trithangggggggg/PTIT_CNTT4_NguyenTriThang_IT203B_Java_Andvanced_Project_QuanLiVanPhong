package service;

import dao.UserDAO;
import model.User;
import util.PasswordHash;

public class AuthService {

    private UserDAO userDAO = new UserDAO();

    // Đăng ký (chỉ dành cho EMPLOYEE)
    public boolean register(String username, String password, String fullName,
                            String email, String phone, String department) {

        // kiểm tra username đã tồn tại chưa
        if (userDAO.findByUsername(username) != null) {
            System.out.println("Username da ton tai!");
            return false;
        }

        // hash password
        String hashedPassword = PasswordHash.hashPassword(password);

        // tạo object user
        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(hashedPassword);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setDepartment(department);
        user.setRole("EMPLOYEE"); // mặc định

        return userDAO.insertUser(user);
    }

    // Đăng nhập
    public User login(String username, String password) {

        User user = userDAO.findByUsername(username);

        if (user == null) {
            System.out.println("Sai username!");
            return null;
        }

        // check password
        if (!PasswordHash.checkPassword(password, user.getPasswordHash())) {
            System.out.println("Sai password!");
            return null;
        }

        return user;
    }
}