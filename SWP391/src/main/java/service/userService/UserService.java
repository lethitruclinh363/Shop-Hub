package service.userService;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Random;

import dao.userDAO.UserDAO;
import model.User;
import utils.EmailUtil;

public class UserService {

    private final UserDAO userDAO = new UserDAO();

    /**
     * Hash password bằng MD5 để lưu vào database
     */
    public String hashMD5(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(password.getBytes());
            
            // Chuyển byte array sang hex string
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            throw new RuntimeException("MD5 algorithm not found", e);
        }
    }
    
    /**
     * Xác thực password bằng cách so sánh MD5 hash
     */
    public boolean verifyPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) {
            return false;
        }
        String hashedInput = hashMD5(plainPassword);
        return hashedInput.equalsIgnoreCase(hashedPassword);
    }

    /**
     * Tạo mật khẩu ngẫu nhiên 10 ký tự
     */
    public String generateRandomPassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789@#$%";
        Random rnd = new Random();
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < 10; i++) {
            sb.append(chars.charAt(rnd.nextInt(chars.length())));
        }

        return sb.toString();
    }

    /**
     * Validate dữ liệu khi tạo user mới
     * @return null nếu hợp lệ, chuỗi thông báo lỗi nếu không hợp lệ
     */
    public String validateCreate(User u) {

        // Validate Username: không được để trống, chỉ cho phép chữ, số, underscore, dấu gạch ngang
        if (u.getUsername() == null || u.getUsername().trim().isEmpty()) {
            return "Username is required.";
        }
        
        String username = u.getUsername().trim();
        if (!username.matches("^[a-zA-Z0-9_-]+$")) {
            return "Username may only include letters, numbers, underscores, and hyphens.";
        }

        if (userDAO.usernameExists(username)) {
            return "Username already exists.";
        }

        // Validate FullName: không được để trống, chỉ cho phép chữ cái và khoảng trắng
        if (u.getFullName() == null || u.getFullName().trim().isEmpty()) {
            return "Full name is required.";
        }
        
        String fullName = u.getFullName().trim();
        if (!fullName.matches("^[a-zA-ZÀ-ỹ\\s]+$")) {
            return "Full name may only include letters and spaces.";
        }

        if (u.getEmail() == null || u.getEmail().trim().isEmpty()) {
            return "Email is required.";
        }
        
        String email = u.getEmail().trim().toLowerCase();
        if (!email.endsWith("@gmail.com") || !email.matches("^[a-zA-Z0-9._-]+@gmail\\.com$")) {
            return "Email must use the @gmail.com format.";
        }

        if (userDAO.emailExists(email)) {
            return "Email already exists.";
        }

        // Validate Phone: không được để trống, phải là 10 số bắt đầu bằng 0
        if (u.getPhone() == null || u.getPhone().trim().isEmpty()) {
            return "Phone number is required.";
        }
        
        String phone = u.getPhone().trim();
        // Kiểm tra chỉ chứa số
        if (!phone.matches("^\\d+$")) {
            return "Phone number must contain digits only.";
        }
        // Kiểm tra format: 10 số bắt đầu bằng 0
        if (!phone.matches("^0[0-9]{9}$")) {
            return "Phone number must be 10 digits and start with 0.";
        }

        // Kiểm tra số điện thoại đã tồn tại chưa
        if (userDAO.phoneExists(phone)) {
            return "Phone number already exists.";
        }

        // Validate Role: phải có role
        if (u.getRole() == null || u.getRole().getName() == null || u.getRole().getName().trim().isEmpty()) {
            return "Role is required. Please select one.";
        }

        return null;
    }

    /**
     * Tạo user mới: validate, tạo mật khẩu, hash, lưu DB, gửi email
     * @return "SUCCESS" nếu thành công, chuỗi thông báo lỗi nếu thất bại
     */
    public String createUser(User u) {

        String error = validateCreate(u);
        if (error != null) {
            return error;
        }

        try {
            String plainPassword = generateRandomPassword();

            String hashed = hashMD5(plainPassword);
            u.setPasswordHash(hashed);

            u.setStatus((byte) 1);

            boolean success = userDAO.createUser(u);

            if (!success) {
                return "Error creating user in database.";
            }

            // Gửi email chứa thông tin đăng nhập (username, password) đến user
            try {
                EmailUtil.sendPasswordToUser(u.getEmail(), u.getFullName(), u.getUsername(), u.getPhone(), plainPassword);
                System.out.println(">>> Email sent successfully to: " + u.getEmail());
            } catch (Exception e) {
                // Log lỗi nhưng không fail việc tạo user (user vẫn được tạo thành công)
                System.err.println(">>> Warning: Failed to send email to " + u.getEmail() + ": " + e.getMessage());
                e.printStackTrace();
            }

            System.out.println("User created successfully. Username: " + u.getUsername() + ", Email: " + u.getEmail());
            return "SUCCESS";

        } catch (Exception e) {
            e.printStackTrace();
            return "System error when creating user.";
        }
    }

    /**
     * Validate dữ liệu khi cập nhật user
     * @return null nếu hợp lệ, chuỗi thông báo lỗi nếu không hợp lệ
     */
    public String validateUpdate(User u) {

        // Validate FullName: không được để trống, chỉ cho phép chữ cái và khoảng trắng
        if (u.getFullName() == null || u.getFullName().trim().isEmpty()) {
            return "Full name is required.";
        }
        
        String fullName = u.getFullName().trim();
        if (!fullName.matches("^[a-zA-ZÀ-ỹ\\s]+$")) {
            return "Full name may only include letters and spaces.";
        }

        // Validate Email: không được để trống, phải là @gmail.com
        if (u.getEmail() == null || u.getEmail().trim().isEmpty()) {
            return "Email is required.";
        }
        
        String email = u.getEmail().trim().toLowerCase();
        if (!email.endsWith("@gmail.com") || !email.matches("^[a-zA-Z0-9._-]+@gmail\\.com$")) {
            return "Email must use the @gmail.com format.";
        }

        // Kiểm tra email có trùng với user khác không
        User existing = userDAO.getUserById(u.getId());
        if (existing != null && !existing.getEmail().equalsIgnoreCase(email)) {
            if (userDAO.emailExists(email)) {
                return "Email already exists.";
            }
        }

        // Validate Phone: không được để trống, phải là 10 số bắt đầu bằng 0
        if (u.getPhone() == null || u.getPhone().trim().isEmpty()) {
            return "Phone number is required.";
        }
        
        String phone = u.getPhone().trim();
        // Kiểm tra chỉ chứa số
        if (!phone.matches("^\\d+$")) {
            return "Phone number must contain digits only.";
        }
        // Kiểm tra format: 10 số bắt đầu bằng 0
        if (!phone.matches("^0[0-9]{9}$")) {
            return "Phone number must be 10 digits and start with 0.";
        }

        // Kiểm tra số điện thoại có trùng với user khác không
        if (existing != null && !existing.getPhone().equals(phone)) {
            if (userDAO.phoneExistsExcludingUser(phone, u.getId())) {
                return "Phone number already exists.";
            }
        }

        return null;
    }

    /**
     * Cập nhật thông tin user: validate và lưu vào database
     * @return "SUCCESS" nếu thành công, chuỗi thông báo lỗi nếu thất bại
     */
    public String updateUser(User u) {

        String error = validateUpdate(u);
        if (error != null) {
            return error;
        }

        boolean success = userDAO.updateUser(u);
        return success ? "SUCCESS" : "Error updating user.";
    }

    /**
     * Vô hiệu hóa user (soft delete - set status = 0)
     * Không cho phép vô hiệu hóa ADMIN
     * @return true nếu thành công, false nếu thất bại
     */
    public boolean softDelete(long id) {

        User u = userDAO.getUserById(id);

        if (u == null) {
            System.out.println("UserService.softDelete - User not found for id: " + id);
            return false;
        }

        // Không cho phép vô hiệu hóa ADMIN
        if (u.getRole() != null && "ADMIN".equalsIgnoreCase(u.getRole().getName())) {
            System.out.println("UserService.softDelete - Cannot deactivate ADMIN user");
            return false;
        }

        if (u.getStatus() == 0) {
            System.out.println("UserService.softDelete - User is already inactive");
            return false;
        }

        boolean result = userDAO.softDelete(id);
        System.out.println("UserService.softDelete - DAO result: " + result);
        return result;
    }

    /**
     * Kích hoạt lại user (reactivate - set status = 1)
     * @return true nếu thành công, false nếu thất bại
     */
    public boolean reactivate(long id) {

        User u = userDAO.getUserById(id);
        if (u == null) {
            System.out.println("UserService.reactivate - User not found for id: " + id);
            return false;
        }

        if (u.getStatus() == 1) {
            System.out.println("UserService.reactivate - User is already active");
            return false;
        }

        boolean result = userDAO.reactivate(id);
        System.out.println("UserService.reactivate - DAO result: " + result);
        return result;
    }

}

