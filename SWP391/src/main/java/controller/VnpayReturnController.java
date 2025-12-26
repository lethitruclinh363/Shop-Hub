package controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import dao.CartDAO;
import dao.OrderItemDAO;
import dao.PaymentDAO;
import dao.ProductDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Order;
import model.OrderItem;
import model.Payment;
import model.User;
import service.CartService;
import service.OrderService;
import utils.DBContext;
import utils.VnpayUtil;

/**
 * VNPAY Return URL Handler
 * Xử lý khi user quay lại từ VNPAY sau khi thanh toán
 */
@WebServlet("/vnpay/return")
public class VnpayReturnController extends HttpServlet {

    private OrderService orderService;
    private OrderItemDAO orderItemDAO;
    private ProductDAO productDAO;
    private CartDAO cartDAO;
    private CartService cartService;
    private PaymentDAO paymentDAO;

    @Override
    public void init() throws ServletException {
        super.init();
        orderService = new OrderService();
        orderItemDAO = new OrderItemDAO();
        productDAO = new ProductDAO();
        cartDAO = new CartDAO();
        cartService = new CartService();
        paymentDAO = new PaymentDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Lấy tất cả params từ VNPAY
        Map<String, String> vnpParams = new HashMap<>();
        for (String paramName : request.getParameterMap().keySet()) {
            if (paramName.startsWith("vnp_")) {
                vnpParams.put(paramName, request.getParameter(paramName));
            }
        }

        String vnp_SecureHash = vnpParams.get("vnp_SecureHash");
        vnpParams.remove("vnp_SecureHash");
        // VNPAY đôi khi gửi kèm loại hash
        vnpParams.remove("vnp_SecureHashType");

        // Verify checksum
        boolean isValidChecksum = VnpayUtil.verifyChecksum(vnpParams, vnp_SecureHash);

        String vnp_ResponseCode = vnpParams.get("vnp_ResponseCode");
        String vnp_TxnRef = vnpParams.get("vnp_TxnRef");
        // Lưu ý: Theo tài liệu VNPAY, trường vnp_TransactionStatus CHỦ YẾU được dùng cho IPN,
        // ở trang Return URL có thể không gửi hoặc không phải "00" dù giao dịch thành công.
        String vnp_TransactionStatus = vnpParams.get("vnp_TransactionStatus");
        String vnp_Amount = vnpParams.get("vnp_Amount");
        String vnp_OrderInfo = vnpParams.get("vnp_OrderInfo");

        // Set attributes để hiển thị trong JSP
        request.setAttribute("isValidChecksum", isValidChecksum);
        request.setAttribute("responseCode", vnp_ResponseCode);
        request.setAttribute("txnRef", vnp_TxnRef);
        request.setAttribute("transactionStatus", vnp_TransactionStatus);
        request.setAttribute("amount", vnp_Amount != null ? Long.parseLong(vnp_Amount) / 100 : 0);
        request.setAttribute("orderInfo", vnp_OrderInfo);

        // Kiểm tra kết quả thanh toán
        boolean isSuccess = false;
        String message = "";

        if (!isValidChecksum) {
            message = "Checksum không hợp lệ. Giao dịch có thể bị giả mạo.";
            // VNPAY: Trên trang Return, chỉ cần vnp_ResponseCode = "00" là giao dịch được xem là thành công.
            // Trạng thái chi tiết giao dịch (vnp_TransactionStatus) được sử dụng chủ yếu ở IPN.
        } else if ("00".equals(vnp_ResponseCode)) {
            isSuccess = true;
            // Nếu có vnp_TransactionStatus thì log/hiển thị kèm để debug, nhưng không dùng để fail giao dịch.
            message = "Thanh toán thành công!";

            // Sau khi thanh toán thành công trên trang Return, tiến hành cập nhật đơn hàng
            // và clear cart (idempotent giống IPN).
            try {
                processSuccessfulPayment(request, vnp_TxnRef, vnpParams);
            } catch (Exception e) {
                // Nếu có lỗi trong quá trình cập nhật đơn hàng, hiển thị thông báo lỗi nhẹ nhàng
                isSuccess = false;
                message = "Payment succeeded but the system failed to update the order. Please contact support.";
            }
        } else {
            isSuccess = false;
            message = "Thanh toán thất bại. Mã lỗi: " + vnp_ResponseCode;
        }

        request.setAttribute("isSuccess", isSuccess);
        request.setAttribute("message", message);

        // Determine if this is an admin order (check if order has staffId)
        boolean isAdminOrder = false;
        Long orderIdForRedirect = null;
        if (vnp_TxnRef != null && !vnp_TxnRef.trim().isEmpty()) {
            try {
                Optional<Order> orderOpt = orderService.getOrderByCode(vnp_TxnRef);
                if (!orderOpt.isPresent()) {
                    // Try parsing as orderId
                    try {
                        Long parsedOrderId = Long.parseLong(vnp_TxnRef.replace("ORD", ""));
                        orderOpt = orderService.getOrderById(parsedOrderId);
                    } catch (NumberFormatException e) {
                        // Ignore
                    }
                }
                
                if (orderOpt.isPresent()) {
                    Order order = orderOpt.get();
                    orderIdForRedirect = order.getId();
                    // If order has staffId, it's an admin-created order
                    isAdminOrder = (order.getStaffId() != null && order.getStaffId() > 0);
                }
            } catch (Exception e) {
                // Log but don't fail
                System.err.println("Error checking order type: " + e.getMessage());
            }
        }

        // Set orderId for redirect
        if (orderIdForRedirect != null) {
            request.setAttribute("orderId", orderIdForRedirect);
        }

        // Forward to appropriate result page
        if (isAdminOrder) {
            request.getRequestDispatcher("/views/admin/vnpay-return.jsp").forward(request, response);
        } else {
            request.getRequestDispatcher("/views/vnpay-return.jsp").forward(request, response);
        }
    }

