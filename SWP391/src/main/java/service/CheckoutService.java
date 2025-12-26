package service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import dao.OrderItemDAO;
import dao.ProductDAO;
import model.CartItem;
import model.Order;
import model.OrderItem;
import model.Product;
import utils.DBContext;

/**
 * Service handling checkout flow (validate cart, create order, items, payment).
 * Moves transaction logic out of servlet for reuse and testability.
 */
public class CheckoutService {

    private static final BigDecimal DEFAULT_SHIPPING_FEE = BigDecimal.valueOf(30000);

    private final CartService cartService;
    private final OrderService orderService;
    private final OrderItemDAO orderItemDAO;
    private final ProductDAO productDAO;

    public CheckoutService() {
        this.cartService = new CartService();
        this.orderService = new OrderService();
        this.orderItemDAO = new OrderItemDAO();
        this.productDAO = new ProductDAO();
    }

    public ProductDAO getProductDAO() {
        return productDAO;
    }

    public List<CartItem> getCartItems(Long customerId) {
        return cartService.list(customerId);
    }

    public List<String> validateCart(List<CartItem> cartItems) {
        List<String> errors = new ArrayList<>();

        if (cartItems == null || cartItems.isEmpty()) {
            errors.add("Your cart is empty.");
            return errors;
        }

        for (CartItem item : cartItems) {
            Product product = productDAO.findById(item.getProductId()).orElse(null);
            if (product == null) {
                errors.add("Product " + item.getProductName() + " does not exist.");
                continue;
            }

            if (product.getStatus() != 1) {
                errors.add("Product " + item.getProductName() + " is no longer for sale.");
                continue;
            }

            // Kiểm tra out of stock (quantity = 0 hoặc null)
            if (product.getQuantity() == null || product.getQuantity() <= 0) {
                errors.add("Product " + item.getProductName() + " is out of stock.");
                continue;
            }

            // Kiểm tra quá số lượng
            if (product.getQuantity() < item.getQuantity()) {
                errors.add("Product " + item.getProductName() + " only has " + product.getQuantity() + " unit(s) left in stock.");
            }
        }

        return errors;
    }

    /**
     * Kiểm tra nghiêm ngặt: có sản phẩm nào không hợp lệ không (inactive, out of stock, quá số lượng)
     * @param cartItems Danh sách cart items
     * @return List các lỗi, empty nếu tất cả đều hợp lệ
     */
    public List<String> validateCartStrict(List<CartItem> cartItems) {
        return validateCart(cartItems);
    }

    /**
     * Lọc và loại bỏ các sản phẩm không đủ số lượng trong kho
     * @param cartItems Danh sách cart items
     * @return Danh sách cart items đã được lọc (chỉ giữ lại sản phẩm đủ số lượng)
     */
    public List<CartItem> filterAvailableItems(List<CartItem> cartItems) {
        List<CartItem> availableItems = new ArrayList<>();
        if (cartItems == null || cartItems.isEmpty()) {
            return availableItems;
        }

        for (CartItem item : cartItems) {
            Product product = productDAO.findById(item.getProductId()).orElse(null);
            if (product == null || product.getStatus() != 1) {
                continue; // Bỏ qua sản phẩm không tồn tại hoặc không còn bán
            }

            // ⭐ Bỏ qua sản phẩm hết hàng (quantity = 0)
            if (product.getQuantity() == null || product.getQuantity() <= 0) {
                continue;
            }

            if (product.getQuantity() >= item.getQuantity()) {
                availableItems.add(item); // Chỉ thêm sản phẩm đủ số lượng
            }
        }

        return availableItems;
    }

    /**
     * Kiểm tra xem có sản phẩm inactive (status != 1) trong cart không
     * @param cartItems Danh sách cart items
     * @return true nếu có sản phẩm inactive
     */
    public boolean hasInactiveProducts(List<CartItem> cartItems) {
        if (cartItems == null || cartItems.isEmpty()) {
            return false;
        }

        for (CartItem item : cartItems) {
            if (item.getIsActive() != null && !item.getIsActive()) {
                return true;
            }
        }

        return false;
    }

