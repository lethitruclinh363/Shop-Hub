package model;

/**
 * Model for spec_template_attributes table
 * Represents attribute templates for product categories
 */
public class SpecTemplateAttribute {
    private Long categoryId;
    private String attributeCode;
    private String attributeName;
    private String dataType;  // TEXT, NUMBER, BOOLEAN, etc.
    private String unit;       // kg, inch, GB, etc.
    private Boolean isRequired;
    private Integer displayOrder;
    private String groupName;  // Group name for organizing attributes

    public SpecTemplateAttribute() {
    }

    public SpecTemplateAttribute(Long categoryId, String attributeCode, String attributeName, 
                                String dataType, String unit, Boolean isRequired, Integer displayOrder, String groupName) {
        this.categoryId = categoryId;
        this.attributeCode = attributeCode;
        this.attributeName = attributeName;
        this.dataType = dataType;
        this.unit = unit;
        this.isRequired = isRequired;
        this.displayOrder = displayOrder;
        this.groupName = groupName;
    }

    // Getters and Setters
    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getAttributeCode() {
        return attributeCode;
    }

    public void setAttributeCode(String attributeCode) {
        this.attributeCode = attributeCode;
    }

    public String getAttributeName() {
        return attributeName;
    }

    public void setAttributeName(String attributeName) {
        this.attributeName = attributeName;
    }

    public String getDataType() {
        return dataType;
    }

    public void setDataType(String dataType) {
        this.dataType = dataType;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public Boolean getIsRequired() {
        return isRequired;
    }

    public void setIsRequired(Boolean isRequired) {
        this.isRequired = isRequired;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    @Override
    public String toString() {
        return "SpecTemplateAttribute{" +
                "categoryId=" + categoryId +
                ", attributeCode='" + attributeCode + '\'' +
                ", attributeName='" + attributeName + '\'' +
                ", dataType='" + dataType + '\'' +
                ", unit='" + unit + '\'' +
                ", isRequired=" + isRequired +
                ", displayOrder=" + displayOrder +
                ", groupName='" + groupName + '\'' +
                '}';
    }
}
