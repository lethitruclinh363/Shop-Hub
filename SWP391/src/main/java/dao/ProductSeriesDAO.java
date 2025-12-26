package dao;

import java.util.ArrayList;
import java.util.List;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.ProductSeries;
import utils.DBContext;

public class ProductSeriesDAO extends DBContext {

    public ProductSeries findById(Long id) throws SQLException {
        String sql = "SELECT id, brand_id, name, description, created_at FROM product_series WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ProductSeries s = new ProductSeries();
                    s.setId(rs.getLong("id"));
                    s.setBrandId(rs.getLong("brand_id"));
                    s.setName(rs.getString("name"));
                    s.setDescription(rs.getString("description"));
                    s.setCreatedAt(rs.getTimestamp("created_at"));
                    return s;
                }
            }
        }
        return null;
    }

    public List<ProductSeries> findAllByBrandId(Long brandId) throws SQLException {
        List<ProductSeries> list = new ArrayList<>();
        String sql = "SELECT id, brand_id, name, description, created_at FROM product_series WHERE brand_id = ? ORDER BY name";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, brandId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ProductSeries s = new ProductSeries();
                    s.setId(rs.getLong("id"));
                    s.setBrandId(rs.getLong("brand_id"));
                    s.setName(rs.getString("name"));
                    s.setDescription(rs.getString("description"));
                    s.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(s);
                }
            }
        }
        return list;
    }

    public List<ProductSeries> findByBrandIdAndCategoryId(Long brandId, Long categoryId) throws SQLException {
        List<ProductSeries> list = new ArrayList<>();
        String sql = "SELECT DISTINCT s.id, s.brand_id, s.name, s.description, s.created_at " +
                     "FROM product_series s " +
                     "JOIN products p ON p.series_id = s.id " +
                     "WHERE s.brand_id = ? AND p.category_id = ? AND p.status = 1 " +
                     "ORDER BY s.name";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, brandId);
            ps.setLong(2, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ProductSeries s = new ProductSeries();
                    s.setId(rs.getLong("id"));
                    s.setBrandId(rs.getLong("brand_id"));
                    s.setName(rs.getString("name"));
                    s.setDescription(rs.getString("description"));
                    s.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(s);
                }
            }
        }
        return list;
    }
}
