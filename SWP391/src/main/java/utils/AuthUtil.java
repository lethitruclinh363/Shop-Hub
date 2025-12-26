package utils;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import model.User;

/**
 * Utility class để kiểm tra phân quyền cho ADMIN và STAFF
 */
public class AuthUtil {

    /**
     * Kiểm tra user đã đăng nhập và có role ADMIN hoặc STAFF
     * @return User nếu hợp lệ, null nếu không hợp lệ
     */
    public static User checkAdminOrStaff(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        HttpSession session = request.getSession(false);
        
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return null;
        }
        
        User user = (User) session.getAttribute("user");
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return null;
        }
        
        String role = null;
        if (user.getRole() != null && user.getRole().getName() != null) {
            role = user.getRole().getName();
        }
        
        if (role == null || (!"ADMIN".equalsIgnoreCase(role) && !"STAFF".equalsIgnoreCase(role))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied. Admin or Staff role required.");
            return null;
        }
        
        return user;
    }

    /**
     * Kiểm tra user có phải ADMIN không
     * @return true nếu là ADMIN, false nếu không
     */
    public static boolean isAdmin(User user) {
        if (user == null || user.getRole() == null || user.getRole().getName() == null) {
            return false;
        }
        return "ADMIN".equalsIgnoreCase(user.getRole().getName());
    }

    /**
     * Kiểm tra user có phải STAFF không
     * @return true nếu là STAFF, false nếu không
     */
    public static boolean isStaff(User user) {
        if (user == null || user.getRole() == null || user.getRole().getName() == null) {
            return false;
        }
        return "STAFF".equalsIgnoreCase(user.getRole().getName());
    }

    /**
     * Kiểm tra user có phải ADMIN không (chỉ ADMIN mới được truy cập)
     * @return User nếu là ADMIN, null nếu không
     */
    public static User checkAdminOnly(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        User user = checkAdminOrStaff(request, response);
        if (user == null) {
            return null;
        }
        
        if (!isAdmin(user)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied. Admin role required.");
            return null;
        }
        
        return user;
    }
}

