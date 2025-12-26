package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import model.Brand;
import utils.DBContext;

public class BrandDAO extends DBContext {

    /**
     * Get all brands with full details
     */
    public List<Brand> findAll() throws SQLException {
        List<Brand> list = new ArrayList<>();
        String sql = "SELECT id, name, description, logo_url, created_at FROM brands ORDER BY name";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Brand b = new Brand();
                b.setId(rs.getLong("id"));
                b.setName(rs.getString("name"));
                b.setDescription(rs.getString("description"));
                b.setLogoUrl(rs.getString("logo_url"));
                Timestamp createdAt = rs.getTimestamp("created_at");
                if (createdAt != null) {
                    b.setCreatedAt(createdAt);
                }
                list.add(b);
            }
        }
        return list;
    }
    
    /**
     * Create new brand (legacy method for backward compatibility)
     * @param brandName Brand name
     * @return ID of created brand or existing brand ID
     * @throws SQLException
     */
    public long create(String brandName) throws SQLException {
        // Kiểm tra brand đã tồn tại chưa (case-insensitive)
        String checkSql = "SELECT id FROM brands WHERE LOWER(name) = LOWER(?)";
        try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
            checkPs.setString(1, brandName.trim());
            try (ResultSet rs = checkPs.executeQuery()) {
                if (rs.next()) {
                    // Brand đã tồn tại, trả về ID hiện có
                    return rs.getLong("id");
                }
            }
        }
        
        // Tạo brand mới
        String insertSql = "INSERT INTO brands (name, created_at) VALUES (?, NOW()) RETURNING id";
        try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
            insertPs.setString(1, brandName.trim());
            try (ResultSet insertRs = insertPs.executeQuery()) {
                if (insertRs.next()) {
                    return insertRs.getLong(1);
                }
            }
        }
        
        return -1;
    }
    
    /**
     * Create new brand with full details
     * @param brand Brand object with name, description, logoUrl
     * @return ID of created brand
     * @throws SQLException
     */
    public Long createBrand(Brand brand) throws SQLException {
        String sql = "INSERT INTO brands (name, description, logo_url, created_at) VALUES (?, ?, ?, NOW()) RETURNING id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, brand.getName());
            ps.setString(2, brand.getDescription());
            ps.setString(3, brand.getLogoUrl());
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        return null;
    }
    
   
    /**
     * Get brand by ID with full details
     */
    public Brand findById(Long id) throws SQLException {
        String sql = "SELECT id, name, description, logo_url, created_at FROM brands WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Brand b = new Brand();
                    b.setId(rs.getLong("id"));
                    b.setName(rs.getString("name"));
                    b.setDescription(rs.getString("description"));
                    b.setLogoUrl(rs.getString("logo_url"));
                    Timestamp createdAt = rs.getTimestamp("created_at");
                    if (createdAt != null) {
                        b.setCreatedAt(createdAt);
                    }
                    return b;
                }
            }
        }
        return null;
    }
    
    /**
     * Update brand
     */
    public boolean update(Brand brand) throws SQLException {
        String sql = "UPDATE brands SET name = ?, description = ?, logo_url = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, brand.getName());
            ps.setString(2, brand.getDescription());
            ps.setString(3, brand.getLogoUrl());
            ps.setLong(4, brand.getId());
            
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
    /**
     * Delete brand by ID
     */
    public boolean delete(Long id) throws SQLException {
        String sql = "DELETE FROM brands WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
    /**
     * Search brands by name (case-insensitive)
     */
    public List<Brand> search(String keyword) throws SQLException {
        List<Brand> list = new ArrayList<>();
        String sql = "SELECT id, name, description, logo_url, created_at FROM brands " +
                     "WHERE LOWER(name) LIKE LOWER(?) ORDER BY name";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Brand b = new Brand();
                    b.setId(rs.getLong("id"));
                    b.setName(rs.getString("name"));
                    b.setDescription(rs.getString("description"));
                    b.setLogoUrl(rs.getString("logo_url"));
                    Timestamp createdAt = rs.getTimestamp("created_at");
                    if (createdAt != null) {
                        b.setCreatedAt(createdAt);
                    }
                    list.add(b);
                }
            }
        }
        return list;
    }
    
    /**
     * Check if brand name exists (case-insensitive)
     * @param name Brand name to check
     * @param excludeId Brand ID to exclude from check (for updates)
     * @return true if name exists, false otherwise
     */
    public boolean brandNameExists(String name, Long excludeId) throws SQLException {
        String sql;
        if (excludeId != null) {
            sql = "SELECT COUNT(*) FROM brands WHERE LOWER(name) = LOWER(?) AND id != ?";
        } else {
            sql = "SELECT COUNT(*) FROM brands WHERE LOWER(name) = LOWER(?)";
        }
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            if (excludeId != null) {
                ps.setLong(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
    
    /**
     * Check if brand has products
     * @param brandId Brand ID to check
     * @return true if brand has products, false otherwise
     */
    public boolean hasProducts(Long brandId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM products WHERE brand_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, brandId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
    
    /**
     * Get product count for a brand
     * @param brandId Brand ID
     * @return Number of products associated with the brand
     */
    public int getProductCount(Long brandId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM products WHERE brand_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, brandId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public List<Brand> findByCategoryId(Long categoryId) throws SQLException {
        List<Brand> list = new ArrayList<>();
        // Lấy các brand có sản phẩm thuộc categoryId
        String sql = "SELECT DISTINCT b.id, b.name " +
                     "FROM brands b " +
                     "JOIN products p ON p.brand_id = b.id " +
                     "WHERE p.category_id = ? " +
                     "ORDER BY b.name";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Brand b = new Brand();
                    b.setId(rs.getLong("id"));
                    b.setName(rs.getString("name"));
                    list.add(b);
                }
            }
        }
        return list;
    }

    public List<Brand> findByCategoryIds(List<Long> categoryIds) throws SQLException {
        List<Brand> list = new ArrayList<>();
        if (categoryIds == null || categoryIds.isEmpty()) return list;

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT DISTINCT b.id, b.name ");
        sql.append("FROM brands b ");
        sql.append("JOIN products p ON p.brand_id = b.id ");
        sql.append("WHERE p.category_id IN (");
        for (int i = 0; i < categoryIds.size(); i++) {
            if (i > 0) sql.append(",");
            sql.append("?");
        }
        sql.append(") ORDER BY b.name");

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            for (Long id : categoryIds) {
                ps.setLong(idx++, id);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Brand b = new Brand();
                    b.setId(rs.getLong("id"));
                    b.setName(rs.getString("name"));
                    list.add(b);
                }
            }
        }
        return list;
    }
}
