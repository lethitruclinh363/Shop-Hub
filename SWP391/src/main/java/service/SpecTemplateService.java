package service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import dao.SpecTemplateDAO;
import model.SpecField;
import model.SpecGroup;

public class SpecTemplateService {
    private final SpecTemplateDAO specTemplateDAO;

    public SpecTemplateService() {
        this.specTemplateDAO = new SpecTemplateDAO();
    }

    public List<SpecGroup> getSpecGroupsByCategory(Long categoryId) {
        // lấy từ database
        List<SpecField> fields = specTemplateDAO.findByCategory(categoryId);
        
        if (fields == null || fields.isEmpty()) {
            System.out.println("WARNING: Không tìm thấy thông số kỹ thuật trong database cho category_id=" + categoryId);
            return new ArrayList<>();
        }
        
        System.out.println("INFO: Đã lấy " + fields.size() + " thông số kỹ thuật từ database cho category_id=" + categoryId);
        // Debug: In ra dataType của các field
        for (SpecField field : fields) {
            System.out.println("  - " + field.getCode() + ": dataType=" + field.getDataType() + ", name=" + field.getName());
        }
        
        // Lấy tất cả group_name từ database 
        Map<String, String> groupNameMap = specTemplateDAO.getGroupNamesByCategory(categoryId);
        
        Map<String, SpecGroup> groupMap = new LinkedHashMap<>();
        for (SpecField field : fields) {
            String groupCode = field.getGroupCode() != null ? field.getGroupCode() : "general";
            // Lấy group_name từ database, nếu không có thì dùng groupCode
            String groupName = groupNameMap.getOrDefault(groupCode, groupCode);
            SpecGroup group = groupMap.computeIfAbsent(groupCode, code -> new SpecGroup(code, groupName));
            group.addField(field);
        }
        // sort fields by displayOrder
        return groupMap.values().stream().peek(g ->
                g.setFields(g.getFields().stream()
                        .sorted(Comparator.comparingInt(SpecField::getDisplayOrder))
                        .collect(Collectors.toList()))
        ).collect(Collectors.toList());
    }

    /**
     * Lấy danh sách các group name đã có sẵn cho category
     */
    public List<String> getDistinctGroupNamesByCategory(Long categoryId) {
        return specTemplateDAO.getDistinctGroupNamesByCategory(categoryId);
    }

}

