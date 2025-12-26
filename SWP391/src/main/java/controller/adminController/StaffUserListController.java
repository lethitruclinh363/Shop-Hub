package controller.adminController;

import dao.userDAO.UserDAO;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import model.User;
import utils.AuthUtil;

@WebServlet(name = "StaffUserListController", urlPatterns = {"/admin/user/staff"})
public class StaffUserListController extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Kiểm tra phân quyền - chỉ ADMIN được xem danh sách staff
        User currentUser = AuthUtil.checkAdminOnly(request, response);
        if (currentUser == null) {
            return;
        }

        // Lấy flash messages từ session (thông báo success/error)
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

        // Lấy tham số tìm kiếm và lọc
        String search = request.getParameter("search");
        String role = "STAFF";
        String statusStr = request.getParameter("status");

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

        // Lấy danh sách Staff từ database
        List<User> users = userDAO.getUsers(search, role, status, page, size);

        // Đếm tổng số Staff để tính số trang
        int totalUsers = userDAO.countUsers(search, role, status);
        int totalPages = (int) Math.ceil((double) totalUsers / size);

        // Gửi dữ liệu sang JSP để hiển thị
        request.setAttribute("users", users);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("currentPage", page);
        request.setAttribute("search", search);
        request.setAttribute("role", role);
        request.setAttribute("status", statusStr);

        request.getRequestDispatcher("/views/admin/staff-user-management.jsp")
       .forward(request, response);
    }
}

