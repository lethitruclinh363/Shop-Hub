package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;
import service.UserService;

import java.io.IOException;

@WebServlet(name = "VerifyOtpController", urlPatterns = {"/verify-otp"})
public class VerifyOtpController extends HttpServlet {

    private UserService userService;

    @Override
    public void init() {
        userService = new UserService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        if (session.getAttribute("tempUser") == null) {
            response.sendRedirect(request.getContextPath() + "/register");
            return;
        }
        request.getRequestDispatcher("/views/security/verify-otp.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String enteredOtp = request.getParameter("otp");
        HttpSession session = request.getSession();
        
        String sessionOtp = (String) session.getAttribute("otp");
        User tempUser = (User) session.getAttribute("tempUser");
        Long otpCreationTime = (Long) session.getAttribute("otpCreationTime");

        if (tempUser == null || sessionOtp == null) {
            response.sendRedirect(request.getContextPath() + "/register");
            return;
        }

        // Check OTP expiration (e.g., 5 minutes)
        if (System.currentTimeMillis() - otpCreationTime > 5 * 60 * 1000) {
            request.setAttribute("error", "OTP has expired. Please register again.");
            session.removeAttribute("otp");
            session.removeAttribute("tempUser");
            session.removeAttribute("otpCreationTime");
            request.getRequestDispatcher("/views/security/verify-otp.jsp").forward(request, response);
            return;
        }

        if (sessionOtp.equals(enteredOtp)) {
            // Success
            try {
                // Register user
                userService.registerUser(tempUser);
                
                // Cleanup session
                session.removeAttribute("otp");
                session.removeAttribute("tempUser");
                session.removeAttribute("otpCreationTime");
                
                // Redirect to login
                response.sendRedirect(request.getContextPath() + "/login?registered=true");
                
            } catch (Exception e) {
                e.printStackTrace();
                request.setAttribute("error", "Registration failed: " + e.getMessage());
                request.getRequestDispatcher("/views/security/verify-otp.jsp").forward(request, response);
            }
        } else {
            // Invalid OTP
            request.setAttribute("error", "Invalid OTP. Please try again.");
            request.getRequestDispatcher("/views/security/verify-otp.jsp").forward(request, response);
        }
    }
}
