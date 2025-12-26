package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import model.Product;
import model.ProductAttributeValue;
import model.ProductImage;
import utils.DBContext;

public class ProductDAO extends DBContext {

    public ProductDAO() {
    }

    public long create(Product product,
            List<ProductImage> images,
            List<ProductAttributeValue> attributes) throws SQLException {
        Connection connection = getConnection();
        PreparedStatement productStmt = null;
        PreparedStatement imageStmt = null;
        PreparedStatement attrStmt = null;
        long newId = -1;
        try {
            connection.setAutoCommit(false);
            String insertProduct = "INSERT INTO products (name, category_id, brand_id, series_id, short_desc, description, base_price, sale_price, quantity, status) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id";
            productStmt = connection.prepareStatement(insertProduct);
            productStmt.setString(1, product.getName());
            productStmt.setLong(2, product.getCategoryId());
            if (product.getBrandId() != null) {
                productStmt.setLong(3, product.getBrandId());
            } else {
                productStmt.setNull(3, Types.BIGINT);
            }
            if (product.getSeriesId() != null) {
                productStmt.setLong(4, product.getSeriesId());
            } else {
                productStmt.setNull(4, Types.BIGINT);
            }
            productStmt.setString(5, product.getShortDesc());
            productStmt.setString(6, product.getDescription());
            productStmt.setBigDecimal(7, product.getBasePrice() != null ? product.getBasePrice() : BigDecimal.ZERO);
            if (product.getSalePrice() != null) {
                productStmt.setBigDecimal(8, product.getSalePrice());
            } else {
                productStmt.setNull(8, Types.NUMERIC);
            }
            productStmt.setInt(9, product.getQuantity() != null ? product.getQuantity() : 0);
            // All new products are created with default status = 1 (Active/On Sale)
            productStmt.setInt(10, 1);

            ResultSet rs = productStmt.executeQuery();
            if (rs.next()) {
                newId = rs.getLong(1);
            }

            if (images != null && !images.isEmpty()) {
                String insertImage = "INSERT INTO product_images (product_id, image_url, is_thumbnail, sort_order) VALUES (?, ?, ?, ?)";
                imageStmt = connection.prepareStatement(insertImage);
                for (ProductImage img : images) {
                    imageStmt.setLong(1, newId);
                    imageStmt.setString(2, img.getImageUrl());
                    imageStmt.setBoolean(3, Boolean.TRUE.equals(img.getIsThumbnail()));
                    imageStmt.setInt(4, img.getSortOrder() != null ? img.getSortOrder() : 0);
                    imageStmt.addBatch();
                }
                imageStmt.executeBatch();
            }

            if (attributes != null && !attributes.isEmpty()) {
                String insertAttr = "INSERT INTO product_attribute_values (product_id, category_id, attribute_code, value_text, value_number, value_bool) "
                        + "VALUES (?, ?, ?, ?, ?, ?)";
                attrStmt = connection.prepareStatement(insertAttr);
                for (ProductAttributeValue attr : attributes) {
                    attrStmt.setLong(1, newId);
                    attrStmt.setLong(2, attr.getCategoryId());
                    attrStmt.setString(3, attr.getAttributeCode());
                    attrStmt.setString(4, attr.getValueText());
                    if (attr.getValueNumber() != null) {
                        attrStmt.setBigDecimal(5, attr.getValueNumber());
                    } else {
                        attrStmt.setNull(5, Types.NUMERIC);
                    }
                    if (attr.getValueBool() != null) {
                        attrStmt.setBoolean(6, attr.getValueBool());
                    } else {
                        attrStmt.setNull(6, Types.BOOLEAN);
                    }
                    attrStmt.addBatch();
                }
                attrStmt.executeBatch();
            }

            connection.commit();
            return newId;
        } catch (SQLException e) {
            if (connection != null) {
                connection.rollback();
            }
            throw e;
        } finally {
            if (connection != null) {
                connection.setAutoCommit(true);
            }
            if (productStmt != null) {
                productStmt.close();
            }
            if (imageStmt != null) {
                imageStmt.close();
            }
            if (attrStmt != null) {
                attrStmt.close();
            }
        }
    }

