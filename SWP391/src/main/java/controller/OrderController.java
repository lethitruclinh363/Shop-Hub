package controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import dao.OrderItemDAO;
import dao.ProductDAO;
import dao.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Order;
import model.OrderItem;
import model.Product;
import model.User;
import service.OrderService;
import utils.VnpayUtil;

/**
 * Controller for admin order management
 * Handles /admin/orders/* routes
 */
@WebServlet("/admin/orders/*")
public class OrderController extends HttpServlet {
    private OrderService orderService;
    private OrderItemDAO orderItemDAO;
    private ProductDAO productDAO;
    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        super.init();
        orderService = new OrderService();
        orderItemDAO = new OrderItemDAO();
        productDAO = new ProductDAO();
        userDAO = new UserDAO();
    }

    /**
     * Check if user is authenticated and has admin/staff role
     */
    private boolean checkAuthorization(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        HttpSession session = request.getSession(false);
        
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        
        User user = (User) session.getAttribute("user");
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        
        // Check role - allow ADMIN and STAFF
        String role = null;
        if (user.getRole() != null && user.getRole().getName() != null) {
            role = user.getRole().getName();
        } else {
            role = (String) session.getAttribute("role");
        }
        
        if (role == null || (!"ADMIN".equalsIgnoreCase(role) && !"STAFF".equalsIgnoreCase(role))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied. Admin or Staff role required.");
            return false;
        }
        
        return true;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!checkAuthorization(request, response)) {
            return;
        }
        
        String path = request.getPathInfo();
        
        if (path == null || path.equals("/")) {
            listOrders(request, response);
        } else if (path.equals("/view")) {
            viewOrderDetail(request, response);
        } else if (path.equals("/search")) {
            searchOrders(request, response);
        } else if (path.equals("/create")) {
            showCreateOrderForm(request, response);
        } else if (path.equals("/customer-address")) {
            // AJAX endpoint for customer address auto-fill
            getCustomerAddresses(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!checkAuthorization(request, response)) {
            return;
        }
        
        String path = request.getPathInfo();
        String action = request.getParameter("action");
        
        if (path == null || path.equals("/")) {
            if ("update-status".equals(action)) {
                updateOrderStatus(request, response);
            } else if ("cancel".equals(action)) {
                cancelOrder(request, response);
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            }
        } else if (path.equals("/create")) {
            createOrderManually(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /**
     * List all orders with optional filters
     */
    private void listOrders(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<Order> orders = orderService.getAllOrders();
            
            // Build map customerId -> customerName
            Map<Long, String> customerNames = new HashMap<>();
            for (Order order : orders) {
                if (order.getCustomerId() != null && !customerNames.containsKey(order.getCustomerId())) {
                    userDAO.findById(order.getCustomerId().intValue()).ifPresent(user -> {
                        String name = user.getFullName() != null && !user.getFullName().trim().isEmpty() 
                            ? user.getFullName() 
                            : user.getUsername();
                        customerNames.put(order.getCustomerId(), name);
                    });
                }
            }
            
            // Calculate statistics
            Map<String, Integer> statistics = new HashMap<>();
            statistics.put("totalOrders", orderService.getTotalOrderCount());
            statistics.put("newOrders", orderService.getOrderCountByStatus(1));
            statistics.put("processingOrders", orderService.getOrderCountByStatus(2));
            statistics.put("shippingOrders", orderService.getOrderCountByStatus(3));
            statistics.put("deliveredOrders", orderService.getOrderCountByStatus(4));
            
            // Flash message pattern: read and remove session attributes
            HttpSession session = request.getSession(false);
            if (session != null) {
                Object success = session.getAttribute("success");
                Object error = session.getAttribute("error");
                if (success != null) {
                    request.setAttribute("success", success);
                    session.removeAttribute("success");
                }
                if (error != null) {
                    request.setAttribute("error", error);
                    session.removeAttribute("error");
                }
            }
            
            request.setAttribute("orders", orders);
            request.setAttribute("customerNames", customerNames);
            request.setAttribute("statistics", statistics);
            request.getRequestDispatcher("/views/admin/order-management.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "An error occurred while loading the order list.");
            request.getRequestDispatcher("/views/admin/order-management.jsp").forward(request, response);
        }
    }

    /**
     * Search orders with filters
     */
    private void searchOrders(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String keyword = request.getParameter("keyword");
            String statusParam = request.getParameter("status");
            String paymentStatus = request.getParameter("paymentStatus");
            
            Integer status = null;
            if (statusParam != null && !statusParam.trim().isEmpty()) {
                try {
                    status = Integer.parseInt(statusParam);
                } catch (NumberFormatException e) {
                    // Invalid status, ignore
                }
            }
            
            List<Order> orders = orderService.searchOrdersWithFilters(keyword, status, paymentStatus);
            
            // Build map customerId -> customerName
            Map<Long, String> customerNames = new HashMap<>();
            for (Order order : orders) {
                if (order.getCustomerId() != null && !customerNames.containsKey(order.getCustomerId())) {
                    userDAO.findById(order.getCustomerId().intValue()).ifPresent(user -> {
                        String name = user.getFullName() != null && !user.getFullName().trim().isEmpty() 
                            ? user.getFullName() 
                            : user.getUsername();
                        customerNames.put(order.getCustomerId(), name);
                    });
                }
            }
            
            // Calculate statistics
            Map<String, Integer> statistics = new HashMap<>();
            statistics.put("totalOrders", orderService.getTotalOrderCount());
            statistics.put("newOrders", orderService.getOrderCountByStatus(1));
            statistics.put("processingOrders", orderService.getOrderCountByStatus(2));
            statistics.put("shippingOrders", orderService.getOrderCountByStatus(3));
            statistics.put("deliveredOrders", orderService.getOrderCountByStatus(4));
            
            // Flash message pattern: read and remove session attributes
            HttpSession session = request.getSession(false);
            if (session != null) {
                Object success = session.getAttribute("success");
                Object error = session.getAttribute("error");
                if (success != null) {
                    request.setAttribute("success", success);
                    session.removeAttribute("success");
                }
                if (error != null) {
                    request.setAttribute("error", error);
                    session.removeAttribute("error");
                }
            }
            
            request.setAttribute("orders", orders);
            request.setAttribute("customerNames", customerNames);
            request.setAttribute("statistics", statistics);
            request.getRequestDispatcher("/views/admin/order-management.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "An error occurred while searching for orders.");
            request.getRequestDispatcher("/views/admin/order-management.jsp").forward(request, response);
        }
    }

    /**
     * View order detail
     */
    private void viewOrderDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String idParam = request.getParameter("id");
            if (idParam == null) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Order ID is required");
                return;
            }

            Long orderId = Long.parseLong(idParam);
            Optional<Order> orderOpt = orderService.getOrderById(orderId);

            if (!orderOpt.isPresent()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Order not found");
                return;
            }

            Order order = orderOpt.get();
            List<OrderItem> items = orderItemDAO.findByOrderId(orderId);

            // Build map productId -> productName để hiển thị trong JSP
            Map<Long, String> productNames = new HashMap<>();
            for (OrderItem it : items) {
                Long pid = it.getProductId();
                if (pid != null && !productNames.containsKey(pid)) {
                    productDAO.findById(pid).ifPresent(p -> productNames.put(pid, p.getName()));
                }
            }

            // Generate VNPAY payment URL if order is VNPAY and UNPAID
            if ("VNPAY".equalsIgnoreCase(order.getPaymentMethod()) && "UNPAID".equals(order.getPaymentStatus())) {
                try {
                    String ipAddr = VnpayUtil.getIpAddr(request);
                    // Build returnUrl giống CheckoutController
                    String returnUrl = request.getScheme() + "://" + request.getServerName() 
                        + (request.getServerPort() != 80 && request.getServerPort() != 443 ? ":" + request.getServerPort() : "")
                        + request.getContextPath() + "/vnpay/return";
                    String orderInfo = "Thanh toan don hang " + order.getOrderCode();
                    
                    String paymentUrl = VnpayUtil.buildPaymentUrl(
                        String.valueOf(orderId),
                        order.getOrderCode(),
                        order.getFinalAmount().longValue(),
                        orderInfo,
                        ipAddr,
                        returnUrl
                    );
                    
                    if (paymentUrl != null) {
                        // Log để debug
                        System.out.println("VNPAY Payment URL generated for order " + orderId + ": " + paymentUrl);
                        request.setAttribute("vnpayPaymentUrl", paymentUrl);
                    } else {
                        System.err.println("Failed to generate VNPAY payment URL for order " + orderId);
                    }
                } catch (Exception e) {
                    // Log error but don't fail the page
                    e.printStackTrace();
                    System.err.println("Failed to generate VNPAY payment URL: " + e.getMessage());
                }
            }

            // Flash message pattern: read and remove session attributes
            HttpSession session = request.getSession(false);
            if (session != null) {
                Object success = session.getAttribute("success");
                Object error = session.getAttribute("error");
                if (success != null) {
                    request.setAttribute("success", success);
                    session.removeAttribute("success");
                }
                if (error != null) {
                    request.setAttribute("error", error);
                    session.removeAttribute("error");
                }
            }

            request.setAttribute("order", order);
            request.setAttribute("items", items);
            request.setAttribute("productNames", productNames);
            request.getRequestDispatcher("/views/admin/order-detail.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid order ID");
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error loading order details");
        }
    }

    /**
     * Update order status
     */
    private void updateOrderStatus(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String idParam = request.getParameter("id");
            String statusParam = request.getParameter("status");
            
            if (idParam == null || statusParam == null) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Order ID and status are required");
                return;
            }
            
            Long orderId = Long.parseLong(idParam);
            Integer status = Integer.parseInt(statusParam);
            
            // Check payment status before updating order status
            Optional<Order> orderOpt = orderService.getOrderById(orderId);
            if (!orderOpt.isPresent()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Order not found");
                return;
            }
            
            Order order = orderOpt.get();
            
            // Block processing VNPAY orders that are not paid
            if (status == 2 && "VNPAY".equalsIgnoreCase(order.getPaymentMethod()) 
                && "UNPAID".equals(order.getPaymentStatus())) {
                HttpSession session = request.getSession(false);
                session.setAttribute("error", "Cannot process VNPAY order that is not paid. Please wait for payment confirmation.");
                response.sendRedirect(request.getContextPath() + "/admin/orders/view?id=" + orderId);
                return;
            }
            
            // Get current user (staff/admin) to set staff_id
            HttpSession session = request.getSession(false);
            User user = (User) session.getAttribute("user");
            
            // Update order status
            boolean success = orderService.updateOrderStatus(orderId, status);
            
            if (success) {
                // Update staff_id if not set
                if (order.getStaffId() == null && user != null) {
                    order.setStaffId(Long.valueOf(user.getId()));
                    orderService.updateOrder(order);
                }
                
                // Auto-set payment status to PAID when order is marked as Completed
                if (status == 5 && "UNPAID".equals(order.getPaymentStatus())) {
                    // Only set PAID for non-VNPAY orders (VNPAY must be paid via callback)
                    // For VNPAY orders that are UNPAID, skip auto-update to maintain data integrity
                    if (!"VNPAY".equalsIgnoreCase(order.getPaymentMethod())) {
                        try {
                            orderService.updatePaymentStatus(orderId, "PAID");
                            // Also update payment record if exists
                            service.PaymentService paymentService = new service.PaymentService();
                            Optional<model.Payment> paymentOpt = paymentService.getPaymentByOrderId(orderId);
                            if (paymentOpt.isPresent()) {
                                paymentService.updatePaymentStatus(paymentOpt.get().getId(), "PAID");
                            }
                        } catch (IllegalArgumentException e) {
                            // If validation fails (e.g., order is cancelled), log but don't fail the status update
                            System.err.println("Warning: Could not auto-set payment status to PAID: " + e.getMessage());
                        }
                    }
                }
                
                session.setAttribute("success", "Order status has been updated successfully.");
            } else {
                session.setAttribute("error", "Unable to update order status.");
            }
            
            response.sendRedirect(request.getContextPath() + "/admin/orders/view?id=" + orderId);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid order ID or status");
        } catch (IllegalArgumentException e) {
            HttpSession session = request.getSession(false);
            session.setAttribute("error", e.getMessage());
            String orderId = request.getParameter("id");
            response.sendRedirect(request.getContextPath() + "/admin/orders/view?id=" + orderId);
        } catch (SQLException e) {
            e.printStackTrace();
            HttpSession session = request.getSession(false);
            session.setAttribute("error", "An error occurred while updating the order status.");
            String orderId = request.getParameter("id");
            response.sendRedirect(request.getContextPath() + "/admin/orders/view?id=" + orderId);
        }
    }

    /**
     * Cancel order and restore stock
     */
    private void cancelOrder(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String idParam = request.getParameter("id");
            if (idParam == null) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Order ID is required");
                return;
            }
            
            Long orderId = Long.parseLong(idParam);
            
            // Get order
            Optional<Order> orderOpt = orderService.getOrderById(orderId);
            if (!orderOpt.isPresent()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Order not found");
                return;
            }
            
            Order order = orderOpt.get();
            
            // Check if order can be cancelled
            if (order.getStatus() == 3 || order.getStatus() == 4 || order.getStatus() == 5) {
                HttpSession session = request.getSession(false);
                session.setAttribute("error", "You cannot cancel an order that has already been delivered or completed.");
                response.sendRedirect(request.getContextPath() + "/admin/orders/view?id=" + orderId);
                return;
            }
            
            java.sql.Connection conn = null;
            try {
                conn = new utils.DBContext().getConnection();
                conn.setAutoCommit(false);

                // 1. Get order items with the same connection
                List<OrderItem> items = orderItemDAO.findByOrderId(conn, orderId);

                // 2. Restore stock for each item inside the transaction
                for (OrderItem item : items) {
                    if (!productDAO.increaseQuantity(conn, item.getProductId(), item.getQuantity())) {
                        throw new SQLException("Failed to restore stock for product " + item.getProductId());
                    }
                }

                // 3. Update order status to Cancelled (0) using transactional variant
                orderService.updateOrderStatus(conn, orderId, 0);

                // 4. Update payment status if paid (REFUND) and update payment record if exists
                if ("PAID".equals(order.getPaymentStatus())) {
                    orderService.updatePaymentStatus(conn, orderId, "REFUND");
                    service.PaymentService paymentService = new service.PaymentService();
                    Optional<model.Payment> paymentOpt = paymentService.getPaymentByOrderId(orderId);
                    if (paymentOpt.isPresent()) {
                        paymentService.updatePaymentStatus(conn, paymentOpt.get().getId(), "REFUND");
                    }
                }

                conn.commit();

                HttpSession session = request.getSession(false);
                session.setAttribute("success", "Order has been cancelled and stock successfully restored.");
                response.sendRedirect(request.getContextPath() + "/admin/orders/view?id=" + orderId);
            } catch (Exception e) {
                if (conn != null) {
                    try {
                        conn.rollback();
                    } catch (SQLException ignore) {
                    }
                }
                throw e;
            } finally {
                if (conn != null) {
                    try {
                        conn.setAutoCommit(true);
                        conn.close();
                    } catch (SQLException ignore) {
                    }
                }
            }
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid order ID");
        } catch (SQLException e) {
            e.printStackTrace();
            HttpSession session = request.getSession(false);
            session.setAttribute("error", "An error occurred while cancelling the order.");
            String orderId = request.getParameter("id");
            response.sendRedirect(request.getContextPath() + "/admin/orders/view?id=" + orderId);
        }
    }

    /**
     * Show create order form (GET)
     */
    private void showCreateOrderForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // Get list of customers
            List<User> customers = userDAO.findAllCustomers();
            
            // Get list of active products
            List<Product> products = productDAO.findAllActive();
            
            request.setAttribute("customers", customers);
            request.setAttribute("products", products);
            request.getRequestDispatcher("/views/admin/order-create.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "An error occurred while loading the create order form.");
            try {
                listOrders(request, response);
            } catch (Exception ex) {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            }
        }
    }

    /**
     * Create order manually (POST)
     */
    private void createOrderManually(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User staff = (User) session.getAttribute("user");
        
        if (staff == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        try {
            // Parse form data
            OrderService.ManualOrderForm form = new OrderService.ManualOrderForm();
            
            // Customer ID (optional - can be null for walk-in customers)
            String customerIdParam = request.getParameter("customerId");
            if (customerIdParam != null && !customerIdParam.trim().isEmpty()) {
                try {
                    form.setCustomerId(Long.parseLong(customerIdParam));
                } catch (NumberFormatException e) {
                    // Invalid customer ID, treat as null
                }
            }

            // Products and quantities
            String[] productIdParams = request.getParameterValues("productId");
            String[] quantityParams = request.getParameterValues("quantity");
            
            if (productIdParams == null || productIdParams.length == 0) {
                session.setAttribute("error", "At least one product is required.");
                response.sendRedirect(request.getContextPath() + "/admin/orders/create");
                return;
            }

            List<Long> productIds = new ArrayList<>();
            List<Integer> quantities = new ArrayList<>();
            
            for (int i = 0; i < productIdParams.length; i++) {
                try {
                    Long productId = Long.parseLong(productIdParams[i]);
                    Integer quantity = Integer.parseInt(quantityParams[i]);
                    
                    if (productId > 0 && quantity > 0) {
                        productIds.add(productId);
                        quantities.add(quantity);
                    }
                } catch (NumberFormatException e) {
                    // Skip invalid entries
                }
            }

            if (productIds.isEmpty()) {
                session.setAttribute("error", "At least one valid product is required.");
                response.sendRedirect(request.getContextPath() + "/admin/orders/create");
                return;
            }

            form.setProductIds(productIds);
            form.setQuantities(quantities);

            // Shipping info
            form.setReceiverName(request.getParameter("receiverName"));
            form.setReceiverPhone(request.getParameter("receiverPhone"));
            form.setShippingAddress(request.getParameter("shippingAddress"));
            form.setNote(request.getParameter("note"));

            // Payment info
            String paymentMethod = request.getParameter("paymentMethod");
            String paymentStatus = request.getParameter("paymentStatus");
            
            if (paymentMethod != null) {
                paymentMethod = paymentMethod.trim();
            }
            if (paymentStatus != null) {
                paymentStatus = paymentStatus.toUpperCase();
            } else {
                paymentStatus = "UNPAID";
            }

            // VALIDATION: VNPAY must be UNPAID
            if ("VNPAY".equalsIgnoreCase(paymentMethod) && "PAID".equals(paymentStatus)) {
                session.setAttribute("error", "VNPAY orders must be UNPAID. Payment will be processed via VNPAY gateway.");
                response.sendRedirect(request.getContextPath() + "/admin/orders/create");
                return;
            }

            // Force UNPAID for VNPAY
            if ("VNPAY".equalsIgnoreCase(paymentMethod)) {
                paymentStatus = "UNPAID";
            }

            form.setPaymentMethod(paymentMethod);
            form.setPaymentStatus(paymentStatus);
            
            String discountAmountParam = request.getParameter("discountAmount");
            if (discountAmountParam != null && !discountAmountParam.trim().isEmpty()) {
                try {
                    form.setDiscountAmount(new BigDecimal(discountAmountParam));
                } catch (NumberFormatException e) {
                    form.setDiscountAmount(BigDecimal.ZERO);
                }
            }

            String shippingFeeParam = request.getParameter("shippingFee");
            if (shippingFeeParam != null && !shippingFeeParam.trim().isEmpty()) {
                try {
                    form.setShippingFee(new BigDecimal(shippingFeeParam));
                } catch (NumberFormatException e) {
                    form.setShippingFee(BigDecimal.valueOf(30000));
                }
            }

            form.setTransactionCode(request.getParameter("transactionCode"));

            // Create order
            Long orderId = orderService.createOrderManually(form, Long.valueOf(staff.getId()));
            
            // If VNPAY, create payment URL and redirect or show link
            if ("VNPAY".equalsIgnoreCase(paymentMethod)) {
                try {
                    Optional<Order> orderOpt = orderService.getOrderById(orderId);
                    if (orderOpt.isPresent()) {
                        Order order = orderOpt.get();
                        String ipAddr = VnpayUtil.getIpAddr(request);
                        // Build returnUrl giống CheckoutController
                        String returnUrl = request.getScheme() + "://" + request.getServerName() 
                            + (request.getServerPort() != 80 && request.getServerPort() != 443 ? ":" + request.getServerPort() : "")
                            + request.getContextPath() + "/vnpay/return";
                        String orderInfo = "Thanh toan don hang " + order.getOrderCode();
                        
                        String paymentUrl = VnpayUtil.buildPaymentUrl(
                            String.valueOf(orderId),
                            order.getOrderCode(),
                            order.getFinalAmount().longValue(),
                            orderInfo,
                            ipAddr,
                            returnUrl
                        );
                        
                        if (paymentUrl != null) {
                            // Log để debug
                            System.out.println("VNPAY Payment URL generated: " + paymentUrl);
                            // Option: Lưu vào session và hiển thị link trong order detail page
                            session.setAttribute("vnpayPaymentUrl", paymentUrl);
                            session.setAttribute("success", "Order created successfully with ID: " + orderId + ". Please complete VNPAY payment.");
                        } else {
                            session.setAttribute("error", "Order created but failed to generate VNPAY payment URL. Please contact support.");
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    session.setAttribute("error", "Order created but failed to generate VNPAY payment URL: " + e.getMessage());
                }
            } else {
                session.setAttribute("success", "Order created successfully with ID: " + orderId);
            }
            
            response.sendRedirect(request.getContextPath() + "/admin/orders/view?id=" + orderId);
        } catch (IllegalArgumentException e) {
            session.setAttribute("error", e.getMessage());
            response.sendRedirect(request.getContextPath() + "/admin/orders/create");
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("error", "An error occurred while creating the order: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/admin/orders/create");
        }
    }

    /**
     * AJAX endpoint: Get customer addresses for auto-fill
     * GET /admin/orders/customer-address?customerId=123
     */
    private void getCustomerAddresses(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Authorization already checked in doGet()
        
        try {
            String customerIdParam = request.getParameter("customerId");
            if (customerIdParam == null || customerIdParam.trim().isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"Customer ID is required\"}");
                return;
            }
            
            Long customerId = Long.parseLong(customerIdParam);
            
            // Get customer info
            Optional<User> customerOpt = userDAO.findById(customerId.intValue());
            
            if (!customerOpt.isPresent()) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"Customer not found\"}");
                return;
            }
            
            User customer = customerOpt.get();
            
            // Get customer addresses
            service.AddressService addressService = new service.AddressService();
            List<model.Address> addresses = addressService.findByCustomerId(customerId);
            
            // Find default address (first one with isDefault=true, or first in list)
            // Addresses are already ordered by is_default DESC, so first is default
            model.Address defaultAddress = addresses.isEmpty() ? null : addresses.get(0);
            
            // Build JSON response
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            
            StringBuilder json = new StringBuilder();
            json.append("{");
            json.append("\"customer\":{");
            json.append("\"id\":").append(customer.getId()).append(",");
            json.append("\"fullName\":\"").append(escapeJson(customer.getFullName() != null ? customer.getFullName() : "")).append("\",");
            json.append("\"phone\":\"").append(escapeJson(customer.getPhone() != null ? customer.getPhone() : "")).append("\",");
            json.append("\"email\":\"").append(escapeJson(customer.getEmail() != null ? customer.getEmail() : "")).append("\"");
            json.append("},");
            json.append("\"addresses\":[");
            
            for (int i = 0; i < addresses.size(); i++) {
                model.Address addr = addresses.get(i);
                if (i > 0) json.append(",");
                json.append("{");
                json.append("\"id\":").append(addr.getId()).append(",");
                json.append("\"receiverName\":\"").append(escapeJson(addr.getReceiverName() != null ? addr.getReceiverName() : "")).append("\",");
                json.append("\"receiverPhone\":\"").append(escapeJson(addr.getReceiverPhone() != null ? addr.getReceiverPhone() : "")).append("\",");
                json.append("\"addressDetails\":\"").append(escapeJson(addr.getAddressDetails() != null ? addr.getAddressDetails() : "")).append("\",");
                json.append("\"isDefault\":").append(addr.getIsDefault() != null && addr.getIsDefault());
                json.append("}");
            }
            
            json.append("],");
            json.append("\"defaultAddress\":");
            
            if (defaultAddress != null) {
                json.append("{");
                json.append("\"id\":").append(defaultAddress.getId()).append(",");
                json.append("\"receiverName\":\"").append(escapeJson(defaultAddress.getReceiverName() != null ? defaultAddress.getReceiverName() : "")).append("\",");
                json.append("\"receiverPhone\":\"").append(escapeJson(defaultAddress.getReceiverPhone() != null ? defaultAddress.getReceiverPhone() : "")).append("\",");
                json.append("\"addressDetails\":\"").append(escapeJson(defaultAddress.getAddressDetails() != null ? defaultAddress.getAddressDetails() : "")).append("\"");
                json.append("}");
            } else {
                json.append("null");
            }
            
            json.append("}");
            
            response.getWriter().write(json.toString());
            
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Invalid customer ID\"}");
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Internal server error\"}");
        }
    }

    /**
     * Escape JSON string to prevent injection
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

