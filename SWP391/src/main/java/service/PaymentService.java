package service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import dao.PaymentDAO;
import model.Payment;

/**
 * Service layer for payments
 * Provides business logic and validation
 */
public class PaymentService {
    private final PaymentDAO paymentDAO;

    public PaymentService() {
        this.paymentDAO = new PaymentDAO();
    }

    /**
     * Create payment record
     * @param payment Payment object
     * @return Generated payment ID
     * @throws SQLException
     * @throws IllegalArgumentException if validation fails
     */
    public Long createPayment(Payment payment) throws SQLException {
        validatePayment(payment);
        return paymentDAO.create(payment);
    }

    /**
     * Create payment with connection (for transaction)
     * @param conn Connection object
     * @param payment Payment object
     * @return Generated payment ID
     * @throws SQLException
     */
    public Long createPayment(Connection conn, Payment payment) throws SQLException {
        validatePayment(payment);
        return paymentDAO.create(conn, payment);
    }

    /**
     * Get payment by ID
     * @param id Payment ID
     * @return Optional Payment
     * @throws SQLException
     */
    public Optional<Payment> getPaymentById(Long id) throws SQLException {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Payment ID cannot be null or invalid");
        }
        return paymentDAO.findById(id);
    }

    /**
     * Get payment by order ID
     * @param orderId Order ID
     * @return Optional Payment
     * @throws SQLException
     */
    public Optional<Payment> getPaymentByOrderId(Long orderId) throws SQLException {
        if (orderId == null || orderId <= 0) {
            throw new IllegalArgumentException("Order ID cannot be null or invalid");
        }
        return paymentDAO.findByOrderId(orderId);
    }

    /**
     * Get all payments by order ID
     * @param orderId Order ID
     * @return List of payments
     * @throws SQLException
     */
    public List<Payment> getPaymentsByOrderId(Long orderId) throws SQLException {
        if (orderId == null || orderId <= 0) {
            throw new IllegalArgumentException("Order ID cannot be null or invalid");
        }
        return paymentDAO.findAllByOrderId(orderId);
    }

    /**
     * Update payment status
     * @param id Payment ID
     * @param status New status
     * @return true if updated successfully
     * @throws SQLException
     */
    public boolean updatePaymentStatus(Long id, String status) throws SQLException {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Payment ID cannot be null or invalid");
        }
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Status cannot be null or empty");
        }
        if (!isValidPaymentStatus(status)) {
            throw new IllegalArgumentException("Invalid payment status: " + status);
        }
        
        // Check if payment exists
        Optional<Payment> existing = paymentDAO.findById(id);
        if (existing.isEmpty()) {
            throw new IllegalArgumentException("Payment not found");
        }
        
        return paymentDAO.updateStatus(id, status);
    }

    /**
     * Update payment status with connection (for transaction)
     * @param conn Connection object
     * @param id Payment ID
     * @param status New status
     * @return true if updated successfully
     * @throws SQLException
     */
    public boolean updatePaymentStatus(Connection conn, Long id, String status) throws SQLException {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Payment ID cannot be null or invalid");
        }
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Status cannot be null or empty");
        }
        return paymentDAO.updateStatus(conn, id, status);
    }

    /**
     * Update payment
     * @param payment Payment object
     * @return true if updated successfully
     * @throws SQLException
     */
    public boolean updatePayment(Payment payment) throws SQLException {
        if (payment == null || payment.getId() == null) {
            throw new IllegalArgumentException("Payment and Payment ID cannot be null");
        }
        
        // Check if payment exists
        Optional<Payment> existing = paymentDAO.findById(payment.getId());
        if (existing.isEmpty()) {
            throw new IllegalArgumentException("Payment not found");
        }
        
        validatePayment(payment);
        return paymentDAO.update(payment);
    }

    /**
     * Validate payment data
     * @param payment Payment object
     * @throws IllegalArgumentException if validation fails
     */
    private void validatePayment(Payment payment) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null");
        }
        if (payment.getOrderId() == null || payment.getOrderId() <= 0) {
            throw new IllegalArgumentException("Order ID cannot be null or invalid");
        }
        if (payment.getAmount() == null || payment.getAmount().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero");
        }
        if (payment.getMethod() == null || payment.getMethod().trim().isEmpty()) {
            throw new IllegalArgumentException("Payment method cannot be null or empty");
        }
        if (payment.getStatus() == null || payment.getStatus().trim().isEmpty()) {
            throw new IllegalArgumentException("Payment status cannot be null or empty");
        }
        if (!isValidPaymentStatus(payment.getStatus())) {
            throw new IllegalArgumentException("Invalid payment status: " + payment.getStatus());
        }
    }

    /**
     * Validate payment status
     * @param status Payment status
     * @return true if valid
     */
    private boolean isValidPaymentStatus(String status) {
        if (status == null) return false;
        String upper = status.toUpperCase();
        return upper.equals("PAID") || upper.equals("UNPAID") || upper.equals("REFUND") || 
               upper.equals("PENDING") || upper.equals("FAILED");
    }
}

