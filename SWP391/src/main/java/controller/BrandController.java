package controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Brand;
import model.User;
import service.BrandService;

@WebServlet("/admin/brands/*")
public class BrandController extends HttpServlet {
    private BrandService brandService;

    @Override
    public void init() throws ServletException {
        super.init();
        brandService = new BrandService();
    }

    /**
     * Check if user is authenticated and has admin/staff role
     * @param request HttpServletRequest
     * @param response HttpServletResponse
     * @return true if authorized, false otherwise
     */
    private boolean checkAuthorization(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        HttpSession session = request.getSession(false);
        
        // Check if user is logged in
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        
        User user = (User) session.getAttribute("user");
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        
        // Check role - allow ADMIN and STAFF
        String role = null;
        if (user.getRole() != null && user.getRole().getName() != null) {
            role = user.getRole().getName();
        } else {
            // Fallback: check session attribute
            role = (String) session.getAttribute("role");
        }
        
        if (role == null || (!"ADMIN".equalsIgnoreCase(role) && !"STAFF".equalsIgnoreCase(role))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied. Admin or Staff role required.");
            return false;
        }
        
        return true;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Check authorization first
        if (!checkAuthorization(request, response)) {
            return;
        }
        
        String path = request.getPathInfo();
        
        if (path == null || path.equals("/")) {
            listBrands(request, response);
        } else if (path.equals("/view")) {
            viewBrand(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Check authorization first
        if (!checkAuthorization(request, response)) {
            return;
        }
        
        String path = request.getPathInfo();
        String action = request.getParameter("action");

        if (path == null || path.equals("/")) {
            if ("create".equals(action)) {
                createBrand(request, response);
            } else if ("update".equals(action)) {
                updateBrand(request, response);
            } else if ("delete".equals(action)) {
                deleteBrand(request, response);
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            }
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // List all brands
    private void listBrands(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String keyword = request.getParameter("keyword");
            
            List<Brand> brands;
            if (keyword != null && !keyword.trim().isEmpty()) {
                // Search brands
                brands = brandService.searchBrands(keyword);
                request.setAttribute("searchKeyword", keyword);
            } else {
                // Get all brands
                brands = brandService.getAllBrands();
            }

            // Get product counts for each brand
            Map<Long, Integer> productCounts = new HashMap<>();
            for (Brand brand : brands) {
                try {
                    int productCount = brandService.getProductCount(brand.getId());
                    productCounts.put(brand.getId(), productCount);
                } catch (SQLException e) {
                    // Ignore errors, default to 0
                    productCounts.put(brand.getId(), 0);
                }
            }

            request.setAttribute("brands", brands);
            request.setAttribute("productCounts", productCounts);
            request.getRequestDispatcher("/views/admin/brand-management.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            // Generic error message - do not expose database errors
            request.setAttribute("error", "An error occurred while loading brands. Please try again.");
            request.getRequestDispatcher("/views/admin/brand-management.jsp").forward(request, response);
        }
    }

    // View single brand details
    private void viewBrand(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String brandIdParam = request.getParameter("id");
            if (brandIdParam == null) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            Long brandId = Long.parseLong(brandIdParam);
            Brand brand = brandService.getBrandById(brandId);

            if (brand == null) {
                request.setAttribute("error", "Brand not found");
                listBrands(request, response);
                return;
            }

            // Get product count
            int productCount = brandService.getProductCount(brandId);
            request.setAttribute("productCount", productCount);

            request.setAttribute("brand", brand);
            request.getRequestDispatcher("/views/admin/brand-details.jsp").forward(request, response);
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            // Generic error message
            request.setAttribute("error", "An error occurred while loading brand details. Please try again.");
            listBrands(request, response);
        }
    }

    // Create brand
    private void createBrand(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            Brand brand = new Brand();
            brand.setName(request.getParameter("name"));
            
            String description = request.getParameter("description");
            if (description != null && !description.trim().isEmpty()) {
                brand.setDescription(description.trim());
            }
            
            String logoUrl = request.getParameter("logoUrl");
            if (logoUrl != null && !logoUrl.trim().isEmpty()) {
                brand.setLogoUrl(logoUrl.trim());
            }

            Long brandId = brandService.createBrand(brand);
            
            HttpSession session = request.getSession();
            if (brandId != null) {
                session.setAttribute("success", "Brand has been created successfully.");
            } else {
                session.setAttribute("error", "Unable to create brand. Please try again.");
            }

            response.sendRedirect(request.getContextPath() + "/admin/brands");
        } catch (IllegalArgumentException e) {
            // User-friendly error message for validation errors
            e.printStackTrace();
            HttpSession session = request.getSession();
            session.setAttribute("error", e.getMessage());
            response.sendRedirect(request.getContextPath() + "/admin/brands");
        } catch (SQLException e) {
            // Generic error message for database errors
            e.printStackTrace();
            HttpSession session = request.getSession();
            session.setAttribute("error", "An error occurred while creating brand. Please try again.");
            response.sendRedirect(request.getContextPath() + "/admin/brands");
        }
    }

    // Update brand
    private void updateBrand(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String idParam = request.getParameter("id");
            if (idParam == null) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            Brand brand = new Brand();
            brand.setId(Long.parseLong(idParam));
            brand.setName(request.getParameter("name"));
            
            String description = request.getParameter("description");
            if (description != null && !description.trim().isEmpty()) {
                brand.setDescription(description.trim());
            } else {
                brand.setDescription(null);
            }
            
            String logoUrl = request.getParameter("logoUrl");
            if (logoUrl != null && !logoUrl.trim().isEmpty()) {
                brand.setLogoUrl(logoUrl.trim());
            } else {
                brand.setLogoUrl(null);
            }

            boolean success = brandService.updateBrand(brand);
            
            HttpSession session = request.getSession();
            if (success) {
                session.setAttribute("success", "Brand has been updated successfully.");
            } else {
                session.setAttribute("error", "Unable to update brand. Please try again.");
            }

            response.sendRedirect(request.getContextPath() + "/admin/brands");
        } catch (IllegalArgumentException e) {
            // User-friendly error message for validation errors
            e.printStackTrace();
            HttpSession session = request.getSession();
            session.setAttribute("error", e.getMessage());
            response.sendRedirect(request.getContextPath() + "/admin/brands");
        } catch (SQLException e) {
            // Generic error message for database errors
            e.printStackTrace();
            HttpSession session = request.getSession();
            session.setAttribute("error", "An error occurred while updating brand. Please try again.");
            response.sendRedirect(request.getContextPath() + "/admin/brands");
        }
    }

    // Delete brand
    private void deleteBrand(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String idParam = request.getParameter("id");
            if (idParam == null) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            Long brandId = Long.parseLong(idParam);
            boolean success = brandService.deleteBrand(brandId);
            
            HttpSession session = request.getSession();
            if (success) {
                session.setAttribute("success", "Brand has been deleted successfully.");
            } else {
                session.setAttribute("error", "Unable to delete brand. Please try again.");
            }

            response.sendRedirect(request.getContextPath() + "/admin/brands");
        } catch (IllegalArgumentException e) {
            // User-friendly error message for validation errors
            e.printStackTrace();
            HttpSession session = request.getSession();
            session.setAttribute("error", e.getMessage());
            response.sendRedirect(request.getContextPath() + "/admin/brands");
        } catch (SQLException e) {
            // Generic error message for database errors
            e.printStackTrace();
            HttpSession session = request.getSession();
            String errorMsg = "An error occurred while deleting brand.";
            // Check specific error message (if brand has products)
            if (e.getMessage() != null && e.getMessage().contains("products")) {
                errorMsg = "Cannot delete this brand because it has products associated with it.";
            }
            session.setAttribute("error", errorMsg);
            response.sendRedirect(request.getContextPath() + "/admin/brands");
        }
    }
}

