package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import model.Order;
import utils.DBContext;

/**
 * DAO for orders table
 * Manages order CRUD operations
 */
public class OrderDAO extends DBContext {

    /**
     * Create a new order
     * @param order Order object to create
     * @return Generated order ID
     * @throws SQLException
     */
    public Long create(Order order) throws SQLException {
        String sql = "INSERT INTO orders (" +
                "customer_id, staff_id, promotion_id, order_code, " +
                "total_amount, discount_amount, shipping_fee, " +
                "payment_method, payment_status, " +
                "receiver_name, receiver_phone, shipping_address, note, " +
                "status, created_at, updated_at" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, order.getCustomerId());
            
            if (order.getStaffId() != null) {
                ps.setLong(2, order.getStaffId());
            } else {
                ps.setNull(2, Types.BIGINT);
            }
            
            if (order.getPromotionId() != null) {
                ps.setLong(3, order.getPromotionId());
            } else {
                ps.setNull(3, Types.BIGINT);
            }
            
            ps.setString(4, order.getOrderCode());
            ps.setBigDecimal(5, order.getTotalAmount());
            ps.setBigDecimal(6, order.getDiscountAmount() != null ? order.getDiscountAmount() : BigDecimal.ZERO);
            ps.setBigDecimal(7, order.getShippingFee() != null ? order.getShippingFee() : BigDecimal.ZERO);
            
            ps.setString(8, order.getPaymentMethod());
            ps.setString(9, order.getPaymentStatus() != null ? order.getPaymentStatus() : "UNPAID");
            
            ps.setString(10, order.getReceiverName());
            ps.setString(11, order.getReceiverPhone());
            ps.setString(12, order.getShippingAddress());
            
            if (order.getNote() != null && !order.getNote().trim().isEmpty()) {
                ps.setString(13, order.getNote());
            } else {
                ps.setNull(13, Types.VARCHAR);
            }
            
            ps.setInt(14, order.getStatus() != null ? order.getStatus() : 1);
            
