package controller.adminController;

import java.io.IOException;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;

import model.Role;
import model.User;
import service.userService.UserService;
import utils.AuthUtil;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet(name = "UserCreateController", urlPatterns = {"/admin/user/create"})
public class UserCreateController extends HttpServlet {

    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect(request.getContextPath() + "/admin/user/list");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Kiểm tra phân quyền - chỉ ADMIN được tạo user
        User currentUser = AuthUtil.checkAdminOnly(request, response);
        if (currentUser == null) {
            return;
        }

        // Set encoding UTF-8 để xử lý tiếng Việt
        request.setCharacterEncoding("UTF-8");

        // Lấy thông tin từ form và tạo đối tượng User
        User u = new User();
        u.setUsername(request.getParameter("username"));
        u.setFullName(request.getParameter("fullName"));
        u.setEmail(request.getParameter("email"));
        u.setPhone(request.getParameter("phone"));
        u.setRole(buildRole(request.getParameter("role")));
        u.setStatus((byte) 1);

        String result = userService.createUser(u);

        // Nếu có lỗi, redirect về trang list kèm thông tin lỗi
        if (!"SUCCESS".equals(result)) {           
            String field = detectField(result);
            String qs = buildErrorQuery(result, field, u);
            response.sendRedirect(request.getContextPath() + "/admin/user/list" + qs);
            return;
        }

        // Nếu thành công, redirect về trang list với thông báo success
        response.sendRedirect(
            request.getContextPath() + "/admin/user/list?success=create"
        );
    }

    /**
     * Xác định field nào bị lỗi dựa vào nội dung thông báo lỗi
     */
    private String detectField(String message) {
        if (message == null) return "general";
        String msg = message.toLowerCase();
        if (msg.contains("username")) return "username";
        if (msg.contains("email")) return "email";
        if (msg.contains("điện thoại") || msg.contains("phone")) return "phone";
        if (msg.contains("họ tên") || msg.contains("full name")) return "fullname";
        if (msg.contains("role")) return "role";
        return "general";
    }

    /**
     * Tạo query string chứa thông tin lỗi và dữ liệu form để hiển thị lại trên modal
     */
    private String buildErrorQuery(String msg, String field, User u) {
        StringBuilder sb = new StringBuilder();
        sb.append("?open=create");
        sb.append("&errorField=").append(encode(field));
        sb.append("&errorMsg=").append(encode(msg));
        sb.append("&username=").append(encode(u.getUsername()));
        sb.append("&fullName=").append(encode(u.getFullName()));
        sb.append("&email=").append(encode(u.getEmail()));
        sb.append("&phone=").append(encode(u.getPhone()));
        if (u.getRole() != null && u.getRole().getName() != null) {
            sb.append("&role=").append(encode(u.getRole().getName()));
        }
        return sb.toString();
    }

    private String encode(String val) {
        return val == null ? "" : URLEncoder.encode(val, StandardCharsets.UTF_8);
    }

    /**
     * Tạo đối tượng Role từ tên role
     */
    private Role buildRole(String roleName) {
        if (roleName == null || roleName.trim().isEmpty()) {
            return null;
        }
        Role r = new Role();
        r.setName(roleName.trim());
        return r;
    }
}
