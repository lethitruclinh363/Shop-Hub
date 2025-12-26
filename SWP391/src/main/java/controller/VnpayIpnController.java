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
import model.Order;
import model.OrderItem;
import model.Payment;
import service.OrderService;
import utils.DBContext;
import utils.VnpayUtil;

/**
 * VNPAY IPN (Instant Payment Notification) Handler
 * VNPAY gọi URL này để thông báo kết quả thanh toán
 */
@WebServlet("/vnpay/ipn")
public class VnpayIpnController extends HttpServlet {
    
    private OrderService orderService;
    private OrderItemDAO orderItemDAO;
    private ProductDAO productDAO;
    private CartDAO cartDAO;
    private PaymentDAO paymentDAO;
    
    @Override
    public void init() throws ServletException {
        super.init();
        orderService = new OrderService();
        orderItemDAO = new OrderItemDAO();
        productDAO = new ProductDAO();
        cartDAO = new CartDAO();
        paymentDAO = new PaymentDAO();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processIpn(request, response);
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processIpn(request, response);
    }
    
    private void processIpn(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        
        // Lấy tất cả params từ VNPAY
        Map<String, String> vnpParams = new HashMap<>();
        for (String paramName : request.getParameterMap().keySet()) {
            if (paramName.startsWith("vnp_")) {
                vnpParams.put(paramName, request.getParameter(paramName));
            }
        }
        
        String vnp_SecureHash = vnpParams.get("vnp_SecureHash");
        vnpParams.remove("vnp_SecureHash");
        vnpParams.remove("vnp_SecureHashType");
        
        // Verify checksum
        boolean isValidChecksum = VnpayUtil.verifyChecksum(vnpParams, vnp_SecureHash);
        
        String vnp_ResponseCode = vnpParams.get("vnp_ResponseCode");
        String vnp_TransactionStatus = vnpParams.get("vnp_TransactionStatus");
        String vnp_TxnRef = vnpParams.get("vnp_TxnRef");
        
        // Response JSON theo format VNPAY yêu cầu
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        if (!isValidChecksum) {
            // Checksum không hợp lệ
            response.getWriter().write("{\"RspCode\":\"97\",\"Message\":\"Checksum failed\"}");
            return;
        }
        
        // Tìm order theo vnp_TxnRef (orderCode hoặc orderId)
        Long orderId = null;
        try {
            // Thử tìm order theo orderCode (vnp_TxnRef có thể là orderCode)
            Optional<Order> orderOpt = orderService.getOrderByCode(vnp_TxnRef);
            if (orderOpt.isPresent()) {
                orderId = orderOpt.get().getId();
            } else {
                // Nếu không tìm thấy, có thể vnp_TxnRef là orderId
                try {
                    orderId = Long.parseLong(vnp_TxnRef.replace("ORD", ""));
                } catch (NumberFormatException e) {
                    // Không parse được
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            response.getWriter().write("{\"RspCode\":\"99\",\"Message\":\"Unknown error\"}");
            return;
        }
        
        if (orderId == null) {
            response.getWriter().write("{\"RspCode\":\"01\",\"Message\":\"Order not found\"}");
            return;
        }
        
        // Kiểm tra kết quả thanh toán
        if ("00".equals(vnp_ResponseCode) && "00".equals(vnp_TransactionStatus)) {
            // Thanh toán thành công
            try {
                // Load order để check idempotent
                Optional<Order> orderOpt = orderService.getOrderById(orderId);
                if (!orderOpt.isPresent()) {
                    response.getWriter().write("{\"RspCode\":\"01\",\"Message\":\"Order not found\"}");
                    return;
                }
                
                Order order = orderOpt.get();
                
                // Idempotent: nếu order đã PAID thì return success luôn
                if ("PAID".equals(order.getPaymentStatus())) {
                    response.getWriter().write("{\"RspCode\":\"00\",\"Message\":\"Success\"}");
                    return;
                }
                
                // Transaction: update paymentStatus + status + decrease stock + clear cart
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
                    response.getWriter().write("{\"RspCode\":\"00\",\"Message\":\"Success\"}");
                } catch (SQLException e) {
                    if (conn != null) {
                        conn.rollback();
                    }
                    e.printStackTrace();
                    response.getWriter().write("{\"RspCode\":\"99\",\"Message\":\"Update order failed: " + e.getMessage() + "\"}");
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
                e.printStackTrace();
                response.getWriter().write("{\"RspCode\":\"99\",\"Message\":\"Unknown error\"}");
            }
        } else {
            // Thanh toán thất bại - giữ order pending (không update gì)
            response.getWriter().write("{\"RspCode\":\"07\",\"Message\":\"Transaction failed\"}");
        }
    }
}

