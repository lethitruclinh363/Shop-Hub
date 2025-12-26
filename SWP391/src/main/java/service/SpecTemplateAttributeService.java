package service;

import java.sql.SQLException;
import java.util.List;

import dao.SpecTemplateAttributeDAO;
import model.SpecTemplateAttribute;

/**
 * Service layer for spec template attributes
 * Provides business logic and validation
 */
public class SpecTemplateAttributeService {
    private final SpecTemplateAttributeDAO specTemplateDAO;

    public SpecTemplateAttributeService() {
        this.specTemplateDAO = new SpecTemplateAttributeDAO();
    }

    /**
     * Get all attributes for a category
     */
    public List<SpecTemplateAttribute> getAttributesByCategoryId(Long categoryId) throws SQLException {
        if (categoryId == null) {
            throw new IllegalArgumentException("Category ID cannot be null");
        }
        return specTemplateDAO.getAttributesByCategoryId(categoryId);
    }

    /**
     * Get a specific attribute by category ID and attribute code
     */
    public SpecTemplateAttribute getAttributeByCode(Long categoryId, String attributeCode) throws SQLException {
        if (categoryId == null) {
            throw new IllegalArgumentException("Category ID cannot be null");
        }
        if (attributeCode == null || attributeCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Attribute code cannot be null or empty");
        }
        return specTemplateDAO.getAttributeByCode(categoryId, attributeCode);
    }

    /**
     * Get all attributes (all categories)
     */
    public List<SpecTemplateAttribute> getAllAttributes() throws SQLException {
        return specTemplateDAO.getAllAttributes();
    }

    /**
     * Create a new spec template attribute
     */
    public boolean createAttribute(SpecTemplateAttribute attribute) throws SQLException {
        validateAttribute(attribute);
        
        // Check if attribute code already exists for this category
        if (specTemplateDAO.attributeCodeExists(attribute.getCategoryId(), attribute.getAttributeCode(), null)) {
            throw new IllegalArgumentException("Attribute code already exists for this category");
        }

        return specTemplateDAO.createAttribute(attribute);
    }

    /**
     * Update spec template attribute
     */
    public boolean updateAttribute(SpecTemplateAttribute attribute) throws SQLException {
        validateAttribute(attribute);
        
        // Check if attribute exists
        SpecTemplateAttribute existing = specTemplateDAO.getAttributeByCode(
            attribute.getCategoryId(), 
            attribute.getAttributeCode()
        );
        if (existing == null) {
            throw new IllegalArgumentException("Attribute not found");
        }

        // Check if new attribute code conflicts (if code is being changed)
        // Note: In this implementation, we don't allow changing the attribute_code
        // If you want to allow it, you'd need to handle it differently

        return specTemplateDAO.updateAttribute(attribute);
    }

    /**
     * Delete spec template attribute
     */
    public boolean deleteAttribute(Long categoryId, String attributeCode) throws SQLException {
        if (categoryId == null) {
            throw new IllegalArgumentException("Category ID cannot be null");
        }
        if (attributeCode == null || attributeCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Attribute code cannot be null or empty");
        }

        // Check if attribute exists
        SpecTemplateAttribute existing = specTemplateDAO.getAttributeByCode(categoryId, attributeCode);
        if (existing == null) {
            throw new IllegalArgumentException("Attribute not found");
        }

        return specTemplateDAO.deleteAttribute(categoryId, attributeCode);
    }

    /**
     * Delete all attributes for a category
     */
    public boolean deleteAttributesByCategoryId(Long categoryId) throws SQLException {
        if (categoryId == null) {
            throw new IllegalArgumentException("Category ID cannot be null");
        }
        return specTemplateDAO.deleteAttributesByCategoryId(categoryId);
    }

    /**
     * Get count of attributes for a category
     */
    public int getAttributeCountByCategoryId(Long categoryId) throws SQLException {
        if (categoryId == null) {
            throw new IllegalArgumentException("Category ID cannot be null");
        }
        return specTemplateDAO.getAttributeCountByCategoryId(categoryId);
    }

    /**
     * Validate attribute data
     */
    private void validateAttribute(SpecTemplateAttribute attribute) {
        if (attribute == null) {
            throw new IllegalArgumentException("Attribute cannot be null");
        }
        if (attribute.getCategoryId() == null) {
            throw new IllegalArgumentException("Category ID cannot be null");
        }
        if (attribute.getAttributeCode() == null || attribute.getAttributeCode().trim().isEmpty()) {
            throw new IllegalArgumentException("Attribute code cannot be null or empty");
        }
        if (attribute.getAttributeName() == null || attribute.getAttributeName().trim().isEmpty()) {
            throw new IllegalArgumentException("Attribute name cannot be null or empty");
        }
        if (attribute.getDataType() == null || attribute.getDataType().trim().isEmpty()) {
            throw new IllegalArgumentException("Data type cannot be null or empty");
        }

        // Validate data type
        String dataType = attribute.getDataType().toUpperCase();
        if (!isValidDataType(dataType)) {
            throw new IllegalArgumentException("Invalid data type. Must be one of: TEXT, NUMBER, BOOLEAN, DATE");
        }

        // Validate attribute code format (should be alphanumeric with underscores)
        String code = attribute.getAttributeCode();
        if (!code.matches("^[A-Za-z0-9_]+$")) {
            throw new IllegalArgumentException("Attribute code must contain only letters, numbers, and underscores");
        }
    }

    /**
     * Validate data type
     */
    private boolean isValidDataType(String dataType) {
        if (dataType == null) return false;
        String upper = dataType.toUpperCase();
        return upper.equals("TEXT") || 
               upper.equals("NUMBER") || 
               upper.equals("BOOLEAN") || 
               upper.equals("DATE") ||
               upper.equals("DECIMAL");
    }

    /**
     * Get valid data types list
     */
    public String[] getValidDataTypes() {
        return new String[]{"TEXT", "NUMBER", "DECIMAL", "BOOLEAN", "DATE"};
    }

    /**
     * Get distinct group names for a category
     */
    public List<String> getDistinctGroupNamesByCategory(Long categoryId) throws SQLException {
        if (categoryId == null) {
            throw new IllegalArgumentException("Category ID cannot be null");
        }
        return specTemplateDAO.getDistinctGroupNamesByCategory(categoryId);
    }

    /**
     * Get the next display order for a category (auto-increment)
     */
    public int getNextDisplayOrder(Long categoryId) throws SQLException {
        if (categoryId == null) {
            throw new IllegalArgumentException("Category ID cannot be null");
        }
        return specTemplateDAO.getNextDisplayOrder(categoryId);
    }
}