    public void update(Product product,
            List<ProductImage> newImages,
            List<ProductAttributeValue> attributes,
            List<Long> deletedImageIds,
            Long thumbnailImageId) throws SQLException {
        Connection connection = getConnection();
        PreparedStatement updateStmt = null;
        PreparedStatement imageStmt = null;
        PreparedStatement updateImageStmt = null;
        PreparedStatement attrStmt = null;
        try {
            connection.setAutoCommit(false);
            // Update Product must NOT change product status. This feature only updates product information.
            String updateProduct = "UPDATE products SET name=?, category_id=?, brand_id=?, series_id=?, short_desc=?, description=?, base_price=?, sale_price=?, quantity=?, updated_at=now() WHERE id=?";
            updateStmt = connection.prepareStatement(updateProduct);
            updateStmt.setString(1, product.getName());
            updateStmt.setLong(2, product.getCategoryId());
            if (product.getBrandId() != null) {
                updateStmt.setLong(3, product.getBrandId());
            } else {
                updateStmt.setNull(3, Types.BIGINT);
            }
            if (product.getSeriesId() != null) {
                updateStmt.setLong(4, product.getSeriesId());
            } else {
                updateStmt.setNull(4, Types.BIGINT);
            }
            updateStmt.setString(5, product.getShortDesc());
            updateStmt.setString(6, product.getDescription());
            updateStmt.setBigDecimal(7, product.getBasePrice() != null ? product.getBasePrice() : BigDecimal.ZERO);
            if (product.getSalePrice() != null) {
                updateStmt.setBigDecimal(8, product.getSalePrice());
            } else {
                updateStmt.setNull(8, Types.NUMERIC);
            }
            updateStmt.setInt(9, product.getQuantity() != null ? product.getQuantity() : 0);
            // Status is NOT updated - preserve existing status
            updateStmt.setLong(10, product.getId());
            updateStmt.executeUpdate();

            deleteAttributes(product.getId());

            if (deletedImageIds != null && !deletedImageIds.isEmpty()) {
                deleteImagesByIds(deletedImageIds);
            }

            if (newImages != null && !newImages.isEmpty()) {
                String insertImage = "INSERT INTO product_images (product_id, image_url, is_thumbnail, sort_order) VALUES (?, ?, ?, ?)";
                imageStmt = connection.prepareStatement(insertImage);
                for (ProductImage img : newImages) {
                    imageStmt.setLong(1, product.getId());
                    imageStmt.setString(2, img.getImageUrl());
                    imageStmt.setBoolean(3, Boolean.TRUE.equals(img.getIsThumbnail()));
                    imageStmt.setInt(4, img.getSortOrder() != null ? img.getSortOrder() : 0);
                    imageStmt.addBatch();
                }
                imageStmt.executeBatch();
            }

            String clearThumbnail = "UPDATE product_images SET is_thumbnail=false WHERE product_id=?";
            PreparedStatement clearStmt = connection.prepareStatement(clearThumbnail);
            clearStmt.setLong(1, product.getId());
            clearStmt.executeUpdate();
            clearStmt.close();

            // Xác định thumbnail cuối cùng: ưu tiên ảnh mới có isThumbnail=true, sau đó mới đến thumbnailImageId
            boolean hasNewThumbnail = false;
            if (newImages != null && !newImages.isEmpty()) {
                for (ProductImage img : newImages) {
                    if (Boolean.TRUE.equals(img.getIsThumbnail())) {
                        // Tìm ID của ảnh mới vừa insert để set thumbnail
                        // Lấy ảnh mới nhất có image_url trùng
                        String findNewImageId = "SELECT id FROM product_images WHERE product_id=? AND image_url=? ORDER BY id DESC LIMIT 1";
                        PreparedStatement findStmt = connection.prepareStatement(findNewImageId);
                        findStmt.setLong(1, product.getId());
                        findStmt.setString(2, img.getImageUrl());
                        ResultSet findRs = findStmt.executeQuery();
                        if (findRs.next()) {
                            long newImageId = findRs.getLong(1);
                            String setThumbnail = "UPDATE product_images SET is_thumbnail=true WHERE id=?";
                            PreparedStatement setStmt = connection.prepareStatement(setThumbnail);
                            setStmt.setLong(1, newImageId);
                            setStmt.executeUpdate();
                            setStmt.close();
                            hasNewThumbnail = true;
                        }
                        findRs.close();
                        findStmt.close();
                        break; // Chỉ set 1 thumbnail
                    }
                }
            }

            // Nếu không có thumbnail từ ảnh mới, set thumbnail cho ảnh cũ
            // Trường hợp: chỉ thêm ảnh mới mà không chọn thumbnail mới → giữ nguyên thumbnail cũ
            // Trường hợp: chọn thumbnail từ ảnh cũ → set thumbnail cho ảnh cũ đó
            if (!hasNewThumbnail && thumbnailImageId != null) {
                String setThumbnail = "UPDATE product_images SET is_thumbnail=true WHERE id=?";
                PreparedStatement setStmt = connection.prepareStatement(setThumbnail);
                setStmt.setLong(1, thumbnailImageId);
                setStmt.executeUpdate();
                setStmt.close();
            }

            // Đảm bảo có ít nhất 1 thumbnail
            String checkThumbnail = "SELECT COUNT(*) FROM product_images WHERE product_id=? AND is_thumbnail=true";
            PreparedStatement checkStmt = connection.prepareStatement(checkThumbnail);
            checkStmt.setLong(1, product.getId());
            ResultSet rs = checkStmt.executeQuery();
            int thumbnailCount = 0;
            if (rs.next()) {
                thumbnailCount = rs.getInt(1);
            }
            rs.close();
            checkStmt.close();

            if (thumbnailCount == 0) {
                // Nếu không có thumbnail, đặt ảnh đầu tiên làm thumbnail
                String setFirstThumbnail = "UPDATE product_images SET is_thumbnail=true WHERE id = (SELECT id FROM product_images WHERE product_id=? ORDER BY sort_order, id LIMIT 1)";
                PreparedStatement firstStmt = connection.prepareStatement(setFirstThumbnail);
                firstStmt.setLong(1, product.getId());
                firstStmt.executeUpdate();
                firstStmt.close();
            }

            if (attributes != null && !attributes.isEmpty()) {
                String insertAttr = "INSERT INTO product_attribute_values (product_id, category_id, attribute_code, value_text, value_number, value_bool) VALUES (?, ?, ?, ?, ?, ?)";
                attrStmt = connection.prepareStatement(insertAttr);
                for (ProductAttributeValue attr : attributes) {
                    attrStmt.setLong(1, product.getId());
                    attrStmt.setLong(2, attr.getCategoryId());
                    attrStmt.setString(3, attr.getAttributeCode());
                    attrStmt.setString(4, attr.getValueText());
                    if (attr.getValueNumber() != null) {
                        attrStmt.setBigDecimal(5, attr.getValueNumber());
                    } else {
                        attrStmt.setNull(5, Types.NUMERIC);
                    }
                    if (attr.getValueBool() != null) {
                        attrStmt.setBoolean(6, attr.getValueBool());
                    } else {
                        attrStmt.setNull(6, Types.BOOLEAN);
                    }
                    attrStmt.addBatch();
                }
                attrStmt.executeBatch();
            }

            connection.commit();
        } catch (SQLException e) {
            if (connection != null) {
                connection.rollback();
            }
            throw e;
        } finally {
            if (connection != null) {
                connection.setAutoCommit(true);
            }
            if (updateStmt != null) {
                updateStmt.close();
            }
            if (imageStmt != null) {
                imageStmt.close();
            }
            if (updateImageStmt != null) {
                updateImageStmt.close();
            }
            if (attrStmt != null) {
                attrStmt.close();
            }
        }
    }

