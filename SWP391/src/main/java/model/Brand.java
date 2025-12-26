package model;

import java.sql.Timestamp;

public class Brand {

    private Long id;
    private String name;
    private String description;
    private String logoUrl;
    private Timestamp createdAt;

    // ===== GETTER & SETTER =====

    public Long getId() {
        return id;
    }

    public void setId(Long id) {           // BrandDAO gọi b.setId(rs.getLong("id"))
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {     // BrandDAO gọi b.setName(...)
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
