package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import model.Category;
import utils.DBContext;

public class CategoryDAO extends DBContext {

    public List<Category> findAll() throws SQLException {
        List<Category> list = new ArrayList<>();
        String sql = "SELECT id, name, parent_id FROM categories ORDER BY sort_order, name";
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            Category c = new Category();
            c.setId(rs.getLong("id"));
            c.setName(rs.getString("name"));
            Long parent = (Long) rs.getObject("parent_id");
            c.setParentId(parent);
            list.add(c);
        }
        rs.close();
        ps.close();
        return list;
    }

    // lấy id category + toàn bộ category con (đệ quy đơn giản)
// Lấy list id category gồm: category cha + tất cả category con của nó
    public List<Long> getCategoryAndChildrenIds(Long categoryId) throws SQLException {
        // Lấy tất cả category trong DB
        List<Category> all = findAll();

        List<Long> ids = new ArrayList<>();
        collectChild(all, categoryId, ids);
        return ids;
    }

// Đệ quy đơn giản để gom id con
    private void collectChild(List<Category> all, Long currentId, List<Long> ids) {
        ids.add(currentId); // thêm chính nó

        for (Category c : all) {
            if (c.getParentId() != null && c.getParentId().equals(currentId)) {
                // nếu c là con của currentId thì duyệt tiếp
                collectChild(all, c.getId(), ids);
            }
        }
    }
    
       /**
     * Generate category code from name (for root categories)
     * Format: Extract first letters of each word, uppercase
     * Example: "Điện Thoại" -> "DT", "Laptop Gaming" -> "LG"
     * 
     * Code is generated dynamically, not stored in database.
     * Uniqueness is ensured by checking existing categories with same name pattern.
     */
    public String generateCategoryCodeFromName(String categoryName, Long excludeId) throws SQLException {
        if (categoryName == null || categoryName.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be empty");
        }

        // Remove Vietnamese accents and extract first letters
        String normalized = removeVietnameseAccents(categoryName.toUpperCase().trim());
        String[] words = normalized.split("\\s+");
        StringBuilder codeBuilder = new StringBuilder();

        for (String word : words) {
            if (!word.isEmpty()) {
                // Take first letter of each word
                char firstChar = word.charAt(0);
                if (Character.isLetter(firstChar)) {
                    codeBuilder.append(firstChar);
                }
            }
        }

        String baseCode = codeBuilder.toString();
        
        // If code is empty, use fallback
        if (baseCode.isEmpty()) {
            baseCode = "CAT";
        }

        // Ensure code is unique by checking existing categories with same name pattern
        return ensureUniqueCodeFromName(baseCode, categoryName, excludeId);
    }

    /**
     * Generate category code for child category (with parent)
     * Format: PARENT_CODE-001, PARENT_CODE-002, etc.
     * 
     * Code is generated based on parent's generated code and sequence number
     */
    public String generateCategoryCodeForChild(String parentCode, Long parentId, String childName, Long excludeId) throws SQLException {
        if (parentCode == null || parentCode.isEmpty()) {
            throw new IllegalArgumentException("Parent code cannot be empty");
        }
        if (parentId == null) {
            throw new IllegalArgumentException("Parent ID cannot be null");
        }

        // Count existing children with same parent
        String sql = "SELECT COUNT(*) as count FROM categories WHERE parent_id = ?";
        if (excludeId != null) {
            sql += " AND id != ?";
        }

        int childCount = 0;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, parentId);
            if (excludeId != null) {
                ps.setLong(2, excludeId);
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    childCount = rs.getInt("count");
                }
            }
        }

        // Generate next sequence (start from 001)
        int nextSequence = childCount + 1;
        return String.format("%s-%03d", parentCode, nextSequence);
    }

    /**
     * Generate category code (auto-detect if parent or root)
     * Code is generated dynamically based on name and parent_id
     */
    public String generateCategoryCode(String categoryName, Long parentId, Long excludeId) throws SQLException {
        if (categoryName == null || categoryName.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be empty");
        }

        if (parentId != null) {
            // Child category - get parent and generate code
            Category parent = getCategoryById(parentId);
            if (parent == null) {
                throw new SQLException("Parent category not found");
            }
            
            // Generate parent code first
            String parentCode = generateCategoryCodeFromName(parent.getName(), parent.getId());
            
            // Generate child code
            return generateCategoryCodeForChild(parentCode, parentId, categoryName, excludeId);
        } else {
            // Root category - generate from name
            return generateCategoryCodeFromName(categoryName, excludeId);
        }
    }

    /**
     * Ensure code is unique by checking categories with similar name patterns
     * Since we don't store code in DB, we check by name similarity
     */
    private String ensureUniqueCodeFromName(String baseCode, String categoryName, Long excludeId) throws SQLException {
        // Get all root categories (parent_id IS NULL) with similar name pattern
        String sql = "SELECT id, name FROM categories WHERE parent_id IS NULL";
        if (excludeId != null) {
            sql += " AND id != ?";
        }

        int sequence = 0;
        boolean foundDuplicate = false;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (excludeId != null) {
                ps.setLong(1, excludeId);
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String existingName = rs.getString("name");
                    String existingCode = generateCodeFromName(existingName);
                    
                    // Check if base code matches
                    if (baseCode.equals(existingCode)) {
                        foundDuplicate = true;
                        // Check if it's the same category (by name)
                        if (!categoryName.equalsIgnoreCase(existingName)) {
                            // Different category with same code pattern - need sequence
                            sequence++;
                        }
                    }
                }
            }
        }

        // If no duplicate found, return base code
        if (!foundDuplicate || sequence == 0) {
            return baseCode;
        }

        // Append sequence number
        return baseCode + String.format("%03d", sequence + 1);
    }

    /**
     * Generate code from name (helper method, no uniqueness check)
     */
    private String generateCodeFromName(String categoryName) {
        if (categoryName == null || categoryName.trim().isEmpty()) {
            return "CAT";
        }

        String normalized = removeVietnameseAccents(categoryName.toUpperCase().trim());
        String[] words = normalized.split("\\s+");
        StringBuilder codeBuilder = new StringBuilder();

        for (String word : words) {
            if (!word.isEmpty()) {
                char firstChar = word.charAt(0);
                if (Character.isLetter(firstChar)) {
                    codeBuilder.append(firstChar);
                }
            }
        }

        String baseCode = codeBuilder.toString();
        return baseCode.isEmpty() ? "CAT" : baseCode;
    }

    /**
     * Remove Vietnamese accents from string
     */
    private String removeVietnameseAccents(String str) {
        if (str == null) return null;
        
        // Vietnamese character mapping
        str = str.replaceAll("[àáạảãâầấậẩẫăằắặẳẵ]", "a");
        str = str.replaceAll("[èéẹẻẽêềếệểễ]", "e");
        str = str.replaceAll("[ìíịỉĩ]", "i");
        str = str.replaceAll("[òóọỏõôồốộổỗơờớợởỡ]", "o");
        str = str.replaceAll("[ùúụủũưừứựửữ]", "u");
        str = str.replaceAll("[ỳýỵỷỹ]", "y");
        str = str.replaceAll("[đ]", "d");
        str = str.replaceAll("[ÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴ]", "A");
        str = str.replaceAll("[ÈÉẸẺẼÊỀẾỆỂỄ]", "E");
        str = str.replaceAll("[ÌÍỊỈĨ]", "I");
        str = str.replaceAll("[ÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠ]", "O");
        str = str.replaceAll("[ÙÚỤỦŨƯỪỨỰỬỮ]", "U");
        str = str.replaceAll("[ỲÝỴỶỸ]", "Y");
        str = str.replaceAll("[Đ]", "D");
        
        return str;
    }

    /**
     * Get category by ID
     */
    public Category getCategoryById(Long id) throws SQLException {
        String sql = "SELECT * FROM categories WHERE id = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCategory(rs);
                }
            }
        }
        return null;
    }

    /**
     * Get generated code for a category (without storing in DB)
     * This method generates code on-the-fly based on category data
     */
    public String getCategoryCode(Category category) throws SQLException {
        if (category == null) {
            return null;
        }
        return generateCategoryCode(category.getName(), category.getParentId(), category.getId());
    }

    /**
     * Map ResultSet to Category object
     */
    private Category mapResultSetToCategory(ResultSet rs) throws SQLException {
        Category category = new Category();
        category.setId(rs.getLong("id"));
        category.setName(rs.getString("name"));
        
        long parentId = rs.getLong("parent_id");
        if (!rs.wasNull()) {
            category.setParentId(parentId);
        }
        
        category.setStatus(rs.getInt("status"));
        category.setSortOrder(rs.getInt("sort_order"));
        category.setCreatedAt(rs.getTimestamp("created_at"));
        return category;
    }

    /**
     * Get all categories
     */
    public List<Category> getAllCategories() throws SQLException {
        String sql = "SELECT * FROM categories ORDER BY sort_order ASC, created_at ASC";
        List<Category> categories = new ArrayList<>();
        
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                categories.add(mapResultSetToCategory(rs));
            }
        }
        return categories;
    }

    /**
     * Get root categories (categories without parent)
     */
    public List<Category> getRootCategories() throws SQLException {
        String sql = "SELECT * FROM categories WHERE parent_id IS NULL ORDER BY sort_order ASC, created_at ASC";
        List<Category> categories = new ArrayList<>();
        
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                categories.add(mapResultSetToCategory(rs));
            }
        }
        return categories;
    }

    /**
     * Get child categories by parent ID
     */
    public List<Category> getChildrenByParentId(Long parentId) throws SQLException {
        String sql = "SELECT * FROM categories WHERE parent_id = ? ORDER BY sort_order ASC, created_at ASC";
        List<Category> categories = new ArrayList<>();
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, parentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    categories.add(mapResultSetToCategory(rs));
                }
            }
        }
        return categories;
    }

    /**
     * Create a new category
     */
    public Long createCategory(Category category) throws SQLException {
        String sql = "INSERT INTO categories (name, parent_id, status, sort_order, created_at) " +
                     "VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP)";
        
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, category.getName());
            if (category.getParentId() != null) {
                ps.setLong(2, category.getParentId());
            } else {
                ps.setNull(2, Types.BIGINT);
            }
            ps.setInt(3, category.getStatus() != null ? category.getStatus() : 1);
            ps.setInt(4, category.getSortOrder() != null ? category.getSortOrder() : 0);
            
            ps.executeUpdate();
            
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        return null;
    }

    /**
     * Update category
     */
    public boolean updateCategory(Category category) throws SQLException {
        String sql = "UPDATE categories SET name = ?, parent_id = ?, status = ?, sort_order = ? WHERE id = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, category.getName());
            if (category.getParentId() != null) {
                ps.setLong(2, category.getParentId());
            } else {
                ps.setNull(2, Types.BIGINT);
            }
            ps.setInt(3, category.getStatus() != null ? category.getStatus() : 1);
            ps.setInt(4, category.getSortOrder() != null ? category.getSortOrder() : 0);
            ps.setLong(5, category.getId());
            
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Delete category by ID
     * Note: This will fail if category has children or products
     */
    public boolean deleteCategory(Long id) throws SQLException {
        // Check if category has children
        List<Category> children = getChildrenByParentId(id);
        if (!children.isEmpty()) {
            throw new SQLException("Cannot delete category with child categories");
        }
        
        String sql = "DELETE FROM categories WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Search categories by name
     */
    public List<Category> searchCategories(String keyword) throws SQLException {
        String sql = "SELECT * FROM categories WHERE name LIKE ? ORDER BY sort_order ASC, created_at ASC";
        List<Category> categories = new ArrayList<>();
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    categories.add(mapResultSetToCategory(rs));
                }
            }
        }
        return categories;
    }

    /**
     * Get categories by status
     */
    public List<Category> getCategoriesByStatus(Integer status) throws SQLException {
        String sql = "SELECT * FROM categories WHERE status = ? ORDER BY sort_order ASC, created_at ASC";
        List<Category> categories = new ArrayList<>();
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    categories.add(mapResultSetToCategory(rs));
                }
            }
        }
        return categories;
    }

    /**
     * Check if category name exists (excluding current category for update)
     */
    public boolean categoryNameExists(String name, Long excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM categories WHERE name = ?";
        if (excludeId != null) {
            sql += " AND id != ?";
        }
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            if (excludeId != null) {
                ps.setLong(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("count") > 0;
                }
            }
        }
        return false;
    }
    
    
    public Category findById(Long id) throws SQLException {
        String sql = "SELECT id, name, parent_id FROM categories WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Category c = new Category();
                    c.setId(rs.getLong("id"));
                    c.setName(rs.getString("name"));
                    c.setParentId((Long) rs.getObject("parent_id"));
                    return c;
                }
            }
        }
        return null;
    }

}
