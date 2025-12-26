package model;

import java.math.BigDecimal;

public class ProductAttributeValue {
    private Long productId;
    private Long categoryId;
    private String attributeCode;
    private String valueText;
    private BigDecimal valueNumber;
    private Boolean valueBool;

    // Extra field for display
    private String attributeName;
    
    public ProductAttributeValue() {
    }

    public ProductAttributeValue(Long productId, Long categoryId, String attributeCode, String valueText, BigDecimal valueNumber, Boolean valueBool) {
        this.productId = productId;
        this.categoryId = categoryId;
        this.attributeCode = attributeCode;
        this.valueText = valueText;
        this.valueNumber = valueNumber;
        this.valueBool = valueBool;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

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

    public String getValueText() {
        return valueText;
    }

    public void setValueText(String valueText) {
        this.valueText = valueText;
    }

    public BigDecimal getValueNumber() {
        return valueNumber;
    }

    public void setValueNumber(BigDecimal valueNumber) {
        this.valueNumber = valueNumber;
    }

    public Boolean getValueBool() {
        return valueBool;
    }

    public void setValueBool(Boolean valueBool) {
        this.valueBool = valueBool;
    }

    public String getAttributeName() {
        return attributeName;
    }

    public void setAttributeName(String attributeName) {
        this.attributeName = attributeName;
    }
    
    
}
