package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.SpecTemplateAttribute;
import utils.DBContext;

/**
 * DAO for spec_template_attributes table
 * Manages attribute templates for product categories
 */
public class SpecTemplateAttributeDAO extends DBContext {

    /**
     * Get all spec template attributes for a category
     * @param categoryId
     * @throws java.sql.SQLException
     */
    public List<SpecTemplateAttribute> getAttributesByCategoryId(Long categoryId) throws SQLException {
        String sql = "SELECT * FROM spec_template_attributes WHERE category_id = ? ORDER BY display_order ASC, attribute_code ASC";
        List<SpecTemplateAttribute> attributes = new ArrayList<>();
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    attributes.add(mapResultSetToAttribute(rs));
                }
            }
        }
        return attributes;
    }

    /**
     * Get a specific attribute by category ID and attribute code
     */
    public SpecTemplateAttribute getAttributeByCode(long categoryId, String attributeCode) throws SQLException {
        String sql = "SELECT * FROM spec_template_attributes WHERE category_id = ? AND attribute_code = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, categoryId);
            ps.setString(2, attributeCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAttribute(rs);
                }
            }
        }
        return null;
    }

    /**
     * Get all spec template attributes (all categories)
     */
    public List<SpecTemplateAttribute> getAllAttributes() throws SQLException {
        String sql = "SELECT * FROM spec_template_attributes ORDER BY category_id ASC, display_order ASC, attribute_code ASC";
        List<SpecTemplateAttribute> attributes = new ArrayList<>();
        
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                attributes.add(mapResultSetToAttribute(rs));
            }
        }
        return attributes;
    }

    /**
     * Create a new spec template attribute
     */
    public boolean createAttribute(SpecTemplateAttribute attribute) throws SQLException {
        String sql = "INSERT INTO spec_template_attributes " +
                     "(category_id, attribute_code, attribute_name, data_type, unit, is_required, display_order, group_name) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, attribute.getCategoryId());
            ps.setString(2, attribute.getAttributeCode());
            ps.setString(3, attribute.getAttributeName());
            ps.setString(4, attribute.getDataType());
            
            if (attribute.getUnit() != null) {
                ps.setString(5, attribute.getUnit());
            } else {
                ps.setNull(5, java.sql.Types.VARCHAR);
            }
            
            ps.setBoolean(6, attribute.getIsRequired() != null ? attribute.getIsRequired() : false);
            ps.setInt(7, attribute.getDisplayOrder() != null ? attribute.getDisplayOrder() : 0);
            ps.setString(8, attribute.getGroupName());
            
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Update spec template attribute
     */
    public boolean updateAttribute(SpecTemplateAttribute attribute) throws SQLException {
        String sql = "UPDATE spec_template_attributes SET " +
                     "attribute_name = ?, data_type = ?, unit = ?, is_required = ?, display_order = ?, group_name = ? " +
                     "WHERE category_id = ? AND attribute_code = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, attribute.getAttributeName());
            ps.setString(2, attribute.getDataType());
            
            if (attribute.getUnit() != null) {
                ps.setString(3, attribute.getUnit());
            } else {
                ps.setNull(3, java.sql.Types.VARCHAR);
            }
            
            ps.setBoolean(4, attribute.getIsRequired() != null ? attribute.getIsRequired() : false);
            ps.setInt(5, attribute.getDisplayOrder() != null ? attribute.getDisplayOrder() : 0);
            ps.setString(6, attribute.getGroupName());
            
            ps.setLong(7, attribute.getCategoryId());
            ps.setString(8, attribute.getAttributeCode());
            
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Delete spec template attribute
     */
    public boolean deleteAttribute(Long categoryId, String attributeCode) throws SQLException {
        String sql = "DELETE FROM spec_template_attributes WHERE category_id = ? AND attribute_code = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, categoryId);
            ps.setString(2, attributeCode);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Delete all attributes for a category
     */
    public boolean deleteAttributesByCategoryId(Long categoryId) throws SQLException {
        String sql = "DELETE FROM spec_template_attributes WHERE category_id = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, categoryId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Check if attribute code exists for a category
     */
    public boolean attributeCodeExists(Long categoryId, String attributeCode, String excludeCode) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM spec_template_attributes " +
                     "WHERE category_id = ? AND attribute_code = ?";
        if (excludeCode != null) {
            sql += " AND attribute_code != ?";
        }
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, categoryId);
            ps.setString(2, attributeCode);
            if (excludeCode != null) {
                ps.setString(3, excludeCode);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("count") > 0;
                }
            }
        }
        return false;
    }

    /**
     * Get count of attributes for a category
     */
    public int getAttributeCountByCategoryId(Long categoryId) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM spec_template_attributes WHERE category_id = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("count");
                }
            }
        }
        return 0;
    }

    /**
     * Get distinct group names for a category
     */
    public List<String> getDistinctGroupNamesByCategory(Long categoryId) throws SQLException {
        String sql = "SELECT DISTINCT group_name FROM spec_template_attributes WHERE category_id = ? AND (group_name IS NOT NULL AND group_name != '') ORDER BY group_name";
        List<String> groupNames = new ArrayList<>();
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String groupName = rs.getString("group_name");
                    if (groupName != null && !groupName.trim().isEmpty()) {
                        groupNames.add(groupName.trim());
                    }
                }
            }
        }
        return groupNames;
    }

    /**
     * Get the maximum display order for a category
     * Returns the max display_order + 1 for auto-increment, or 0 if no attributes exist
     */
    public int getNextDisplayOrder(Long categoryId) throws SQLException {
        String sql = "SELECT COALESCE(MAX(display_order), -1) + 1 as next_order FROM spec_template_attributes WHERE category_id = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("next_order");
                }
            }
        }
        return 0;
    }

    /**
     * Map ResultSet to SpecTemplateAttribute object
     */
    private SpecTemplateAttribute mapResultSetToAttribute(ResultSet rs) throws SQLException {
        SpecTemplateAttribute attribute = new SpecTemplateAttribute();
        attribute.setCategoryId(rs.getLong("category_id"));
        attribute.setAttributeCode(rs.getString("attribute_code"));
        attribute.setAttributeName(rs.getString("attribute_name"));
        attribute.setDataType(rs.getString("data_type"));
        attribute.setUnit(rs.getString("unit"));
        attribute.setIsRequired(rs.getBoolean("is_required"));
        attribute.setDisplayOrder(rs.getInt("display_order"));
        attribute.setGroupName(rs.getString("group_name"));
        return attribute;
    }
    
    public static void main(String[] args) throws SQLException {
        SpecTemplateAttributeDAO dao = new SpecTemplateAttributeDAO();
        long id = 6;
        List<String> list = dao.getDistinctGroupNamesByCategory(id);
        for (String s : list){
            System.out.println(s);
        }
    }
}

