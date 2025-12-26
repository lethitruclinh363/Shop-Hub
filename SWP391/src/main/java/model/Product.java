  package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Product {
    private Long id;
    private String name;
    private Long categoryId;
    private Long brandId;
    private Long seriesId;
    private String shortDesc;
    private String description;
    private BigDecimal basePrice;
    private BigDecimal salePrice;
    private Integer quantity;
    private Integer status;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private String categoryName;
    private String thumbnailUrl;

    public Product() {
    }

    public Product(Long id, String name, Long categoryId, Long brandId, Long seriesId,
                   String shortDesc, String description, BigDecimal basePrice, BigDecimal salePrice,
                   Integer quantity, Integer status, Timestamp createdAt, Timestamp updatedAt) {
        this.id = id;
        this.name = name;
        this.categoryId = categoryId;
        this.brandId = brandId;
        this.seriesId = seriesId;
        this.shortDesc = shortDesc;
        this.description = description;
        this.basePrice = basePrice;
        this.salePrice = salePrice;
        this.quantity = quantity;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Long getBrandId() {
        return brandId;
    }
    
    public void setBrandId(Long brandId) {
        this.brandId = brandId;
    }

    public Long getSeriesId() {
        return seriesId;
    }

    public void setSeriesId(Long seriesId) {
        this.seriesId = seriesId;
    }

    public String getShortDesc() {
        return shortDesc;
    }

    public void setShortDesc(String shortDesc) {
        this.shortDesc = shortDesc;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    public BigDecimal getSalePrice() {
        return salePrice;
    }

    public void setSalePrice(BigDecimal salePrice) {
        this.salePrice = salePrice;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }

    /**
     * Get display price for showing to customers
     * Logic: Returns salePrice if it exists and is valid (> 0), otherwise returns basePrice
     * Used in JSP: ${p.displayPrice}
     * 
     * @return BigDecimal - The price to display (salePrice if on sale, otherwise basePrice)
     */
    public BigDecimal getDisplayPrice() {
        // If sale price exists and is greater than 0, use it
        if (salePrice != null && salePrice.compareTo(BigDecimal.ZERO) > 0) {
            return salePrice;
        }
        // Otherwise, use base price (default to ZERO if basePrice is null)
        if (basePrice != null && basePrice.compareTo(BigDecimal.ZERO) >= 0) {
            return basePrice;
        }
        // Fallback to zero if both are null or invalid
        return BigDecimal.ZERO;
    }
}
