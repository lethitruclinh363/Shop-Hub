package controller;

import dao.ProductDAO;
import dao.CategoryDAO;
import dao.BrandDAO;
import dao.ProductSeriesDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Product;
import model.Category;
import model.Brand;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/products")
public class ProductController extends HttpServlet {

    private ProductDAO productDAO = new ProductDAO();
    private CategoryDAO categoryDAO = new CategoryDAO();
    private BrandDAO brandDAO = new BrandDAO();
    private ProductSeriesDAO seriesDAO = new ProductSeriesDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // --- đọc param ---
        String q = request.getParameter("q");

        String catParam = request.getParameter("categoryId");
        String brandParam = request.getParameter("brandId");
        String seriesParam = request.getParameter("seriesId");
        String sort = request.getParameter("sort");
        String pageParam = request.getParameter("page");
        String minPriceRaw = request.getParameter("minPrice");
        String maxPriceRaw = request.getParameter("maxPrice");
        String attrCode = request.getParameter("attrCode");
        String attrValue = request.getParameter("attrValue");

        Long categoryId = null;
        Long brandId = null;
        Long seriesId = null;
        int page = 1;
        int pageSize = 20;
        java.math.BigDecimal minPrice = null;
        java.math.BigDecimal maxPrice = null;

        try {
            if (catParam != null && !catParam.isEmpty()) {
                categoryId = Long.parseLong(catParam);
            }
        } catch (NumberFormatException ignored) {}

        try {
            if (brandParam != null && !brandParam.isEmpty()) {
                brandId = Long.parseLong(brandParam);
            }
        } catch (NumberFormatException ignored) {}

        try {
            if (seriesParam != null && !seriesParam.isEmpty()) {
                seriesId = Long.parseLong(seriesParam);
            }
        } catch (NumberFormatException ignored) {}

        try {
            if (pageParam != null && !pageParam.isEmpty()) {
                page = Integer.parseInt(pageParam);
                if (page <= 0) page = 1;
            }
        } catch (NumberFormatException ignored) {}

        String minSan = minPriceRaw != null ? minPriceRaw.replaceAll("[^0-9]", "") : null;
        String maxSan = maxPriceRaw != null ? maxPriceRaw.replaceAll("[^0-9]", "") : null;
        try {
            if (minSan != null && !minSan.isEmpty()) {
                minPrice = new java.math.BigDecimal(minSan);
            }
        } catch (Exception ignored) {}
        try {
            if (maxSan != null && !maxSan.isEmpty()) {
                maxPrice = new java.math.BigDecimal(maxSan);
            }
        } catch (Exception ignored) {}
        if (minPrice != null && minPrice.compareTo(java.math.BigDecimal.ZERO) < 0) {
            minPrice = java.math.BigDecimal.ZERO;
            minPriceRaw = "0";
        }
        if (maxPrice != null && maxPrice.compareTo(java.math.BigDecimal.ZERO) < 0) {
            maxPrice = null;
            maxPriceRaw = null;
        }

        // lấy list id category (cả con) nếu có categoryId
        List<Long> categoryIds = null;
        if (categoryId != null) {
            categoryIds = new java.util.ArrayList<>();
            categoryIds.add(categoryId);
        }

        boolean isSmartphones = (categoryId != null && categoryId == 2L);
        boolean isElectronics = (categoryId != null && categoryId == 1L);
        boolean isLaptops = (categoryId != null && categoryId == 3L);
        boolean isAccessories = (categoryId != null && categoryId == 4L);
        if (isSmartphones) {
            java.math.BigDecimal MIN_BOUND = new java.math.BigDecimal("6790000");
            java.math.BigDecimal MAX_BOUND = new java.math.BigDecimal("18599000");
            if (minPrice == null) {
                minPrice = MIN_BOUND;
                minPriceRaw = MIN_BOUND.toString();
            }
            if (maxPrice == null) {
                maxPrice = MAX_BOUND;
                maxPriceRaw = MAX_BOUND.toString();
            }
            if (minPrice.compareTo(MIN_BOUND) < 0) {
                minPrice = MIN_BOUND;
                minPriceRaw = MIN_BOUND.toString();
            }
            if (maxPrice.compareTo(MAX_BOUND) > 0) {
                maxPrice = MAX_BOUND;
                maxPriceRaw = MAX_BOUND.toString();
            }
            if (minPrice.compareTo(maxPrice) > 0) {
                minPrice = MIN_BOUND;
                maxPrice = MAX_BOUND;
                minPriceRaw = MIN_BOUND.toString();
                maxPriceRaw = MAX_BOUND.toString();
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
                java.math.BigDecimal tmp = minPrice;
                minPrice = maxPrice;
                maxPrice = tmp;
                minPriceRaw = minPrice.toString();
                maxPriceRaw = maxPrice.toString();
            }
        }

