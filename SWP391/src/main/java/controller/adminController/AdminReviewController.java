package controller.adminController;

import dao.ReviewDAO;
import model.Review;
import model.User;
import utils.AuthUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "AdminReviewController", urlPatterns = {"/admin/review"})
public class AdminReviewController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Kiểm tra phân quyền - chỉ ADMIN và STAFF được truy cập
        User user = AuthUtil.checkAdminOrStaff(req, resp);
        if (user == null) {
            return;
        }

        ReviewDAO reviewDAO = new ReviewDAO();
        List<Review> reviews = reviewDAO.getAllReviews();
        reviewDAO.close();
        
        req.setAttribute("reviews", reviews);
        req.getRequestDispatcher("/views/admin/review-management.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Kiểm tra phân quyền - chỉ ADMIN và STAFF được truy cập
        User user = AuthUtil.checkAdminOrStaff(req, resp);
        if (user == null) {
            return;
        }

        String action = req.getParameter("action");
        String idStr = req.getParameter("id");
        
        if (idStr != null && action != null) {
            try {
                Long id = Long.parseLong(idStr);
                ReviewDAO reviewDAO = new ReviewDAO();
                
                if ("delete".equals(action)) {
                    reviewDAO.deleteReview(id);
                } else if ("hide".equals(action)) {
                    reviewDAO.updateStatus(id, 0);
                } else if ("show".equals(action)) {
                    reviewDAO.updateStatus(id, 1);
                }
                
                reviewDAO.close();
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        }
        
        resp.sendRedirect(req.getContextPath() + "/admin/review");
    }
}
