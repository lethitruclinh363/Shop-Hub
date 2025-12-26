package controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.User;
import service.AdminReportService;
import utils.AuthUtil;

/**
 * Controller cho trang báo cáo trong khu vực admin.
 *
 * URL chính: /admin/reports
 */
@WebServlet(name = "AdminReportController", urlPatterns = {"/admin/reports"})
public class AdminReportController extends HttpServlet {

    private AdminReportService reportService;

    @Override
    public void init() {
        reportService = new AdminReportService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Kiểm tra phân quyền - chỉ ADMIN và STAFF được xem reports
        User user = AuthUtil.checkAdminOrStaff(request, response);
        if (user == null) {
            return;
        }

        request.setAttribute("activeMenu", "reports");
        request.setAttribute("pageTitle", "Admin • Reports");

        try {
            Map<String, Object> summary = reportService.getOrderSummary();
            List<Map<String, Object>> dailyStats = reportService.getDailyRevenueStats(7);

            request.setAttribute("reportSummary", summary);
            request.setAttribute("dailyStats", dailyStats);
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Cannot load reports: " + e.getMessage());
        }

        request.getRequestDispatcher("/views/admin/reports.jsp").forward(request, response);
    }
}


