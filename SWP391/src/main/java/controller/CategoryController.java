package controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Category;
import model.SpecTemplateAttribute;
import model.User;
import service.CategoryService;
import service.SpecTemplateAttributeService;



@WebServlet("/admin/categories/*")
public class CategoryController extends HttpServlet {
    private CategoryService categoryService;
    private SpecTemplateAttributeService specTemplateService;

    @Override
    public void init() throws ServletException {
        super.init();
        categoryService = new CategoryService();
        specTemplateService = new SpecTemplateAttributeService();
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
        // ✅ Check authorization first
        if (!checkAuthorization(request, response)) {
            return;
        }
        
        String path = request.getPathInfo();
        
        if (path == null || path.equals("/")) {
            listCategories(request, response);
        } else if (path.equals("/view")) {
            viewCategory(request, response);
        } else if (path.equals("/search")) {
            searchCategories(request, response);
        } else if (path.equals("/specs")) {
            manageSpecTemplates(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // ✅ Check authorization first
        if (!checkAuthorization(request, response)) {
            return;
        }
        
        String path = request.getPathInfo();
        String action = request.getParameter("action");

        if (path == null || path.equals("/")) {
            if ("create".equals(action)) {
                createCategory(request, response);
            } else if ("update".equals(action)) {
                updateCategory(request, response);
            } else if ("delete".equals(action)) {
                deleteCategory(request, response);
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            }
        } else if (path.equals("/specs")) {
            // Handle spec template actions
            String specAction = request.getParameter("specAction");
            if ("create".equals(specAction)) {
                createSpecTemplate(request, response);
            } else if ("update".equals(specAction)) {
                updateSpecTemplate(request, response);
            } else if ("delete".equals(specAction)) {
                deleteSpecTemplate(request, response);
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            }
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // List all categories
    private void listCategories(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String statusParam = request.getParameter("status");
            String parentParam = request.getParameter("parent");
            
            List<Category> categories;
            List<Category> rootCategories = categoryService.getRootCategories();
            
            if (parentParam != null && !parentParam.isEmpty()) {
                // Get children of specific parent
                Long parentId = Long.parseLong(parentParam);
                categories = categoryService.getChildrenByParentId(parentId);
                request.setAttribute("parentCategory", categoryService.getCategoryById(parentId));
            } else if (statusParam != null && !statusParam.isEmpty()) {
                // Filter by status
                categories = categoryService.getCategoriesByStatus(Integer.parseInt(statusParam));
            } else {
                // Get all categories
                categories = categoryService.getAllCategories();
            }

            // Generate category codes for display
            for (Category cat : categories) {
                try {
                    String code = categoryService.getCategoryCode(cat);
                    // Store code in a way that JSP can access - we'll use a map or add to request
                } catch (SQLException e) {
                    // Ignore code generation errors
                }
            }

            request.setAttribute("categories", categories);
            request.setAttribute("rootCategories", rootCategories);
            request.setAttribute("statusFilter", statusParam);
            request.setAttribute("parentFilter", parentParam);
            request.setAttribute("categoryService", categoryService);

            request.getRequestDispatcher("/views/admin/category-management.jsp").forward(request, response);
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            // ✅ Generic error message - do not expose database errors
            request.setAttribute("error", "An error occurred while loading categories. Please try again.");
            request.getRequestDispatcher("/views/admin/category-management.jsp").forward(request, response);
        }
    }

    // View single category details
    private void viewCategory(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String categoryIdParam = request.getParameter("id");
            if (categoryIdParam == null) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            Long categoryId = Long.parseLong(categoryIdParam);
            Category category = categoryService.getCategoryById(categoryId);

            if (category == null) {
                request.setAttribute("error", "Category not found");
                listCategories(request, response);
                return;
            }

            // Get children if any
            List<Category> children = categoryService.getChildrenByParentId(categoryId);
            
            // Get parent if exists
            Category parent = null;
            if (category.getParentId() != null) {
                parent = categoryService.getCategoryById(category.getParentId());
            }

            request.setAttribute("category", category);
            request.setAttribute("children", children);
            request.setAttribute("parent", parent);
            
            // Generate category code for display
            String categoryCode = categoryService.getCategoryCode(category);
            request.setAttribute("categoryCode", categoryCode);

            request.getRequestDispatcher("/views/admin/category-details.jsp").forward(request, response);
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            // ✅ Generic error message
            request.setAttribute("error", "An error occurred while loading category details. Please try again.");
            listCategories(request, response);
        }
    }

    // Search categories
    private void searchCategories(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String keyword = request.getParameter("keyword");
            if (keyword == null || keyword.trim().isEmpty()) {
                listCategories(request, response);
                return;
            }

            List<Category> categories = categoryService.searchCategories(keyword);
            request.setAttribute("categories", categories);
            request.setAttribute("searchKeyword", keyword);
            request.setAttribute("rootCategories", categoryService.getRootCategories());

            request.getRequestDispatcher("/views/admin/category-management.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            // ✅ Generic error message
            request.setAttribute("error", "An error occurred while searching for categories. Please try again.");
            request.getRequestDispatcher("/views/admin/category-management.jsp").forward(request, response);
        }
    }

    // Create category
    private void createCategory(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            Category category = new Category();
            category.setName(request.getParameter("name"));
            
            String parentIdParam = request.getParameter("parentId");
            if (parentIdParam != null && !parentIdParam.trim().isEmpty()) {
                category.setParentId(Long.parseLong(parentIdParam));
            }
            
            String statusParam = request.getParameter("status");
            category.setStatus(statusParam != null ? Integer.parseInt(statusParam) : 1);
            
            String sortOrderParam = request.getParameter("sortOrder");
            category.setSortOrder(sortOrderParam != null && !sortOrderParam.trim().isEmpty() 
                ? Integer.parseInt(sortOrderParam) : 0);

            Long categoryId = categoryService.createCategory(category);
            
            HttpSession session = request.getSession();
            if (categoryId != null) {
                session.setAttribute("success", "Category has been created successfully.");
            } else {
                session.setAttribute("error", "Unable to create category. Please try again.");
            }

            response.sendRedirect(request.getContextPath() + "/admin/categories");
        } catch (IllegalArgumentException e) {
            // ✅ User-friendly error message cho validation errors
            e.printStackTrace();
            HttpSession session = request.getSession();
            session.setAttribute("error", e.getMessage());
            response.sendRedirect(request.getContextPath() + "/admin/categories");
        } catch (SQLException e) {
            // ✅ Generic error message for database errors
            e.printStackTrace();
            HttpSession session = request.getSession();
            session.setAttribute("error", "An error occurred while creating category. Please try again.");
            response.sendRedirect(request.getContextPath() + "/admin/categories");
        }
    }

    // Update category
    private void updateCategory(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String idParam = request.getParameter("id");
            if (idParam == null) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            Category category = new Category();
            category.setId(Long.parseLong(idParam));
            category.setName(request.getParameter("name"));
            
            String parentIdParam = request.getParameter("parentId");
            if (parentIdParam != null && !parentIdParam.trim().isEmpty()) {
                category.setParentId(Long.parseLong(parentIdParam));
            } else {
                category.setParentId(null);
            }
            
            String statusParam = request.getParameter("status");
            category.setStatus(statusParam != null ? Integer.parseInt(statusParam) : 1);
            
            String sortOrderParam = request.getParameter("sortOrder");
            category.setSortOrder(sortOrderParam != null && !sortOrderParam.trim().isEmpty() 
                ? Integer.parseInt(sortOrderParam) : 0);

            boolean success = categoryService.updateCategory(category);
            
            HttpSession session = request.getSession();
            if (success) {
                session.setAttribute("success", "Category has been updated successfully.");
            } else {
                session.setAttribute("error", "Unable to update category. Please try again.");
            }

            response.sendRedirect(request.getContextPath() + "/admin/categories");
        } catch (IllegalArgumentException e) {
            // ✅ User-friendly error message cho validation errors
            e.printStackTrace();
            HttpSession session = request.getSession();
            session.setAttribute("error", e.getMessage());
            response.sendRedirect(request.getContextPath() + "/admin/categories");
        } catch (SQLException e) {
            // ✅ Generic error message for database errors
            e.printStackTrace();
            HttpSession session = request.getSession();
            session.setAttribute("error", "An error occurred while updating category. Please try again.");
            response.sendRedirect(request.getContextPath() + "/admin/categories");
        }
    }

