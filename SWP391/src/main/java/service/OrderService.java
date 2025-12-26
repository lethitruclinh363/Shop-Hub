package service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import dao.OrderDAO;
import dao.OrderItemDAO;
import dao.ProductDAO;
import model.Order;
import model.OrderItem;
import model.Product;
import utils.DBContext;

/**
 * Service layer for orders
 * Provides business logic and validation
 */
public class OrderService {
    private final OrderDAO orderDAO;

    public OrderService() {
        this.orderDAO = new OrderDAO();
    }

    /**
     * Create a new order
     * @param order Order object
     * @return Generated order ID
     * @throws SQLException
     * @throws IllegalArgumentException if validation fails
     */
    public Long createOrder(Order order) throws SQLException {
        validateOrder(order);
        return orderDAO.create(order);
    }

    /**
     * Create order with connection (for transaction)
     * @param conn Connection object
     * @param order Order object
     * @return Generated order ID
     * @throws SQLException
     * @throws IllegalArgumentException if validation fails
     */
    public Long createOrder(Connection conn, Order order) throws SQLException {
        validateOrder(order);
        return orderDAO.create(conn, order);
    }

    /**
     * Get order by ID
     * @param id Order ID
     * @return Optional Order
     * @throws SQLException
     */
    public Optional<Order> getOrderById(Long id) throws SQLException {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Order ID cannot be null or invalid");
        }
        return orderDAO.findById(id);
    }

    /**
     * Get order by order code
     * @param orderCode Order code
     * @return Optional Order
     * @throws SQLException
     */
    public Optional<Order> getOrderByCode(String orderCode) throws SQLException {
        if (orderCode == null || orderCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Order code cannot be null or empty");
        }
        return orderDAO.findByOrderCode(orderCode);
    }

    /**
     * Get all orders
     * @return List of orders
     * @throws SQLException
     */
    public List<Order> getAllOrders() throws SQLException {
        return orderDAO.findAll();
    }

    /**
     * Get orders by customer ID
     * @param customerId Customer ID
     * @return List of orders
     * @throws SQLException
     */
    public List<Order> getOrdersByCustomerId(Long customerId) throws SQLException {
        if (customerId == null || customerId <= 0) {
            throw new IllegalArgumentException("Customer ID cannot be null or invalid");
        }
        return orderDAO.findByCustomerId(customerId);
    }

    /**
     * Get orders by status
     * @param status Order status
     * @return List of orders
     * @throws SQLException
     */
    public List<Order> getOrdersByStatus(Integer status) throws SQLException {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        return orderDAO.findByStatus(status);
    }

    /**
     * Search orders by keyword
     * @param keyword Search keyword
     * @return List of orders
     * @throws SQLException
     */
    public List<Order> searchOrders(String keyword) throws SQLException {
        if (keyword == null) {
            keyword = "";
        }
        return orderDAO.search(keyword);
    }

    /**
     * Search orders with filters
     * @param keyword Search keyword (optional)
     * @param status Order status (optional)
     * @param paymentStatus Payment status (optional)
     * @return List of orders
     * @throws SQLException
     */
    public List<Order> searchOrdersWithFilters(String keyword, Integer status, String paymentStatus) throws SQLException {
        return orderDAO.searchWithFilters(keyword, status, paymentStatus);
    }

    /**
     * Update order
     * @param order Order object with updated data
     * @return true if updated successfully
     * @throws SQLException
     * @throws IllegalArgumentException if validation fails
     */
    public boolean updateOrder(Order order) throws SQLException {
        if (order == null || order.getId() == null) {
            throw new IllegalArgumentException("Order and Order ID cannot be null");
        }
        
        // Check if order exists
        Optional<Order> existing = orderDAO.findById(order.getId());
        if (!existing.isPresent()) {
            throw new IllegalArgumentException("Order not found");
        }
        
        validateOrder(order);
        return orderDAO.update(order);
    }

    /**
     * Update order status
     * @param orderId Order ID
     * @param status New status
     * @return true if updated successfully
     * @throws SQLException
     * @throws IllegalArgumentException if validation fails
     */
    public boolean updateOrderStatus(Long orderId, Integer status) throws SQLException {
        if (orderId == null || orderId <= 0) {
            throw new IllegalArgumentException("Order ID cannot be null or invalid");
        }
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        
        // Check if order exists
        Optional<Order> existing = orderDAO.findById(orderId);
        if (!existing.isPresent()) {
            throw new IllegalArgumentException("Order not found");
        }
        
        // Validate status transition (basic validation)
        Order order = existing.get();
        if (!isValidStatusTransition(order.getStatus(), status)) {
            throw new IllegalArgumentException("Invalid status transition from " + order.getStatus() + " to " + status);
        }
        
        return orderDAO.updateStatus(orderId, status);
    }

    /**
     * Update order status with connection (for transaction)
     * @param conn Connection object
     * @param orderId Order ID
     * @param status New status
     * @return true if updated successfully
     * @throws SQLException
     */
    public boolean updateOrderStatus(Connection conn, Long orderId, Integer status) throws SQLException {
        if (orderId == null || orderId <= 0) {
            throw new IllegalArgumentException("Order ID cannot be null or invalid");
        }
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        return orderDAO.updateStatus(conn, orderId, status);
    }

    /**
     * Update payment status
     * @param orderId Order ID
     * @param paymentStatus New payment status
     * @return true if updated successfully
     * @throws SQLException
     * @throws IllegalArgumentException if validation fails
     */
    public boolean updatePaymentStatus(Long orderId, String paymentStatus) throws SQLException {
        if (orderId == null || orderId <= 0) {
            throw new IllegalArgumentException("Order ID cannot be null or invalid");
        }
        if (paymentStatus == null || paymentStatus.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment status cannot be null or empty");
        }
        
        // Validate payment status format
        if (!isValidPaymentStatus(paymentStatus)) {
            throw new IllegalArgumentException("Invalid payment status: " + paymentStatus);
        }
        
        // Check if order exists
        Optional<Order> existing = orderDAO.findById(orderId);
        if (!existing.isPresent()) {
            throw new IllegalArgumentException("Order not found");
        }
        
        Order order = existing.get();
        
        // R1: Block PAID when order is CANCELLED
        if ("PAID".equals(paymentStatus) && order.getStatus() == 0) {
            throw new IllegalArgumentException("Cannot set payment to PAID for cancelled order");
        }
        
        // R2: Block manual PAID for VNPAY orders (must be callback-only)
        if ("PAID".equals(paymentStatus) && "VNPAY".equalsIgnoreCase(order.getPaymentMethod())) {
            throw new IllegalArgumentException("VNPAY payment status can only be updated via payment callback. Cannot set PAID manually.");
        }
        
        // R3: Block REFUND for non-cancelled orders
        if ("REFUND".equals(paymentStatus) && order.getStatus() != 0) {
            throw new IllegalArgumentException("Cannot set payment to REFUND for non-cancelled order. Use cancel order action instead.");
        }
        
        return orderDAO.updatePaymentStatus(orderId, paymentStatus);
    }

    /**
     * Update payment status with connection (for transaction)
     * Used by VNPAY callbacks and other transaction contexts
     * @param conn Connection object
     * @param orderId Order ID
     * @param paymentStatus New payment status
     * @return true if updated successfully
     * @throws SQLException
     * @throws IllegalArgumentException if validation fails
     */
    public boolean updatePaymentStatus(Connection conn, Long orderId, String paymentStatus) throws SQLException {
        if (orderId == null || orderId <= 0) {
            throw new IllegalArgumentException("Order ID cannot be null or invalid");
        }
        if (paymentStatus == null || paymentStatus.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment status cannot be null or empty");
        }
        
        // Validate payment status format
        if (!isValidPaymentStatus(paymentStatus)) {
            throw new IllegalArgumentException("Invalid payment status: " + paymentStatus);
        }
        
        // Note: This method is used in transaction contexts (e.g., VNPAY callbacks)
        // where order validation is done by the caller. However, we still check
        // critical business rules to prevent data inconsistency.
        
        // R1: Block PAID when order is CANCELLED (even in transaction context)
        if ("PAID".equals(paymentStatus)) {
            Optional<Order> existing = orderDAO.findById(orderId);
            if (existing.isPresent() && existing.get().getStatus() == 0) {
                throw new IllegalArgumentException("Cannot set payment to PAID for cancelled order");
            }
        }
        
        return orderDAO.updatePaymentStatus(conn, orderId, paymentStatus);
    }

    /**
     * Delete order
     * @param id Order ID
     * @return true if deleted successfully
     * @throws SQLException
     */
    public boolean deleteOrder(Long id) throws SQLException {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Order ID cannot be null or invalid");
        }
        
        // Check if order exists
        Optional<Order> existing = orderDAO.findById(id);
        if (!existing.isPresent()) {
            throw new IllegalArgumentException("Order not found");
        }
        
        // Business rule: Only allow delete if order is cancelled or new
        Order order = existing.get();
        if (order.getStatus() != 0 && order.getStatus() != 1) {
            throw new IllegalArgumentException("Cannot delete order that is not cancelled or new");
        }
        
        return orderDAO.delete(id);
    }

    /**
     * Get total order count
     * @return Total count
     * @throws SQLException
     */
    public int getTotalOrderCount() throws SQLException {
        return orderDAO.count();
    }

    /**
     * Get order count by status
     * @param status Order status
     * @return Count
     * @throws SQLException
     */
    public int getOrderCountByStatus(Integer status) throws SQLException {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        return orderDAO.countByStatus(status);
    }

    /**
     * Validate order data
     * @param order Order object
     * @throws IllegalArgumentException if validation fails
     */
    private void validateOrder(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }
        if (order.getCustomerId() == null || order.getCustomerId() <= 0) {
            throw new IllegalArgumentException("Customer ID cannot be null or invalid");
        }
        if (order.getOrderCode() == null || order.getOrderCode().trim().isEmpty()) {
            throw new IllegalArgumentException("Order code cannot be null or empty");
        }
        if (order.getTotalAmount() == null || order.getTotalAmount().compareTo(java.math.BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Total amount cannot be null or negative");
        }
        if (order.getReceiverName() == null || order.getReceiverName().trim().isEmpty()) {
            throw new IllegalArgumentException("Receiver name cannot be null or empty");
        }
        if (order.getReceiverPhone() == null || order.getReceiverPhone().trim().isEmpty()) {
            throw new IllegalArgumentException("Receiver phone cannot be null or empty");
        }
        if (order.getShippingAddress() == null || order.getShippingAddress().trim().isEmpty()) {
            throw new IllegalArgumentException("Shipping address cannot be null or empty");
        }
        if (order.getPaymentMethod() == null || order.getPaymentMethod().trim().isEmpty()) {
            throw new IllegalArgumentException("Payment method cannot be null or empty");
        }
        if (order.getStatus() == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        if (!isValidStatus(order.getStatus())) {
            throw new IllegalArgumentException("Invalid order status: " + order.getStatus());
        }
    }

    /**
     * Validate status transition
     * @param currentStatus Current status
     * @param newStatus New status
     * @return true if transition is valid
     *
     * Status meaning:
     * 0 = Cancelled
     * 1 = New
     * 2 = Processing
     * 3 = Shipping
     * 4 = Delivered
     * 5 = Completed
     * 6 = Pending payment (for online gateways like VNPAY)
     */
    private boolean isValidStatusTransition(Integer currentStatus, Integer newStatus) {
        // Status: 0=Cancelled, 1=New, 2=Processing, 3=Shipping, 4=Delivered, 5=Completed, 6=Pending payment
        
        // Cancelled cannot transition to anything
        if (currentStatus == 0) {
            return false;
        }
        
        // Completed cannot transition to anything except itself
        if (currentStatus == 5) {
            return newStatus == 5;
        }
        
        // New can go to Processing or Cancelled
        if (currentStatus == 1) {
            return newStatus == 2 || newStatus == 0;
        }
        
        // Processing can go to Shipping or Cancelled
        if (currentStatus == 2) {
            return newStatus == 3 || newStatus == 0;
        }
        
        // Shipping can go to Delivered
        if (currentStatus == 3) {
            return newStatus == 4;
        }
        
        // Delivered can go to Completed
        if (currentStatus == 4) {
            return newStatus == 5;
        }
        
        return false;
    }

    /**
     * Validate order status
     * @param status Order status
     * @return true if valid
     */
    private boolean isValidStatus(Integer status) {
        // Status: 0=Cancelled, 1=New, 2=Processing, 3=Shipping, 4=Delivered, 5=Completed, 6=Pending payment
        return status >= 0 && status <= 6;
    }

    /**
     * Validate payment status
     * @param paymentStatus Payment status
     * @return true if valid
     */
    private boolean isValidPaymentStatus(String paymentStatus) {
        String upper = paymentStatus.toUpperCase();
        return upper.equals("PAID") || upper.equals("UNPAID") || upper.equals("REFUND");
    }

    /**
     * Generate order code
     * Format: ORD-YYYYMMDD-HHMMSS-XXXX (last 4 random digits)
     * @return Generated order code
     */
    private String generateOrderCode() {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        String dateTime = now.format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        int random = (int) (Math.random() * 10000);
        return "ORD-" + dateTime + "-" + String.format("%04d", random);
    }

    /**
     * Create order manually by admin/staff
     * @param form Manual order form data
     * @param staffId Staff/Admin ID who creates the order
     * @return Created order ID
     * @throws SQLException
     * @throws IllegalArgumentException if validation fails
     */
    public Long createOrderManually(ManualOrderForm form, Long staffId) throws SQLException {
        if (form == null) {
            throw new IllegalArgumentException("Order form cannot be null");
        }
        if (staffId == null || staffId <= 0) {
            throw new IllegalArgumentException("Staff ID cannot be null or invalid");
        }

        // Validate customer (optional - can be null for walk-in customers)
        if (form.getCustomerId() != null && form.getCustomerId() > 0) {
            dao.UserDAO userDAO = new dao.UserDAO();
            Optional<model.User> customerOpt = userDAO.findById(form.getCustomerId().intValue());
            if (!customerOpt.isPresent()) {
                throw new IllegalArgumentException("Customer not found");
            }
        }

        // Validate products and stock
        ProductDAO productDAO = new ProductDAO();
        List<Product> products = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        if (form.getProductIds() == null || form.getProductIds().isEmpty()) {
            throw new IllegalArgumentException("At least one product is required");
        }

        for (int i = 0; i < form.getProductIds().size(); i++) {
            Long productId = form.getProductIds().get(i);
            Integer quantity = form.getQuantities().get(i);

            if (productId == null || productId <= 0) {
                throw new IllegalArgumentException("Invalid product ID");
            }
            if (quantity == null || quantity <= 0) {
                throw new IllegalArgumentException("Quantity must be greater than 0");
            }

            Optional<Product> productOpt = productDAO.findById(productId);
            if (!productOpt.isPresent()) {
                throw new IllegalArgumentException("Product with ID " + productId + " not found");
            }

            Product product = productOpt.get();
            if (product.getStatus() == null || product.getStatus() != 1) {
                throw new IllegalArgumentException("Product " + product.getName() + " is not active");
            }

            if (product.getQuantity() == null || product.getQuantity() < quantity) {
                throw new IllegalArgumentException("Insufficient stock for product " + product.getName() + 
                    ". Available: " + product.getQuantity() + ", Requested: " + quantity);
            }

            products.add(product);
            BigDecimal unitPrice = product.getSalePrice() != null ? product.getSalePrice() : product.getBasePrice();
            totalAmount = totalAmount.add(unitPrice.multiply(BigDecimal.valueOf(quantity)));
        }

        // Validate shipping info
        if (form.getReceiverName() == null || form.getReceiverName().trim().isEmpty()) {
            throw new IllegalArgumentException("Receiver name is required");
        }
        if (form.getReceiverPhone() == null || form.getReceiverPhone().trim().isEmpty()) {
            throw new IllegalArgumentException("Receiver phone is required");
        }
        if (form.getShippingAddress() == null || form.getShippingAddress().trim().isEmpty()) {
            throw new IllegalArgumentException("Shipping address is required");
        }
        if (form.getPaymentMethod() == null || form.getPaymentMethod().trim().isEmpty()) {
            throw new IllegalArgumentException("Payment method is required");
        }

        // Validate payment status
        String paymentStatus = form.getPaymentStatus() != null ? form.getPaymentStatus().toUpperCase() : "UNPAID";
        if (!isValidPaymentStatus(paymentStatus)) {
            throw new IllegalArgumentException("Invalid payment status: " + paymentStatus);
        }

        // Validate VNPAY + PAID combination
        String paymentMethod = form.getPaymentMethod().trim();
        if ("VNPAY".equalsIgnoreCase(paymentMethod) && "PAID".equals(paymentStatus)) {
            throw new IllegalArgumentException("VNPAY orders must be UNPAID. Payment will be processed via VNPAY gateway.");
        }

        // Force UNPAID for VNPAY
        if ("VNPAY".equalsIgnoreCase(paymentMethod)) {
            paymentStatus = "UNPAID";
        }

        // Calculate amounts
        BigDecimal discountAmount = form.getDiscountAmount() != null ? form.getDiscountAmount() : BigDecimal.ZERO;
        BigDecimal shippingFee = form.getShippingFee() != null ? form.getShippingFee() : BigDecimal.valueOf(30000);
        BigDecimal finalAmount = totalAmount.subtract(discountAmount).add(shippingFee);

        // Create order in transaction
        Connection conn = null;
        try {
            conn = new DBContext().getConnection();
            conn.setAutoCommit(false);

            Order order = new Order();
            order.setCustomerId(form.getCustomerId());
            order.setStaffId(staffId);
            order.setOrderCode(generateOrderCode());
            order.setTotalAmount(totalAmount);
            order.setDiscountAmount(discountAmount);
            order.setShippingFee(shippingFee);
            order.setFinalAmount(finalAmount);
            order.setPaymentMethod(paymentMethod);
            order.setPaymentStatus(paymentStatus);
            order.setReceiverName(form.getReceiverName().trim());
            order.setReceiverPhone(form.getReceiverPhone().trim());
            order.setShippingAddress(form.getShippingAddress().trim());
            order.setNote(form.getNote() != null ? form.getNote().trim() : null);
            // Status: 1=New, 2=Processing. For manual orders, start at Processing if paid, New if unpaid
            order.setStatus("PAID".equals(paymentStatus) ? 2 : 1);

            Long orderId = createOrder(order);
            if (orderId == null) {
                throw new SQLException("Failed to create order");
            }

            // Create order items and decrease stock
            OrderItemDAO orderItemDAO = new OrderItemDAO();
            for (int i = 0; i < products.size(); i++) {
                Product product = products.get(i);
                Integer quantity = form.getQuantities().get(i);
                BigDecimal unitPrice = product.getSalePrice() != null ? product.getSalePrice() : product.getBasePrice();

                OrderItem orderItem = new OrderItem();
                orderItem.setOrderId(orderId);
                orderItem.setProductId(product.getId());
                orderItem.setQuantity(quantity);
                orderItem.setUnitPrice(unitPrice);

                orderItemDAO.create(conn, orderItem);

                // Decrease stock immediately for all orders to prevent race condition
                // The decreaseQuantity method uses "WHERE quantity >= ?" to ensure atomicity
                // Stock will be restored if order is cancelled or payment fails
                if (!productDAO.decreaseQuantity(conn, product.getId(), quantity)) {
                    throw new IllegalArgumentException("Insufficient stock for product " + product.getName() + 
                        ". Stock may have been depleted by another concurrent order.");
                }
            }

            // Create payment record only if PAID and not VNPAY (VNPAY payment will be created when callback confirms)
            if ("PAID".equals(paymentStatus) && !"VNPAY".equalsIgnoreCase(paymentMethod)) {
                service.PaymentService paymentService = new service.PaymentService();
                model.Payment payment = new model.Payment();
                payment.setOrderId(orderId);
                payment.setAmount(finalAmount);
                payment.setMethod(paymentMethod);
                payment.setStatus("PAID");
                payment.setTransactionCode(form.getTransactionCode() != null ? form.getTransactionCode().trim() : null);
                paymentService.createPayment(conn, payment);
            }

            conn.commit();
            return orderId;
        } catch (SQLException | RuntimeException e) {
            if (conn != null) {
                conn.rollback();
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
    }

    /**
     * Form data for manual order creation
     */
    public static class ManualOrderForm {
        private Long customerId;
        private List<Long> productIds;
        private List<Integer> quantities;
        private String receiverName;
        private String receiverPhone;
        private String shippingAddress;
        private String paymentMethod;
        private String paymentStatus;
        private BigDecimal discountAmount;
        private BigDecimal shippingFee;
        private String transactionCode;
        private String note;

        // Getters and Setters
        public Long getCustomerId() {
            return customerId;
        }

        public void setCustomerId(Long customerId) {
            this.customerId = customerId;
        }

        public List<Long> getProductIds() {
            return productIds;
        }

        public void setProductIds(List<Long> productIds) {
            this.productIds = productIds;
        }

        public List<Integer> getQuantities() {
            return quantities;
        }

        public void setQuantities(List<Integer> quantities) {
            this.quantities = quantities;
        }

        public String getReceiverName() {
            return receiverName;
        }

        public void setReceiverName(String receiverName) {
            this.receiverName = receiverName;
        }

        public String getReceiverPhone() {
            return receiverPhone;
        }

        public void setReceiverPhone(String receiverPhone) {
            this.receiverPhone = receiverPhone;
        }

        public String getShippingAddress() {
            return shippingAddress;
        }

        public void setShippingAddress(String shippingAddress) {
            this.shippingAddress = shippingAddress;
        }

        public String getPaymentMethod() {
            return paymentMethod;
        }

        public void setPaymentMethod(String paymentMethod) {
            this.paymentMethod = paymentMethod;
        }

        public String getPaymentStatus() {
            return paymentStatus;
        }

        public void setPaymentStatus(String paymentStatus) {
            this.paymentStatus = paymentStatus;
        }

        public BigDecimal getDiscountAmount() {
            return discountAmount;
        }

        public void setDiscountAmount(BigDecimal discountAmount) {
            this.discountAmount = discountAmount;
        }

        public BigDecimal getShippingFee() {
            return shippingFee;
        }

        public void setShippingFee(BigDecimal shippingFee) {
            this.shippingFee = shippingFee;
        }

        public String getTransactionCode() {
            return transactionCode;
        }

        public void setTransactionCode(String transactionCode) {
            this.transactionCode = transactionCode;
        }

        public String getNote() {
            return note;
        }

        public void setNote(String note) {
            this.note = note;
        }
    }
}