    /**
     * Xử lý cập nhật đơn hàng, trừ kho và clear cart khi thanh toán VNPAY thành công
     * trên trang Return URL. Đảm bảo idempotent: nếu order đã PAID thì không làm gì thêm.
     */
    private void processSuccessfulPayment(HttpServletRequest request, String vnp_TxnRef, Map<String, String> vnpParams) throws SQLException {
        if (vnp_TxnRef == null || vnp_TxnRef.trim().isEmpty()) {
            throw new IllegalArgumentException("TxnRef không hợp lệ");
        }

        Long orderId = null;

        try {
            // Thử tìm order theo orderCode (vnp_TxnRef có thể là orderCode)
            Optional<Order> orderOpt = orderService.getOrderByCode(vnp_TxnRef);
            if (orderOpt.isPresent()) {
                orderId = orderOpt.get().getId();
            } else {
                // Nếu không tìm thấy, có thể vnp_TxnRef là orderId (tuỳ cấu hình)
                try {
                    orderId = Long.parseLong(vnp_TxnRef.replace("ORD", ""));
                } catch (NumberFormatException e) {
                    // Không parse được
                }
            }
        } catch (SQLException e) {
            throw e;
        }

        if (orderId == null) {
            throw new IllegalArgumentException("Không tìm thấy đơn hàng tương ứng với mã giao dịch.");
        }

        try {
            Optional<Order> orderOpt = orderService.getOrderById(orderId);
            if (!orderOpt.isPresent()) {
                throw new IllegalArgumentException("Order không tồn tại.");
            }

            Order order = orderOpt.get();

            // Idempotent: nếu order đã PAID thì bỏ qua (có thể IPN đã xử lý trước đó)
            if ("PAID".equals(order.getPaymentStatus())) {
                // Cập nhật lại cartCount trong session cho user (nếu có)
                    HttpSession session = request.getSession(false);
                    if (session != null) {
                        session.setAttribute("cartCount", 0);
                    }
                return;
            }

            Connection conn = null;
            try {
                conn = new DBContext().getConnection();
                conn.setAutoCommit(false);

                // Update payment status và order status
                orderService.updatePaymentStatus(conn, orderId, "PAID");
                orderService.updateOrderStatus(conn, orderId, 2); // PROCESSING

                // Tạo hoặc update payment record
                Optional<Payment> existingPayment = paymentDAO.findByOrderId(orderId);

                Payment payment;
                if (existingPayment.isPresent()) {
                    payment = existingPayment.get();
                    payment.setStatus("PAID");
                    // Update transactionCode và paid_at nếu chưa có
                    String vnp_TransactionNo = vnpParams.get("vnp_TransactionNo");
                    if (vnp_TransactionNo != null && !vnp_TransactionNo.trim().isEmpty()) {
                        payment.setTransactionCode(vnp_TransactionNo);
                    }
                    payment.setPaidAt(new Timestamp(System.currentTimeMillis()));
                    // Update payment using DAO directly
                    String updateSql = "UPDATE payments SET status = ?, transaction_code = ?, paid_at = ? WHERE id = ?";
                    try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                        ps.setString(1, "PAID");
                        if (payment.getTransactionCode() != null) {
                            ps.setString(2, payment.getTransactionCode());
                        } else {
                            ps.setNull(2, Types.VARCHAR);
                        }
                        ps.setTimestamp(3, payment.getPaidAt());
                        ps.setLong(4, payment.getId());
                        ps.executeUpdate();
                    }
                } else {
                    payment = new Payment();
                    payment.setOrderId(orderId);
                    // Get amount from VNPAY params (vnp_Amount is in cents, divide by 100)
                    String vnp_Amount = vnpParams.get("vnp_Amount");
                    if (vnp_Amount != null && !vnp_Amount.trim().isEmpty()) {
                        try {
                            long amountInCents = Long.parseLong(vnp_Amount);
                            payment.setAmount(BigDecimal.valueOf(amountInCents / 100));
                        } catch (NumberFormatException e) {
                            // Fallback to order final amount
                            payment.setAmount(order.getFinalAmount());
                        }
                    } else {
                        payment.setAmount(order.getFinalAmount());
                    }
                    payment.setMethod("VNPAY");
                    payment.setStatus("PAID");
                    
                    // Set transactionCode từ VNPAY
                    String vnp_TransactionNo = vnpParams.get("vnp_TransactionNo");
                    if (vnp_TransactionNo != null && !vnp_TransactionNo.trim().isEmpty()) {
                        payment.setTransactionCode(vnp_TransactionNo);
                    }
                    
                    // Set paid_at
                    payment.setPaidAt(new Timestamp(System.currentTimeMillis()));
                    
                    // Create payment using DAO with connection
                    paymentDAO.create(conn, payment);
                }

                // Load order items
                List<OrderItem> orderItems = orderItemDAO.findByOrderId(orderId);

                // Check if stock was already decreased when order was created
                // New VNPAY orders (status = 6 PENDING_PAYMENT) have stock decreased at creation
                // Old orders (status = 1 NEW) need stock decreased here for backward compatibility
                boolean stockAlreadyDecreased = (order.getStatus() != null && order.getStatus() == 6);
                
                if (!stockAlreadyDecreased) {
                    // Decrease stock for old orders (backward compatibility)
                    // Use the same connection so this is part of the payment transaction.
                    for (OrderItem item : orderItems) {
                        if (!productDAO.decreaseQuantity(conn, item.getProductId(), item.getQuantity())) {
                            throw new SQLException("Failed to decrease stock for product " + item.getProductId());
                        }
                    }
                }
                // For new orders, stock was already decreased at creation, no need to decrease again

                // Clear cart của customer
                cartDAO.clear(conn, order.getCustomerId());

                conn.commit();

                // Cập nhật lại cartCount trong session cho user đang đăng nhập
                HttpSession session = request.getSession(false);
                if (session != null) {
                    User user = (User) session.getAttribute("user");
                    if (user != null) {
                        int cartCount = cartService.getTotalQuantity(user.getId());
                        session.setAttribute("cartCount", cartCount);
                    } else {
                        session.setAttribute("cartCount", 0);
                    }
                }

            } catch (SQLException e) {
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
        } catch (SQLException e) {
            throw e;
        }
    }
}