    // Delete category
    private void deleteCategory(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String idParam = request.getParameter("id");
            if (idParam == null) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            Long categoryId = Long.parseLong(idParam);
            boolean success = categoryService.deleteCategory(categoryId);
            
            HttpSession session = request.getSession();
            if (success) {
                session.setAttribute("success", "Category has been deleted successfully.");
            } else {
                session.setAttribute("error", "Unable to delete category. Please try again.");
            }

            response.sendRedirect(request.getContextPath() + "/admin/categories");
        } catch (IllegalArgumentException e) {
            // ✅ User-friendly error message cho validation errors
            e.printStackTrace();
            HttpSession session = request.getSession();
            session.setAttribute("error", e.getMessage());
            response.sendRedirect(request.getContextPath() + "/admin/categories");
        } catch (SQLException e) {
            // ✅ Generic error message for database errors
            e.printStackTrace();
            HttpSession session = request.getSession();
            String errorMsg = "An error occurred while deleting category.";
            // ✅ Check specific error message (if there are children or products)
            if (e.getMessage() != null && e.getMessage().contains("child")) {
                errorMsg = "Cannot delete this category because it has subcategories.";
            }
            session.setAttribute("error", errorMsg);
            response.sendRedirect(request.getContextPath() + "/admin/categories");
        }
    }

    // Manage spec templates for a category
    private void manageSpecTemplates(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String categoryIdParam = request.getParameter("categoryId");
            if (categoryIdParam == null) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Category ID is required");
                return;
            }

            Long categoryId = Long.parseLong(categoryIdParam);
            Category category = categoryService.getCategoryById(categoryId);
            
            if (category == null) {
                request.setAttribute("error", "Category not found");
                listCategories(request, response);
                return;
            }

            List<SpecTemplateAttribute> attributes = specTemplateService.getAttributesByCategoryId(categoryId);
            List<String> groupNames = specTemplateService.getDistinctGroupNamesByCategory(categoryId);
            
            // Ensure groupNames is never null
            if (groupNames == null) {
                groupNames = new ArrayList<>();
            }
            
            request.setAttribute("category", category);
            request.setAttribute("attributes", attributes);
            request.setAttribute("dataTypes", specTemplateService.getValidDataTypes());
            request.setAttribute("groupNames", groupNames);

            request.getRequestDispatcher("/views/admin/spec-template-management.jsp").forward(request, response);
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            // ✅ Generic error message
            request.setAttribute("error", "An error occurred while loading attribute templates. Please try again.");
            listCategories(request, response);
        }
    }

    // Create spec template attribute
    private void createSpecTemplate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String categoryIdParam = request.getParameter("categoryId");
            if (categoryIdParam == null) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            SpecTemplateAttribute attribute = new SpecTemplateAttribute();
            attribute.setCategoryId(Long.parseLong(categoryIdParam));
            attribute.setAttributeCode(request.getParameter("attributeCode"));
            attribute.setAttributeName(request.getParameter("attributeName"));
            attribute.setDataType(request.getParameter("dataType"));
            attribute.setUnit(request.getParameter("unit"));
            
            String isRequiredParam = request.getParameter("isRequired");
            attribute.setIsRequired(isRequiredParam != null && "true".equals(isRequiredParam));
            
            // Auto-set display order if not provided
            String displayOrderParam = request.getParameter("displayOrder");
            if (displayOrderParam != null && !displayOrderParam.trim().isEmpty()) {
                attribute.setDisplayOrder(Integer.parseInt(displayOrderParam));
            } else {
                // Auto-increment: get max display_order + 1
                int nextOrder = specTemplateService.getNextDisplayOrder(attribute.getCategoryId());
                attribute.setDisplayOrder(nextOrder);
            }
            
            String groupNameParam = request.getParameter("groupName");
            attribute.setGroupName(groupNameParam != null && !groupNameParam.trim().isEmpty() 
                ? groupNameParam.trim() : null);

            boolean success = specTemplateService.createAttribute(attribute);
            
            HttpSession session = request.getSession();
            if (success) {
                session.setAttribute("success", "Attribute template has been created successfully.");
            } else {
                session.setAttribute("error", "Unable to create attribute template. Please try again.");
            }

            response.sendRedirect(request.getContextPath() + "/admin/categories/specs?categoryId=" + categoryIdParam);
        } catch (IllegalArgumentException e) {
            // ✅ User-friendly error message
            e.printStackTrace();
            HttpSession session = request.getSession();
            session.setAttribute("error", e.getMessage());
            String categoryId = request.getParameter("categoryId");
            response.sendRedirect(request.getContextPath() + "/admin/categories/specs?categoryId=" + categoryId);
        } catch (SQLException e) {
            // ✅ Generic error message
            e.printStackTrace();
            HttpSession session = request.getSession();
            session.setAttribute("error", "An error occurred while creating attribute template. Please try again.");
            String categoryId = request.getParameter("categoryId");
            response.sendRedirect(request.getContextPath() + "/admin/categories/specs?categoryId=" + categoryId);
        }
    }

    // Update spec template attribute
    private void updateSpecTemplate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String categoryIdParam = request.getParameter("categoryId");
            String attributeCode = request.getParameter("attributeCode");
            
            if (categoryIdParam == null || attributeCode == null) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            SpecTemplateAttribute attribute = new SpecTemplateAttribute();
            attribute.setCategoryId(Long.parseLong(categoryIdParam));
            attribute.setAttributeCode(attributeCode);
            attribute.setAttributeName(request.getParameter("attributeName"));
            attribute.setDataType(request.getParameter("dataType"));
            attribute.setUnit(request.getParameter("unit"));
            
            String isRequiredParam = request.getParameter("isRequired");
            attribute.setIsRequired(isRequiredParam != null && "true".equals(isRequiredParam));
     
            String displayOrderParam = request.getParameter("displayOrder");
            attribute.setDisplayOrder(displayOrderParam != null && !displayOrderParam.trim().isEmpty()
                    ? Integer.parseInt(displayOrderParam) : 0);

            String groupNameParam = request.getParameter("groupName");
            attribute.setGroupName((groupNameParam == null || groupNameParam.trim().isEmpty())
                    ? null : groupNameParam.trim());

            boolean success = specTemplateService.updateAttribute(attribute);

            HttpSession session = request.getSession();
            if (success) {
                session.setAttribute("success", "Attribute template has been updated successfully.");
            } else {
                session.setAttribute("error", "Unable to update attribute template. Please try again.");
            }

            response.sendRedirect(request.getContextPath() + "/admin/categories/specs?categoryId=" + categoryIdParam);
        } catch (IllegalArgumentException e) {
            // ✅ User-friendly error message
            e.printStackTrace();
            HttpSession session = request.getSession();
            session.setAttribute("error", e.getMessage());
            String categoryId = request.getParameter("categoryId");
            response.sendRedirect(request.getContextPath() + "/admin/categories/specs?categoryId=" + categoryId);
        } catch (SQLException e) {
            // ✅ Generic error message
            e.printStackTrace();
            HttpSession session = request.getSession();
            session.setAttribute("error", "An error occurred while updating attribute template. Please try again.");
            String categoryId = request.getParameter("categoryId");
            response.sendRedirect(request.getContextPath() + "/admin/categories/specs?categoryId=" + categoryId);
        }
    }

    // Delete spec template attribute
    private void deleteSpecTemplate(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String categoryIdParam = request.getParameter("categoryId");
            String attributeCode = request.getParameter("attributeCode");
            
            if (categoryIdParam == null || attributeCode == null) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            Long categoryId = Long.parseLong(categoryIdParam);
            boolean success = specTemplateService.deleteAttribute(categoryId, attributeCode);
            
            HttpSession session = request.getSession();
            if (success) {
                session.setAttribute("success", "Attribute template has been deleted successfully.");
            } else {
                session.setAttribute("error", "Unable to delete attribute template. Please try again.");
            }

            response.sendRedirect(request.getContextPath() + "/admin/categories/specs?categoryId=" + categoryIdParam);
        } catch (IllegalArgumentException e) {
            // ✅ User-friendly error message
            e.printStackTrace();
            HttpSession session = request.getSession();
            session.setAttribute("error", e.getMessage());
            String categoryId = request.getParameter("categoryId");
            response.sendRedirect(request.getContextPath() + "/admin/categories/specs?categoryId=" + categoryId);
        } catch (SQLException e) {
            // ✅ Generic error message
            e.printStackTrace();
            HttpSession session = request.getSession();
            session.setAttribute("error", "An error occurred while deleting attribute template. Please try again.");
            String categoryId = request.getParameter("categoryId");
            response.sendRedirect(request.getContextPath() + "/admin/categories/specs?categoryId=" + categoryId);
        }
    }
}

