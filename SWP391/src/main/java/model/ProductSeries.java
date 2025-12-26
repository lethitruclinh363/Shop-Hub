package model;

import java.sql.Timestamp;

public class ProductSeries {
    private Long id;
    private Long brandId;
    private String name;
    private String description;
    private Timestamp createdAt;

    public ProductSeries() {
    }

    public ProductSeries(Long id, Long brandId, String name, String description, Timestamp createdAt) {
        this.id = id;
        this.brandId = brandId;
        this.name = name;
        this.description = description;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBrandId() {
        return brandId;
    }

    public void setBrandId(Long brandId) {
        this.brandId = brandId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    
}
