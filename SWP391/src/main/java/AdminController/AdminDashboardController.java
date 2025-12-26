/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

package AdminController;


import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.stream.Collectors;
import dao.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;
import utils.AuthUtil;

/**
 *
 * @author ADMIN
 */
@WebServlet(name="AdminController", urlPatterns={"/admin"})
public class AdminDashboardController extends HttpServlet {
   
    /** 
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code> methods.
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            /* TODO output your page here. You may use following sample code. */
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Servlet AdminController</title>");  
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet AdminController at " + request.getContextPath () + "</h1>");
            out.println("</body>");
            out.println("</html>");
        }
    } 

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /** 
     * Handles the HTTP <code>GET</code> method.
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
            // Kiểm tra phân quyền - chỉ ADMIN và STAFF được truy cập
            User user = AuthUtil.checkAdminOrStaff(request, response);
            if (user == null) {
                return;
            }

            // Calculate stats
            UserDAO userDAO = new UserDAO();
            List<User> users = userDAO.findAll();
            
            // Luôn loại bỏ ADMIN khỏi thống kê
            users = users.stream()
                .filter(u -> u.getRole() == null || !"ADMIN".equalsIgnoreCase(u.getRole().getName()))
                .collect(Collectors.toList());
            
            // Nếu là STAFF, chỉ tính thống kê cho CUSTOMER
            if (AuthUtil.isStaff(user)) {
                users = users.stream()
                    .filter(u -> u.getRole() != null && "CUSTOMER".equalsIgnoreCase(u.getRole().getName()))
                    .collect(Collectors.toList());
            }
            
            int totalUsers = users.size();
            long activeUsers = users.stream().filter(u -> u.getStatus() == 1).count();
            
            long sevenDaysAgo = System.currentTimeMillis() - (7L * 24 * 60 * 60 * 1000);
            long newUsers7d = users.stream()
                    .filter(u -> u.getCreatedAt() != null && u.getCreatedAt().getTime() > sevenDaysAgo)
                    .count();
            
            request.setAttribute("statTotalUsers", totalUsers);
            request.setAttribute("statActive", activeUsers);
            request.setAttribute("statNew7d", newUsers7d);
            request.setAttribute("isStaff", AuthUtil.isStaff(user)); // Để JSP biết có phải STAFF không
            
            request.getRequestDispatcher("/views/admin/admin-dashboard.jsp").forward(request, response);
    } 

    /** 
     * Handles the HTTP <code>POST</code> method.
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        processRequest(request, response);
    }

    /** 
     * Returns a short description of the servlet.
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