            Timestamp now = new Timestamp(System.currentTimeMillis());
            ps.setTimestamp(15, now);
            ps.setTimestamp(16, now);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("id");
                }
            }
        }
        return null;
    }

    /**
     * Create order with connection (for transaction)
     * @param conn Connection object
     * @param order Order object to create
     * @return Generated order ID
     * @throws SQLException
     */
    public Long create(Connection conn, Order order) throws SQLException {
        String sql = "INSERT INTO orders (" +
                "customer_id, staff_id, promotion_id, order_code, " +
                "total_amount, discount_amount, shipping_fee, " +
                "payment_method, payment_status, " +
                "receiver_name, receiver_phone, shipping_address, note, " +
                "status, created_at, updated_at" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, order.getCustomerId());
            
            if (order.getStaffId() != null) {
                ps.setLong(2, order.getStaffId());
            } else {
                ps.setNull(2, Types.BIGINT);
            }
            
            if (order.getPromotionId() != null) {
                ps.setLong(3, order.getPromotionId());
            } else {
                ps.setNull(3, Types.BIGINT);
            }
            
            ps.setString(4, order.getOrderCode());
            ps.setBigDecimal(5, order.getTotalAmount());
            ps.setBigDecimal(6, order.getDiscountAmount() != null ? order.getDiscountAmount() : BigDecimal.ZERO);
            ps.setBigDecimal(7, order.getShippingFee() != null ? order.getShippingFee() : BigDecimal.ZERO);
            
            ps.setString(8, order.getPaymentMethod());
            ps.setString(9, order.getPaymentStatus() != null ? order.getPaymentStatus() : "UNPAID");
            
            ps.setString(10, order.getReceiverName());
            ps.setString(11, order.getReceiverPhone());
            ps.setString(12, order.getShippingAddress());
            
            if (order.getNote() != null && !order.getNote().trim().isEmpty()) {
                ps.setString(13, order.getNote());
            } else {
                ps.setNull(13, Types.VARCHAR);
            }
            
            ps.setInt(14, order.getStatus() != null ? order.getStatus() : 1);
            
            Timestamp now = new Timestamp(System.currentTimeMillis());
            ps.setTimestamp(15, now);
            ps.setTimestamp(16, now);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("id");
                }
            }
        }
        return null;
    }

    /**
     * Find order by ID
     * @param id Order ID
     * @return Optional Order
     * @throws SQLException
     */
    public Optional<Order> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM orders WHERE id = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToOrder(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Find order by order code
     * @param orderCode Order code
     * @return Optional Order
     * @throws SQLException
     */
    public Optional<Order> findByOrderCode(String orderCode) throws SQLException {
        String sql = "SELECT * FROM orders WHERE order_code = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToOrder(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Find all orders
     * @return List of orders
     * @throws SQLException
     */
    public List<Order> findAll() throws SQLException {
        String sql = "SELECT * FROM orders ORDER BY created_at DESC";
        List<Order> orders = new ArrayList<>();
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapResultSetToOrder(rs));
                }
            }
        }
        return orders;
    }

    /**
     * Find orders by customer ID
     * @param customerId Customer ID
     * @return List of orders
     * @throws SQLException
     */
    public List<Order> findByCustomerId(Long customerId) throws SQLException {
        String sql = "SELECT * FROM orders WHERE customer_id = ? ORDER BY created_at DESC";
        List<Order> orders = new ArrayList<>();
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapResultSetToOrder(rs));
                }
            }
        }
        return orders;
    }

    /**
     * Find orders by status
     * @param status Order status
     * @return List of orders
     * @throws SQLException
     */
    public List<Order> findByStatus(Integer status) throws SQLException {
        String sql = "SELECT * FROM orders WHERE status = ? ORDER BY created_at DESC";
        List<Order> orders = new ArrayList<>();
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapResultSetToOrder(rs));
                }
            }
        }
        return orders;
    }

    /**
     * Search orders by keyword (order_code, receiver_name, receiver_phone)
     * @param keyword Search keyword
     * @return List of orders
     * @throws SQLException
     */
    public List<Order> search(String keyword) throws SQLException {
        String sql = "SELECT * FROM orders WHERE " +
                "order_code ILIKE ? OR receiver_name ILIKE ? OR receiver_phone ILIKE ? " +
                "ORDER BY created_at DESC";
        List<Order> orders = new ArrayList<>();
        
        String searchPattern = "%" + keyword + "%";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, searchPattern);
            ps.setString(2, searchPattern);
            ps.setString(3, searchPattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapResultSetToOrder(rs));
                }
            }
        }
        return orders;
    }

    /**
     * Search orders with filters
     * @param keyword Search keyword (optional)
     * @param status Order status (optional)
     * @param paymentStatus Payment status (optional)
     * @return List of orders
     * @throws SQLException
     */
    public List<Order> searchWithFilters(String keyword, Integer status, String paymentStatus) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM orders WHERE 1=1");
        List<Object> params = new ArrayList<>();
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (order_code ILIKE ? OR receiver_name ILIKE ? OR receiver_phone ILIKE ?)");
            String searchPattern = "%" + keyword + "%";
            params.add(searchPattern);
            params.add(searchPattern);
            params.add(searchPattern);
        }
        
        if (status != null) {
            sql.append(" AND status = ?");
            params.add(status);
        }
        
        if (paymentStatus != null && !paymentStatus.trim().isEmpty()) {
            sql.append(" AND payment_status = ?");
            params.add(paymentStatus);
        }
        
        sql.append(" ORDER BY created_at DESC");
        
        List<Order> orders = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object param = params.get(i);
                if (param instanceof String) {
                    ps.setString(i + 1, (String) param);
                } else if (param instanceof Integer) {
                    ps.setInt(i + 1, (Integer) param);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapResultSetToOrder(rs));
                }
            }
        }
        return orders;
    }

    /**
     * Update order
     * @param order Order object with updated data
     * @return true if updated successfully
     * @throws SQLException
     */
    public boolean update(Order order) throws SQLException {
        String sql = "UPDATE orders SET " +
                "staff_id = ?, promotion_id = ?, " +
                "total_amount = ?, discount_amount = ?, shipping_fee = ?, " +
                "payment_method = ?, payment_status = ?, " +
                "receiver_name = ?, receiver_phone = ?, shipping_address = ?, note = ?, " +
                "status = ?, updated_at = ? " +
                "WHERE id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (order.getStaffId() != null) {
                ps.setLong(1, order.getStaffId());
            } else {
                ps.setNull(1, Types.BIGINT);
            }
            
            if (order.getPromotionId() != null) {
                ps.setLong(2, order.getPromotionId());
            } else {
                ps.setNull(2, Types.BIGINT);
            }
            
            ps.setBigDecimal(3, order.getTotalAmount());
            ps.setBigDecimal(4, order.getDiscountAmount() != null ? order.getDiscountAmount() : BigDecimal.ZERO);
            ps.setBigDecimal(5, order.getShippingFee() != null ? order.getShippingFee() : BigDecimal.ZERO);
            
            ps.setString(6, order.getPaymentMethod());
            ps.setString(7, order.getPaymentStatus());
            
            ps.setString(8, order.getReceiverName());
            ps.setString(9, order.getReceiverPhone());
            ps.setString(10, order.getShippingAddress());
            
            if (order.getNote() != null && !order.getNote().trim().isEmpty()) {
                ps.setString(11, order.getNote());
            } else {
                ps.setNull(11, Types.VARCHAR);
            }
            
            ps.setInt(12, order.getStatus());
            ps.setTimestamp(13, new Timestamp(System.currentTimeMillis()));
            ps.setLong(14, order.getId());
            
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Update order status
     * @param orderId Order ID
     * @param status New status
     * @return true if updated successfully
     * @throws SQLException
     */
    public boolean updateStatus(Long orderId, Integer status) throws SQLException {
        String sql = "UPDATE orders SET status = ?, updated_at = ? WHERE id = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, status);
            ps.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
            ps.setLong(3, orderId);
            
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Update order status with connection (for transaction)
     * @param conn Connection object
     * @param orderId Order ID
     * @param status New status
     * @return true if updated successfully
     * @throws SQLException
     */
    public boolean updateStatus(Connection conn, Long orderId, Integer status) throws SQLException {
        String sql = "UPDATE orders SET status = ?, updated_at = ? WHERE id = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, status);
            ps.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
            ps.setLong(3, orderId);
            
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Update payment status
     * @param orderId Order ID
     * @param paymentStatus New payment status
     * @return true if updated successfully
     * @throws SQLException
     */
    public boolean updatePaymentStatus(Long orderId, String paymentStatus) throws SQLException {
        String sql = "UPDATE orders SET payment_status = ?, updated_at = ? WHERE id = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, paymentStatus);
            ps.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
            ps.setLong(3, orderId);
            
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Update payment status with connection (for transaction)
     * @param conn Connection object
     * @param orderId Order ID
     * @param paymentStatus New payment status
     * @return true if updated successfully
     * @throws SQLException
     */
    public boolean updatePaymentStatus(Connection conn, Long orderId, String paymentStatus) throws SQLException {
        String sql = "UPDATE orders SET payment_status = ?, updated_at = ? WHERE id = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, paymentStatus);
            ps.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
            ps.setLong(3, orderId);
            
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Delete order by ID
     * @param id Order ID
     * @return true if deleted successfully
     * @throws SQLException
     */
    public boolean delete(Long id) throws SQLException {
        String sql = "DELETE FROM orders WHERE id = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Count total orders
     * @return Total count
     * @throws SQLException
     */
    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) as total FROM orders";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
        }
        return 0;
    }

    /**
     * Count orders by status
     * @param status Order status
     * @return Count
     * @throws SQLException
     */
    public int countByStatus(Integer status) throws SQLException {
        String sql = "SELECT COUNT(*) as total FROM orders WHERE status = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
        }
        return 0;
    }

    /**
     * Map ResultSet to Order object
     * @param rs ResultSet
     * @return Order object
     * @throws SQLException
     */
    private Order mapResultSetToOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getLong("id"));
        order.setCustomerId(rs.getLong("customer_id"));
        
        Long staffId = rs.getLong("staff_id");
        if (!rs.wasNull()) {
            order.setStaffId(staffId);
        }
        
        Long promotionId = rs.getLong("promotion_id");
        if (!rs.wasNull()) {
            order.setPromotionId(promotionId);
        }
        
        order.setOrderCode(rs.getString("order_code"));
        order.setTotalAmount(rs.getBigDecimal("total_amount"));
        order.setDiscountAmount(rs.getBigDecimal("discount_amount"));
        order.setShippingFee(rs.getBigDecimal("shipping_fee"));
        order.setFinalAmount(rs.getBigDecimal("final_amount"));
        
        order.setPaymentMethod(rs.getString("payment_method"));
        order.setPaymentStatus(rs.getString("payment_status"));
        
        order.setReceiverName(rs.getString("receiver_name"));
        order.setReceiverPhone(rs.getString("receiver_phone"));
        order.setShippingAddress(rs.getString("shipping_address"));
        order.setNote(rs.getString("note"));
        
        order.setStatus(rs.getInt("status"));
        order.setCreatedAt(rs.getTimestamp("created_at"));
        order.setUpdatedAt(rs.getTimestamp("updated_at"));
        
        return order;
    }

    /**
     * Check if user has purchased a product (status Delivered or Completed)
     * @param userId User ID
     * @param productId Product ID
     * @return true if purchased
     */
    public boolean hasPurchased(Long userId, Long productId) {
        if (conn == null) return false;
        
        // Allow review for New (1), Processing (2), Shipping (3), Delivered (4), Completed (5)
        // Only exclude Cancelled (0) and Pending Payment (6 - if strictly unpaid)
        // However, if user placed order (1), they might want to review immediately.
        String sql = "SELECT 1 FROM orders o " +
                     "JOIN order_items oi ON o.id = oi.order_id " +
                     "WHERE o.customer_id = ? AND oi.product_id = ? " +
                     "AND (o.status IN (1, 2, 3, 4, 5))";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, productId);
            try (ResultSet rs = ps.executeQuery()) {
                boolean result = rs.next();
                if (!result) {
                    // Debugging: Check if order exists with ANY status
                     String checkSql = "SELECT o.status FROM orders o " +
                                     "JOIN order_items oi ON o.id = oi.order_id " +
                                     "WHERE o.customer_id = ? AND oi.product_id = ?";
                     try (PreparedStatement ps2 = conn.prepareStatement(checkSql)) {
                         ps2.setLong(1, userId);
                         ps2.setLong(2, productId);
                         try (ResultSet rs2 = ps2.executeQuery()) {
                             while (rs2.next()) {
                                 System.out.println("OrderDAO.hasPurchased: Found order with status " + rs2.getInt("status") + " for user " + userId + " product " + productId);
                             }
                         }
                     }
                }
                return result;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
