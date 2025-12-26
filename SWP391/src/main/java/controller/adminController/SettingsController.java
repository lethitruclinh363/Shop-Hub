package controller.adminController;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import model.User;
import utils.AuthUtil;

@WebServlet(name = "SettingsController", urlPatterns = {"/admin/settings"})
public class SettingsController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Kiểm tra phân quyền - chỉ ADMIN và STAFF được truy cập
        User user = AuthUtil.checkAdminOrStaff(request, response);
        if (user == null) {
            return;
        }

        request.getRequestDispatcher("/views/admin/settings.jsp")
               .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Kiểm tra phân quyền - chỉ ADMIN và STAFF được truy cập
        User user = AuthUtil.checkAdminOrStaff(request, response);
        if (user == null) {
            return;
        }
        String currentPassword = request.getParameter("currentPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        service.UserService userService = new service.UserService();

        try {
            // 1. Verify current password
            User verifiedUser = userService.login(user.getEmail(), currentPassword);
            if (verifiedUser == null) {
                request.setAttribute("error", "Incorrect current password.");
                request.getRequestDispatcher("/views/admin/settings.jsp").forward(request, response);
                return;
            }

            // 2. Validate new password
            if (newPassword == null || newPassword.length() < 6) {
                request.setAttribute("error", "New password must be at least 6 characters.");
                request.getRequestDispatcher("/views/admin/settings.jsp").forward(request, response);
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                request.setAttribute("error", "Confirm password does not match.");
                request.getRequestDispatcher("/views/admin/settings.jsp").forward(request, response);
                return;
            }

            // 3. Update password
            userService.updatePassword(user.getId(), newPassword);
            request.setAttribute("success", "Password changed successfully.");
            
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Error: " + e.getMessage());
        }
        
        request.getRequestDispatcher("/views/admin/settings.jsp").forward(request, response);
    }
}


