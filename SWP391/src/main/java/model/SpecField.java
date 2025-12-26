package model;

public class SpecField {
    private String code;
    private String name;
    private String dataType; // text | number | bool
    private String unit;
    private boolean required;
    private int displayOrder;
    private String groupCode;

    public SpecField() {
    }

    public SpecField(String code, String name, String dataType, String unit, boolean required, int displayOrder, String groupCode) {
        this.code = code;
        this.name = name;
        this.dataType = dataType;
        this.unit = unit;
        this.required = required;
        this.displayOrder = displayOrder;
        this.groupCode = groupCode;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public boolean isRequired() {
        return required;
    }

    public void setRequired(boolean required) {
        this.required = required;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }

    public String getGroupCode() {
        return groupCode;
    }

    public void setGroupCode(String groupCode) {
        this.groupCode = groupCode;
    }
}

