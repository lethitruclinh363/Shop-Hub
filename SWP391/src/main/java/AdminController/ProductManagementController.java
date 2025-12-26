package AdminController;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import dao.BrandDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Brand;
import model.Category;
import model.Product;
import model.User;
import service.CategoryService;
import service.ProductService;
import utils.AuthUtil;

@WebServlet(name = "ProductManagementController", urlPatterns = {
        "/admin/products",
        "/admin/products/create",
        "/admin/products/edit",
        "/admin/products/view"
})
@MultipartConfig(fileSizeThreshold = 1024 * 1024,
        maxFileSize = 5 * 1024 * 1024,
        maxRequestSize = 20 * 1024 * 1024)
public class ProductManagementController extends HttpServlet {
    private final ProductService productService = new ProductService();
    private final CategoryService categoryService = new CategoryService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Kiểm tra phân quyền - chỉ ADMIN và STAFF được truy cập
        User user = AuthUtil.checkAdminOrStaff(request, response);
        if (user == null) {
            return;
        }
        
        String servletPath = request.getServletPath();
        String action = request.getParameter("action");

         if ("/admin/products/view".equals(servletPath) || "view".equalsIgnoreCase(action)) {
            Long productId = ProductService.parseLongOrNull(request.getParameter("id"));
            if (productId == null) {
                response.sendRedirect(request.getContextPath() + "/admin/products");
                return;
            }
            Optional<Product> productOpt = productService.findById(productId);
            if (productOpt.isPresent()) {
                loadDetail(request, response, productOpt.get());
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/products");
            }
            return;
        }
         
        if ("/admin/products/create".equals(servletPath) || "create".equalsIgnoreCase(action)) {
            Long categoryId = ProductService.parseLongOrNull(request.getParameter("categoryId"));
            if (categoryId == null) {
                response.sendRedirect(request.getContextPath() + "/admin/products");
                return;
            }
            loadForm(request, response, null, categoryId);
            return;
        }

        if ("/admin/products/edit".equals(servletPath) || "edit".equalsIgnoreCase(action)) {
            Long productId = ProductService.parseLongOrNull(request.getParameter("id"));
            if (productId == null) {
                response.sendRedirect(request.getContextPath() + "/admin/products");
                return;
            }
            Optional<Product> productOpt = productService.findById(productId);
            if (productOpt.isPresent()) {
                loadForm(request, response, productOpt.get(), null);
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/products");
            }
            return;
        }

        String keyword = request.getParameter("keyword");
        Long categoryId = ProductService.parseLongOrNull(request.getParameter("categoryId"));
        Integer status = ProductService.parseIntOrNull(request.getParameter("status"));
        List<Product> products = productService.search(keyword, categoryId, status);
        request.setAttribute("products", products);
        request.setAttribute("keyword", keyword);
        request.setAttribute("categoryId", categoryId);
        request.setAttribute("status", status);
        request.setAttribute("categories", categoryService.getAvailableCategories());

        Object flash = request.getSession().getAttribute("flashMessage");
        if (flash != null) {
            request.setAttribute("flashMessage", flash);
            request.getSession().removeAttribute("flashMessage");
        }

        request.getRequestDispatcher("/views/admin/product-list.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Kiểm tra phân quyền - chỉ ADMIN và STAFF được truy cập
        User user = AuthUtil.checkAdminOrStaff(request, response);
        if (user == null) {
            return;
        }
        
        String action = request.getParameter("action");
        if ("create".equalsIgnoreCase(action)) {
            handleCreate(request, response);
            return;
        }
        if ("update".equalsIgnoreCase(action)) {
            handleUpdate(request, response);
            return;
        }
       
        if ("toggleAvailability".equalsIgnoreCase(action)) {
            Long id = ProductService.parseLongOrNull(request.getParameter("id"));
            if (id != null) {
                Optional<Product> productOpt = productService.findById(id);
                if (productOpt.isPresent()) {
                    Product product = productOpt.get();
                    int oldStatus = product.getStatus();
                    productService.toggleAvailability(id);
                    String newStatus = (oldStatus == 1) ? "Inactive" : "Active";
                    request.getSession().setAttribute("flashMessage", "Product availability toggled to " + newStatus + " (ID: #" + id + ")");
                } else {
                    request.getSession().setAttribute("flashMessage", "Product not found (ID: #" + id + ")");
                }
            }
            response.sendRedirect(request.getContextPath() + "/admin/products");
            return;
        }

        response.sendRedirect(request.getContextPath() + "/admin/products");
    }

