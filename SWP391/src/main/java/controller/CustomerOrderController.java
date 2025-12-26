package controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import dao.OrderItemDAO;
import dao.ProductDAO;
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

/**
 * Controller for customer order management
 * Handles /my-orders/* routes
 */
@WebServlet("/my-orders/*")
public class CustomerOrderController extends HttpServlet {
    private OrderService orderService;
    private OrderItemDAO orderItemDAO;
    private ProductDAO productDAO;

    @Override
    public void init() throws ServletException {
        super.init();
        orderService = new OrderService();
        orderItemDAO = new OrderItemDAO();
        productDAO = new ProductDAO();
    }

    /**
     * Check if user is authenticated and is customer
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
        
        return true;
    }

    /**
     * Check if order belongs to current customer
     */
    private boolean checkOrderOwnership(Long orderId, Long customerId) throws SQLException {
        Optional<Order> orderOpt = orderService.getOrderById(orderId);
        if (!orderOpt.isPresent()) {
            return false;
        }
        Order order = orderOpt.get();
        return order.getCustomerId().equals(customerId);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!checkAuthorization(request, response)) {
            return;
        }
        
        HttpSession session = request.getSession(false);
        User user = (User) session.getAttribute("user");
        Long customerId = Long.valueOf(user.getId());
        
        String path = request.getPathInfo();
        
        if (path == null || path.equals("/")) {
            listMyOrders(request, response, customerId);
        } else if (path.equals("/view")) {
            viewOrderDetail(request, response, customerId);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /**
     * List customer's orders
     */
    private void listMyOrders(HttpServletRequest request, HttpServletResponse response, Long customerId)
            throws ServletException, IOException {
        try {
            String statusParam = request.getParameter("status");
            Integer status = null;
            if (statusParam != null && !statusParam.trim().isEmpty()) {
                try {
                    status = Integer.parseInt(statusParam);
                } catch (NumberFormatException e) {
                    // Invalid status, ignore
                }
            }
            
            List<Order> orders;
            if (status != null) {
                orders = orderService.getOrdersByStatus(status);
                // Filter by customer
                orders.removeIf(order -> !order.getCustomerId().equals(customerId));
            } else {
                orders = orderService.getOrdersByCustomerId(customerId);
            }
            
            request.setAttribute("orders", orders);
            request.getRequestDispatcher("/views/my-orders.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "An error occurred while loading your orders.");
            request.getRequestDispatcher("/views/my-orders.jsp").forward(request, response);
        }
    }

    /**
     * View order detail (customer can only view their own orders)
     */
    private void viewOrderDetail(HttpServletRequest request, HttpServletResponse response, Long customerId)
            throws ServletException, IOException {
        try {
            String idParam = request.getParameter("id");
            if (idParam == null) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Order ID is required");
                return;
            }
            
            Long orderId = Long.parseLong(idParam);
            
            // Check ownership
            if (!checkOrderOwnership(orderId, customerId)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "You can only view your own orders");
                return;
            }
            
            Optional<Order> orderOpt = orderService.getOrderById(orderId);
            if (!orderOpt.isPresent()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Order not found");
                return;
            }
            
            Order order = orderOpt.get();
            List<OrderItem> items = orderItemDAO.findByOrderId(orderId);

            // build productName map and productThumbnail map by productId
            Map<Long, String> productNames = new HashMap<>();
            Map<Long, String> productThumbnails = new HashMap<>();
            for (OrderItem it : items) {
                Long pid = it.getProductId();
                if (pid != null && !productNames.containsKey(pid)) {
                    Optional<Product> pOpt = productDAO.findById(pid);
                    pOpt.ifPresent(p -> {
                        productNames.put(pid, p.getName());
                        if (p.getThumbnailUrl() != null && !p.getThumbnailUrl().trim().isEmpty()) {
                            productThumbnails.put(pid, p.getThumbnailUrl());
                        }
                    });
                }
            }

            request.setAttribute("order", order);
            request.setAttribute("items", items);
            request.setAttribute("productNames", productNames);
            request.setAttribute("productThumbnails", productThumbnails);
            request.getRequestDispatcher("/views/order-detail.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid order ID");
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error loading order details");
        }
    }
}

