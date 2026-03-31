package service;

import dao.UserDAO;
import model.User;
import util.PasswordHash;

import java.util.List;

public class AdminService {

    private UserDAO userDAO = new UserDAO();

    // Admin tạo tài khoản cho nhân viên hỗ trợ
    public boolean createSupport(String username, String password, String fullName,
                                 String email, String phone, String department) {

        if (userDAO.findByUsername(username) != null) {
            System.out.println("Username da ton tai!");
            return false;
        }

        String hash = PasswordHash.hashPassword(password);

        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(hash);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setDepartment(department);
        user.setRole("SUPPORT");

        return userDAO.insertUser(user);
    }


    // Admin xem danh sách tất cả nhân viên và nhân viên hỗ trợ
    public List<User> getAllUsers() {
        return new UserDAO().getAllUsers();
    }

    // Admin tạo tài khoản cho admin khác
    public boolean createAdmin(String username, String password, String name,
                               String email, String phone, String dep) {

        if (userDAO.findByUsername(username) != null) {
            System.out.println("Username da ton tai!");
            return false;
        }

        String hash = PasswordHash.hashPassword(password);
        return userDAO.insertAdmin(username, hash, name, email, phone, dep);
    }
}