    /**
     * Kiểm tra xem có sản phẩm hết hàng (quantity = 0 hoặc null) trong cart không
     * @param cartItems Danh sách cart items
     * @return true nếu có sản phẩm hết hàng
     */
    public boolean hasOutOfStockProducts(List<CartItem> cartItems) {
        if (cartItems == null || cartItems.isEmpty()) {
            return false;
        }

        for (CartItem item : cartItems) {
            // Chỉ kiểm tra sản phẩm active
            if (item.getIsActive() != null && item.getIsActive()) {
                if (item.getAvailableQuantity() == null || item.getAvailableQuantity() == 0) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Tìm các sản phẩm có quantity trong cart > quantity trong kho (nhưng kho vẫn còn > 0)
     * @param cartItems Danh sách cart items
     * @return Map với key là productId, value là CartItem cần điều chỉnh
     */
    public java.util.Map<Long, CartItem> findItemsNeedingQuantityAdjustment(List<CartItem> cartItems) {
        java.util.Map<Long, CartItem> itemsNeedingAdjustment = new java.util.HashMap<>();
        if (cartItems == null || cartItems.isEmpty()) {
            return itemsNeedingAdjustment;
        }

        for (CartItem item : cartItems) {
            Product product = productDAO.findById(item.getProductId()).orElse(null);
            if (product == null || product.getStatus() != 1) {
                continue;
            }

            // Nếu quantity trong cart > quantity trong kho nhưng kho vẫn còn > 0
            if (product.getQuantity() > 0 && product.getQuantity() < item.getQuantity()) {
                itemsNeedingAdjustment.put(item.getProductId(), item);
            }
        }

        return itemsNeedingAdjustment;
    }

    public BigDecimal calculateTotal(List<CartItem> cartItems) {
        BigDecimal total = BigDecimal.ZERO;
        if (cartItems == null) {
            return total;
        }
        for (CartItem item : cartItems) {
            total = total.add(BigDecimal.valueOf(item.getTotal()));
        }
        return total;
    }

    public BigDecimal getDefaultShippingFee() {
        return DEFAULT_SHIPPING_FEE;
    }

    /**
     * Checkout với COD - giảm stock và xóa cart ngay
     *
     * @param customerId customer id
     * @param form checkout data
     * @return CheckoutResult containing orderId and orderCode
     */
    public CheckoutResult checkoutCOD(Long customerId, CheckoutForm form) throws SQLException {
        if (customerId == null || customerId <= 0) {
            throw new IllegalArgumentException("Invalid customer.");
        }
        if (form == null) {
            throw new IllegalArgumentException("Missing checkout data.");
        }

        // Get cart items
        List<CartItem> allCartItems = cartService.list(customerId);
        if (allCartItems == null || allCartItems.isEmpty()) {
            throw new IllegalArgumentException("Giỏ hàng của bạn đang trống.");
        }

        // ⭐ KIỂM TRA NGHIÊM NGẶT: Nếu có BẤT KỲ sản phẩm nào không hợp lệ → CHẶN đơn
        List<String> validationErrors = validateCartStrict(allCartItems);
        if (!validationErrors.isEmpty()) {
            StringBuilder errorMessage = new StringBuilder("Cannot place order. Please check your cart:\n");
            for (String error : validationErrors) {
                errorMessage.append("• ").append(error).append("\n");
            }
            throw new IllegalArgumentException(errorMessage.toString());
        }

        // Tất cả sản phẩm đều hợp lệ, sử dụng toàn bộ cart items
        List<CartItem> cartItems = allCartItems;

        // Validate shipping information
        if (isBlank(form.getReceiverName())
                || isBlank(form.getReceiverPhone())
                || isBlank(form.getShippingAddress())) {
            throw new IllegalArgumentException("Please fill in all required shipping information.");
        }

        BigDecimal totalAmount = calculateTotal(cartItems);
        BigDecimal discountAmount = BigDecimal.ZERO;
        BigDecimal shippingFee = DEFAULT_SHIPPING_FEE;
        BigDecimal finalAmount = totalAmount.subtract(discountAmount).add(shippingFee);

        Connection conn = null;
        try {
            conn = new DBContext().getConnection();
            conn.setAutoCommit(false);

            Order order = new Order();
            order.setCustomerId(customerId);
            order.setOrderCode(generateOrderCode());
            order.setTotalAmount(totalAmount);
            order.setDiscountAmount(discountAmount);
            order.setShippingFee(shippingFee);
            order.setPaymentMethod("COD");
            order.setPaymentStatus("UNPAID");
            order.setReceiverName(form.getReceiverName().trim());
            order.setReceiverPhone(form.getReceiverPhone().trim());
            order.setShippingAddress(form.getShippingAddress().trim());
            order.setNote(!isBlank(form.getNote()) ? form.getNote().trim() : null);
            order.setStatus(1); // NEW

            Long orderId = orderService.createOrder(conn, order);
            if (orderId == null) {
                throw new SQLException("Failed to create order");
            }
            order.setId(orderId);

            // Create order items + decrease stock
            for (CartItem cartItem : cartItems) {
                Product product = productDAO.findById(cartItem.getProductId()).orElse(null);
                if (product == null) {
                    throw new IllegalArgumentException("Product " + cartItem.getProductName() + " does not exist.");
                }
                if (product.getStatus() != 1) {
                    throw new IllegalArgumentException("Product " + cartItem.getProductName() + " is no longer for sale.");
                }
                if (product.getQuantity() == null || product.getQuantity() <= 0) {
                    throw new IllegalArgumentException("Product " + cartItem.getProductName() + " is out of stock.");
                }
                if (product.getQuantity() < cartItem.getQuantity()) {
                    throw new IllegalArgumentException("Product " + cartItem.getProductName() + " only has " + product.getQuantity() + " unit(s) left in stock.");
                }

                OrderItem orderItem = new OrderItem();
                orderItem.setOrderId(orderId);
                orderItem.setProductId(cartItem.getProductId());
                orderItem.setQuantity(cartItem.getQuantity());
                orderItem.setUnitPrice(BigDecimal.valueOf(cartItem.getUnitPrice()));

                orderItemDAO.create(conn, orderItem);

                // Decrease stock
                if (!productDAO.decreaseQuantity(conn, cartItem.getProductId(), cartItem.getQuantity())) {
                    throw new SQLException("Failed to decrease stock for product " + cartItem.getProductId());
                }
            }

            // Clear cart
            clearCartWithConnection(conn, customerId);

            conn.commit();
            return new CheckoutResult(orderId, order.getOrderCode(), finalAmount);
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
     * Create order for VNPAY payment (status PENDING_PAYMENT) KHÔNG giảm stock,
     * KHÔNG xóa cart
     *
     * @param customerId customer id
     * @param form checkout data
     * @return CheckoutResult containing orderId and orderCode
     */
    public CheckoutResult createOrderForVnpay(Long customerId, CheckoutForm form) throws SQLException {
        if (customerId == null || customerId <= 0) {
            throw new IllegalArgumentException("Invalid customer.");
        }
        if (form == null) {
            throw new IllegalArgumentException("Missing checkout data.");
        }

        // Get cart items
        List<CartItem> allCartItems = cartService.list(customerId);
        if (allCartItems == null || allCartItems.isEmpty()) {
            throw new IllegalArgumentException("Giỏ hàng của bạn đang trống.");
        }

        // ⭐ KIỂM TRA NGHIÊM NGẶT: Nếu có BẤT KỲ sản phẩm nào không hợp lệ → CHẶN đơn
        List<String> validationErrors = validateCartStrict(allCartItems);
        if (!validationErrors.isEmpty()) {
            StringBuilder errorMessage = new StringBuilder("Cannot place order. Please check your cart:\n");
            for (String error : validationErrors) {
                errorMessage.append("• ").append(error).append("\n");
            }
            throw new IllegalArgumentException(errorMessage.toString());
        }

        // Tất cả sản phẩm đều hợp lệ, sử dụng toàn bộ cart items
        List<CartItem> cartItems = allCartItems;

        // Validate shipping information
        if (isBlank(form.getReceiverName())
                || isBlank(form.getReceiverPhone())
                || isBlank(form.getShippingAddress())) {
            throw new IllegalArgumentException("Please fill in all required shipping information.");
        }

        BigDecimal totalAmount = calculateTotal(cartItems);
        BigDecimal discountAmount = BigDecimal.ZERO;
        BigDecimal shippingFee = DEFAULT_SHIPPING_FEE;
        BigDecimal finalAmount = totalAmount.subtract(discountAmount).add(shippingFee);

        Connection conn = null;
        try {
            conn = new DBContext().getConnection();
            conn.setAutoCommit(false);

            Order order = new Order();
            order.setCustomerId(customerId);
            order.setOrderCode(generateOrderCode());
            order.setTotalAmount(totalAmount);
            order.setDiscountAmount(discountAmount);
            order.setShippingFee(shippingFee);
            order.setPaymentMethod("VNPAY");
            order.setPaymentStatus("UNPAID");
            order.setReceiverName(form.getReceiverName().trim());
            order.setReceiverPhone(form.getReceiverPhone().trim());
            order.setShippingAddress(form.getShippingAddress().trim());
            order.setNote(!isBlank(form.getNote()) ? form.getNote().trim() : null);
            order.setStatus(6); // PENDING_PAYMENT

            Long orderId = orderService.createOrder(conn, order);
            if (orderId == null) {
                throw new SQLException("Failed to create order");
            }
            order.setId(orderId);

            // Create order items and decrease stock immediately to prevent race condition
            // Stock will be restored if payment fails or order is cancelled
            for (CartItem cartItem : cartItems) {
                Product product = productDAO.findById(cartItem.getProductId()).orElse(null);
                if (product == null) {
                    throw new IllegalArgumentException("Product " + cartItem.getProductName() + " does not exist.");
                }
                if (product.getStatus() != 1) {
                    throw new IllegalArgumentException("Product " + cartItem.getProductName() + " is no longer for sale.");
                }
                if (product.getQuantity() == null || product.getQuantity() <= 0) {
                    throw new IllegalArgumentException("Product " + cartItem.getProductName() + " is out of stock.");
                }
                if (product.getQuantity() < cartItem.getQuantity()) {
                    throw new IllegalArgumentException("Product " + cartItem.getProductName() + " only has " + product.getQuantity() + " unit(s) left in stock.");
                }

                OrderItem orderItem = new OrderItem();
                orderItem.setOrderId(orderId);
                orderItem.setProductId(cartItem.getProductId());
                orderItem.setQuantity(cartItem.getQuantity());
                orderItem.setUnitPrice(BigDecimal.valueOf(cartItem.getUnitPrice()));

                orderItemDAO.create(conn, orderItem);

                // Decrease stock immediately to prevent race condition with concurrent orders.
                // Use the same connection so this is part of the checkout transaction.
                // The decreaseQuantity method uses "WHERE quantity >= ?" to ensure atomicity.
                if (!productDAO.decreaseQuantity(conn, cartItem.getProductId(), cartItem.getQuantity())) {
                    throw new IllegalArgumentException("Insufficient stock for product " + cartItem.getProductName() + 
                        ". Stock may have been depleted by another concurrent order.");
                }
            }

            // KHÔNG clear cart ở đây
            conn.commit();
            return new CheckoutResult(orderId, order.getOrderCode(), finalAmount);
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

    private void clearCartWithConnection(Connection conn, long customerId) throws SQLException {
        String sql = "DELETE FROM cart WHERE customer_id=?";
        try ( PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            ps.executeUpdate();
        }
    }

    private String generateOrderCode() {
        String datePart = LocalDate.now()
                .format(DateTimeFormatter.ofPattern("yyMMdd")); // 6 ký tự

        String randomPart = UUID.randomUUID()
                .toString()
                .substring(0, 6)
                .toUpperCase(); // 6 ký tự

        return "ORD" + datePart + randomPart;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    /**
     * Input data for checkout.
     */
    public static class CheckoutForm {

        private String receiverName;
        private String receiverPhone;
        private String shippingAddress;
        private String note;
        private String paymentMethod;
        private String promotionCode;
        private String transactionCode;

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

        public String getNote() {
            return note;
        }

        public void setNote(String note) {
            this.note = note;
        }

        public String getPaymentMethod() {
            return paymentMethod;
        }

        public void setPaymentMethod(String paymentMethod) {
            this.paymentMethod = paymentMethod;
        }

        public String getPromotionCode() {
            return promotionCode;
        }

        public void setPromotionCode(String promotionCode) {
            this.promotionCode = promotionCode;
        }

        public String getTransactionCode() {
            return transactionCode;
        }

        public void setTransactionCode(String transactionCode) {
            this.transactionCode = transactionCode;
        }
    }

    /**
     * Result returned after a successful checkout.
     */
    public static class CheckoutResult {

        private final Long orderId;
        private final String orderCode;
        private final BigDecimal finalAmount;

        public CheckoutResult(Long orderId, String orderCode, BigDecimal finalAmount) {
            this.orderId = orderId;
            this.orderCode = orderCode;
            this.finalAmount = finalAmount;
        }

        public Long getOrderId() {
            return orderId;
        }

        public String getOrderCode() {
            return orderCode;
        }

        public BigDecimal getFinalAmount() {
            return finalAmount;
        }
    }
}
