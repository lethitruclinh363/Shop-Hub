package controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Address;
import model.Order;
import model.User;
import service.AddressService;
import service.OrderService;
import service.UserService;
import utils.EmailUtils;

@WebServlet(name = "ProfileController", urlPatterns = {"/profile", "/profile/update", "/profile/change-email", "/profile/verify-email-otp", "/profile/addresses/add", "/profile/addresses/default", "/profile/addresses/delete", "/profile/change-password"})
public class ProfileController extends HttpServlet {

    private UserService userService;
    private OrderService orderService;
    private AddressService addressService;

    @Override
    public void init() {
        userService = new UserService();
        orderService = new OrderService();
        addressService = new AddressService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if (path.equals("/profile")) {
            // Load orders for this user (like my-orders.jsp but nhúng vào profile)
            try {
                Long customerId = Long.valueOf(user.getId());

                String statusParam = request.getParameter("status");
                Integer status = null;
                if (statusParam != null && !statusParam.trim().isEmpty()) {
                    try {
                        status = Integer.parseInt(statusParam);
                    } catch (NumberFormatException ignored) {
                    }
                }

                // Get all orders (for filtering)
                List<Order> allOrders;
                if (status != null) {
                    allOrders = orderService.getOrdersByStatus(status);
                    // filter theo customer hiện tại
                    allOrders.removeIf(o -> !o.getCustomerId().equals(customerId));
                } else {
                    allOrders = orderService.getOrdersByCustomerId(customerId);
                }

                // Pagination for orders
                int orderPage = 1;
                int orderPageSize = 4;
                String orderPageParam = request.getParameter("orderPage");
                if (orderPageParam != null && !orderPageParam.trim().isEmpty()) {
                    try {
                        orderPage = Integer.parseInt(orderPageParam);
                        if (orderPage < 1) orderPage = 1;
                    } catch (NumberFormatException ignored) {
                    }
                }
                int totalOrders = allOrders.size();
                int totalOrderPages = totalOrders > 0 ? (int) Math.ceil((double) totalOrders / orderPageSize) : 1;
                int orderStart = (orderPage - 1) * orderPageSize;
                int orderEnd = Math.min(orderStart + orderPageSize, totalOrders);
                
                List<Order> orders;
                if (totalOrders > 0 && orderStart < totalOrders) {
                    orders = allOrders.subList(orderStart, orderEnd);
                } else {
                    orders = java.util.Collections.emptyList();
                }
                
                request.setAttribute("orders", orders);
                request.setAttribute("orderPage", orderPage);
                request.setAttribute("totalOrderPages", totalOrderPages);
                request.setAttribute("totalOrders", totalOrders);
                
                // Load all addresses
                List<Address> allAddresses = addressService.findByCustomerId(customerId);
                
                // Pagination for addresses
                int addressPage = 1;
                int addressPageSize = 4;
                String addressPageParam = request.getParameter("addressPage");
                if (addressPageParam != null && !addressPageParam.trim().isEmpty()) {
                    try {
                        addressPage = Integer.parseInt(addressPageParam);
                        if (addressPage < 1) addressPage = 1;
                    } catch (NumberFormatException ignored) {
                    }
                }
                int totalAddresses = allAddresses.size();
                int totalAddressPages = totalAddresses > 0 ? (int) Math.ceil((double) totalAddresses / addressPageSize) : 1;
                int addressStart = (addressPage - 1) * addressPageSize;
                int addressEnd = Math.min(addressStart + addressPageSize, totalAddresses);
                
                List<Address> addresses;
                if (totalAddresses > 0 && addressStart < totalAddresses) {
                    addresses = allAddresses.subList(addressStart, addressEnd);
                } else {
                    addresses = java.util.Collections.emptyList();
                }
                
                request.setAttribute("addresses", addresses);
                request.setAttribute("addressPage", addressPage);
                request.setAttribute("totalAddressPages", totalAddressPages);
                request.setAttribute("totalAddresses", totalAddresses);
            } catch (SQLException e) {
                e.printStackTrace();
                request.setAttribute("error", "Unable to load your orders. Please try again later.");
            }

            request.getRequestDispatcher("/views/profile.jsp").forward(request, response);
        } else if (path.equals("/profile/verify-email-otp")) {
             request.getRequestDispatcher("/views/security/verify-email-otp.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if (path.equals("/profile/update")) {
            // Update Full Name, Phone
            String fullName = request.getParameter("fullName");
            String phone = request.getParameter("phone");
            
            String errorMessage = null;

            // Validate Full Name
            if (fullName == null || fullName.trim().isEmpty()) {
                errorMessage = "Họ và tên không được để trống.";
            } else if (fullName.length() > 50) {
                errorMessage = "Họ và tên không được quá 50 ký tự.";
            } else if (!fullName.matches("^[\\p{L} .'-]+$")) {
                errorMessage = "Họ và tên không được chứa số hoặc ký tự đặc biệt.";
            }

            // Validate Phone if Full Name is valid
            if (errorMessage == null) {
                if (phone == null || phone.trim().isEmpty()) {
                    errorMessage = "Số điện thoại không được để trống.";
                } else if (!phone.matches("0[0-9]{9}")) {
                    errorMessage = "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng số 0.";
                }
            }

            if (errorMessage != null) {
                session.setAttribute("errorMessage", errorMessage);
                response.sendRedirect(request.getContextPath() + "/profile#profile-section");
                return;
            }
            
            user.setFullName(fullName.trim());
            user.setPhone(phone.trim());
            
            userService.updateUser(user);
            session.setAttribute("user", user); // update session
            session.setAttribute("successMessage", "Cập nhật thông tin thành công.");
            
            response.sendRedirect(request.getContextPath() + "/profile");
            
        } else if (path.equals("/profile/change-email")) {
            // 1. Get new email
            String newEmail = request.getParameter("newEmail");
            
            try {
                 if (userService.isEmailTaken(newEmail)) {
                     throw new Exception("Email already exists.");
                 }

                // Generate OTP
                String otp = EmailUtils.generateOTP();
                
                // Store in session
                session.setAttribute("newEmail", newEmail);
                session.setAttribute("emailOtp", otp);
                session.setAttribute("emailOtpTime", System.currentTimeMillis());
                
                // Send OTP to NEW email
                EmailUtils.sendEmail(newEmail, "Verify your new email", "Your OTP is: " + otp);
                
                // Redirect to verify page
                response.sendRedirect(request.getContextPath() + "/profile/verify-email-otp");
                
            } catch (Exception e) {
                session.setAttribute("errorMessage", "Error: " + e.getMessage());
                response.sendRedirect(request.getContextPath() + "/profile");
            }
            
        } else if (path.equals("/profile/verify-email-otp")) {
            String enteredOtp = request.getParameter("otp");
            String sessionOtp = (String) session.getAttribute("emailOtp");
            String newEmail = (String) session.getAttribute("newEmail");
            
            if (sessionOtp != null && sessionOtp.equals(enteredOtp)) {
                // Update email
                user.setEmail(newEmail);
                userService.updateUser(user);
                session.setAttribute("user", user);
                
                // Clear session otp
                session.removeAttribute("emailOtp");
                session.removeAttribute("newEmail");
                session.removeAttribute("emailOtpTime");
                
                session.setAttribute("successMessage", "Email changed successfully.");
                response.sendRedirect(request.getContextPath() + "/profile");
            } else {
                request.setAttribute("error", "Invalid OTP");
                request.getRequestDispatcher("/views/security/verify-email-otp.jsp").forward(request, response);
            }
        } else if (path.equals("/profile/addresses/add")) {
            // Add new address
            try {
                Long customerId = Long.valueOf(user.getId());
                String receiverName = request.getParameter("receiverName");
                String phone = request.getParameter("phone");
                String addressLine = request.getParameter("addressLine");
                
                if (receiverName == null || phone == null || addressLine == null ||
                    receiverName.trim().isEmpty() || phone.trim().isEmpty() || addressLine.trim().isEmpty()) {
                    session.setAttribute("errorMessage", "Please fill in all required address fields.");
                    response.sendRedirect(request.getContextPath() + "/profile#addresses-section");
                    return;
                }
                
                Address address = new Address();
                address.setCustomerId(customerId);
                address.setReceiverName(receiverName.trim());
                address.setReceiverPhone(phone.trim());
                address.setAddressDetails(addressLine.trim());
                
                // Nếu user chưa có địa chỉ nào => set default
                List<Address> existing = addressService.findByCustomerId(customerId);
                address.setIsDefault(existing.isEmpty());
                
                long addressId = addressService.create(address);
                
                if (addressId > 0) {
                    session.setAttribute("successMessage", "Address added successfully.");
                } else {
                    session.setAttribute("errorMessage", "Could not add address. Please try again.");
                }
            } catch (Exception e) {
                e.printStackTrace();
                session.setAttribute("errorMessage", "Lỗi: " + e.getMessage());
            }
            response.sendRedirect(request.getContextPath() + "/profile#addresses-section");
            
        } else if (path.equals("/profile/addresses/default")) {
            // Set default address
            try {
                Long customerId = Long.valueOf(user.getId());
                String addressIdParam = request.getParameter("addressId");
                
                if (addressIdParam == null || addressIdParam.trim().isEmpty()) {
                    session.setAttribute("errorMessage", "Missing address information.");
                    response.sendRedirect(request.getContextPath() + "/profile#addresses-section");
                    return;
                }
                
                long addressId = Long.parseLong(addressIdParam);
                addressService.setDefault(customerId, addressId);
                session.setAttribute("successMessage", "Default address updated.");
            } catch (Exception e) {
                e.printStackTrace();
                session.setAttribute("errorMessage", "Lỗi: " + e.getMessage());
            }
            response.sendRedirect(request.getContextPath() + "/profile#addresses-section");
        } else if (path.equals("/profile/addresses/delete")) {
            // Delete address
            try {
                Long customerId = Long.valueOf(user.getId());
                String addressIdParam = request.getParameter("addressId");
                
                if (addressIdParam == null || addressIdParam.trim().isEmpty()) {
                    session.setAttribute("errorMessage", "Thiếu thông tin địa chỉ.");
                    response.sendRedirect(request.getContextPath() + "/profile#addresses-section");
                    return;
                }
                
                long addressId = Long.parseLong(addressIdParam);
                
                // Kiểm tra địa chỉ có thuộc về user này không và không phải địa chỉ mặc định
                List<Address> userAddresses = addressService.findByCustomerId(customerId);
                Address addressToDelete = null;
                for (Address addr : userAddresses) {
                    if (addr.getId() == addressId) {
                        addressToDelete = addr;
                        break;
                    }
                }
                
                if (addressToDelete == null) {
                    session.setAttribute("errorMessage", "The address does not exist or does not belong to you.");
                    response.sendRedirect(request.getContextPath() + "/profile#addresses-section");
                    return;
                }
                
                if (addressToDelete.getIsDefault()) {
                    session.setAttribute("errorMessage", "Cannot delete the default address. Please set another address as default first.");
                    response.sendRedirect(request.getContextPath() + "/profile#addresses-section");
                    return;
                }
                
                // Xóa địa chỉ
                boolean deleted = addressService.delete(addressId);
                if (deleted) {
                    session.setAttribute("successMessage", "Address deleted successfully.");
                } else {
                    session.setAttribute("errorMessage", "Could not delete address. Please try again.");
                }
            } catch (Exception e) {
                e.printStackTrace();
                session.setAttribute("errorMessage", "Lỗi: " + e.getMessage());
            }
            response.sendRedirect(request.getContextPath() + "/profile#addresses-section");
        } else if (path.equals("/profile/change-password")) {
            String currentPassword = request.getParameter("currentPassword");
            String newPassword = request.getParameter("newPassword");
            String confirmPassword = request.getParameter("confirmPassword");

            try {
                // 1. Verify current password
                User verifiedUser = userService.login(user.getEmail(), currentPassword);
                if (verifiedUser == null) {
                    session.setAttribute("errorMessage", "Mật khẩu hiện tại không đúng.");
                    response.sendRedirect(request.getContextPath() + "/profile#security-section");
                    return;
                }

                // 2. Validate new password
                if (newPassword == null || newPassword.length() < 6) {
                    session.setAttribute("errorMessage", "Mật khẩu mới phải có ít nhất 6 ký tự.");
                    response.sendRedirect(request.getContextPath() + "/profile#security-section");
                    return;
                }

                if (!newPassword.equals(confirmPassword)) {
                    session.setAttribute("errorMessage", "Mật khẩu xác nhận không khớp.");
                    response.sendRedirect(request.getContextPath() + "/profile#security-section");
                    return;
                }

                // 3. Update password
                userService.updatePassword(user.getId(), newPassword);
                session.setAttribute("successMessage", "Đổi mật khẩu thành công.");
                
            } catch (Exception e) {
                e.printStackTrace();
                session.setAttribute("errorMessage", "Lỗi: " + e.getMessage());
            }
            response.sendRedirect(request.getContextPath() + "/profile#security-section");
        }
    }
}
