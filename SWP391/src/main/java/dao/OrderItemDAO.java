package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.OrderItem;
import utils.DBContext;

/**
 * DAO for order_items table
 * Manages order items CRUD operations
 */
public class OrderItemDAO extends DBContext {

    /**
     * Create order item
     * @param item OrderItem object
     * @return Generated item ID
     * @throws SQLException
     */
    public Long create(OrderItem item) throws SQLException {
        String sql = "INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?) RETURNING id";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, item.getOrderId());
            ps.setLong(2, item.getProductId());
            ps.setInt(3, item.getQuantity());
            ps.setBigDecimal(4, item.getUnitPrice());
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("id");
                }
            }
        }
        return null;
    }

    /**
     * Create order item with connection (for transaction)
     * @param conn Connection object
     * @param item OrderItem object
     * @return Generated item ID
     * @throws SQLException
     */
    public Long create(Connection conn, OrderItem item) throws SQLException {
        String sql = "INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?) RETURNING id";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, item.getOrderId());
            ps.setLong(2, item.getProductId());
            ps.setInt(3, item.getQuantity());
            ps.setBigDecimal(4, item.getUnitPrice());
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("id");
                }
            }
        }
        return null;
    }

    /**
     * Create multiple order items
     * @param items List of OrderItem objects
     * @return Number of items created
     * @throws SQLException
     */
    public int createBatch(List<OrderItem> items) throws SQLException {
        String sql = "INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)";
        int count = 0;
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (OrderItem item : items) {
                ps.setLong(1, item.getOrderId());
                ps.setLong(2, item.getProductId());
                ps.setInt(3, item.getQuantity());
                ps.setBigDecimal(4, item.getUnitPrice());
                ps.addBatch();
            }
            int[] results = ps.executeBatch();
            for (int result : results) {
                if (result > 0) count++;
            }
        }
        return count;
    }

    /**
     * Create multiple order items with connection (for transaction)
     * @param conn Connection object
     * @param items List of OrderItem objects
     * @return Number of items created
     * @throws SQLException
     */
    public int createBatch(Connection conn, List<OrderItem> items) throws SQLException {
        String sql = "INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)";
        int count = 0;
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (OrderItem item : items) {
                ps.setLong(1, item.getOrderId());
                ps.setLong(2, item.getProductId());
                ps.setInt(3, item.getQuantity());
                ps.setBigDecimal(4, item.getUnitPrice());
                ps.addBatch();
            }
            int[] results = ps.executeBatch();
            for (int result : results) {
                if (result > 0) count++;
            }
        }
        return count;
    }

    /**
     * Find order item by ID
     * @param id Item ID
     * @return OrderItem or null
     * @throws SQLException
     */
    public OrderItem findById(Long id) throws SQLException {
        String sql = "SELECT * FROM order_items WHERE id = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToOrderItem(rs);
                }
            }
        }
        return null;
    }

    /**
     * Find all items by order ID
     * @param orderId Order ID
     * @return List of order items
     * @throws SQLException
     */
    public List<OrderItem> findByOrderId(Long orderId) throws SQLException {
        String sql = "SELECT * FROM order_items WHERE order_id = ? ORDER BY id";
        List<OrderItem> items = new ArrayList<>();
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapResultSetToOrderItem(rs));
                }
            }
        }
        return items;
    }

    /**
     * Find all items by order ID with connection (for transaction)
     * @param conn Connection object
     * @param orderId Order ID
     * @return List of order items
     * @throws SQLException
     */
    public List<OrderItem> findByOrderId(Connection conn, Long orderId) throws SQLException {
        String sql = "SELECT * FROM order_items WHERE order_id = ? ORDER BY id";
        List<OrderItem> items = new ArrayList<>();
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapResultSetToOrderItem(rs));
                }
            }
        }
        return items;
    }

    /**
     * Find items by product ID
     * @param productId Product ID
     * @return List of order items
     * @throws SQLException
     */
    public List<OrderItem> findByProductId(Long productId) throws SQLException {
        String sql = "SELECT * FROM order_items WHERE product_id = ? ORDER BY id DESC";
        List<OrderItem> items = new ArrayList<>();
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapResultSetToOrderItem(rs));
                }
            }
        }
        return items;
    }

    /**
     * Update order item
     * @param item OrderItem object
     * @return true if updated successfully
     * @throws SQLException
     */
    public boolean update(OrderItem item) throws SQLException {
        String sql = "UPDATE order_items SET quantity = ?, unit_price = ? WHERE id = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, item.getQuantity());
            ps.setBigDecimal(2, item.getUnitPrice());
            ps.setLong(3, item.getId());
            
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Delete order item by ID
     * @param id Item ID
     * @return true if deleted successfully
     * @throws SQLException
     */
    public boolean delete(Long id) throws SQLException {
        String sql = "DELETE FROM order_items WHERE id = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Delete all items by order ID
     * @param orderId Order ID
     * @return true if deleted successfully
     * @throws SQLException
     */
    public boolean deleteByOrderId(Long orderId) throws SQLException {
        String sql = "DELETE FROM order_items WHERE order_id = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Delete all items by order ID with connection (for transaction)
     * @param conn Connection object
     * @param orderId Order ID
     * @return true if deleted successfully
     * @throws SQLException
     */
    public boolean deleteByOrderId(Connection conn, Long orderId) throws SQLException {
        String sql = "DELETE FROM order_items WHERE order_id = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Map ResultSet to OrderItem object
     * @param rs ResultSet
     * @return OrderItem object
     * @throws SQLException
     */
    private OrderItem mapResultSetToOrderItem(ResultSet rs) throws SQLException {
        OrderItem item = new OrderItem();
        item.setId(rs.getLong("id"));
        item.setOrderId(rs.getLong("order_id"));
        item.setProductId(rs.getLong("product_id"));
        item.setQuantity(rs.getInt("quantity"));
        item.setUnitPrice(rs.getBigDecimal("unit_price"));
        return item;
    }
}