    public void toggleAvailability(long productId) {
        String sql = "UPDATE products SET status = CASE WHEN status = 1 THEN 0 ELSE 1 END, updated_at=now() WHERE id=?";
        try {
            PreparedStatement ps = getConnection().prepareStatement(sql);
            ps.setLong(1, productId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * @deprecated Use toggleAvailability instead
     */
    @Deprecated
    public void updateStatus(long productId, boolean publish) {
        String sql = "UPDATE products SET status=?, updated_at=now() WHERE id=?";
        try {
            PreparedStatement ps = getConnection().prepareStatement(sql);
            ps.setInt(1, publish ? 1 : 0);
            ps.setLong(2, productId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Product> search(String keyword, Long categoryId, Integer status) {
        List<Product> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT p.*, c.name as category_name, "
                + "(SELECT image_url FROM product_images WHERE product_id = p.id AND is_thumbnail = true ORDER BY sort_order LIMIT 1) as thumbnail_url "
                + "FROM products p "
                + "LEFT JOIN categories c ON p.category_id = c.id "
                + "WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND lower(p.name) LIKE ?");
            params.add("%" + keyword.toLowerCase() + "%");
        }
        if (categoryId != null) {
            sql.append(" AND p.category_id = ?");
            params.add(categoryId);
        }
        if (status != null) {
            sql.append(" AND p.status = ?");
            params.add(status);
        }
        sql.append(" ORDER BY p.id ASC");

        try {
            PreparedStatement ps = getConnection().prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Product product = mapRow(rs);
                try {
                    String categoryName = rs.getString("category_name");
                    if (categoryName != null && !rs.wasNull()) {
                        product.setCategoryName(categoryName);
                    }
                } catch (SQLException e) {
                    // ignore
                }
                try {
                    String thumbnailUrl = rs.getString("thumbnail_url");
                    if (thumbnailUrl != null && !rs.wasNull()) {
                        product.setThumbnailUrl(thumbnailUrl);
                    }
                } catch (SQLException e) {
                    // ignore
                }
                list.add(product);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Optional<Product> findById(long id) {
        String sql = "SELECT * FROM products WHERE id = ?";
        try {
            PreparedStatement ps = getConnection().prepareStatement(sql);
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    public List<ProductImage> findImages(long productId) {
        List<ProductImage> imgs = new ArrayList<>();
        String sql = "SELECT * FROM product_images WHERE product_id = ? ORDER BY sort_order";
        try {
            PreparedStatement ps = getConnection().prepareStatement(sql);
            ps.setLong(1, productId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ProductImage img = new ProductImage();
                img.setId(rs.getLong("id"));
                img.setProductId(rs.getLong("product_id"));
                img.setImageUrl(rs.getString("image_url"));
                img.setIsThumbnail(rs.getBoolean("is_thumbnail"));
                img.setSortOrder(rs.getInt("sort_order"));
                img.setCreatedAt(rs.getTimestamp("created_at"));
                imgs.add(img);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return imgs;
    }

    public List<ProductAttributeValue> findAttributes(long productId) {
        List<ProductAttributeValue> attrs = new ArrayList<>();
        String sql = "SELECT * FROM product_attribute_values WHERE product_id = ? ORDER BY product_id, category_id, attribute_code";
        try {
            PreparedStatement ps = getConnection().prepareStatement(sql);
            ps.setLong(1, productId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ProductAttributeValue v = new ProductAttributeValue();
                v.setProductId(rs.getLong("product_id"));
                v.setCategoryId(rs.getLong("category_id"));
                v.setAttributeCode(rs.getString("attribute_code"));
                v.setValueText(rs.getString("value_text"));
                v.setValueNumber(rs.getBigDecimal("value_number"));
                v.setValueBool((Boolean) rs.getObject("value_bool"));
                attrs.add(v);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return attrs;
    }

    private void deleteImages(long productId) throws SQLException {
        String sql = "DELETE FROM product_images WHERE product_id = ?";
        PreparedStatement ps = getConnection().prepareStatement(sql);
        ps.setLong(1, productId);
        ps.executeUpdate();
    }

    private void deleteImagesByIds(List<Long> imageIds) throws SQLException {
        if (imageIds == null || imageIds.isEmpty()) {
            return;
        }
        String sql = "DELETE FROM product_images WHERE id = ?";
        PreparedStatement ps = getConnection().prepareStatement(sql);
        for (Long id : imageIds) {
            ps.setLong(1, id);
            ps.addBatch();
        }
        ps.executeBatch();
    }

    private void deleteAttributes(long productId) throws SQLException {
        String sql = "DELETE FROM product_attribute_values WHERE product_id = ?";
        PreparedStatement ps = getConnection().prepareStatement(sql);
        ps.setLong(1, productId);
        ps.executeUpdate();
    }

    public void delete(long productId) throws SQLException {
        Connection connection = getConnection();
        PreparedStatement delAttr = null;
        PreparedStatement delImg = null;
        PreparedStatement delProd = null;
        try {
            connection.setAutoCommit(false);
            delAttr = connection.prepareStatement("DELETE FROM product_attribute_values WHERE product_id = ?");
            delAttr.setLong(1, productId);
            delAttr.executeUpdate();

            delImg = connection.prepareStatement("DELETE FROM product_images WHERE product_id = ?");
            delImg.setLong(1, productId);
            delImg.executeUpdate();

            delProd = connection.prepareStatement("DELETE FROM products WHERE id = ?");
            delProd.setLong(1, productId);
            delProd.executeUpdate();

            connection.commit();
        } catch (SQLException e) {
            if (connection != null) {
                connection.rollback();
            }
            throw e;
        } finally {
            if (connection != null) {
                connection.setAutoCommit(true);
            }
            if (delAttr != null) {
                delAttr.close();
            }
            if (delImg != null) {
                delImg.close();
            }
            if (delProd != null) {
                delProd.close();
            }
        }
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getLong("id"));
        p.setName(rs.getString("name"));
        p.setCategoryId(rs.getLong("category_id"));

        long brandId = rs.getLong("brand_id");
        if (!rs.wasNull()) {
            p.setBrandId(brandId);
        }

        long seriesId = rs.getLong("series_id");
        if (!rs.wasNull()) {
            p.setSeriesId(seriesId);
        }

        p.setShortDesc(rs.getString("short_desc"));
        p.setDescription(rs.getString("description"));
        p.setBasePrice(rs.getBigDecimal("base_price"));
        p.setSalePrice(rs.getBigDecimal("sale_price"));
        p.setQuantity(rs.getInt("quantity"));
        p.setStatus(rs.getInt("status"));
        p.setCreatedAt(rs.getTimestamp("created_at"));
        p.setUpdatedAt(rs.getTimestamp("updated_at"));

        // Optional columns: category_name, thumbnail_url (có trong một số truy vấn JOIN)
        try {
            String categoryName = rs.getString("category_name");
            if (categoryName != null && !rs.wasNull()) {
                p.setCategoryName(categoryName);
            }
        } catch (SQLException ignore) {
            // Cột không tồn tại trong ResultSet -> bỏ qua
        }

        try {
            String thumbnailUrl = rs.getString("thumbnail_url");
            if (thumbnailUrl != null && !rs.wasNull()) {
                p.setThumbnailUrl(thumbnailUrl);
            }
        } catch (SQLException ignore) {
            // Cột không tồn tại trong ResultSet -> bỏ qua
        }

        return p;
    }

    // ===================== 4. Chi tiết sản phẩm =====================
    public Product findByIdForCart(long id) throws SQLException {
        Product p = null;

        String sql
                = "SELECT p.*, img.image_url AS thumbnail_url "
                + "FROM products p "
                + "LEFT JOIN product_images img "
                + "       ON img.product_id = p.id AND img.is_thumbnail = TRUE "
                + "WHERE p.id = ?";

        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setLong(1, id);

        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            p = mapRow(rs);
        }

        rs.close();
        ps.close();
        return p;
    }

    // ===================== 1. Sản phẩm mới nhất cho Home =====================
    // Lấy N sản phẩm mới nhất (có thumbnail) cho trang chủ
    // Lấy N sản phẩm mới nhất cho trang chủ
// Lấy N sản phẩm mới nhất
// 1. Lấy N sản phẩm mới nhất
    public List<Product> getLatest(int limit) throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.*, img.image_url AS thumbnail_url "
                + "FROM products p "
                + "LEFT JOIN product_images img "
                + " ON img.product_id = p.id AND img.is_thumbnail = TRUE "
                + "WHERE p.status = 1 "
                + "ORDER BY p.created_at DESC "
                + "LIMIT ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, limit);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            list.add(mapRow(rs));
        }
        rs.close();
        ps.close();
        return list;
    }

// 2. Lọc theo category
    public List<Product> getByCategory(long categoryId) throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.*, img.image_url AS thumbnail_url "
                + "FROM products p "
                + "LEFT JOIN product_images img "
                + " ON img.product_id = p.id AND img.is_thumbnail = TRUE "
                + "WHERE p.status = 1 AND p.category_id = ? "
                + "ORDER BY p.created_at DESC";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setLong(1, categoryId);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            list.add(mapRow(rs));
        }
        rs.close();
        ps.close();
        return list;
    }

// 3. Lọc theo brand
    public List<Product> getByBrand(long brandId) throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.*, img.image_url AS thumbnail_url "
                + "FROM products p "
                + "LEFT JOIN product_images img "
                + " ON img.product_id = p.id AND img.is_thumbnail = TRUE "
                + "WHERE p.status = 1 AND p.brand_id = ? "
                + "ORDER BY p.created_at DESC";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setLong(1, brandId);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            list.add(mapRow(rs));
        }
        rs.close();
        ps.close();
        return list;
    }

// 4. Tìm theo tên
    public List<Product> searchByName(String keyword) throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.*, img.image_url AS thumbnail_url "
                + "FROM products p "
                + "LEFT JOIN product_images img "
                + " ON img.product_id = p.id AND img.is_thumbnail = TRUE "
                + "WHERE p.status = 1 AND LOWER(p.name) LIKE ? "
                + "ORDER BY p.created_at DESC";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, "%" + keyword.toLowerCase() + "%");
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            list.add(mapRow(rs));
        }
        rs.close();
        ps.close();
        return list;
    }

    public List<Product> search(String q,
            List<Long> categoryIds,
            Long brandId,
            String sort,
            int page,
            int pageSize) throws SQLException {

        List<Product> list = new ArrayList<>();

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT p.*, img.image_url AS thumbnail_url ");
        sql.append("FROM products p ");
        sql.append("LEFT JOIN product_images img ");
        sql.append(" ON img.product_id = p.id AND img.is_thumbnail = TRUE ");
        sql.append("WHERE p.status = 1 ");

        List<Object> params = new ArrayList<>();

        if (q != null && !q.trim().isEmpty()) {
            sql.append("AND LOWER(p.name) LIKE ? ");
            params.add("%" + q.trim().toLowerCase() + "%");
        }

        if (categoryIds != null && !categoryIds.isEmpty()) {
            sql.append("AND p.category_id IN (");
            for (int i = 0; i < categoryIds.size(); i++) {
                if (i > 0) {
                    sql.append(",");
                }
                sql.append("?");
            }
            sql.append(") ");
            params.addAll(categoryIds);
        }

        if (brandId != null) {
            sql.append("AND p.brand_id = ? ");
            params.add(brandId);
        }

        if ("price_asc".equals(sort)) {
            sql.append("ORDER BY p.sale_price IS NULL, ");
            sql.append("COALESCE(p.sale_price, p.base_price) ASC ");
        } else if ("price_desc".equals(sort)) {
            sql.append("ORDER BY COALESCE(p.sale_price, p.base_price) DESC ");
        } else {
            sql.append("ORDER BY p.created_at DESC ");
        }

        sql.append("LIMIT ? OFFSET ?");

        PreparedStatement ps = conn.prepareStatement(sql.toString());

        int index = 1;
        for (Object param : params) {
            ps.setObject(index++, param);
        }

        ps.setInt(index++, pageSize);
        ps.setInt(index, (page - 1) * pageSize);

        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            list.add(mapRow(rs));
        }

        rs.close();
        ps.close();
        return list;
    }

