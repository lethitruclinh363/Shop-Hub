package AdminController;

import model.Role;
import model.User;
import service.RoleService;
import utils.AuthUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "RoleManagementController", urlPatterns = {"/admin/roles"})
public class RoleManagementController extends HttpServlet {

    private RoleService roleService;

    @Override
    public void init() throws ServletException {
        roleService = new RoleService();
    }

    /**
     * Xử lý GET request - hiển thị danh sách role
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Kiểm tra phân quyền - chỉ ADMIN được truy cập
        User user = AuthUtil.checkAdminOnly(req, resp);
        if (user == null) {
            return;
        }
        
        // Hiển thị danh sách role
        listRoles(req, resp, user);
    }

    /**
     * Lấy danh sách role từ database và forward sang JSP
     */
    private void listRoles(HttpServletRequest req, HttpServletResponse resp, User user) throws ServletException, IOException {
        // Lấy danh sách tất cả role từ database
        List<Role> roles = roleService.getAllRoles();
        req.setAttribute("roles", roles);
        // Forward sang JSP để hiển thị
        req.getRequestDispatcher("/views/admin/role-management.jsp").forward(req, resp);
    }
}
