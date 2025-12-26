 package controller;

import dao.ProductDAO;
import dao.CategoryDAO;
import dao.BrandDAO;
import dao.ProductSeriesDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import model.Product;
import model.Category;
import model.Brand;
import model.ProductSeries;

public class HomeController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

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

        service.HomeService homeService = new service.HomeService();
        try {
            homeService.fillHomeData(request);
        } catch (SQLException e) {
            e.printStackTrace();
        }

        request.getRequestDispatcher("/views/home.jsp").forward(request, response);
    }
}
