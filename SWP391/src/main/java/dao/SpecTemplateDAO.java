package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.SpecField;
import utils.DBContext;

public class SpecTemplateDAO extends DBContext {

    public List<SpecField> findByCategory(Long categoryId) {
        List<SpecField> fields = new ArrayList<>();
        String sql = "SELECT * FROM spec_template_attributes WHERE category_id = ? ORDER BY display_order, attribute_name";
        try {
            PreparedStatement ps = getConnection().prepareStatement(sql);
            ps.setLong(1, categoryId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                SpecField f = new SpecField();
                f.setCode(rs.getString("attribute_code"));
                f.setName(rs.getString("attribute_name"));
                String dataType = rs.getString("data_type");
                f.setDataType(dataType);
                f.setUnit(rs.getString("unit"));
                f.setRequired(rs.getBoolean("is_required"));
                f.setDisplayOrder(rs.getInt("display_order"));
                
                // Lấy group_name từ database 
                String groupName = rs.getString("group_name");
                // Nếu có group_name, dùng làm groupCode; nếu không, tạo từ attribute_code
                String groupCode = "general";
                if (groupName != null && !groupName.trim().isEmpty()) {
                    // Dùng group_name làm groupCode (có thể normalize nếu cần)
                    groupCode = groupName.trim().toLowerCase().replace(" ", "_");
                } else {
                    // Fallback: tạo từ attribute_code nếu không có group_name
                    String attributeCode = rs.getString("attribute_code");
                    if (attributeCode != null) {
                        if (attributeCode.contains(".")) {
                            groupCode = attributeCode.split("\\.")[0];
                        } else if (attributeCode.contains("_")) {
                            groupCode = attributeCode.split("_")[0];
                        }
                    }
                }
                f.setGroupCode(groupCode);
                
                // Debug: In ra thông tin từ database
                System.out.println("DEBUG SpecTemplateDAO: category_id=" + categoryId + 
                    ", attribute_code=" + f.getCode() + 
                    ", data_type=" + dataType + 
                    ", group_name=" + groupName +
                    ", group_code=" + groupCode +
                    " (from database)");
                fields.add(f);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return fields;
    }
    
    /**
     * Lấy tất cả group_name từ database theo category_id
     * Trả về map: group_code -> group_name (lấy từ database, KHÔNG hardcode)
     */
    public Map<String, String> getGroupNamesByCategory(Long categoryId) {
        Map<String, String> groupNameMap = new HashMap<>();
        // Lấy group_name từ database, group theo group_name và tạo groupCode từ attribute_code
        String sql = "SELECT DISTINCT group_name, attribute_code FROM spec_template_attributes WHERE category_id = ? AND (group_name IS NOT NULL AND group_name != '')";
        try {
            PreparedStatement ps = getConnection().prepareStatement(sql);
            ps.setLong(1, categoryId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String groupName = rs.getString("group_name");
                String attributeCode = rs.getString("attribute_code");
                if (groupName != null && !groupName.trim().isEmpty() && attributeCode != null) {
                    // Tạo groupCode từ attribute_code để map với groupCode trong SpecField
                    String groupCode = "general";
                    if (attributeCode.contains(".")) {
                        groupCode = attributeCode.split("\\.")[0];
                    } else if (attributeCode.contains("_")) {
                        groupCode = attributeCode.split("_")[0];
                    }
                    // Lưu group_name từ database 
                    groupNameMap.putIfAbsent(groupCode, groupName.trim());
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return groupNameMap;
    }
    
    /**
     * Lấy danh sách tất cả group_name distinct từ database theo category_id
     * Trả về List<String> các group name đã có sẵn
     */
    public List<String> getDistinctGroupNamesByCategory(Long categoryId) {
        List<String> groupNames = new ArrayList<>();
        String sql = "SELECT DISTINCT group_name FROM spec_template_attributes WHERE category_id = ? AND (group_name IS NOT NULL AND group_name != '') ORDER BY group_name";
        try {
            PreparedStatement ps = getConnection().prepareStatement(sql);
            ps.setLong(1, categoryId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String groupName = rs.getString("group_name");
                if (groupName != null && !groupName.trim().isEmpty()) {
                    groupNames.add(groupName.trim());
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return groupNames;
    }
    
}