        try {
            boolean hasKeyword = q != null && !q.trim().isEmpty();
            int totalProducts = hasKeyword
                    ? productDAO.countSearchLooseAll(q, categoryIds, brandId, seriesId)
                    : productDAO.countSearchAll(q, categoryIds, brandId, seriesId);
            int totalPages = (int) Math.ceil((double) Math.max(totalProducts, 0) / pageSize);
            if (totalPages <= 0) {
                totalPages = 1;
            }
            if (page > totalPages) {
                page = totalPages;
            }

            // danh sách sp trang hiện tại
            List<Product> products = hasKeyword
                    ? productDAO.searchLooseAll(q, categoryIds, brandId, seriesId, minPrice, maxPrice, sort, page, pageSize)
                    : productDAO.searchAllAdvanced(q, categoryIds, brandId, seriesId, minPrice, maxPrice, attrCode, attrValue, sort, page, pageSize);

            // danh sách category cho header/quick links + mega menu
            List<Category> categories = categoryDAO.findAll();
            List<Brand> brands = brandDAO.findAll();

            if (categories != null) {
                java.util.Map<Long, List<Brand>> categoryBrands = new java.util.HashMap<>();
                for (Category cat : categories) {
                    List<Long> idsForCat = categoryDAO.getCategoryAndChildrenIds(cat.getId());
                    List<Brand> brandsInCat = brandDAO.findByCategoryIds(idsForCat);
                    if (brandsInCat != null && !brandsInCat.isEmpty()) {
                        categoryBrands.put(cat.getId(), brandsInCat);
                    }
                }
                request.setAttribute("categoryBrands", categoryBrands);
            }

            if (categoryIds != null && !categoryIds.isEmpty()) {
                List<Brand> brandsForCategory = brandDAO.findByCategoryIds(categoryIds);
                request.setAttribute("brandsForCategory", brandsForCategory);

                java.util.Map<String, java.util.List<String>> facets = productDAO.getFacetValues(categoryIds, brandId);
                request.setAttribute("facets", facets);

                java.util.Map<String, String> facetNames = productDAO.getFacetDisplayNames(categoryIds);
                request.setAttribute("facetNames", facetNames);

                java.math.BigDecimal[] range = productDAO.getPriceRangeAll(categoryIds, brandId, seriesId, q);
                request.setAttribute("priceMin", range[0]);
                request.setAttribute("priceMax", range[1]);
            }

            if (brandId != null) {
                List<model.ProductSeries> seriesList = null;
                if (categoryId != null) {
                    try {
                        seriesList = seriesDAO.findByBrandIdAndCategoryId(brandId, categoryId);
                    } catch (SQLException ignored) {}
                } else {
                    try {
                        seriesList = seriesDAO.findAllByBrandId(brandId);
                    } catch (SQLException ignored) {}
                }
                request.setAttribute("seriesList", seriesList);
                try {
                    model.Brand currentBrand = brandDAO.findById(brandId);
                    request.setAttribute("currentBrand", currentBrand);
                } catch (SQLException ignored) {}
            }

            if (categoryId != null) {
                Category currentCategory = categoryDAO.findById(categoryId);
                request.setAttribute("currentCategory", currentCategory);
                Category root = currentCategory;
                while (root != null && root.getParentId() != null) {
                    Category parent = categoryDAO.findById(root.getParentId());
                    if (parent == null) break;
                    root = parent;
                }
                request.setAttribute("rootCategory", root);
            }
            if (seriesId != null) {
                try {
                    model.ProductSeries currentSeries = seriesDAO.findById(seriesId);
                    request.setAttribute("currentSeries", currentSeries);
                } catch (SQLException ignored) {}
            }

            request.setAttribute("products", products);
            request.setAttribute("categories", categories);
            request.setAttribute("brands", brands);

            request.setAttribute("currentPage", page);
            request.setAttribute("totalPage", totalPages);
            request.setAttribute("totalProducts", totalProducts);

            // để giữ lại giá trị filter trên form
            request.setAttribute("keyword", q);
            request.setAttribute("selectedCateId", categoryId);
            request.setAttribute("selectedBrandId", brandId);
            request.setAttribute("selectedSeriesId", seriesId);
            request.setAttribute("sort", sort);
            request.setAttribute("currentMinPrice", minPriceRaw);
            request.setAttribute("currentMaxPrice", maxPriceRaw);
            request.setAttribute("currentAttrCode", attrCode);
            request.setAttribute("currentAttrValue", attrValue);

        } catch (SQLException e) {
            e.printStackTrace();
        }

        request.getRequestDispatcher("/views/product-list.jsp").forward(request, response);
    }
}
