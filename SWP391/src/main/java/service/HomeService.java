package service;

import dao.ProductDAO;
import dao.CategoryDAO;
import dao.BrandDAO;
import dao.ProductSeriesDAO;
import jakarta.servlet.http.HttpServletRequest;
import model.Brand;
import model.Category;
import model.Product;
import model.ProductSeries;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HomeService {
    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final BrandDAO brandDAO = new BrandDAO();
    private final ProductSeriesDAO seriesDAO = new ProductSeriesDAO();

    public void fillHomeData(HttpServletRequest request) throws SQLException {
        String keyword = request.getParameter("q");
        String cateRaw = request.getParameter("categoryId");
        String brandRaw = request.getParameter("brandId");
        String seriesRaw = request.getParameter("seriesId");
        String pageRaw = request.getParameter("page");
        String sort = request.getParameter("sort");
        String attrCode = request.getParameter("attrCode");
        String attrValue = request.getParameter("attrValue");
        String minPriceRaw = request.getParameter("minPrice");
        String maxPriceRaw = request.getParameter("maxPrice");

        List<Product> products = new ArrayList<>();
        List<Category> categories = null;
        Map<Long, List<Brand>> categoryBrands = new HashMap<>();
        List<ProductSeries> seriesList = null;

        int page = 1;
        int pageSize = 20;
        int totalProducts = 0;
        int totalPages = 0;

        categories = categoryDAO.findAll();
        if (categories != null) {
            for (Category c : categories) {
                List<Long> idsForCat = categoryDAO.getCategoryAndChildrenIds(c.getId());
                List<Brand> brands = brandDAO.findByCategoryIds(idsForCat);
                if (brands != null && !brands.isEmpty()) {
                    categoryBrands.put(c.getId(), brands);
                }
            }
        }

        List<Long> categoryIds = new ArrayList<>();
        if (cateRaw != null && !cateRaw.isEmpty()) {
            try {
                Long catId = Long.parseLong(cateRaw);
                categoryIds = categoryDAO.getCategoryAndChildrenIds(catId);
                if (categoryIds == null) {
                    categoryIds = new ArrayList<>();
                    categoryIds.add(catId);
                }
            } catch (NumberFormatException e) {
            } catch (SQLException e) {
                try {
                    categoryIds = new ArrayList<>();
                    categoryIds.add(Long.parseLong(cateRaw));
                } catch (NumberFormatException ignored) {}
            }
        }

        Long brandId = null;
        if (brandRaw != null && !brandRaw.isEmpty()) {
            try {
                brandId = Long.parseLong(brandRaw);
            } catch (NumberFormatException e) {
            }
        }

        Long seriesId = null;
        if (seriesRaw != null && !seriesRaw.isEmpty()) {
            try {
                seriesId = Long.parseLong(seriesRaw);
            } catch (NumberFormatException e) {
            }
        }

        if (cateRaw != null && !cateRaw.isEmpty()) {
            try {
                Long cid = Long.parseLong(cateRaw);
                Category currentCategory = categoryDAO.findById(cid);
                request.setAttribute("currentCategory", currentCategory);
            } catch (Exception ignored) {}
        }
        if (brandId != null) {
            try {
                Brand currentBrand = brandDAO.findById(brandId);
                request.setAttribute("currentBrand", currentBrand);
            } catch (Exception ignored) {}
        }
        if (seriesId != null) {
            try {
                ProductSeries currentSeries = seriesDAO.findById(seriesId);
                request.setAttribute("currentSeries", currentSeries);
            } catch (Exception ignored) {}
        }

        if (pageRaw != null && !pageRaw.isEmpty()) {
            try {
                page = Integer.parseInt(pageRaw);
                if (page < 1) page = 1;
            } catch (NumberFormatException e) {
                page = 1;
            }
        }

        java.math.BigDecimal minPrice = null, maxPrice = null;
        String minSan = minPriceRaw != null ? minPriceRaw.replaceAll("[^0-9]", "") : null;
        String maxSan = maxPriceRaw != null ? maxPriceRaw.replaceAll("[^0-9]", "") : null;
        try {
            if (minSan != null && !minSan.isEmpty()) minPrice = new java.math.BigDecimal(minSan);
            if (maxSan != null && !maxSan.isEmpty()) maxPrice = new java.math.BigDecimal(maxSan);
        } catch (Exception ignored) {}
        if (minPrice != null && minPrice.compareTo(java.math.BigDecimal.ZERO) < 0) {
            minPrice = java.math.BigDecimal.ZERO;
            minPriceRaw = "0";
        }
        if (maxPrice != null && maxPrice.compareTo(java.math.BigDecimal.ZERO) < 0) {
            maxPrice = null;
            maxPriceRaw = null;
        }
        boolean isSmartphones = (cateRaw != null && !cateRaw.isEmpty() && "2".equals(cateRaw));
        boolean isElectronics = (cateRaw != null && !cateRaw.isEmpty() && "1".equals(cateRaw));
        boolean isLaptops = (cateRaw != null && !cateRaw.isEmpty() && "3".equals(cateRaw));
        boolean isAccessories = (cateRaw != null && !cateRaw.isEmpty() && "4".equals(cateRaw));
        if (isSmartphones) {
            java.math.BigDecimal MIN_BOUND = new java.math.BigDecimal("6790000");
            java.math.BigDecimal MAX_BOUND = new java.math.BigDecimal("18599000");
            if (minPrice == null) { minPrice = MIN_BOUND; minPriceRaw = MIN_BOUND.toString(); }
            if (maxPrice == null) { maxPrice = MAX_BOUND; maxPriceRaw = MAX_BOUND.toString(); }
            if (minPrice.compareTo(MIN_BOUND) < 0) { minPrice = MIN_BOUND; minPriceRaw = MIN_BOUND.toString(); }
            if (maxPrice.compareTo(MAX_BOUND) > 0) { maxPrice = MAX_BOUND; maxPriceRaw = MAX_BOUND.toString(); }
            if (minPrice.compareTo(maxPrice) > 0) {
                minPrice = MIN_BOUND; maxPrice = MAX_BOUND;
                minPriceRaw = MIN_BOUND.toString(); maxPriceRaw = MAX_BOUND.toString();
            }
        } else if (isElectronics) {
            java.math.BigDecimal MIN_BOUND = new java.math.BigDecimal("5490000");
            java.math.BigDecimal MAX_BOUND = new java.math.BigDecimal("18990000");
            if (minPrice == null) { minPrice = MIN_BOUND; minPriceRaw = MIN_BOUND.toString(); }
            if (maxPrice == null) { maxPrice = MAX_BOUND; maxPriceRaw = MAX_BOUND.toString(); }
            if (minPrice.compareTo(MIN_BOUND) < 0) { minPrice = MIN_BOUND; minPriceRaw = MIN_BOUND.toString(); }
            if (maxPrice.compareTo(MAX_BOUND) > 0) { maxPrice = MAX_BOUND; maxPriceRaw = MAX_BOUND.toString(); }
            if (minPrice.compareTo(maxPrice) > 0) {
                minPrice = MIN_BOUND; maxPrice = MAX_BOUND;
                minPriceRaw = MIN_BOUND.toString(); maxPriceRaw = MAX_BOUND.toString();
            }
        } else if (isLaptops) {
            java.math.BigDecimal MIN_BOUND = new java.math.BigDecimal("16490000");
            java.math.BigDecimal MAX_BOUND = new java.math.BigDecimal("46990000");
            if (minPrice == null) { minPrice = MIN_BOUND; minPriceRaw = MIN_BOUND.toString(); }
            if (maxPrice == null) { maxPrice = MAX_BOUND; maxPriceRaw = MAX_BOUND.toString(); }
            if (minPrice.compareTo(MIN_BOUND) < 0) { minPrice = MIN_BOUND; minPriceRaw = MIN_BOUND.toString(); }
            if (maxPrice.compareTo(MAX_BOUND) > 0) { maxPrice = MAX_BOUND; maxPriceRaw = MAX_BOUND.toString(); }
            if (minPrice.compareTo(maxPrice) > 0) {
                minPrice = MIN_BOUND; maxPrice = MAX_BOUND;
                minPriceRaw = MIN_BOUND.toString(); maxPriceRaw = MAX_BOUND.toString();
            }
        } else if (isAccessories) {
            java.math.BigDecimal MIN_BOUND = new java.math.BigDecimal("99000");
            java.math.BigDecimal MAX_BOUND = new java.math.BigDecimal("4490000");
            if (minPrice == null) { minPrice = MIN_BOUND; minPriceRaw = MIN_BOUND.toString(); }
            if (maxPrice == null) { maxPrice = MAX_BOUND; maxPriceRaw = MAX_BOUND.toString(); }
            if (minPrice.compareTo(MIN_BOUND) < 0) { minPrice = MIN_BOUND; minPriceRaw = MIN_BOUND.toString(); }
            if (maxPrice.compareTo(MAX_BOUND) > 0) { maxPrice = MAX_BOUND; maxPriceRaw = MAX_BOUND.toString(); }
            if (minPrice.compareTo(maxPrice) > 0) {
                minPrice = MIN_BOUND; maxPrice = MAX_BOUND;
                minPriceRaw = MIN_BOUND.toString(); maxPriceRaw = MAX_BOUND.toString();
            }
        } else {
            if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
                java.math.BigDecimal t = minPrice; minPrice = maxPrice; maxPrice = t;
                minPriceRaw = minPrice.toString(); maxPriceRaw = maxPrice.toString();
            }
        }

        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        if (hasKeyword) {
            totalProducts = productDAO.countSearchLoose(keyword, categoryIds, brandId, seriesId);
        } else {
            totalProducts = productDAO.countSearch(keyword, categoryIds, brandId, seriesId);
        }
        totalPages = (int) Math.ceil((double) Math.max(totalProducts, 0) / pageSize);
        if (totalPages <= 0) {
            totalPages = 1;
        }
        if (page > totalPages) {
            page = totalPages;
        }
        if (hasKeyword) {
            products = productDAO.searchLoose(keyword, categoryIds, brandId, seriesId, minPrice, maxPrice, sort, page, pageSize);
        } else {
            products = productDAO.search(keyword, categoryIds, brandId, seriesId, minPrice, maxPrice, attrCode, attrValue, sort, page, pageSize);
        } 

        if (brandId != null) {
            if (cateRaw != null && !cateRaw.isEmpty()) {
                try {
                    Long cid = Long.parseLong(cateRaw);
                    seriesList = seriesDAO.findByBrandIdAndCategoryId(brandId, cid);
                } catch (NumberFormatException | SQLException e) {
                }
            } else {
                seriesList = seriesDAO.findAllByBrandId(brandId);
            }
        }

        if (categoryIds != null && !categoryIds.isEmpty()) {
            List<Brand> brandsForCategory = brandDAO.findByCategoryIds(categoryIds);
            request.setAttribute("brandsForCategory", brandsForCategory);

            java.util.Map<String, java.util.List<String>> facets = productDAO.getFacetValues(categoryIds, brandId);
            request.setAttribute("facets", facets);

            java.util.Map<String, String> facetNames = productDAO.getFacetDisplayNames(categoryIds);
            request.setAttribute("facetNames", facetNames);

            java.math.BigDecimal[] range = productDAO.getPriceRange(categoryIds, brandId, seriesId, keyword);
            request.setAttribute("priceMin", range[0]);
            request.setAttribute("priceMax", range[1]);

            List<Product> relatedProducts = productDAO.getTopByCategoryIds(categoryIds, 24);
            request.setAttribute("relatedProducts", relatedProducts);
        }

        request.setAttribute("latestProducts", products);
        request.setAttribute("categories", categories);
        request.setAttribute("categoryBrands", categoryBrands);
        request.setAttribute("seriesList", seriesList);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalProducts", totalProducts);
        request.setAttribute("currentKeyword", keyword);
        request.setAttribute("currentCategoryId", cateRaw);
        request.setAttribute("currentBrandId", brandRaw);
        request.setAttribute("currentSeriesId", seriesRaw);
        request.setAttribute("currentSort", sort);
        request.setAttribute("currentAttrCode", attrCode);
        request.setAttribute("currentAttrValue", attrValue);
        request.setAttribute("currentMinPrice", minPriceRaw);
        request.setAttribute("currentMaxPrice", maxPriceRaw);
    }
}
