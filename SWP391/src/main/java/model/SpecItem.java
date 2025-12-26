package model;

import java.math.BigDecimal;

public class SpecItem {
    private String attributeName;
    private String groupName;
    private String valueText;
    private BigDecimal valueNumber;
    private Boolean valueBool;
    private String unit;

    public String getAttributeName() { return attributeName; }
    public void setAttributeName(String attributeName) { this.attributeName = attributeName; }
    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }
    public String getValueText() { return valueText; }
    public void setValueText(String valueText) { this.valueText = valueText; }
    public BigDecimal getValueNumber() { return valueNumber; }
    public void setValueNumber(BigDecimal valueNumber) { this.valueNumber = valueNumber; }
    public Boolean getValueBool() { return valueBool; }
    public void setValueBool(Boolean valueBool) { this.valueBool = valueBool; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
}
