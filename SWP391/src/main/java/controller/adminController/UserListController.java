package controller.adminController;

import dao.userDAO.UserDAO;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import model.User;
import utils.AuthUtil;

@WebServlet(name = "UserListController", urlPatterns = {"/admin/user/list"})
public class UserListController extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    /**
     * Xử lý GET request - hiển thị danh sách user với tìm kiếm và phân trang
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Kiểm tra phân quyền - ADMIN hoặc STAFF đều được xem
        User currentUser = AuthUtil.checkAdminOrStaff(request, response);
        if (currentUser == null) {
            return;
        }

        // Lấy flash messages từ session (thông báo success/error từ các action khác)
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object flashSuccess = session.getAttribute("success");
            Object flashError = session.getAttribute("error");
            if (flashSuccess != null) {
                request.setAttribute("flashSuccess", flashSuccess);
                session.removeAttribute("success");
            }
            if (flashError != null) {
                request.setAttribute("flashError", flashError);
                session.removeAttribute("error");
            }
        }

        // Lấy các tham số tìm kiếm và lọc từ request
        String search = request.getParameter("search");
        String role = request.getParameter("role");
        String statusStr = request.getParameter("status");
        String type = request.getParameter("type");

        // Nếu là STAFF, chỉ được xem CUSTOMER
        if (AuthUtil.isStaff(currentUser)) {
            role = "CUSTOMER";
            type = "customer";
        } else {
            // Nếu có type parameter, tự động set role filter (chỉ cho ADMIN)
            if (type != null && !type.isEmpty()) {
                if ("staff".equalsIgnoreCase(type)) {
                    role = "STAFF";
                } else if ("customer".equalsIgnoreCase(type)) {
                    role = "CUSTOMER";
                }
            }
        }

        // Parse status filter (1 = Active, 0 = Inactive)
        Integer status = null;
        if (statusStr != null && !statusStr.isEmpty()) {
            status = Integer.parseInt(statusStr);
        }

        // Xử lý phân trang
        int page = 1;
        int size = 10;

        try {
            page = Integer.parseInt(request.getParameter("page"));
        } catch (Exception e) {
            page = 1;
        }

        // Lấy danh sách user
        List<User> users = userDAO.getUsers(search, role, status, page, size);

        // Đếm tổng số user để tính số trang
        int totalUsers = userDAO.countUsers(search, role, status);
        int totalPages = (int) Math.ceil((double) totalUsers / size);

        // Gửi dữ liệu sang JSP để hiển thị
        request.setAttribute("users", users);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("currentPage", page);
        request.setAttribute("search", search);
        request.setAttribute("role", role);
        request.setAttribute("status", statusStr);
        request.setAttribute("type", type);
        request.setAttribute("isStaff", AuthUtil.isStaff(currentUser));

        request.getRequestDispatcher("/views/admin/user-management.jsp")
       .forward(request, response);
    }
}
