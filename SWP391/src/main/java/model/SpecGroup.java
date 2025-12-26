package model;

import java.util.ArrayList;
import java.util.List;

public class SpecGroup {
    private String code;
    private String name;
    private List<SpecField> fields = new ArrayList<>();

    public SpecGroup() {
    }

    
    public SpecGroup(String code, String name) {
        this.code = code;
        this.name = name;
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

    public List<SpecField> getFields() {
        return fields;
    }

    public void setFields(List<SpecField> fields) {
        this.fields = fields;
    }

    public void addField(SpecField field) {
        this.fields.add(field);
    }
}

