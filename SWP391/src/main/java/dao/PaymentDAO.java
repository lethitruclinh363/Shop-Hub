package dao;

import model.Payment;
import utils.DBContext;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO for payments table
 * Manages payment records CRUD operations
 */
public class PaymentDAO extends DBContext {

    /**
     * Create payment record
     * @param payment Payment object
     * @return Generated payment ID
     * @throws SQLException
     */
    public Long create(Payment payment) throws SQLException {
        String sql = "INSERT INTO payments (order_id, amount, method, status, transaction_code, paid_at) " +
                "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, payment.getOrderId());
            ps.setBigDecimal(2, payment.getAmount());
            ps.setString(3, payment.getMethod());
            ps.setString(4, payment.getStatus());
            
            if (payment.getTransactionCode() != null && !payment.getTransactionCode().trim().isEmpty()) {
                ps.setString(5, payment.getTransactionCode());
            } else {
                ps.setNull(5, Types.VARCHAR);
            }
            
            if (payment.getPaidAt() != null) {
                ps.setTimestamp(6, payment.getPaidAt());
            } else {
                ps.setNull(6, Types.TIMESTAMP);
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("id");
                }
            }
        }
        return null;
    }

    /**
     * Create payment with connection (for transaction)
     * @param conn Connection object
     * @param payment Payment object
     * @return Generated payment ID
     * @throws SQLException
     */
    public Long create(Connection conn, Payment payment) throws SQLException {
        String sql = "INSERT INTO payments (order_id, amount, method, status, transaction_code, paid_at) " +
                "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, payment.getOrderId());
            ps.setBigDecimal(2, payment.getAmount());
            ps.setString(3, payment.getMethod());
            ps.setString(4, payment.getStatus());
            
            if (payment.getTransactionCode() != null && !payment.getTransactionCode().trim().isEmpty()) {
                ps.setString(5, payment.getTransactionCode());
            } else {
                ps.setNull(5, Types.VARCHAR);
            }
            
            if (payment.getPaidAt() != null) {
                ps.setTimestamp(6, payment.getPaidAt());
            } else {
                ps.setNull(6, Types.TIMESTAMP);
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("id");
                }
            }
        }
        return null;
    }

    /**
     * Find payment by ID
     * @param id Payment ID
     * @return Optional Payment
     * @throws SQLException
     */
    public Optional<Payment> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM payments WHERE id = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToPayment(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Find payment by order ID
     * @param orderId Order ID
     * @return Optional Payment
     * @throws SQLException
     */
    public Optional<Payment> findByOrderId(Long orderId) throws SQLException {
        String sql = "SELECT * FROM payments WHERE order_id = ? ORDER BY id DESC LIMIT 1";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToPayment(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Find all payments by order ID
     * @param orderId Order ID
     * @return List of payments
     * @throws SQLException
     */
    public List<Payment> findAllByOrderId(Long orderId) throws SQLException {
        String sql = "SELECT * FROM payments WHERE order_id = ? ORDER BY id DESC";
        List<Payment> payments = new ArrayList<>();
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    payments.add(mapResultSetToPayment(rs));
                }
            }
        }
        return payments;
    }

    /**
     * Update payment status
     * @param id Payment ID
     * @param status New status
     * @return true if updated successfully
     * @throws SQLException
     */
    public boolean updateStatus(Long id, String status) throws SQLException {
        String sql = "UPDATE payments SET status = ? WHERE id = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Update payment status with connection (for transaction)
     * @param conn Connection object
     * @param id Payment ID
     * @param status New status
     * @return true if updated successfully
     * @throws SQLException
     */
    public boolean updateStatus(Connection conn, Long id, String status) throws SQLException {
        String sql = "UPDATE payments SET status = ? WHERE id = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Update payment
     * @param payment Payment object
     * @return true if updated successfully
     * @throws SQLException
     */
    public boolean update(Payment payment) throws SQLException {
        String sql = "UPDATE payments SET amount = ?, method = ?, status = ?, transaction_code = ?, paid_at = ? WHERE id = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, payment.getAmount());
            ps.setString(2, payment.getMethod());
            ps.setString(3, payment.getStatus());
            
            if (payment.getTransactionCode() != null && !payment.getTransactionCode().trim().isEmpty()) {
                ps.setString(4, payment.getTransactionCode());
            } else {
                ps.setNull(4, Types.VARCHAR);
            }
            
            if (payment.getPaidAt() != null) {
                ps.setTimestamp(5, payment.getPaidAt());
            } else {
                ps.setNull(5, Types.TIMESTAMP);
            }
            
            ps.setLong(6, payment.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Map ResultSet to Payment object
     * @param rs ResultSet
     * @return Payment object
     * @throws SQLException
     */
    private Payment mapResultSetToPayment(ResultSet rs) throws SQLException {
        Payment payment = new Payment();
        payment.setId(rs.getLong("id"));
        payment.setOrderId(rs.getLong("order_id"));
        payment.setAmount(rs.getBigDecimal("amount"));
        payment.setMethod(rs.getString("method"));
        payment.setStatus(rs.getString("status"));
        payment.setTransactionCode(rs.getString("transaction_code"));
        payment.setPaidAt(rs.getTimestamp("paid_at"));
        return payment;
    }
}

