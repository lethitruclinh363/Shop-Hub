package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;
import service.UserService;
import service.CartService;

@WebServlet(name = "LoginController", urlPatterns = {"/login"})
public class LoginController extends HttpServlet {

    private UserService userService = new UserService();
    private CartService cartService = new CartService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        
        if (username != null) {
            username = username.trim();
        }

        try {
            User user = userService.login(username, password);

            if (user != null) {
                HttpSession session = request.getSession();
                session.setAttribute("user", user);
                session.setAttribute("userId", user.getId());            // ⭐ QUAN TRỌNG

                // Đồng bộ số lượng sản phẩm trong giỏ ngay sau khi đăng nhập
                try {
                    int cartCount = cartService.getTotalQuantity(user.getId());
                    session.setAttribute("cartCount", cartCount);
                } catch (Exception ignored) {
                    // Nếu có lỗi khi đọc giỏ thì không chặn đăng nhập, chỉ không set được cartCount
                }
                
                // Kiểm tra role và redirect tương ứng
                String role = (user.getRole() != null && user.getRole().getName() != null) 
                        ? user.getRole().getName() 
                        : "CUSTOMER";
                session.setAttribute("role", role);
                
                if ("ADMIN".equalsIgnoreCase(role) || "STAFF".equalsIgnoreCase(role)) {
                    // Admin và Staff -> redirect đến trang admin
                    response.sendRedirect(request.getContextPath() + "/admin");
                } else {
                    // Customer -> redirect đến trang chủ
                    response.sendRedirect(request.getContextPath() + "/home");
                }
            } else {
                request.setAttribute("error", "Invalid username or password");
                request.setAttribute("username", username); // Keep username for retry
                request.getRequestDispatcher("/views/security/login.jsp")
                       .forward(request, response);
            }
        } catch (Exception e) {
            // Check if account is locked
            if ("Account is locked".equals(e.getMessage())) {
                request.setAttribute("error", "Account is locked");
            } else {
                request.setAttribute("error", "Invalid username or password");
            }
            request.setAttribute("username", username); // Keep username for retry
            request.getRequestDispatcher("/views/security/login.jsp")
                   .forward(request, response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // chỉ show form login
        request.getRequestDispatcher("/views/security/login.jsp")
               .forward(request, response);
    }
}