    // ===================== 2a. Tìm kiếm nâng cao (bao gồm cả inactive) =====================
    public List<Product> searchAllAdvanced(String q,
            List<Long> categoryIds,
            Long brandId,
            Long seriesId,
            java.math.BigDecimal minPrice,
            java.math.BigDecimal maxPrice,
            String attrCode,
            String attrValue,
            String sort,
            int page,
            int pageSize) throws SQLException {

        List<Product> list = new ArrayList<>();

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT p.*, img.image_url AS thumbnail_url ");
        sql.append("FROM products p ");
        sql.append("LEFT JOIN product_images img ");
        sql.append(" ON img.product_id = p.id AND img.is_thumbnail = TRUE ");
        sql.append("WHERE 1=1 ");

        List<Object> params = new ArrayList<>();

        if (q != null && !q.trim().isEmpty()) {
            sql.append("AND LOWER(p.name) LIKE ? ");
            params.add("%" + q.trim().toLowerCase() + "%");
        }

        if (categoryIds != null && !categoryIds.isEmpty()) {
            sql.append("AND p.category_id IN (");
            for (int i = 0; i < categoryIds.size(); i++) {
                if (i > 0) {
                    sql.append(",");
                }
                sql.append("?");
            }
            sql.append(") ");
            params.addAll(categoryIds);
        }

        if (brandId != null) {
            sql.append("AND p.brand_id = ? ");
            params.add(brandId);
        }

        if (seriesId != null) {
            sql.append("AND p.series_id = ? ");
            params.add(seriesId);
        }

        if (minPrice != null) {
            sql.append("AND COALESCE(p.sale_price, p.base_price) >= ? ");
            params.add(minPrice);
        }
        if (maxPrice != null) {
            sql.append("AND COALESCE(p.sale_price, p.base_price) <= ? ");
            params.add(maxPrice);
        }

        if (attrCode != null && !attrCode.isEmpty() && attrValue != null && !attrValue.isEmpty()) {
            sql.append("AND EXISTS (SELECT 1 FROM product_attribute_values pav ")
               .append(" WHERE pav.product_id = p.id AND pav.attribute_code = ? AND (pav.value_text = ? OR CAST(pav.value_number AS TEXT) = ?)) ");
            params.add(attrCode);
            params.add(attrValue);
            params.add(attrValue);
        }

        if ("price_asc".equals(sort)) {
            sql.append("ORDER BY p.sale_price IS NULL, ");
            sql.append("COALESCE(p.sale_price, p.base_price) ASC ");
        } else if ("price_desc".equals(sort)) {
            sql.append("ORDER BY COALESCE(p.sale_price, p.base_price) DESC ");
        } else {
            sql.append("ORDER BY p.created_at DESC ");
        }

        sql.append("LIMIT ? OFFSET ?");
        params.add(pageSize);
        params.add((page - 1) * pageSize);

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            for (Object param : params) ps.setObject(idx++, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    // ===================== Search including inactive (simple) =====================
    public List<Product> searchAll(String q,
            List<Long> categoryIds,
            Long brandId,
            String sort,
            int page,
            int pageSize) throws SQLException {

        List<Product> list = new ArrayList<>();

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT p.*, img.image_url AS thumbnail_url ");
        sql.append("FROM products p ");
        sql.append("LEFT JOIN product_images img ");
        sql.append(" ON img.product_id = p.id AND img.is_thumbnail = TRUE ");
        sql.append("WHERE 1=1 ");

        List<Object> params = new ArrayList<>();

        if (q != null && !q.trim().isEmpty()) {
            sql.append("AND LOWER(p.name) LIKE ? ");
            params.add("%" + q.trim().toLowerCase() + "%");
        }

        if (categoryIds != null && !categoryIds.isEmpty()) {
            sql.append("AND p.category_id IN (");
            for (int i = 0; i < categoryIds.size(); i++) {
                if (i > 0) {
                    sql.append(",");
                }
                sql.append("?");
            }
            sql.append(") ");
            params.addAll(categoryIds);
        }

        if (brandId != null) {
            sql.append("AND p.brand_id = ? ");
            params.add(brandId);
        }

        if ("price_asc".equals(sort)) {
            sql.append("ORDER BY p.sale_price IS NULL, ");
            sql.append("COALESCE(p.sale_price, p.base_price) ASC ");
        } else if ("price_desc".equals(sort)) {
            sql.append("ORDER BY COALESCE(p.sale_price, p.base_price) DESC ");
        } else {
            sql.append("ORDER BY p.created_at DESC ");
        }

        sql.append("LIMIT ? OFFSET ?");

        PreparedStatement ps = conn.prepareStatement(sql.toString());

        int index = 1;
        for (Object param : params) {
            ps.setObject(index++, param);
        }

        ps.setInt(index++, pageSize);
        ps.setInt(index, (page - 1) * pageSize);

        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            list.add(mapRow(rs));
        }

        rs.close();
        ps.close();
        return list;
    }

    public int countSearch(String q,
            List<Long> categoryIds,
            Long brandId) throws SQLException {

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT COUNT(*) ");
        sql.append("FROM products p ");
        sql.append("WHERE p.status = 1 ");

        List<Object> params = new ArrayList<>();

        if (q != null && !q.trim().isEmpty()) {
            sql.append("AND LOWER(p.name) LIKE ? ");
            params.add("%" + q.trim().toLowerCase() + "%");
        }

        if (categoryIds != null && !categoryIds.isEmpty()) {
            sql.append("AND p.category_id IN (");
            for (int i = 0; i < categoryIds.size(); i++) {
                if (i > 0) {
                    sql.append(",");
                }
                sql.append("?");
            }
            sql.append(") ");
            params.addAll(categoryIds);
        }

        if (brandId != null) {
            sql.append("AND p.brand_id = ? ");
            params.add(brandId);
        }

        PreparedStatement ps = conn.prepareStatement(sql.toString());

        int index = 1;
        for (Object param : params) {
            ps.setObject(index++, param);
        }

        ResultSet rs = ps.executeQuery();
        int count = 0;
        if (rs.next()) {
            count = rs.getInt(1);
        }

        rs.close();
        ps.close();
        return count;
    }

    public int countSearchAll(String q,
            List<Long> categoryIds,
            Long brandId) throws SQLException {

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT COUNT(*) ");
        sql.append("FROM products p ");
        sql.append("WHERE 1=1 ");

        List<Object> params = new ArrayList<>();

        if (q != null && !q.trim().isEmpty()) {
            sql.append("AND LOWER(p.name) LIKE ? ");
            params.add("%" + q.trim().toLowerCase() + "%");
        }

        if (categoryIds != null && !categoryIds.isEmpty()) {
            sql.append("AND p.category_id IN (");
            for (int i = 0; i < categoryIds.size(); i++) {
                if (i > 0) {
                    sql.append(",");
                }
                sql.append("?");
            }
            sql.append(") ");
            params.addAll(categoryIds);
        }

        if (brandId != null) {
            sql.append("AND p.brand_id = ? ");
            params.add(brandId);
        }

        PreparedStatement ps = conn.prepareStatement(sql.toString());

        int index = 1;
        for (Object param : params) {
            ps.setObject(index++, param);
        }

        ResultSet rs = ps.executeQuery();
        int count = 0;
        if (rs.next()) {
            count = rs.getInt(1);
        }

        rs.close();
        ps.close();
        return count;
    }

    public int countSearchAll(String q,
            List<Long> categoryIds,
            Long brandId,
            Long seriesId) throws SQLException {

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT COUNT(*) ");
        sql.append("FROM products p ");
        sql.append("WHERE 1=1 ");

        List<Object> params = new ArrayList<>();

        if (q != null && !q.trim().isEmpty()) {
            sql.append("AND LOWER(p.name) LIKE ? ");
            params.add("%" + q.trim().toLowerCase() + "%");
        }

        if (categoryIds != null && !categoryIds.isEmpty()) {
            sql.append("AND p.category_id IN (");
            for (int i = 0; i < categoryIds.size(); i++) {
                if (i > 0) {
                    sql.append(",");
                }
                sql.append("?");
            }
            sql.append(") ");
            params.addAll(categoryIds);
        }

        if (brandId != null) {
            sql.append("AND p.brand_id = ? ");
            params.add(brandId);
        }

        if (seriesId != null) {
            sql.append("AND p.series_id = ? ");
            params.add(seriesId);
        }

        PreparedStatement ps = conn.prepareStatement(sql.toString());

        int index = 1;
        for (Object param : params) {
            ps.setObject(index++, param);
        }

        ResultSet rs = ps.executeQuery();
        int count = 0;
        if (rs.next()) {
            count = rs.getInt(1);
        }

        rs.close();
        ps.close();
        return count;
    }

    /**
     * Increase product quantity (for restocking when order cancelled)
     *
     * @param productId Product ID
     * @param quantity Quantity to add
     * @return true if updated successfully
     * @throws SQLException
     */
    public boolean increaseQuantity(Long productId, Integer quantity) throws SQLException {
        String sql = "UPDATE products SET quantity = quantity + ? WHERE id = ?";
        try ( PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setLong(2, productId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Increase product quantity with connection (for transaction)
     *
     * @param conn Connection object
     * @param productId Product ID
     * @param quantity Quantity to add
     * @return true if updated successfully
     * @throws SQLException
     */
    public boolean increaseQuantity(Connection conn, Long productId, Integer quantity) throws SQLException {
        String sql = "UPDATE products SET quantity = quantity + ? WHERE id = ?";
        try ( PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setLong(2, productId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Decrease product quantity (for order checkout)
     *
     * @param productId Product ID
     * @param quantity Quantity to subtract
     * @return true if updated successfully
     * @throws SQLException
     */
    public boolean decreaseQuantity(Long productId, Integer quantity) throws SQLException {
        String sql = "UPDATE products SET quantity = quantity - ? WHERE id = ? AND quantity >= ?";
        try ( PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setLong(2, productId);
            ps.setInt(3, quantity);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Decrease product quantity with connection (for transaction)
     *
     * @param conn Connection object
     * @param productId Product ID
     * @param quantity Quantity to subtract
     * @return true if updated successfully
     * @throws SQLException
     */
    public boolean decreaseQuantity(Connection conn, Long productId, Integer quantity) throws SQLException {
        String sql = "UPDATE products SET quantity = quantity - ? WHERE id = ? AND quantity >= ?";
        try ( PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setLong(2, productId);
            ps.setInt(3, quantity);
            return ps.executeUpdate() > 0;
        }
    }

    // ===================== 7. Lấy sản phẩm liên quan (cùng series) =====================
    public List<Product> getRelatedProductsBySeries(long seriesId, long currentProductId) throws SQLException {
        List<Product> list = new ArrayList<>();
        // Lấy các sản phẩm cùng series, trừ sản phẩm hiện tại
        String sql = "SELECT p.*, img.image_url AS thumbnail_url "
                + "FROM products p "
                + "LEFT JOIN product_images img "
                + " ON img.product_id = p.id AND img.is_thumbnail = TRUE "
                + "WHERE p.status = 1 AND p.series_id = ? AND p.id <> ? "
                + "ORDER BY p.base_price ASC"; // Sắp xếp theo giá để hiển thị 256GB, 512GB... theo thứ tự giá

        try ( PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, seriesId);
            ps.setLong(2, currentProductId);
            try ( ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Product> getTopByCategoryIds(List<Long> categoryIds, int limit) throws SQLException {
        List<Product> list = new ArrayList<>();

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT p.*, img.image_url AS thumbnail_url ");
        sql.append("FROM products p ");
        sql.append("LEFT JOIN product_images img ");
        sql.append(" ON img.product_id = p.id AND img.is_thumbnail = TRUE ");
        sql.append("WHERE p.status = 1 ");

        List<Object> params = new ArrayList<>();
        if (categoryIds != null && !categoryIds.isEmpty()) {
            sql.append("AND p.category_id IN (");
            for (int i = 0; i < categoryIds.size(); i++) {
                if (i > 0) {
                    sql.append(",");
                }
                sql.append("?");
            }
            sql.append(") ");
            params.addAll(categoryIds);
        }

        sql.append("ORDER BY p.created_at DESC ");
        sql.append("LIMIT ?");
        params.add(limit);

        try ( PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            for (Object param : params) {
                ps.setObject(idx++, param);
            }
            try ( ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    // ===================== 5. Lấy danh sách ảnh =====================
    public List<ProductImage> getImagesByProductId(long productId) throws SQLException {
        List<ProductImage> list = new ArrayList<>();
        String sql = "SELECT * FROM product_images WHERE product_id = ? ORDER BY sort_order, id";
        try ( PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, productId);
            try ( ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ProductImage img = new ProductImage();
                    img.setId(rs.getLong("id"));
                    img.setProductId(rs.getLong("product_id"));
                    img.setImageUrl(rs.getString("image_url"));
                    img.setIsThumbnail(rs.getBoolean("is_thumbnail"));
                    img.setSortOrder(rs.getInt("sort_order"));
                    img.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(img);
                }
            }
        }
        return list;
    }

    // ===================== 6. Lấy thuộc tính (Specs) =====================
    public List<ProductAttributeValue> getAttributesByProductId(long productId) throws SQLException {
        List<ProductAttributeValue> list = new ArrayList<>();
        // Join với spec_template_attributes để lấy attribute_name
        String sql = "SELECT pav.*, sta.attribute_name "
                + "FROM product_attribute_values pav "
                + "JOIN spec_template_attributes sta "
                + "  ON pav.category_id = sta.category_id AND pav.attribute_code = sta.attribute_code "
                + "WHERE pav.product_id = ? "
                + "ORDER BY sta.display_order";

        try ( PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, productId);
            try ( ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ProductAttributeValue v = new ProductAttributeValue();
                    v.setProductId(rs.getLong("product_id"));
                    v.setAttributeCode(rs.getString("attribute_code"));
                    v.setValueText(rs.getString("value_text"));
                    v.setValueNumber(rs.getBigDecimal("value_number"));
                    v.setValueBool(rs.getBoolean("value_bool"));
                    v.setAttributeName(rs.getString("attribute_name"));
                    list.add(v);
                }
            }
        }
        return list;
    }

    public int countSearchLoose(String q, List<Long> categoryIds, Long brandId, Long seriesId) throws SQLException {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT COUNT(*) ");
        sql.append("FROM products p ");
        sql.append("LEFT JOIN brands b ON b.id = p.brand_id ");
        sql.append("LEFT JOIN categories c ON c.id = p.category_id ");
        sql.append("LEFT JOIN product_series s ON s.id = p.series_id ");
        sql.append("WHERE p.status = 1 ");

        List<Object> params = new ArrayList<>();
        addSearchTokenConditions(sql, params, q);
        if (categoryIds != null && !categoryIds.isEmpty()) {
            sql.append("AND p.category_id IN (");
            for (int i = 0; i < categoryIds.size(); i++) {
                if (i > 0) {
                    sql.append(",");
                }
                sql.append("?");
            }
            sql.append(") ");
            params.addAll(categoryIds);
        }
        if (brandId != null) {
            sql.append("AND p.brand_id = ? ");
            params.add(brandId);
        }
        if (seriesId != null) {
            sql.append("AND p.series_id = ? ");
            params.add(seriesId);
        }

        PreparedStatement ps = conn.prepareStatement(sql.toString());
        int idx = 1;
        for (Object param : params) {
            ps.setObject(idx++, param);
        }
        ResultSet rs = ps.executeQuery();
        int count = 0;
        if (rs.next()) {
            count = rs.getInt(1);
        }
        rs.close();
        ps.close();
        return count;
    }

    public int countSearchLooseAll(String q, List<Long> categoryIds, Long brandId, Long seriesId) throws SQLException {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT COUNT(*) ");
        sql.append("FROM products p ");
        sql.append("LEFT JOIN brands b ON b.id = p.brand_id ");
        sql.append("LEFT JOIN categories c ON c.id = p.category_id ");
        sql.append("LEFT JOIN product_series s ON s.id = p.series_id ");
        sql.append("WHERE 1=1 ");

        List<Object> params = new ArrayList<>();
        addSearchTokenConditions(sql, params, q);
        if (categoryIds != null && !categoryIds.isEmpty()) {
            sql.append("AND p.category_id IN (");
            for (int i = 0; i < categoryIds.size(); i++) {
                if (i > 0) {
                    sql.append(",");
                }
                sql.append("?");
            }
            sql.append(") ");
            params.addAll(categoryIds);
        }
        if (brandId != null) {
            sql.append("AND p.brand_id = ? ");
            params.add(brandId);
        }
        if (seriesId != null) {
            sql.append("AND p.series_id = ? ");
            params.add(seriesId);
        }

        PreparedStatement ps = conn.prepareStatement(sql.toString());
        int idx = 1;
        for (Object param : params) {
            ps.setObject(idx++, param);
        }
        ResultSet rs = ps.executeQuery();
        int count = 0;
        if (rs.next()) {
            count = rs.getInt(1);
        }
        rs.close();
        ps.close();
        return count;
    }

    public int countSearch(String q, List<Long> categoryIds, Long brandId, Long seriesId) throws SQLException {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT COUNT(*) FROM products p WHERE p.status = 1 ");

        List<Object> params = new ArrayList<>();

        if (q != null && !q.trim().isEmpty()) {
            sql.append("AND LOWER(p.name) LIKE ? ");
            params.add("%" + q.trim().toLowerCase() + "%");
        }

        if (categoryIds != null && !categoryIds.isEmpty()) {
            sql.append("AND p.category_id IN (");
            for (int i = 0; i < categoryIds.size(); i++) {
                if (i > 0) {
                    sql.append(",");
                }
                sql.append("?");
            }
            sql.append(") ");
            params.addAll(categoryIds);
        }

        if (brandId != null) {
            sql.append("AND p.brand_id = ? ");
            params.add(brandId);
        }

        if (seriesId != null) {
            sql.append("AND p.series_id = ? ");
            params.add(seriesId);
        }

        PreparedStatement ps = conn.prepareStatement(sql.toString());
        int index = 1;
        for (Object param : params) {
            ps.setObject(index++, param);
        }
        ResultSet rs = ps.executeQuery();
        int count = 0;
        if (rs.next()) {
            count = rs.getInt(1);
        }
        rs.close();
        ps.close();
        return count;
    }

    public List<Product> searchLoose(String q,
            List<Long> categoryIds,
            Long brandId,
            Long seriesId,
            java.math.BigDecimal minPrice,
            java.math.BigDecimal maxPrice,
            String sort,
            int page,
            int pageSize) throws SQLException {

        List<Product> list = new ArrayList<>();

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT p.*, img.image_url AS thumbnail_url ");
        sql.append("FROM products p ");
        sql.append("LEFT JOIN product_images img ON img.product_id = p.id AND img.is_thumbnail = TRUE ");
        sql.append("LEFT JOIN brands b ON b.id = p.brand_id ");
        sql.append("LEFT JOIN categories c ON c.id = p.category_id ");
        sql.append("LEFT JOIN product_series s ON s.id = p.series_id ");
        sql.append("WHERE p.status = 1 ");

        List<Object> params = new ArrayList<>();

        addSearchTokenConditions(sql, params, q);

        if (categoryIds != null && !categoryIds.isEmpty()) {
            sql.append("AND p.category_id IN (");
            for (int i = 0; i < categoryIds.size(); i++) {
                if (i > 0) {
                    sql.append(",");
                }
                sql.append("?");
            }
            sql.append(") ");
            params.addAll(categoryIds);
        }
        if (brandId != null) {
            sql.append("AND p.brand_id = ? ");
            params.add(brandId);
        }
        if (seriesId != null) {
            sql.append("AND p.series_id = ? ");
            params.add(seriesId);
        }
        if (minPrice != null) {
            sql.append("AND COALESCE(p.sale_price, p.base_price) >= ? ");
            params.add(minPrice);
        }
        if (maxPrice != null) {
            sql.append("AND COALESCE(p.sale_price, p.base_price) <= ? ");
            params.add(maxPrice);
        }

        if ("price_asc".equals(sort)) {
            sql.append("ORDER BY p.sale_price IS NULL, COALESCE(p.sale_price, p.base_price) ASC ");
        } else if ("price_desc".equals(sort)) {
            sql.append("ORDER BY COALESCE(p.sale_price, p.base_price) DESC ");
        } else {
            sql.append("ORDER BY p.created_at DESC ");
        }

        sql.append("LIMIT ? OFFSET ? ");
        params.add(pageSize);
        params.add((page - 1) * pageSize);

        PreparedStatement ps = conn.prepareStatement(sql.toString());
        int idx = 1;
        for (Object param : params) {
            ps.setObject(idx++, param);
        }
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            list.add(mapRow(rs));
        }
        rs.close();
        ps.close();
        return list;
    }

    public List<Product> searchLooseAll(String q,
            List<Long> categoryIds,
            Long brandId,
            Long seriesId,
            java.math.BigDecimal minPrice,
            java.math.BigDecimal maxPrice,
            String sort,
            int page,
            int pageSize) throws SQLException {

        List<Product> list = new ArrayList<>();

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT p.*, img.image_url AS thumbnail_url ");
        sql.append("FROM products p ");
        sql.append("LEFT JOIN product_images img ON img.product_id = p.id AND img.is_thumbnail = TRUE ");
        sql.append("LEFT JOIN brands b ON b.id = p.brand_id ");
        sql.append("LEFT JOIN categories c ON c.id = p.category_id ");
        sql.append("LEFT JOIN product_series s ON s.id = p.series_id ");
        sql.append("WHERE 1=1 ");

        List<Object> params = new ArrayList<>();

        addSearchTokenConditions(sql, params, q);
        if (categoryIds != null && !categoryIds.isEmpty()) {
            sql.append("AND p.category_id IN (");
            for (int i = 0; i < categoryIds.size(); i++) {
                if (i > 0) {
                    sql.append(",");
                }
                sql.append("?");
            }
            sql.append(") ");
            params.addAll(categoryIds);
        }
        if (brandId != null) {
            sql.append("AND p.brand_id = ? ");
            params.add(brandId);
        }
        if (seriesId != null) {
            sql.append("AND p.series_id = ? ");
            params.add(seriesId);
        }

        if (minPrice != null) {
            sql.append("AND COALESCE(p.sale_price, p.base_price) >= ? ");
            params.add(minPrice);
        }
        if (maxPrice != null) {
            sql.append("AND COALESCE(p.sale_price, p.base_price) <= ? ");
            params.add(maxPrice);
        }

        if ("price_asc".equals(sort)) {
            sql.append("ORDER BY p.sale_price IS NULL, ");
            sql.append("COALESCE(p.sale_price, p.base_price) ASC ");
        } else if ("price_desc".equals(sort)) {
            sql.append("ORDER BY COALESCE(p.sale_price, p.base_price) DESC ");
        } else {
            sql.append("ORDER BY p.created_at DESC ");
        }

        sql.append("LIMIT ? OFFSET ? ");
        params.add(pageSize);
        params.add((page - 1) * pageSize);

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            for (Object param : params) ps.setObject(idx++, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    // ===================== 2. Tìm kiếm + sort + phân trang (bản nâng cao) =====================
    public List<Product> search(String q,
            List<Long> categoryIds,
            Long brandId,
            Long seriesId,
            java.math.BigDecimal minPrice,
            java.math.BigDecimal maxPrice,
            String attrCode,
            String attrValue,
            String sort,
            int page,
            int pageSize) throws SQLException {

        List<Product> list = new ArrayList<>();

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT p.*, img.image_url AS thumbnail_url ");
        sql.append("FROM products p ");
        sql.append("LEFT JOIN product_images img ");
        sql.append(" ON img.product_id = p.id AND img.is_thumbnail = TRUE ");
        sql.append("WHERE p.status = 1 ");

        List<Object> params = new ArrayList<>();

        if (q != null && !q.trim().isEmpty()) {
            sql.append("AND LOWER(p.name) LIKE ? ");
            params.add("%" + q.trim().toLowerCase() + "%");
        }

        if (categoryIds != null && !categoryIds.isEmpty()) {
            sql.append("AND p.category_id IN (");
            for (int i = 0; i < categoryIds.size(); i++) {
                if (i > 0) {
                    sql.append(",");
                }
                sql.append("?");
            }
            sql.append(") ");
            params.addAll(categoryIds);
        }

        if (brandId != null) {
            sql.append("AND p.brand_id = ? ");
            params.add(brandId);
        }

        if (seriesId != null) {
            sql.append("AND p.series_id = ? ");
            params.add(seriesId);
        }

        // Price range filter
        if (minPrice != null) {
            sql.append("AND COALESCE(p.sale_price, p.base_price) >= ? ");
            params.add(minPrice);
        }
        if (maxPrice != null) {
            sql.append("AND COALESCE(p.sale_price, p.base_price) <= ? ");
            params.add(maxPrice);
        }

        // Attribute filter (text-based)
        if (attrCode != null && !attrCode.isEmpty() && attrValue != null && !attrValue.isEmpty()) {
            sql.append("AND EXISTS (SELECT 1 FROM product_attribute_values pav ")
               .append(" WHERE pav.product_id = p.id AND pav.attribute_code = ? AND (pav.value_text = ? OR CAST(pav.value_number AS TEXT) = ?)) ");
            params.add(attrCode);
            params.add(attrValue);
            params.add(attrValue);
        }

        if ("price_asc".equals(sort)) {
            sql.append("ORDER BY p.sale_price IS NULL, ");
            sql.append("COALESCE(p.sale_price, p.base_price) ASC ");
        } else if ("price_desc".equals(sort)) {
            sql.append("ORDER BY COALESCE(p.sale_price, p.base_price) DESC ");
        } else {
            sql.append("ORDER BY p.created_at DESC ");
        }

        sql.append("LIMIT ? OFFSET ?");
        params.add(pageSize);
        params.add((page - 1) * pageSize);

        PreparedStatement ps = conn.prepareStatement(sql.toString());

        int index = 1;
        for (Object param : params) {
            ps.setObject(index++, param);
        }
        
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            list.add(mapRow(rs));
        }
        rs.close();
        ps.close();
        
        return list;
    }
    
    public java.util.Map<String, java.util.List<String>> getFacetValues(List<Long> categoryIds, Long brandId) throws SQLException {
        java.util.Map<String, java.util.List<String>> facets = new java.util.HashMap<>();
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT pav.attribute_code, COALESCE(pav.value_text, CAST(pav.value_number AS TEXT)) AS val ");
        sql.append("FROM product_attribute_values pav ");
        sql.append("JOIN products p ON p.id = pav.product_id ");
        sql.append("WHERE p.status = 1 ");

        java.util.List<Object> params = new java.util.ArrayList<>();
        if (categoryIds != null && !categoryIds.isEmpty()) {
            sql.append("AND p.category_id IN (");
            for (int i = 0; i < categoryIds.size(); i++) {
                if (i > 0) sql.append(",");
                sql.append("?");
            }
            sql.append(") ");
            params.addAll(categoryIds);
        }
        if (brandId != null) {
            sql.append("AND p.brand_id = ? ");
            params.add(brandId);
        }
        sql.append("AND (pav.value_text IS NOT NULL OR pav.value_number IS NOT NULL) ");

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            for (Object param : params) ps.setObject(idx++, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String code = rs.getString("attribute_code");
                    String val = rs.getString("val");
                    if (code == null || val == null || val.trim().isEmpty()) continue;
                    facets.computeIfAbsent(code, k -> new java.util.ArrayList<>());
                    java.util.List<String> arr = facets.get(code);
                    if (!arr.contains(val)) arr.add(val);
                }
            }
        }
        if (!facets.isEmpty()) {
            for (java.util.Map.Entry<String, java.util.List<String>> e : facets.entrySet()) {
                java.util.List<String> list = e.getValue();
                list.sort((a, b) -> {
                    try {
                        java.math.BigDecimal da = new java.math.BigDecimal(a.replaceAll("[^0-9.]", ""));
                        java.math.BigDecimal db = new java.math.BigDecimal(b.replaceAll("[^0-9.]", ""));
                        int ca = a.matches(".*[0-9].*") ? 1 : 0;
                        int cb = b.matches(".*[0-9].*") ? 1 : 0;
                        if (ca == 1 && cb == 1) return da.compareTo(db);
                    } catch (Exception ignore) {}
                    return a.compareToIgnoreCase(b);
                });
            }
        }
        return facets;
    }

    public java.util.Map<String, String> getFacetDisplayNames(List<Long> categoryIds) throws SQLException {
        java.util.Map<String, String> names = new java.util.HashMap<>();
        if (categoryIds == null || categoryIds.isEmpty()) return names;
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT attribute_code, attribute_name FROM spec_template_attributes WHERE category_id IN (");
        for (int i = 0; i < categoryIds.size(); i++) {
            if (i > 0) sql.append(",");
            sql.append("?");
        }
        sql.append(") ORDER BY display_order");
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            for (Long id : categoryIds) ps.setObject(idx++, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    names.put(rs.getString("attribute_code"), rs.getString("attribute_name"));
                }
            }
        }
        return names;
    }
    
    public java.math.BigDecimal[] getPriceRange(List<Long> categoryIds, Long brandId, Long seriesId, String q) throws SQLException {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT MIN(COALESCE(p.sale_price, p.base_price)) AS min_price, ");
        sql.append("       MAX(COALESCE(p.sale_price, p.base_price)) AS max_price ");
        sql.append("FROM products p WHERE p.status = 1 ");

        List<Object> params = new ArrayList<>();
        if (q != null && !q.trim().isEmpty()) {
            sql.append("AND LOWER(p.name) LIKE ? ");
            params.add("%" + q.trim().toLowerCase() + "%");
        }
        if (categoryIds != null && !categoryIds.isEmpty()) {
            sql.append("AND p.category_id IN (");
            for (int i = 0; i < categoryIds.size(); i++) {
                if (i > 0) sql.append(",");
                sql.append("?");
            }
            sql.append(") ");
            params.addAll(categoryIds);
        }
        if (brandId != null) {
            sql.append("AND p.brand_id = ? ");
            params.add(brandId);
        }
        if (seriesId != null) {
            sql.append("AND p.series_id = ? ");
            params.add(seriesId);
        }

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            for (Object param : params) ps.setObject(idx++, param);
            try (ResultSet rs = ps.executeQuery()) {
                java.math.BigDecimal[] range = new java.math.BigDecimal[]{java.math.BigDecimal.ZERO, java.math.BigDecimal.ZERO};
                if (rs.next()) {
                    range[0] = rs.getBigDecimal("min_price");
                    range[1] = rs.getBigDecimal("max_price");
                }
                return range;
            }
        }
    }

    public java.math.BigDecimal[] getPriceRangeAll(List<Long> categoryIds, Long brandId, Long seriesId, String q) throws SQLException {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT MIN(COALESCE(p.sale_price, p.base_price)) AS min_price, ");
        sql.append("       MAX(COALESCE(p.sale_price, p.base_price)) AS max_price ");
        sql.append("FROM products p WHERE 1=1 ");

        List<Object> params = new ArrayList<>();
        if (q != null && !q.trim().isEmpty()) {
            sql.append("AND LOWER(p.name) LIKE ? ");
            params.add("%" + q.trim().toLowerCase() + "%");
        }
        if (categoryIds != null && !categoryIds.isEmpty()) {
            sql.append("AND p.category_id IN (");
            for (int i = 0; i < categoryIds.size(); i++) {
                if (i > 0) sql.append(",");
                sql.append("?");
            }
            sql.append(") ");
            params.addAll(categoryIds);
        }
        if (brandId != null) {
            sql.append("AND p.brand_id = ? ");
            params.add(brandId);
        }
        if (seriesId != null) {
            sql.append("AND p.series_id = ? ");
            params.add(seriesId);
        }

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            for (Object param : params) ps.setObject(idx++, param);
            try (ResultSet rs = ps.executeQuery()) {
                java.math.BigDecimal[] range = new java.math.BigDecimal[]{java.math.BigDecimal.ZERO, java.math.BigDecimal.ZERO};
                if (rs.next()) {
                    range[0] = rs.getBigDecimal("min_price");
                    range[1] = rs.getBigDecimal("max_price");
                }
                return range;
            }
        }
    }
    
    public java.util.List<model.SpecGroup_1> getSpecGroups_1ByProductId(long productId) throws SQLException {
        java.util.Map<String, java.util.List<model.SpecItem>> grouped = new java.util.LinkedHashMap<>();
        String sql = "SELECT sta.group_name, sta.attribute_name, sta.unit, pav.value_text, pav.value_number, pav.value_bool " +
                "FROM product_attribute_values pav " +
                "JOIN spec_template_attributes sta " +
                  "  ON pav.category_id = sta.category_id AND pav.attribute_code = sta.attribute_code " +
                "WHERE pav.product_id = ? " +
                "ORDER BY COALESCE(sta.group_name,'Khác'), sta.display_order";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.SpecItem item = new model.SpecItem();
                    String g = rs.getString("group_name");
                    if (g == null || g.isEmpty()) g = "Khác";
                    item.setGroupName(g);
                    item.setAttributeName(rs.getString("attribute_name"));
                    item.setUnit(rs.getString("unit"));
                    item.setValueText(rs.getString("value_text"));
                    item.setValueNumber(rs.getBigDecimal("value_number"));
                    item.setValueBool((Boolean) rs.getObject("value_bool"));
                    grouped.computeIfAbsent(g, k -> new java.util.ArrayList<>()).add(item);
                }
            }
        }
        java.util.List<model.SpecGroup_1> groups = new java.util.ArrayList<>();
        for (java.util.Map.Entry<String, java.util.List<model.SpecItem>> e : grouped.entrySet()) {
            groups.add(new model.SpecGroup_1(e.getKey(), e.getValue()));
        }
        return groups;
    }
    
    private String getThumbnailUrlSafe(Long productId) {
        if (productId == null) return null;
        String sql = "SELECT image_url FROM product_images WHERE product_id = ? AND is_thumbnail = TRUE ORDER BY id ASC LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("image_url");
                }
            }
        } catch (SQLException ignored) {}
        return null;
    }
    
    
     // ===================== 3. Bản getProducts nâng cao (giữ nguyên) =====================
    public List<Product> getProducts(List<Long> categoryIds,
            Long brandId,
            String keyword,
            String sort,
            int page,
            int pageSize) throws SQLException {

        List<Product> list = new ArrayList<>();

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT p.*, img.image_url AS thumbnail_url ");
        sql.append("FROM products p ");
        sql.append("LEFT JOIN product_images img ");
        sql.append("       ON img.product_id = p.id AND img.is_thumbnail = TRUE ");
        sql.append("WHERE p.status = 1 ");

        List<Object> params = new ArrayList<>();

        if (categoryIds != null && !categoryIds.isEmpty()) {
            sql.append(" AND p.category_id IN (");
            for (int i = 0; i < categoryIds.size(); i++) {
                if (i > 0) {
                    sql.append(",");
                }
                sql.append("?");
                params.add(categoryIds.get(i));
            }
            sql.append(") ");
        }

        if (brandId != null) {
            sql.append(" AND p.brand_id = ? ");
            params.add(brandId);
        }

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND LOWER(p.name) LIKE ? ");
            params.add("%" + keyword.trim().toLowerCase() + "%");
        }

        if ("priceAsc".equals(sort)) {
            sql.append(" ORDER BY COALESCE(p.sale_price, p.base_price) ASC ");
        } else if ("priceDesc".equals(sort)) {
            sql.append(" ORDER BY COALESCE(p.sale_price, p.base_price) DESC ");
        } else if ("nameAsc".equals(sort)) {
            sql.append(" ORDER BY p.name ASC ");
        } else {
            sql.append(" ORDER BY p.created_at DESC ");
        }

        sql.append(" LIMIT ? OFFSET ? ");
        params.add(pageSize);
        params.add((page - 1) * pageSize);

        PreparedStatement ps = conn.prepareStatement(sql.toString());
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }

        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            list.add(mapRow(rs));
        }

        rs.close();
        ps.close();
        return list;
    }

    /**
     * Find all active products (status = 1)
     * @return List of active products
     * @throws SQLException
     */
    public List<Product> findAllActive() throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.*, img.image_url AS thumbnail_url "
                + "FROM products p "
                + "LEFT JOIN product_images img "
                + " ON img.product_id = p.id AND img.is_thumbnail = TRUE "
                + "WHERE p.status = 1 "
                + "ORDER BY p.name";
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            list.add(mapRow(rs));
        }
        rs.close();
        ps.close();
        return list;
    }

    private void addSearchTokenConditions(StringBuilder sql, List<Object> params, String q) {
        if (q != null && !q.trim().isEmpty()) {
            String[] tokens = q.trim().toLowerCase().split("\\s+");
            for (String token : tokens) {
                if (token.matches("\\d+")) {
                    // Use regex for exact word match for numbers
                    // \y matches word boundary in Postgres
                    // Changed to \y...\y to ensure it's a standalone word (not part of 65W, 65kg, etc.)
                    String regex = "\\y" + token + "\\y";
                    sql.append("AND (");
                    sql.append("p.name ~* ? ");
                    sql.append("OR p.short_desc ~* ? ");
                    sql.append("OR p.description ~* ? ");
                    sql.append("OR b.name ~* ? ");
                    sql.append("OR c.name ~* ? ");
                    sql.append("OR s.name ~* ? ");
                    sql.append("OR CAST(COALESCE(p.sale_price, p.base_price) AS TEXT) ~* ? ");
                    sql.append("OR EXISTS (SELECT 1 FROM product_attribute_values pav ");
                    sql.append("            WHERE pav.product_id = p.id ");
                    sql.append("              AND (pav.value_text ~* ? OR CAST(pav.value_number AS TEXT) ~* ?))");
                    sql.append(") ");
                    for (int i = 0; i < 9; i++) {
                        params.add(regex);
                    }
                } else {
                    // Use LIKE for normal text tokens
                    String like = "%" + token + "%";
                    sql.append("AND (");
                    sql.append("LOWER(p.name) LIKE ? ");
                    sql.append("OR LOWER(p.short_desc) LIKE ? ");
                    sql.append("OR LOWER(p.description) LIKE ? ");
                    sql.append("OR LOWER(b.name) LIKE ? ");
                    sql.append("OR LOWER(c.name) LIKE ? ");
                    sql.append("OR LOWER(s.name) LIKE ? ");
                    sql.append("OR CAST(COALESCE(p.sale_price, p.base_price) AS TEXT) LIKE ? ");
                    sql.append("OR EXISTS (SELECT 1 FROM product_attribute_values pav ");
                    sql.append("            WHERE pav.product_id = p.id ");
                    sql.append("              AND (LOWER(pav.value_text) LIKE ? OR CAST(pav.value_number AS TEXT) LIKE ?))");
                    sql.append(") ");
                    for (int i = 0; i < 9; i++) {
                        params.add(like);
                    }
                }
            }
        }
    }
}
