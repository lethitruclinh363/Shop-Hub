package controller;

import model.Role;
import model.User;
import service.UserService;
import utils.EmailUtils;
import utils.MD5;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.List;

@WebServlet(name = "AdminUserController", urlPatterns = {"/admin/users", "/admin/users/create", "/admin/users/update", "/admin/users/delete"})
public class AdminUserController extends HttpServlet {

    private UserService userService;

    @Override
    public void init() {
        userService = new UserService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        
        if (path.equals("/admin/users")) {
            String query = request.getParameter("q");
            String roleId = request.getParameter("roleId");
            String status = request.getParameter("status");
            
            List<User> users;
            
            String roleName = null;
            if ("1".equals(roleId)) roleName = "ADMIN";
            else if ("2".equals(roleId)) roleName = "STAFF";
            else if ("3".equals(roleId)) roleName = "CUSTOMER";
            
            Integer statusInt = null;
            try {
                if (status != null && !status.isEmpty()) statusInt = Integer.parseInt(status);
            } catch (NumberFormatException e) {}
            
            if ((query != null && !query.isEmpty()) || roleName != null || statusInt != null) {
                users = userService.searchUsers(query, roleName, statusInt);
            } else {
                users = userService.getAllUsers();
            }
            
            request.setAttribute("users", users);
            request.getRequestDispatcher("/views/admin/user-management.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        HttpSession session = request.getSession();
        
        try {
            if (path.equals("/admin/users/create")) {
                createUser(request, session);
            } else if (path.equals("/admin/users/update")) {
                updateUser(request, session);
            } else if (path.equals("/admin/users/delete")) {
                deleteUser(request, session);
            }
            response.sendRedirect(request.getContextPath() + "/admin/users");
        } catch (Exception e) {
            e.printStackTrace();
            session.setAttribute("errorMessage", "Error: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/admin/users");
        }
    }

    private void createUser(HttpServletRequest request, HttpSession session) throws Exception {
        String username = request.getParameter("username");
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String password = request.getParameter("password");
        String statusStr = request.getParameter("status");
        String roleIdStr = request.getParameter("roleId");

        // Validate existence
        userService.checkUserExistence(username, email);

        User user = new User();
        user.setUsername(username);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPasswordHash(MD5.getMd5(password));
        user.setStatus(Byte.parseByte(statusStr));
        user.setCreatedAt(new Timestamp(System.currentTimeMillis()));

        Role role = new Role();
        long roleId = Long.parseLong(roleIdStr);
        role.setId(roleId);
        if (roleId == 1) role.setName("ADMIN");
        else if (roleId == 2) role.setName("STAFF");
        else role.setName("CUSTOMER");
        user.setRole(role);

        userService.createUser(user);

        // Send email with credentials
        String subject = "Account Created - ShopHub";
        String content = "Hello " + fullName + ",\n\n"
                + "An account has been created for you at ShopHub.\n\n"
                + "Username: " + username + "\n"
                + "Password: " + password + "\n\n"
                + "Please login and change your password immediately.\n\n"
                + "Best regards,\nShopHub Admin";
        
        try {
            EmailUtils.sendEmail(email, subject, content);
            session.setAttribute("successMessage", "User created and email sent successfully.");
        } catch (Exception e) {
            session.setAttribute("successMessage", "User created but email failed: " + e.getMessage());
        }
    }

    private void updateUser(HttpServletRequest request, HttpSession session) {
        int id = Integer.parseInt(request.getParameter("id"));
        String username = request.getParameter("username");
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String statusStr = request.getParameter("status");
        
        User user = userService.getUserById(id);
        if (user != null) {
            // Lưu email cũ để so sánh
            String oldEmail = user.getEmail();
            
            // Note: Not updating password here, usually separate flow
            user.setUsername(username);
            user.setFullName(fullName);
            user.setEmail(email);
            user.setPhone(phone);
            user.setStatus(Byte.parseByte(statusStr));
            userService.updateUser(user);
            
            // Nếu email đã thay đổi, gửi thông báo đến email mới
            if (oldEmail != null && email != null && !oldEmail.equalsIgnoreCase(email)) {
                try {
                    String subject = "Account Email Updated - ShopHub";
                    String content = "Hello " + fullName + ",\n\n"
                            + "Your account email has been updated.\n\n"
                            + "Old Email: " + oldEmail + "\n"
                            + "New Email: " + email + "\n\n"
                            + "If you did not request this change, please contact support immediately.\n\n"
                            + "Best regards,\nShopHub Admin";
                    
                    EmailUtils.sendEmail(email, subject, content);
                    session.setAttribute("successMessage", "User updated and email notification sent successfully.");
                } catch (Exception e) {
                    System.err.println(">>> Warning: Failed to send email notification to " + email + ": " + e.getMessage());
                    e.printStackTrace();
                    session.setAttribute("successMessage", "User updated successfully, but email notification failed.");
                }
            } else {
                session.setAttribute("successMessage", "User updated successfully.");
            }
        } else {
            session.setAttribute("errorMessage", "User not found.");
        }
    }

    private void deleteUser(HttpServletRequest request, HttpSession session) {
        String idStr = request.getParameter("id");
        if(idStr != null) {
             int id = Integer.parseInt(idStr);
             userService.deleteUser(id);
             session.setAttribute("successMessage", "User deleted successfully.");
        }
    }
}
