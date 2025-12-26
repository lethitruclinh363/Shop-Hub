package controller.adminController;

import java.io.IOException;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import model.User;

import service.userService.UserService;
import utils.AuthUtil;

@WebServlet(name = "UserDeleteController", urlPatterns = {"/admin/user/status"})
public class UserStatusController extends HttpServlet {

    private final UserService userService = new UserService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        
        // Kiểm tra phân quyền - chỉ ADMIN được thay đổi status user
        User currentUser = AuthUtil.checkAdminOnly(request, response);
        if (currentUser == null) {
            return;
        }

        try {
            String idParam = request.getParameter("id");
            String action = request.getParameter("action"); 

            // Validate id
            if (idParam == null || idParam.isEmpty()) {
                request.getSession().setAttribute("error", "User ID is missing.");
                response.sendRedirect(request.getContextPath() + "/admin/user/list");
                return;
            }

            // Validate action
            if (action == null || action.isEmpty()) {
                request.getSession().setAttribute("error", "Action is missing.");
                response.sendRedirect(request.getContextPath() + "/admin/user/list");
                return;
            }

            long id = Long.parseLong(idParam);
            boolean success = false;

            // Xử lý deactivate (vô hiệu hóa user)
            if ("soft".equalsIgnoreCase(action)) {
                success = userService.softDelete(id);
                request.getSession().setAttribute(
                    success ? "success" : "error",
                    success ? "deactivate" : "Cannot deactivate this user."
                );

            // Xử lý reactivate (kích hoạt lại user)
            } else if ("reactivate".equalsIgnoreCase(action)) {
                success = userService.reactivate(id);
                request.getSession().setAttribute(
                    success ? "success" : "error",
                    success ? "activate" : "Cannot reactivate this user."
                );
            } else {
                request.getSession().setAttribute("error", "Invalid action: " + action);
            }

        } catch (NumberFormatException e) {
            e.printStackTrace();
            request.getSession().setAttribute("error", "Invalid user ID format.");
        } catch (Exception e) {
            e.printStackTrace();
            request.getSession().setAttribute("error", "System error: " + e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/admin/user/list");
    }
}
