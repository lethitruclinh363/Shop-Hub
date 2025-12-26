package controller.adminController;

import dao.AddressDAO;
import dao.userDAO.UserDAO;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import model.Address;
import model.User;
import service.AddressService;

import java.io.IOException;

@WebServlet(name = "AddressController", urlPatterns = {"/admin/user/address/*"})
public class AddressController extends HttpServlet {

    private final AddressDAO addressDAO = new AddressDAO();
    private final UserDAO userDAO = new UserDAO();
    private final AddressService addressService = new AddressService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        
        if (pathInfo == null || pathInfo.equals("/")) {
            // Lấy userId và userType từ request
            String userIdStr = request.getParameter("userId");
            String userType = request.getParameter("userType");
            
            if (userIdStr != null && userType != null) {
                try {
                    Long userId = Long.parseLong(userIdStr);
                    // Lấy danh sách địa chỉ từ database
                    java.util.List<Address> addresses = addressDAO.getAddressesByUserId(userId, userType);
                    
                    // Trả về JSON cho frontend
                    response.setContentType("application/json");
                    response.setCharacterEncoding("UTF-8");
                    
                    // Tạo JSON array chứa danh sách địa chỉ
                    StringBuilder json = new StringBuilder("[");
                    for (int i = 0; i < addresses.size(); i++) {
                        Address addr = addresses.get(i);
                        if (i > 0) json.append(",");
                        json.append("{")
                            .append("\"id\":").append(addr.getId() != null ? addr.getId() : "null").append(",")
                            .append("\"receiverName\":\"").append(escapeJson(addr.getReceiverName() != null ? addr.getReceiverName() : "")).append("\",")
                            .append("\"receiverPhone\":\"").append(escapeJson(addr.getReceiverPhone() != null ? addr.getReceiverPhone() : "")).append("\",")
                            .append("\"addressDetails\":\"").append(escapeJson(addr.getAddressDetails() != null ? addr.getAddressDetails() : "")).append("\",")
                            .append("\"isDefault\":").append(addr.getIsDefault() != null && addr.getIsDefault())
                            .append("}");
                    }
                    json.append("]");
                    
                    response.getWriter().write(json.toString());
                    return;
                } catch (Exception e) {
                    e.printStackTrace();
                    // Trả về JSON error để frontend có thể xử lý
                    response.setContentType("application/json");
                    response.setCharacterEncoding("UTF-8");
                    response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    response.getWriter().write("{\"error\":\"Failed to load addresses: " + escapeJson(e.getMessage()) + "\"}");
                    return;
                }
            }
        }
        
