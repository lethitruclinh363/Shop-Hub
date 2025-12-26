package service;

import java.sql.SQLException;
import java.util.List;

import dao.BrandDAO;
import model.Brand;

public class BrandService {
    private final BrandDAO brandDAO;

    public BrandService() {
        this.brandDAO = new BrandDAO();
    }

    /**
     * Get all brands
     */
    public List<Brand> getAllBrands() throws SQLException {
        return brandDAO.findAll();
    }

    /**
     * Get brand by ID
     */
    public Brand getBrandById(Long id) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("Brand ID cannot be null");
        }
        return brandDAO.findById(id);
    }

    /**
     * Create a new brand
     */
    public Long createBrand(Brand brand) throws SQLException {
        if (brand == null) {
            throw new IllegalArgumentException("Brand cannot be null");
        }
        if (brand.getName() == null || brand.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Brand name cannot be empty");
        }

        // Check if name already exists
        if (brandDAO.brandNameExists(brand.getName(), null)) {
            throw new IllegalArgumentException("Brand name already exists");
        }

        return brandDAO.createBrand(brand);
    }

    /**
     * Update brand
     */
    public boolean updateBrand(Brand brand) throws SQLException {
        if (brand == null) {
            throw new IllegalArgumentException("Brand cannot be null");
        }
        if (brand.getId() == null) {
            throw new IllegalArgumentException("Brand ID cannot be null");
        }
        if (brand.getName() == null || brand.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Brand name cannot be empty");
        }

        // Check if brand exists
        Brand existing = brandDAO.findById(brand.getId());
        if (existing == null) {
            throw new IllegalArgumentException("Brand not found");
        }

        // Check if name already exists (excluding current brand)
        if (brandDAO.brandNameExists(brand.getName(), brand.getId())) {
            throw new IllegalArgumentException("Brand name already exists");
        }

        return brandDAO.update(brand);
    }

    /**
     * Delete brand
     */
    public boolean deleteBrand(Long id) throws SQLException {
        if (id == null) {
            throw new IllegalArgumentException("Brand ID cannot be null");
        }

        Brand brand = brandDAO.findById(id);
        if (brand == null) {
            throw new IllegalArgumentException("Brand not found");
        }

        // Check if brand has products
        if (brandDAO.hasProducts(id)) {
            throw new IllegalArgumentException("Cannot delete brand because it has products associated with it");
        }

        return brandDAO.delete(id);
    }

    /**
     * Search brands by name
     */
    public List<Brand> searchBrands(String keyword) throws SQLException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllBrands();
        }
        return brandDAO.search(keyword.trim());
    }

    /**
     * Check if brand name exists
     */
    public boolean brandNameExists(String name, Long excludeId) throws SQLException {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        return brandDAO.brandNameExists(name, excludeId);
    }

    /**
     * Check if brand has products
     */
    public boolean hasProducts(Long brandId) throws SQLException {
        if (brandId == null) {
            return false;
        }
        return brandDAO.hasProducts(brandId);
    }

    /**
     * Get product count for a brand
     */
    public int getProductCount(Long brandId) throws SQLException {
        if (brandId == null) {
            return 0;
        }
        return brandDAO.getProductCount(brandId);
    }
}

