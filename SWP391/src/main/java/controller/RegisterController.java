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
import utils.EmailUtils;
import utils.MD5;

@WebServlet(name = "RegisterController", urlPatterns = {"/register"})
public class RegisterController extends HttpServlet {

    private UserService userService;

    @Override
    public void init() {
        userService = new UserService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/views/security/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        
        if (fullName != null) fullName = fullName.trim();
        if (email != null) email = email.trim();
        if (phone != null) phone = phone.trim();
        if (password != null) password = password.trim();
        
        // Auto-generate username
        String username = "customer"+phone;

        String errorMessage = null;
        
        //  Error enter form
        // Validate Full Name
        if (fullName == null || fullName.trim().isEmpty()) {
            errorMessage = "Full Name cannot be empty.";
        } else if (fullName.length() > 50) {
            errorMessage = "Full Name cannot exceed 50 characters.";
        } 
        // Validate Phone
        if (errorMessage == null) {
            if (phone == null || phone.trim().isEmpty()) {
                errorMessage = "Phone Number cannot be empty.";
            } else if (!phone.matches("0[0-9]{9}")) {
                errorMessage = "Phone Number must be 10 digits starting with 0.";
            }
        }

        // Validate Email
        if (errorMessage == null) {
            if (email == null || email.trim().isEmpty()) {
                errorMessage = "Email cannot be empty.";
            } else if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                errorMessage = "Invalid Email format.";
            }
        }

        // Validate Password
        if (errorMessage == null) {
            if (password == null || password.length() < 6) {
                errorMessage = "Password must be at least 6 characters.";
            } else if (!password.equals(confirmPassword)) {
                errorMessage = "Passwords do not match.";
            }
        }

        if (errorMessage != null) {
            request.setAttribute("error", errorMessage);
            request.getRequestDispatcher("/views/security/register.jsp").forward(request, response);
            return;
        }

        User user = new User();
        user.setFullName(fullName);
        user.setUsername(username);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPasswordHash(MD5.getMd5(password)); // Store MD5 hash

        try {
            // Check error
            if (userService.isFullNameTaken(fullName)) {
                request.setAttribute("error", "Full Name already exists");
                request.getRequestDispatcher("/views/security/register.jsp").forward(request, response);
                return;
            }
            
            if (userService.isEmailTaken(email)) {
                request.setAttribute("error", "Email already exists");
                request.getRequestDispatcher("/views/security/register.jsp").forward(request, response);
                return;
            }
            
            if (userService.isUsernameTaken(username)) {
                request.setAttribute("error", "Phone number already exists");
                request.getRequestDispatcher("/views/security/register.jsp").forward(request, response);
                return;
            }

            // Generate OTP
            String otp = EmailUtils.generateOTP();
            
            // Store user and otp in session
            HttpSession session = request.getSession();
            session.setAttribute("tempUser", user);
            session.setAttribute("otp", otp);
            session.setAttribute("otpCreationTime", System.currentTimeMillis());
            
            // Send OTP Email
            EmailUtils.sendEmail(email, "ShopHub - Email Verification", "Your OTP Code is: " + otp);
            
            // Redirect to OTP verification page
            response.sendRedirect(request.getContextPath() + "/verify-otp");
            
        } catch (Exception e) {
            e.printStackTrace();
            String errorMsg = "Error: " + e.getMessage();
            // Check if it's an email-related error
            if (e.getMessage() != null && (e.getMessage().contains("MessagingException") 
                    || e.getMessage().contains("Email") 
                    || e.getMessage().contains("mail"))) {
                errorMsg = "System Error: Email library missing or configuration invalid. Please contact admin.";
            }
            request.setAttribute("error", errorMsg);
            request.getRequestDispatcher("/views/security/register.jsp").forward(request, response);
        }
    }
}
