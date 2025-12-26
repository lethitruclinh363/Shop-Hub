package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.CartItem;
import utils.DBContext;

public class CartDAO extends DBContext {

    public boolean add(long customerId, long productId, int quantity, double unitPrice) {
        try {
            // ✅ SỬ DỤNG UPSERT - Tránh race condition
            // PostgreSQL INSERT ... ON CONFLICT
            String sql = "INSERT INTO cart(customer_id, product_id, quantity, unit_price) "
                    + "VALUES(?, ?, ?, ?) "
                    + "ON CONFLICT (customer_id, product_id) "
                    + "DO UPDATE SET quantity = cart.quantity + EXCLUDED.quantity, "
                    + "              unit_price = EXCLUDED.unit_price";
            
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, customerId);
            ps.setLong(2, productId);
            ps.setInt(3, quantity);
            ps.setDouble(4, unitPrice);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("CartDAO add error: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    // ============================
    // ⭐ FIXED LIST() — MAP ĐÚNG THỨ TỰ
    // ============================
    public List<CartItem> list(long customerId) {
        List<CartItem> list = new ArrayList<>();
        try {
            // ⭐ Lấy TẤT CẢ cart items (cả active và inactive) - không xóa
            String sql
                    = "SELECT "
                    + "   c.customer_id, "
                    + "   c.product_id, "
                    + "   c.quantity, "
                    + "   c.unit_price, "
                    + "   p.name AS product_name, "
                    + "   p.base_price, "
                    + "   p.sale_price, "
                    + "   p.quantity AS product_stock, "
                    + "   p.status AS product_status, "
                    + "   (SELECT image_url FROM product_images "
                    + "       WHERE product_id = c.product_id "
                    + "       AND is_thumbnail = TRUE "
                    + "       LIMIT 1) AS image_url "
                    + "FROM cart c "
                    + "JOIN products p ON c.product_id = p.id "
                    + "WHERE c.customer_id = ?";  // ✅ Lấy tất cả, không lọc status

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, customerId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                CartItem item = new CartItem();

                item.setCustomerId(rs.getLong("customer_id"));
                item.setProductId(rs.getLong("product_id"));
                item.setQuantity(rs.getInt("quantity"));
                // Giá hiển thị/ tính tổng dùng giá hiện tại (sale_price nếu có, ngược lại base_price)
                double basePrice = rs.getDouble("base_price");
                Number salePriceNumber = (Number) rs.getObject("sale_price");
                Double salePriceObj = (salePriceNumber != null) ? salePriceNumber.doubleValue() : null;
                double effectivePrice = (salePriceObj != null && salePriceObj > 0) ? salePriceObj : basePrice;
                item.setUnitPrice(effectivePrice);

                item.setProductName(rs.getString("product_name"));
                item.setImageUrl(rs.getString("image_url"));
                item.setBasePrice(basePrice);
                if (salePriceObj != null) {
                    item.setSalePrice(salePriceObj);
                } else {
                    item.setSalePrice(null);
                }
                
                // ⭐ Set isActive dựa trên product status
                int productStatus = rs.getInt("product_status");
                item.setIsActive(productStatus == 1);
                
                // Chỉ set availableQuantity và available nếu sản phẩm active
                if (productStatus == 1) {
                    int productStock = rs.getInt("product_stock");
                    item.setAvailableQuantity(productStock);
                    item.setAvailable(item.getQuantity() <= productStock);
                } else {
                    // Sản phẩm inactive, không cần set availableQuantity và available
                    item.setAvailableQuantity(null);
                    item.setAvailable(false);
                }

                list.add(item);
            }

        } catch (SQLException e) {
            System.out.println("CartDAO list error: " + e.getMessage());
        }
        return list;
    }

    public boolean update(long customerId, long productId, int quantity, double unitPrice) {
        try {
            String sql = "UPDATE cart SET quantity=?, unit_price=? WHERE customer_id=? AND product_id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, quantity);
            ps.setDouble(2, unitPrice);
            ps.setLong(3, customerId);
            ps.setLong(4, productId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("CartDAO update error: " + e.getMessage());
        }
        return false;
    }

    public boolean delete(long customerId, long productId) {
        try {
            String sql = "DELETE FROM cart WHERE customer_id=? AND product_id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, customerId);
            ps.setLong(2, productId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("CartDAO delete error: " + e.getMessage());
        }
        return false;
    }

    public boolean clear(long customerId) {
        try {
            String sql = "DELETE FROM cart WHERE customer_id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, customerId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("CartDAO clear error: " + e.getMessage());
        }
        return false;
    }

    /**
     * Clear cart with connection (for transaction)
     * @param conn Connection object
     * @param customerId Customer ID
     * @return true if cleared successfully
     * @throws SQLException
     */
    public boolean clear(Connection conn, long customerId) throws SQLException {
        String sql = "DELETE FROM cart WHERE customer_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            return ps.executeUpdate() > 0;
        }
    }
    public int getQuantity(long customerId, long productId) {
    try {
        String sql = "SELECT quantity FROM cart WHERE customer_id=? AND product_id=?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setLong(1, customerId);
        ps.setLong(2, productId);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            return rs.getInt("quantity");
        }
    } catch (SQLException e) {
        System.out.println("getQuantity error: " + e.getMessage());
    }
    return 0;
}

    public int getTotalQuantity(long customerId) {
        try {
            // ⭐ Tính tất cả sản phẩm trong cart (cả active và inactive)
            String sql = "SELECT COALESCE(SUM(c.quantity), 0) AS total_qty "
                    + "FROM cart c "
                    + "WHERE c.customer_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setLong(1, customerId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("total_qty");
            }
        } catch (SQLException e) {
            System.out.println("getTotalQuantity error: " + e.getMessage());
        }
        return 0;
    }

}
