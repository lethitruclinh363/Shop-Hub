package model;

import java.util.List;

public class SpecGroup_1 {
    private String name;
    private List<SpecItem> items;

    public SpecGroup_1() {}
    public SpecGroup_1(String name, List<SpecItem> items) { this.name = name; this.items = items; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public List<SpecItem> getItems() { return items; }
    public void setItems(List<SpecItem> items) { this.items = items; }
}
