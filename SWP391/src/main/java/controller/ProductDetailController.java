package controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import dao.BrandDAO;
import dao.CategoryDAO;
import dao.ProductDAO;
import dao.ProductSeriesDAO;
import dao.ReviewDAO;
import dao.OrderDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.Brand;
import model.Category;
import model.Product;
import model.ProductAttributeValue;
import model.ProductImage;
import model.ProductSeries;
import model.Review;
import model.SpecGroup_1;
import model.User;

@WebServlet("/product-detail")
public class ProductDetailController extends HttpServlet {

    private ProductDAO productDAO = new ProductDAO();
    private CategoryDAO categoryDAO = new CategoryDAO();
    private BrandDAO brandDAO = new BrandDAO();
    private ProductSeriesDAO seriesDAO = new ProductSeriesDAO();
    // private ReviewDAO reviewDAO = new ReviewDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String id_raw = req.getParameter("id");
        if (id_raw == null) {
            resp.sendRedirect(req.getContextPath() + "/products");
            return;
        }

        long id;
        try {
            id = Long.parseLong(id_raw);
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/products");
            return;
        }

        ReviewDAO reviewDAO = new ReviewDAO();
        try {
            Product p = productDAO.findById(id).orElse(null);
            if (p == null) {
                resp.sendRedirect(req.getContextPath() + "/products");
                return;
            }

            req.setAttribute("product", p);

            // Fetch additional info for breadcrumb
            if (p.getCategoryId() != null) {
                Category c = categoryDAO.findById(p.getCategoryId());
                req.setAttribute("category", c);
                Category root = c;
                while (root != null && root.getParentId() != null) {
                    Category parent = categoryDAO.findById(root.getParentId());
                    if (parent == null) {
                        break;
                    }
                    root = parent;
                }
                req.setAttribute("rootCategory", root);
            }
            if (p.getBrandId() != null) {
                Brand b = brandDAO.findById(p.getBrandId());
                req.setAttribute("brand", b);
            }
            if (p.getSeriesId() != null) {
                ProductSeries s = seriesDAO.findById(p.getSeriesId());
                req.setAttribute("series", s);

                // Fetch related products (variants) in the same series
                List<Product> variants = productDAO.getRelatedProductsBySeries(p.getSeriesId(), p.getId());
                req.setAttribute("variants", variants);
            }

            // Fetch images
            List<ProductImage> images = productDAO.getImagesByProductId(p.getId());
            req.setAttribute("images", images);

            // Fetch attributes (specs)
            List<SpecGroup_1> specGroups = productDAO.getSpecGroups_1ByProductId(p.getId());
            req.setAttribute("specGroups", specGroups);

            // ==========================================
            // FETCH REVIEWS
            // ==========================================
            System.out.println("ProductDetailController: Fetching reviews for product " + p.getId());

            HttpSession session = req.getSession();
            User currentUser = (User) session.getAttribute("user");
            Long currentUserId = (currentUser != null) ? (long) currentUser.getId() : null;

            List<Review> reviews = reviewDAO.findByProductId(p.getId(), currentUserId);
            System.out.println("ProductDetailController: Found " + reviews.size() + " reviews");
            req.setAttribute("reviews", reviews);

            int reviewCount = reviews.size();
            double averageRating = 0.0;
            int count5 = 0, count4 = 0, count3 = 0, count2 = 0, count1 = 0;

            if (reviewCount > 0) {
                double sum = 0;
                for (Review r : reviews) {
                    sum += r.getRating();
                    int rating = r.getRating();
                    if (rating == 5) count5++;
                    else if (rating == 4) count4++;
                    else if (rating == 3) count3++;
                    else if (rating == 2) count2++;
                    else if (rating == 1) count1++;
                }
                averageRating = sum / reviewCount;
            }
            // Round to 1 decimal place
            averageRating = Math.round(averageRating * 10.0) / 10.0;

            req.setAttribute("averageRating", averageRating);
            req.setAttribute("reviewCount", reviewCount);
            
            req.setAttribute("count5", count5);
            req.setAttribute("count4", count4);
            req.setAttribute("count3", count3);
            req.setAttribute("count2", count2);
            req.setAttribute("count1", count1);
            
            int total = reviewCount > 0 ? reviewCount : 1; // avoid division by zero
            req.setAttribute("percent5", (int) ((count5 * 100.0) / total));
            req.setAttribute("percent4", (int) ((count4 * 100.0) / total));
            req.setAttribute("percent3", (int) ((count3 * 100.0) / total));
            req.setAttribute("percent2", (int) ((count2 * 100.0) / total));
            req.setAttribute("percent1", (int) ((count1 * 100.0) / total));

            // Check if current user has reviewed
            boolean hasReviewed = false;
            boolean hasPurchased = false;
            if (currentUser != null) {
                // Cast user ID to long
                hasReviewed = reviewDAO.hasReviewed(p.getId(), (long) currentUser.getId());
                
                OrderDAO orderDAO = new OrderDAO();
                try {
                    hasPurchased = orderDAO.hasPurchased((long) currentUser.getId(), p.getId());
                } finally {
                    orderDAO.close();
                }
            }
            req.setAttribute("hasReviewed", hasReviewed);
            req.setAttribute("hasPurchased", hasPurchased);
            // ==========================================

            // ==========================================
            // FETCH DATA FOR HEADER (MEGA MENU)
            // ==========================================
            List<Category> categories = categoryDAO.findAll();
            req.setAttribute("categories", categories);

            if (categories != null) {
                java.util.Map<Long, List<Brand>> categoryBrands = new java.util.HashMap<>();
                for (Category cat : categories) {
                    List<Long> idsForCat = categoryDAO.getCategoryAndChildrenIds(cat.getId());
                    List<Brand> brands = brandDAO.findByCategoryIds(idsForCat);
                    if (brands != null && !brands.isEmpty()) {
                        categoryBrands.put(cat.getId(), brands);
                    }
                }
                req.setAttribute("categoryBrands", categoryBrands);
            }
            // ==========================================

            req.getRequestDispatcher("/views/product-detail.jsp")
                    .forward(req, resp);
        } catch (SQLException e) {
            e.printStackTrace();
            throw new ServletException("Lỗi tải chi tiết sản phẩm", e);
        } finally {
            reviewDAO.close();
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        System.out.println("ProductDetailController: doPost called");
        HttpSession session = req.getSession();
        User user = (User) session.getAttribute("user");

        if (user == null) {
            System.out.println("ProductDetailController: User is null, redirecting to login");
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        
        String action = req.getParameter("action");
        String productIdRaw = req.getParameter("productId");
        
        // Fallback for productId if it's not provided explicitly but can be found in 'id' param (common issue)
        if (productIdRaw == null || productIdRaw.isEmpty()) {
            productIdRaw = req.getParameter("id");
        }

        if (productIdRaw == null) {
            resp.sendRedirect(req.getContextPath() + "/products");
            return;
        }

        ReviewDAO reviewDAO = new ReviewDAO();
        try {
            if ("reply".equals(action)) {
                handleReply(req, resp, user, productIdRaw, reviewDAO);
            } else if ("like".equals(action)) {
                handleLike(req, resp, user, productIdRaw, reviewDAO);
            } else {
                handleReview(req, resp, user, productIdRaw, reviewDAO);
            }
        } finally {
            reviewDAO.close();
        }

    }

    private void handleReply(HttpServletRequest req, HttpServletResponse resp, User user, String productIdRaw, ReviewDAO reviewDAO) throws IOException {
        String reviewIdRaw = req.getParameter("reviewId");
        String comment = req.getParameter("comment");
        if (reviewIdRaw != null && comment != null && !comment.trim().isEmpty()) {
            try {
                long reviewId = Long.parseLong(reviewIdRaw);
                model.ReviewReply reply = new model.ReviewReply();
                reply.setReviewId(reviewId);
                reply.setUserId((long) user.getId());
                reply.setComment(comment);
                boolean success = reviewDAO.insertReply(reply);
                if (success) {
                    sessionMsg(req, "Trả lời thành công!", "success");

                } else {
                    sessionMsg(req, "Lỗi khi trả lời.", "danger");
                }
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        }
        resp.sendRedirect(req.getContextPath() + "/product-detail?id=" + productIdRaw);
    }
    
    private void handleLike(HttpServletRequest req, HttpServletResponse resp, User user, String productIdRaw, ReviewDAO reviewDAO) throws IOException {
        String reviewIdRaw = req.getParameter("reviewId");
        if (reviewIdRaw != null) {
            try {
                long reviewId = Long.parseLong(reviewIdRaw);
                reviewDAO.toggleLike(reviewId, (long) user.getId());
                // No message needed for like toggle usually, or maybe a small one
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        }
        resp.sendRedirect(req.getContextPath() + "/product-detail?id=" + productIdRaw);
    }

    private void handleReview(HttpServletRequest req, HttpServletResponse resp, User user, String productIdRaw, ReviewDAO reviewDAO) throws IOException {
        String ratingRaw = req.getParameter("rating");
        String comment = req.getParameter("comment");
        System.out.println("ProductDetailController: Received params - productId=" + productIdRaw + ", rating=" + ratingRaw + ", comment=" + comment);

        if (ratingRaw != null) {
            try {
                long productId = Long.parseLong(productIdRaw);

                // Verify purchase
                OrderDAO orderDAO = new OrderDAO();
                boolean hasPurchased = false;
                try {
                    hasPurchased = orderDAO.hasPurchased((long) user.getId(), productId);
                } finally {
                    orderDAO.close();
                }

                if (!hasPurchased) {
                    sessionMsg(req, "Bạn phải mua sản phẩm này mới được đánh giá.", "danger");
                    resp.sendRedirect(req.getContextPath() + "/product-detail?id=" + productIdRaw);
                    return;
                }

                int rating = Integer.parseInt(ratingRaw);

                // Validate rating
                if (rating < 1) {
                    rating = 1;
                }
                if (rating > 5) {
                    rating = 5;
                }

                // Check if already reviewed (double check) - DISABLED to allow multiple reviews
                // if (reviewDAO.hasReviewed(productId, (long) user.getId())) {
                //    sessionMsg(req, "Bạn đã đánh giá sản phẩm này rồi.", "warning");
                // } else {
                System.out.println("ProductDetailController: Inserting new review for user " + user.getId());

                Review review = new Review();

                review.setProductId(productId);
                review.setUserId((long) user.getId());
                review.setRating(rating);
                review.setComment(comment);
                
                boolean success = reviewDAO.insert(review);
                
                if (success) {
                    System.out.println("ProductDetailController: Review inserted successfully");
                    sessionMsg(req, "Your review has been submitted successfully!", "success");
                } else {
                    System.err.println("ProductDetailController: Review insert failed");
                    sessionMsg(req, "An error occurred while submitting your review. Please try again.", "danger");
                }
                // }
                resp.sendRedirect(req.getContextPath() + "/product-detail?id=" + productId);
            } catch (NumberFormatException e) {
                System.err.println("ProductDetailController: Error parsing numbers");
                e.printStackTrace();
                resp.sendRedirect(req.getContextPath() + "/products");
            }
        } else {
            System.out.println("ProductDetailController: Missing required parameters");
            resp.sendRedirect(req.getContextPath() + "/products");
        }
    }

    private void sessionMsg(HttpServletRequest req, String msg, String type) {
        HttpSession session = req.getSession();
        session.setAttribute("reviewMsg", msg);
        session.setAttribute("reviewMsgType", type);

    }
}
