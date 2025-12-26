package service;

import java.util.ArrayList;
import java.util.List;

import dao.CategoryDAO;
import java.sql.SQLException;
import model.Category;

public class CategoryService {
    private static final long DEFAULT_CATEGORY_ID = 1L;
    private final CategoryDAO categoryDAO;


    public CategoryService() {
        this.categoryDAO = new CategoryDAO();
    }

    public List<Category> getAvailableCategories() {
        try {
            List<Category> dbCategories = categoryDAO.findAll();
            if (dbCategories != null && !dbCategories.isEmpty()) {
                return dbCategories;
            }
        } catch (java.sql.SQLException e) {
            e.printStackTrace();
        }

        // Category chưa sẵn sàng => dùng dữ liệu tạm
        List<Category> fallback = new ArrayList<>();
        fallback.add(new Category(DEFAULT_CATEGORY_ID, "Điện thoại (tạm)"));
        fallback.add(new Category(2L, "Laptop (tạm)"));
        return fallback;
    }

    public Category getDefaultCategory() {
        return new Category(DEFAULT_CATEGORY_ID, "Điện thoại (tạm)");
    }
    
  
    /**
     * Generate category code based on category name and parent
     * Code is generated dynamically, not stored in database
     * 
     * For root categories: extracts first letters (e.g., "Điện Thoại" -> "DT")
     * For child categories: uses parent code + sequence (e.g., "DT-001")
     * 
     * @param categoryName The name of the category
     * @param parentId The parent category ID (null for root categories)
     * @param excludeId Category ID to exclude from uniqueness check (for updates)
     * @return Generated unique category code
     * @throws SQLException If database error occurs
     */
    public String generateCategoryCode(String categoryName, Long parentId, Long excludeId) throws SQLException {
        if (categoryName == null || categoryName.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be empty");
        }

        return categoryDAO.generateCategoryCode(categoryName, parentId, excludeId);
    }

    /**
     * Generate category code (convenience method without excludeId)
     */
    public String generateCategoryCode(String categoryName, Long parentId) throws SQLException {
        return generateCategoryCode(categoryName, parentId, null);
    }

    /**
     * Generate category code from name only (for root categories)
     * 
     * @param categoryName The name of the category
     * @param excludeId Category ID to exclude from uniqueness check
     * @return Generated unique category code
     * @throws SQLException If database error occurs
     */
    public String generateCategoryCodeFromName(String categoryName, Long excludeId) throws SQLException {
        if (categoryName == null || categoryName.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be empty");
        }

        return categoryDAO.generateCategoryCodeFromName(categoryName, excludeId);
    }

    /**
     * Generate category code from name (convenience method)
     */
    public String generateCategoryCodeFromName(String categoryName) throws SQLException {
        return generateCategoryCodeFromName(categoryName, null);
    }

    /**
     * Generate category code for child category
     * 
     * @param parentCode The generated code of parent category
     * @param parentId The parent category ID
     * @param childName The name of child category
     * @param excludeId Category ID to exclude from check
     * @return Generated unique category code (format: PARENT_CODE-001)
     * @throws SQLException If database error occurs
     */
    public String generateCategoryCodeForChild(String parentCode, Long parentId, String childName, Long excludeId) throws SQLException {
        if (parentCode == null || parentCode.isEmpty()) {
            throw new IllegalArgumentException("Parent code cannot be empty");
        }
        if (parentId == null) {
            throw new IllegalArgumentException("Parent ID cannot be null");
        }

        return categoryDAO.generateCategoryCodeForChild(parentCode, parentId, childName, excludeId);
    }

    /**
     * Get generated code for a category
     * Code is generated on-the-fly based on category data
     * 
     * @param category The category to get code for
     * @return Generated category code
     * @throws SQLException If database error occurs
     */
    public String getCategoryCode(Category category) throws SQLException {
        if (category == null) {
            return null;
        }
        return categoryDAO.getCategoryCode(category);
    }

    /**
     * Validate category code format
     * Rules:
     * - Must be uppercase
     * - Can contain letters, numbers, and hyphens
     * - Length between 2 and 20 characters
     * 
     * @param code The code to validate
     * @return true if valid, false otherwise
     */
    public boolean isValidCodeFormat(String code) {
        if (code == null || code.trim().isEmpty()) {
            return false;
        }

        // Check length
        if (code.length() < 2 || code.length() > 20) {
            return false;
        }

        // Check format: uppercase letters, numbers, and hyphens only
        return code.matches("^[A-Z0-9-]+$");
    }

    /**
     * Get all categories
     */
    public List<Category> getAllCategories() throws SQLException {
        return categoryDAO.getAllCategories();
    }

    /**
     * Get root categories (categories without parent)
     */
    public List<Category> getRootCategories() throws SQLException {
        return categoryDAO.getRootCategories();
    }

    /**
     * Get child categories by parent ID
     */
    public List<Category> getChildrenByParentId(Long parentId) throws SQLException {
        if (parentId == null) {
            throw new IllegalArgumentException("Parent ID cannot be null");
        }
        return categoryDAO.getChildrenByParentId(parentId);
    }

    /**
     * Get category by ID
     */
    public Category getCategoryById(Long id) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("Category ID cannot be null");
        }
        return categoryDAO.getCategoryById(id);
    }

    /**
     * Create a new category
     */
    public Long createCategory(Category category) throws SQLException {
        if (category == null) {
            throw new IllegalArgumentException("Category cannot be null");
        }
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be empty");
        }

        // Check if name already exists
        if (categoryDAO.categoryNameExists(category.getName(), null)) {
            throw new IllegalArgumentException("Category name already exists");
        }

        // Validate parent if provided
        if (category.getParentId() != null) {
            Category parent = categoryDAO.getCategoryById(category.getParentId());
            if (parent == null) {
                throw new IllegalArgumentException("Parent category not found");
            }
        }

        return categoryDAO.createCategory(category);
    }

    /**
     * Update category
     */
    public boolean updateCategory(Category category) throws SQLException {
        if (category == null) {
            throw new IllegalArgumentException("Category cannot be null");
        }
        if (category.getId() == null) {
            throw new IllegalArgumentException("Category ID cannot be null");
        }
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be empty");
        }

        // Check if category exists
        Category existing = categoryDAO.getCategoryById(category.getId());
        if (existing == null) {
            throw new IllegalArgumentException("Category not found");
        }

        // Check if name already exists (excluding current category)
        if (categoryDAO.categoryNameExists(category.getName(), category.getId())) {
            throw new IllegalArgumentException("Category name already exists");
        }

        // Validate parent if provided (prevent circular reference)
        if (category.getParentId() != null) {
            if (category.getParentId().equals(category.getId())) {
                throw new IllegalArgumentException("Category cannot be its own parent");
            }
            Category parent = categoryDAO.getCategoryById(category.getParentId());
            if (parent == null) {
                throw new IllegalArgumentException("Parent category not found");
            }
        }

        return categoryDAO.updateCategory(category);
    }

    /**
     * Delete category
     */
    public boolean deleteCategory(Long id) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("Category ID cannot be null");
        }

        Category category = categoryDAO.getCategoryById(id);
        if (category == null) {
            throw new IllegalArgumentException("Category not found");
        }

        return categoryDAO.deleteCategory(id);
    }

    /**
     * Search categories by name
     */
    public List<Category> searchCategories(String keyword) throws SQLException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllCategories();
        }
        return categoryDAO.searchCategories(keyword.trim());
    }

    /**
     * Get categories by status
     */
    public List<Category> getCategoriesByStatus(Integer status) throws SQLException {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        return categoryDAO.getCategoriesByStatus(status);
    }

}