    private void loadForm(HttpServletRequest request, HttpServletResponse response, Product product, Long categoryIdFromRequest) throws ServletException, IOException {
        // Lấy dữ liệu form từ Service
        Map<String, Object> formData = productService.getFormData(product, categoryIdFromRequest);
        
        // Lấy categories
        List<Category> categories = categoryService.getAvailableCategories();
        
        // Lấy brands
        List<Brand> brands = new java.util.ArrayList<>();
        try {
            BrandDAO brandDAO = new BrandDAO();
            brands = brandDAO.findAll();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        // Set attributes cho JSP
        request.setAttribute("product", formData.get("product"));
        request.setAttribute("categories", categories);
        request.setAttribute("brands", brands); // Added: brands list
        request.setAttribute("selectedCategoryId", formData.get("selectedCategoryId"));
        request.setAttribute("specGroups", formData.get("specGroups"));
        request.setAttribute("specValues", formData.get("specValues"));
        request.setAttribute("images", formData.get("images"));
        
        request.getRequestDispatcher("/views/admin/product-form.jsp").forward(request, response);
    }

    private void handleCreate(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        try {
            long newId = productService.createProductFromRequest(request);
            request.getSession().setAttribute("flashMessage", "Product created successfully (ID: " + newId + ")");
            response.sendRedirect(request.getContextPath() + "/admin/products");
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Cannot create product: " + e.getMessage());
            loadForm(request, response, null, null);
        }
    }

    private void handleUpdate(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        try {
            Long productId = ProductService.parseLongOrNull(request.getParameter("id"));
            if (productId == null) {
                response.sendRedirect(request.getContextPath() + "/admin/products");
                return;
            }

            productService.updateProductFromRequest(request, productId);
            
            request.getSession().setAttribute("flashMessage", "Product updated #" + productId);
            response.sendRedirect(request.getContextPath() + "/admin/products");
        } catch (IllegalArgumentException e) {
            response.sendRedirect(request.getContextPath() + "/admin/products");
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Cannot update product: " + e.getMessage());
            Long productId = ProductService.parseLongOrNull(request.getParameter("id"));
            Product existing = productId != null ? productService.findById(productId).orElse(null) : null;
            loadForm(request, response, existing, null);
        }
    }
    
     private void loadDetail(HttpServletRequest request, HttpServletResponse response, Product product) throws ServletException, IOException {
        Map<String, Object> formData = productService.getFormData(product, product.getCategoryId());

        List<Category> categories = categoryService.getAvailableCategories();

        List<Brand> brands = new java.util.ArrayList<>();
        try {
            BrandDAO brandDAO = new BrandDAO();
            brands = brandDAO.findAll();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        request.setAttribute("viewOnly", true);
        request.setAttribute("product", formData.get("product"));
        request.setAttribute("categories", categories);
        request.setAttribute("brands", brands);
        request.setAttribute("selectedCategoryId", formData.get("selectedCategoryId"));
        request.setAttribute("specGroups", formData.get("specGroups"));
        request.setAttribute("specValues", formData.get("specValues"));
        request.setAttribute("images", formData.get("images"));

        request.getRequestDispatcher("/views/admin/product-detail.jsp").forward(request, response);
    }

}

