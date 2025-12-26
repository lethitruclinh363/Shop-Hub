package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.UserService;
import utils.EmailUtils;

import java.io.IOException;

@WebServlet(name = "ForgotPasswordController", urlPatterns = {"/forgot-password"})
public class ForgotPasswordController extends HttpServlet {

    private UserService userService;

    @Override
    public void init() {
        userService = new UserService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/views/security/forgot-password.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = request.getParameter("email");

        if (email == null || email.trim().isEmpty()) {
            request.setAttribute("error", "Please enter your email.");
            request.getRequestDispatcher("/views/security/forgot-password.jsp").forward(request, response);
            return;
        }

        // Check if email exists
        if (!userService.isEmailTaken(email)) {
            request.setAttribute("error", "Email not found in our system.");
            request.getRequestDispatcher("/views/security/forgot-password.jsp").forward(request, response);
            return;
        }

        try {
            // Generate OTP
            String otp = EmailUtils.generateOTP();

            // Store email and OTP in session
            jakarta.servlet.http.HttpSession session = request.getSession();
            session.setAttribute("resetEmail", email);
            session.setAttribute("resetOtp", otp);
            session.setAttribute("resetOtpTime", System.currentTimeMillis());

            // Send OTP email
            String subject = "Password Reset OTP - ShopHub";
            String content = "Hello,\n\n"
                    + "You requested a password reset. Your OTP code is:\n\n"
                    + otp + "\n\n"
                    + "This code is valid for 5 minutes.\n\n"
                    + "Best regards,\nShopHub Team";
            
            EmailUtils.sendEmail(email, subject, content);

            // Redirect to verify OTP page
            response.sendRedirect(request.getContextPath() + "/verify-reset-otp");

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Error sending OTP: " + e.getMessage());
            request.getRequestDispatcher("/views/security/forgot-password.jsp").forward(request, response);
        }
    }
}