        response.sendError(HttpServletResponse.SC_BAD_REQUEST);
    }

    /**
     * Xử lý POST request - phân loại action (create, update, delete, setDefault)
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        
        if ("create".equals(action)) {
            createAddress(request, response);
        } else if ("update".equals(action)) {
            updateAddress(request, response);
        } else if ("delete".equals(action)) {
            deleteAddress(request, response);
        } else if ("setDefault".equals(action)) {
            setDefaultAddress(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    /**
     * Tạo địa chỉ mới cho user
     */
    private void createAddress(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            // Lấy thông tin từ form
            Long userId = Long.parseLong(request.getParameter("userId"));
            String userType = request.getParameter("userType");
            String receiverName = request.getParameter("receiverName");
            String receiverPhone = request.getParameter("receiverPhone");
            String addressDetails = request.getParameter("addressDetails");
            Boolean isDefault = "true".equals(request.getParameter("isDefault"));

            // Tạo đối tượng Address
            Address address = new Address();
            if ("CUSTOMER".equalsIgnoreCase(userType)) {
                address.setCustomerId(userId);
            } else {
                address.setStaffId(userId);
            }
            address.setReceiverName(receiverName);
            address.setReceiverPhone(receiverPhone);
            address.setAddressDetails(addressDetails);
            address.setIsDefault(isDefault);

            // Tạo địa chỉ trong database (có validation)
            long addressId = addressService.create(address);
            if (addressId > 0) {
                // Nếu đặt làm default, cần bỏ default của các địa chỉ khác
                if (isDefault) {
                    addressDAO.setDefaultAddress(userId, userType, addressId);
                }
                
                HttpSession session = request.getSession();
                session.setAttribute("success", "Address created successfully.");
            } else {
                HttpSession session = request.getSession();
                session.setAttribute("error", "Failed to create address.");
            }
            
            String redirectUrl = request.getContextPath() + "/admin/user/list";
            String referer = request.getHeader("Referer");
            String typeParam = request.getParameter("type");
            if (typeParam != null && !typeParam.isEmpty()) {
                redirectUrl += "?type=" + typeParam;
            } else if (referer != null && referer.contains("type=")) {
                if (referer.contains("type=staff")) {
                    redirectUrl += "?type=staff";
                } else if (referer.contains("type=customer")) {
                    redirectUrl += "?type=customer";
                }
            }
            response.sendRedirect(redirectUrl);
        } catch (IllegalArgumentException e) {
            // Bắt lỗi validation từ AddressService
            HttpSession session = request.getSession();
            session.setAttribute("error", e.getMessage());
            String redirectUrl = request.getContextPath() + "/admin/user/list";
            String referer = request.getHeader("Referer");
            String typeParam = request.getParameter("type");
            if (typeParam != null && !typeParam.isEmpty()) {
                redirectUrl += "?type=" + typeParam;
            } else if (referer != null && referer.contains("type=")) {
                if (referer.contains("type=staff")) {
                    redirectUrl += "?type=staff";
                } else if (referer.contains("type=customer")) {
                    redirectUrl += "?type=customer";
                }
            }
            response.sendRedirect(redirectUrl);
        } catch (Exception e) {
            e.printStackTrace();
            HttpSession session = request.getSession();
            session.setAttribute("error", "Error: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/admin/user/list");
        }
    }

    /**
     * Cập nhật thông tin địa chỉ
     */
    private void updateAddress(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            // Lấy thông tin từ form
            Long id = Long.parseLong(request.getParameter("id"));
            Long userId = Long.parseLong(request.getParameter("userId"));
            String userType = request.getParameter("userType");
            String receiverName = request.getParameter("receiverName");
            String receiverPhone = request.getParameter("receiverPhone");
            String addressDetails = request.getParameter("addressDetails");
            Boolean isDefault = "true".equals(request.getParameter("isDefault"));

            // Tạo đối tượng Address với thông tin mới
            Address address = new Address();
            address.setId(id);
            if ("CUSTOMER".equalsIgnoreCase(userType)) {
                address.setCustomerId(userId);
            } else {
                address.setStaffId(userId);
            }
            address.setReceiverName(receiverName);
            address.setReceiverPhone(receiverPhone);
            address.setAddressDetails(addressDetails);
            address.setIsDefault(isDefault);

            // Cập nhật địa chỉ trong database (có validation)
            if (addressService.update(address)) {
                // Nếu đặt làm default, cần bỏ default của các địa chỉ khác
                if (isDefault) {
                    addressDAO.setDefaultAddress(userId, userType, id);
                }
                
                HttpSession session = request.getSession();
                session.setAttribute("success", "Address updated successfully.");
            } else {
                HttpSession session = request.getSession();
                session.setAttribute("error", "Failed to update address.");
            }
            
            // Redirect về trang list và giữ lại type parameter
            String redirectUrl = request.getContextPath() + "/admin/user/list";
            String referer = request.getHeader("Referer");
            String typeParam = request.getParameter("type");
            if (typeParam != null && !typeParam.isEmpty()) {
                redirectUrl += "?type=" + typeParam;
            } else if (referer != null && referer.contains("type=")) {
                if (referer.contains("type=staff")) {
                    redirectUrl += "?type=staff";
                } else if (referer.contains("type=customer")) {
                    redirectUrl += "?type=customer";
                }
            }
            response.sendRedirect(redirectUrl);
        } catch (IllegalArgumentException e) {
            // Bắt lỗi validation từ AddressService
            HttpSession session = request.getSession();
            session.setAttribute("error", e.getMessage());
            String redirectUrl = request.getContextPath() + "/admin/user/list";
            String referer = request.getHeader("Referer");
            String typeParam = request.getParameter("type");
            if (typeParam != null && !typeParam.isEmpty()) {
                redirectUrl += "?type=" + typeParam;
            } else if (referer != null && referer.contains("type=")) {
                if (referer.contains("type=staff")) {
                    redirectUrl += "?type=staff";
                } else if (referer.contains("type=customer")) {
                    redirectUrl += "?type=customer";
                }
            }
            response.sendRedirect(redirectUrl);
        } catch (Exception e) {
            e.printStackTrace();
            HttpSession session = request.getSession();
            session.setAttribute("error", "Error: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/admin/user/list");
        }
    }

    /**
     * Xóa địa chỉ
     */
    private void deleteAddress(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            Long id = Long.parseLong(request.getParameter("id"));

            // Xóa địa chỉ từ database
            if (addressDAO.deleteAddress(id)) {
                HttpSession session = request.getSession();
                session.setAttribute("success", "Address deleted successfully.");
            } else {
                HttpSession session = request.getSession();
                session.setAttribute("error", "Failed to delete address.");
            }
            
            String redirectUrl = request.getContextPath() + "/admin/user/list";
            String referer = request.getHeader("Referer");
            String typeParam = request.getParameter("type");
            if (typeParam != null && !typeParam.isEmpty()) {
                redirectUrl += "?type=" + typeParam;
            } else if (referer != null && referer.contains("type=")) {
                if (referer.contains("type=staff")) {
                    redirectUrl += "?type=staff";
                } else if (referer.contains("type=customer")) {
                    redirectUrl += "?type=customer";
                }
            }
            response.sendRedirect(redirectUrl);
        } catch (Exception e) {
            e.printStackTrace();
            HttpSession session = request.getSession();
            session.setAttribute("error", "Error: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/admin/user/list");
        }
    }

    /**
     * Đặt địa chỉ làm mặc định (set default address)
     */
    private void setDefaultAddress(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            Long userId = Long.parseLong(request.getParameter("userId"));
            String userType = request.getParameter("userType");
            Long addressId = Long.parseLong(request.getParameter("addressId"));

            // Đặt địa chỉ làm default và bỏ default của các địa chỉ khác
            if (addressDAO.setDefaultAddress(userId, userType, addressId)) {
                HttpSession session = request.getSession();
                session.setAttribute("success", "Default address updated successfully.");
            } else {
                HttpSession session = request.getSession();
                session.setAttribute("error", "Failed to update default address.");
            }
            
            String redirectUrl = request.getContextPath() + "/admin/user/list";
            String referer = request.getHeader("Referer");
            String typeParam = request.getParameter("type");
            if (typeParam != null && !typeParam.isEmpty()) {
                redirectUrl += "?type=" + typeParam;
            } else if (referer != null && referer.contains("type=")) {
                if (referer.contains("type=staff")) {
                    redirectUrl += "?type=staff";
                } else if (referer.contains("type=customer")) {
                    redirectUrl += "?type=customer";
                }
            }
            response.sendRedirect(redirectUrl);
        } catch (Exception e) {
            e.printStackTrace();
            HttpSession session = request.getSession();
            session.setAttribute("error", "Error: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/admin/user/list");
        }
    }

    /**
     * Escape các ký tự đặc biệt trong JSON để tránh lỗi parse
     */
    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }
}

