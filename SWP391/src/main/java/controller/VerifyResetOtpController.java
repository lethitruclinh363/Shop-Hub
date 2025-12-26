package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import service.UserService;
import utils.EmailUtils;

@WebServlet(name = "VerifyResetOtpController", urlPatterns = {"/verify-reset-otp"})
public class VerifyResetOtpController extends HttpServlet {

    private UserService userService;

    @Override
    public void init() {
        userService = new UserService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String resetEmail = (String) session.getAttribute("resetEmail");
        
        if (resetEmail == null) {
            response.sendRedirect(request.getContextPath() + "/forgot-password");
            return;
        }
        
        request.getRequestDispatcher("/views/security/verify-reset-otp.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String enteredOtp = request.getParameter("otp");
        String sessionOtp = (String) session.getAttribute("resetOtp");
        String resetEmail = (String) session.getAttribute("resetEmail");
        Long otpTime = (Long) session.getAttribute("resetOtpTime");

        if (resetEmail == null || sessionOtp == null) {
            response.sendRedirect(request.getContextPath() + "/forgot-password");
            return;
        }

        // Check expiration (5 minutes)
        if (otpTime == null || System.currentTimeMillis() - otpTime > 5 * 60 * 1000) {
            request.setAttribute("error", "OTP has expired. Please request a new one.");
            request.getRequestDispatcher("/views/security/verify-reset-otp.jsp").forward(request, response);
            return;
        }

        if (enteredOtp != null && enteredOtp.trim().equals(sessionOtp)) {
            try {
                // Generate new password
                String newPassword = EmailUtils.generateRandomPassword();
                
                // Update password in DB
                userService.updatePassword(resetEmail, newPassword);
                
                // Send email with new password
                String subject = "New Password - ShopHub";
                String content = "Hello,\n\n"
                        + "Your password has been successfully reset. Here is your new password:\n\n"
                        + newPassword + "\n\n"
                        + "Please login and change your password immediately.\n\n"
                        + "Best regards,\nShopHub Team";
                
                EmailUtils.sendEmail(resetEmail, subject, content);
                
                // Clear session
                session.removeAttribute("resetOtp");
                session.removeAttribute("resetEmail");
                session.removeAttribute("resetOtpTime");
                
                // Redirect to login with success message
                request.setAttribute("message", "Password reset successful. Check your email for the new password.");
                request.getRequestDispatcher("/views/security/login.jsp").forward(request, response);
                
            } catch (Exception e) {
                e.printStackTrace();
                request.setAttribute("error", "System Error: " + e.getMessage());
                request.getRequestDispatcher("/views/security/verify-reset-otp.jsp").forward(request, response);
            }
        } else {
            request.setAttribute("error", "Invalid OTP code.");
            request.getRequestDispatcher("/views/security/verify-reset-otp.jsp").forward(request, response);
        }
    }
}
