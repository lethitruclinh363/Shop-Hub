package controller.adminController;

import java.io.IOException;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;

import model.User;
import dao.userDAO.UserDAO;
import service.userService.UserService;
import utils.AuthUtil;
import utils.EmailUtil;

/**
 * Controller xử lý chức năng cập nhật thông tin user
 */
@WebServlet(name = "UserUpdateController", urlPatterns = {"/admin/user/update"})
public class UserUpdateController extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final UserService userService = new UserService();

    /**
     * Xử lý GET request - redirect về trang danh sách user
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.sendRedirect(request.getContextPath() + "/admin/user/list");
    }

    /**
     * Xử lý POST request - cập nhật thông tin user
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        try {
            // Kiểm tra phân quyền - chỉ ADMIN được sửa user
            User currentUser = AuthUtil.checkAdminOnly(request, response);
            if (currentUser == null) {
                return;
            }

            request.setCharacterEncoding("UTF-8");

            // Validate và parse id từ request
            String idParam = request.getParameter("id");
            if (idParam == null || idParam.trim().isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/admin/user/list?error=ID không hợp lệ");
                return;
            }

            long id;
            try {
                id = Long.parseLong(idParam);
            } catch (NumberFormatException e) {
                response.sendRedirect(request.getContextPath() + "/admin/user/list?error=ID không hợp lệ");
                return;
            }

            // Lấy user từ database
            User u = userDAO.getUserById(id);
            if (u == null) {
                response.sendRedirect(request.getContextPath() + "/admin/user/list?error=notfound");
                return;
            }

            // Kiểm tra email có thay đổi không (nếu thay đổi thì cần tạo mật khẩu mới)
            String oldEmail = u.getEmail();
            String newEmail = request.getParameter("email");
            boolean emailChanged = oldEmail != null && newEmail != null && !oldEmail.equalsIgnoreCase(newEmail);
            
            u.setFullName(request.getParameter("fullName"));
            u.setEmail(newEmail);
            u.setPhone(request.getParameter("phone"));
            u.setStatus(u.getStatus());

            // Gọi service để cập nhật user
            String result = userService.updateUser(u);

            if (!"SUCCESS".equals(result)) {
                String encodedError = java.net.URLEncoder.encode(result, "UTF-8");
                response.sendRedirect(
                        request.getContextPath() + "/admin/user/list?error=" + encodedError
                );
                return;
            }

            // Nếu email thay đổi, tạo mật khẩu mới và gửi email thông báo
            if (emailChanged) {
                try {
                    String newPassword = userService.generateRandomPassword();
                    String hashedPassword = userService.hashMD5(newPassword);
                    boolean passwordUpdated = userDAO.updatePasswordById(u.getId(), hashedPassword);
                    
                    if (passwordUpdated) {
                        // Gửi email chứa thông tin đăng nhập mới đến email mới
                        EmailUtil.sendPasswordToUser(newEmail, u.getFullName(), u.getUsername(), u.getPhone(), newPassword);
                        System.out.println(">>> Account information email sent to new email: " + newEmail);
                    } else {
                        System.err.println(">>> Warning: Failed to update password for user id=" + u.getId());
                    }
                } catch (Exception e) {
                    System.err.println(">>> Warning: Failed to send account information email to " + newEmail + ": " + e.getMessage());
                    e.printStackTrace();
                    // Không fail việc update user nếu gửi email thất bại
                }
            }

            response.sendRedirect(
                    request.getContextPath() + "/admin/user/list?success=update"
            );
            
        } catch (Exception e) {
            e.printStackTrace();
            // Xử lý exception tổng quát để tránh trang trắng
            String errorMsg = java.net.URLEncoder.encode("Lỗi hệ thống khi cập nhật user: " + e.getMessage(), "UTF-8");
            response.sendRedirect(request.getContextPath() + "/admin/user/list?error=" + errorMsg);
        }
    }
}
