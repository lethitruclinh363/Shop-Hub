package AdminController;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.List;
import java.util.stream.Collectors;
import model.Role;
import model.User;
import service.UserService;
import utils.AuthUtil;
import utils.EmailUtils;
import utils.MD5;

@WebServlet(name = "AdminUserController", urlPatterns = {"/admin/users", "/admin/users/create", "/admin/users/update", "/admin/users/delete"})
public class AdminUserController extends HttpServlet {

    private UserService userService;

    @Override
    public void init() throws ServletException {
        userService = new UserService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Kiểm tra phân quyền
        User currentUser = AuthUtil.checkAdminOrStaff(request, response);
        if (currentUser == null) {
            return;
        }
        
        String path = request.getServletPath();
        
        if (path.equals("/admin/users")) {
            List<User> users = userService.getAllUsers();
            
            // Nếu là STAFF, chỉ hiển thị user có role CUSTOMER
            if (AuthUtil.isStaff(currentUser)) {
                users = users.stream()
                    .filter(u -> u.getRole() != null && "CUSTOMER".equalsIgnoreCase(u.getRole().getName()))
                    .collect(Collectors.toList());
            }
            
            request.setAttribute("users", users);
            request.setAttribute("isStaff", AuthUtil.isStaff(currentUser));
            request.getRequestDispatcher("/views/admin/user-management.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Kiểm tra phân quyền - STAFF không được tạo/sửa/xóa user
        User currentUser = AuthUtil.checkAdminOnly(request, response);
        if (currentUser == null) {
            return;
        }
        
        String path = request.getServletPath();
        HttpSession session = request.getSession();

        if (path.equals("/admin/users/create")) {
            try {
                String username = request.getParameter("username");
                String password = request.getParameter("password");
                String fullName = request.getParameter("fullName");
                String email = request.getParameter("email");
                String phone = request.getParameter("phone");
                String roleIdStr = request.getParameter("roleId");
                String statusStr = request.getParameter("status");

                // Basic validation
                userService.checkUserExistence(username, email);

                User user = new User();
                user.setUsername(username);
                user.setPasswordHash(MD5.getMd5(password)); // Hash password
                user.setFullName(fullName);
                user.setEmail(email);
                user.setPhone(phone);
                
                // Status
                byte status = 1;
                if (statusStr != null) {
                    status = Byte.parseByte(statusStr);
                }
                user.setStatus(status);
                
                // Role
                Role role = new Role();
                if ("1".equals(roleIdStr)) {
                    role.setId(1);
                    role.setName("ADMIN");
                } else if ("2".equals(roleIdStr)) {
                    role.setId(2);
                    role.setName("STAFF");
                } else {
                    role.setId(3);
                    role.setName("CUSTOMER");
                }
                user.setRole(role);
                
                user.setCreatedAt(new Timestamp(System.currentTimeMillis()));

                // Create user
                userService.createUser(user);

                // Send email
                String subject = "Account Created - ShopHub";
                String content = "Hello " + fullName + ",\n\n"
                        + "Your account has been created successfully.\n"
                        + "Username: " + username + "\n"
                        + "Password: " + password + "\n\n"
                        + "Please login and change your password immediately.\n\n"
                        + "Best regards,\nShopHub Team";
                
                EmailUtils.sendEmail(email, subject, content);

                session.setAttribute("successMessage", "User created successfully and email sent!");

            } catch (Exception e) {
                e.printStackTrace();
                session.setAttribute("errorMessage", "Error creating user: " + e.getMessage());
            } catch (Throwable t) {
                t.printStackTrace();
                session.setAttribute("errorMessage", "System Error: Email library missing. User created but email failed.");
            }
            
            response.sendRedirect(request.getContextPath() + "/admin/users");
            
        } else if (path.equals("/admin/users/update")) {
             // Placeholder for update logic
             response.sendRedirect(request.getContextPath() + "/admin/users");
        } else if (path.equals("/admin/users/delete")) {
            String userIdStr = request.getParameter("id");
            if (userIdStr != null && !userIdStr.isEmpty()) {
                try {
                    int userId = Integer.parseInt(userIdStr);
                    userService.deleteUser(userId);
                    session.setAttribute("successMessage", "User deleted successfully!");
                } catch (NumberFormatException e) {
                    session.setAttribute("errorMessage", "Invalid user ID format");
                    e.printStackTrace();
                } catch (Exception e) {
                    session.setAttribute("errorMessage", "Error deleting user: " + e.getMessage());
                    e.printStackTrace();
                }
            } else {
                session.setAttribute("errorMessage", "User ID is required for deletion");
            }
            response.sendRedirect(request.getContextPath() + "/admin/users");
        }
    }
}
