package controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import dao.ProductDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.CartItem;
import model.Product;
import service.CartService;
import service.CheckoutService;
import java.util.Map;

@WebServlet(name = "CartController", urlPatterns = {"/cart"})
public class CartController extends HttpServlet {

    private static final int MAX_QUANTITY_PER_PRODUCT = 5;
    private final CartService service = new CartService();
    private final CheckoutService checkoutService = new CheckoutService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);

        Integer userIdObj = (session != null)
                ? (Integer) session.getAttribute("userId")
                : null;

        boolean isAjax = "1".equals(req.getParameter("ajax"));

        if (userIdObj == null) {
            if (isAjax) {
                writeJson(resp, false, "Please login to add items to cart.", 0, true);
            } else {
                resp.sendRedirect(req.getContextPath() + "/login");
            }
            return;
        }

        long userId = userIdObj.longValue();

        // Dùng tham số "service" (giống trong JSP & URL)
        String serviceType = req.getParameter("service");
        if (serviceType == null) {
            serviceType = "list";
        }

        switch (serviceType) {

            case "add": {
                String pidRaw = req.getParameter("productId");
                if (pidRaw == null) {
                    if (isAjax) {
                        writeJson(resp, false, "Product ID is missing.", service.getTotalQuantity(userId), false);
                    } else {
                        resp.sendRedirect(req.getContextPath() + "/home");
                    }
                    return;
                }

                long pid;
                try {
                    pid = Long.parseLong(pidRaw);
                } catch (NumberFormatException ex) {
                    if (isAjax) {
                        writeJson(resp, false, "Invalid product ID.", service.getTotalQuantity(userId), false);
                    } else {
                        resp.sendRedirect(req.getContextPath() + "/home");
                    }
                    return;
                }

                // Lấy quantity từ request (mặc định = 1 nếu null)
                String qtyRaw = req.getParameter("quantity");
                int qty = 1;
                if (qtyRaw != null && !qtyRaw.trim().isEmpty()) {
                    try {
                        qty = Integer.parseInt(qtyRaw);
                        if (qty < 1) {
                            qty = 1; // Đảm bảo quantity >= 1
                        }
                    } catch (NumberFormatException e) {
                        qty = 1; // Mặc định nếu parse lỗi
                    }
                }

                // Lấy sản phẩm
                ProductDAO pdao = new ProductDAO();
                Product p = pdao.findById(pid).orElse(null);

                // Không tìm thấy sản phẩm
                if (p == null) {
                    if (isAjax) {
                        writeJson(resp, false, "Product not found.", service.getTotalQuantity(userId), false);
                    } else {
                        resp.sendRedirect(req.getContextPath() + "/home");
                    }
                    return;
                }

                String referer = req.getHeader("Referer");
                if (referer == null) {
                    referer = req.getContextPath() + "/home";
                }

                // 1. Kiểm tra status - sản phẩm phải active
                if (p.getStatus() != 1) {
                    if (isAjax) {
                        writeJson(resp, false, "Product is no longer available.", service.getTotalQuantity(userId), false);
                    } else {
                        resp.sendRedirect(referer + (referer.contains("?") ? "&" : "?") + "error=inactive");
                    }
                    return;
                }

                // 2. Kiểm tra tồn kho
                if (p.getQuantity() <= 0) {
                    if (isAjax) {
                        writeJson(resp, false, "Product is out of stock.", service.getTotalQuantity(userId), false);
                    } else {
                        resp.sendRedirect(referer + (referer.contains("?") ? "&" : "?") + "error=out");
                    }
                    return;
                }

                // 3. Lấy số lượng hiện tại trong giỏ
                int currentQty = service.getQuantity(userId, pid);

                // 3.1 Kiểm tra tồn kho: không cho tổng trong giỏ vượt quá số lượng kho
                int stock = p.getQuantity();

                // Nếu trong giỏ đã bằng hoặc vượt tồn kho, không cho thêm nữa
                if (currentQty >= stock) {
                    if (isAjax) {
                        writeJson(resp, false,
                                "Only " + stock + " items left in stock and you already have this amount in cart.",
                                service.getTotalQuantity(userId), false);
                    } else {
                        resp.sendRedirect(referer + (referer.contains("?") ? "&" : "?") + "error=outofstock");
                    }
                    return;
                }

                // 3.2 Áp dụng giới hạn tối đa theo tồn kho và rule MAX_QUANTITY_PER_PRODUCT
                int maxAllowed = Math.min(stock, MAX_QUANTITY_PER_PRODUCT);

                // Nếu đã đạt mức tối đa cho phép (do tồn kho hoặc rule tối đa 5/sp)
                if (currentQty >= maxAllowed) {
                    if (isAjax) {
                        writeJson(resp, false,
                                "You can only buy maximum " + maxAllowed + " of this product!",
                                service.getTotalQuantity(userId), false);
                    } else {
                        resp.sendRedirect(referer + (referer.contains("?") ? "&" : "?") + "error=max");
                    }
                    return;
                }

                // 3.3 Điều chỉnh qty để không vượt quá giới hạn cho phép
                if (currentQty + qty > maxAllowed) {
                    qty = maxAllowed - currentQty; // Chỉ thêm phần còn lại cho đủ maxAllowed
                }

                // 4. Thêm vào giỏ hàng
                service.add(userId, pid, qty);

                int newCount = service.getTotalQuantity(userId);
                updateCartCount(session, newCount);

                if (isAjax) {
                    writeJson(resp, true, "Added to cart", newCount, false);
                } else {
                    String redirectUrl = referer;
                    if (redirectUrl == null || redirectUrl.isEmpty()) {
                        redirectUrl = req.getContextPath() + "/home";
                    }
                    redirectUrl += (redirectUrl.contains("?") ? "&" : "?") + "added=1";
                    resp.sendRedirect(redirectUrl);
                }
                break;
            }


            case "update": {
                long pid;
                try {
                    pid = Long.parseLong(req.getParameter("productId"));
                } catch (NumberFormatException e) {
                    if (isAjax) {
                        writeJson(resp, false, "Invalid product ID.", service.getTotalQuantity(userId), false);
                    } else {
                        resp.sendRedirect(req.getContextPath() + "/cart?service=list");
                    }
                    return;
                }

                String q = req.getParameter("quantity");
                int qty = 1;

                if (q != null && !q.trim().isEmpty()) {
                    try {
                        qty = Integer.parseInt(q);
                        if (qty < 1) {
                            qty = 1;
                        }
                    } catch (NumberFormatException e) {
                        qty = 1;
                    }
                }

                // Lấy thông tin sản phẩm từ DB
                ProductDAO pdao = new ProductDAO();
                Product p = pdao.findById(pid).orElse(null);

                // Sản phẩm không tồn tại
                if (p == null) {
                    if (isAjax) {
                        writeJson(resp, false, "Product not found.", service.getTotalQuantity(userId), false);
                    } else {
                        resp.sendRedirect(req.getContextPath() + "/home");
                    }
                    return;
                }

                // Kiểm tra status - sản phẩm phải active
                if (p.getStatus() != 1) {
                    if (isAjax) {
                        writeJson(resp, false, "Product is no longer available.", service.getTotalQuantity(userId), false);
                    } else {
                        req.getSession().setAttribute("cartError", "Product is no longer available.");
                        resp.sendRedirect(req.getContextPath() + "/cart?service=list");
                    }
                    return;
                }

                // Kiểm tra tồn kho
                if (qty > p.getQuantity()) {
                    if (isAjax) {
                        writeJson(resp, false, "Selected quantity exceeds stock! Only " + p.getQuantity() + " items available.", service.getTotalQuantity(userId), false);
                    } else {
                        req.getSession().setAttribute("cartError",
                                "Selected quantity exceeds stock! Only " + p.getQuantity() + " items available.");
                        resp.sendRedirect(req.getContextPath() + "/cart?service=list");
                    }
                    return;
                }

                // Kiểm tra giới hạn tối đa
                if (qty > MAX_QUANTITY_PER_PRODUCT) {
                    if (isAjax) {
                        writeJson(resp, false, "You can only buy maximum " + MAX_QUANTITY_PER_PRODUCT + " of this product!", service.getTotalQuantity(userId), false);
                        return;
                    } else {
                        qty = MAX_QUANTITY_PER_PRODUCT; // Set cứng lại cho chắc
                        req.getSession().setAttribute("cartError",
                                "You can only buy maximum " + MAX_QUANTITY_PER_PRODUCT + " of this product!");
                    }
                }

                // Cập nhật giỏ hàng
                try {
                    service.update(userId, pid, qty);
                    int newCount = service.getTotalQuantity(userId);
                    updateCartCount(session, newCount);

                    // Lấy thông tin item sau khi update để trả về
                    List<CartItem> items = service.list(userId);
                    CartItem updatedItem = null;
                    for (CartItem item : items) {
                        if (item.getProductId() == pid) {
                            updatedItem = item;
                            break;
                        }
                    }

                    if (isAjax) {
                        resp.setContentType("application/json;charset=UTF-8");
                        resp.setCharacterEncoding("UTF-8");
                        try (PrintWriter out = resp.getWriter()) {
                            out.print("{");
                            out.print("\"success\":true,");
                            out.print("\"message\":\"Quantity updated\",");
                            out.print("\"cartCount\":" + newCount + ",");
                            if (updatedItem != null) {
                                out.print("\"itemTotal\":" + updatedItem.getTotal() + ",");
                                out.print("\"itemQuantity\":" + updatedItem.getQuantity() + ",");
                            }
                            // Tính tổng tiền
                            double grandTotal = 0;
                            for (CartItem item : items) {
                                grandTotal += item.getTotal();
                            }
                            out.print("\"grandTotal\":" + grandTotal);
                            out.print("}");
                        }
                        return;
                    } else {
                        resp.sendRedirect(req.getContextPath() + "/cart?service=list");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    if (isAjax) {
                        writeJson(resp, false, "Error updating cart: " + e.getMessage(), service.getTotalQuantity(userId), false);
                    } else {
                        req.getSession().setAttribute("cartError", "Error updating cart.");
                        resp.sendRedirect(req.getContextPath() + "/cart?service=list");
                    }
                }
                break;
            }


            case "delete": {
                long pid;
                try {
                    pid = Long.parseLong(req.getParameter("productId"));
                } catch (NumberFormatException e) {
                    if (isAjax) {
                        writeJson(resp, false, "Invalid product ID.", service.getTotalQuantity(userId), false);
                    } else {
                        resp.sendRedirect(req.getContextPath() + "/cart?service=list");
                    }
                    return;
                }
                service.delete(userId, pid);
                int newCount = service.getTotalQuantity(userId);
                updateCartCount(session, newCount);

                if (isAjax) {
                    // Lấy danh sách items sau khi xóa để tính tổng
                    List<CartItem> items = service.list(userId);
                    double grandTotal = 0;
                    for (CartItem item : items) {
                        grandTotal += item.getTotal();
                    }

                    resp.setContentType("application/json;charset=UTF-8");
                    try (PrintWriter out = resp.getWriter()) {
                        out.print("{");
                        out.print("\"success\":true,");
                        out.print("\"message\":\"Product removed from cart\",");
                        out.print("\"cartCount\":" + newCount + ",");
                        out.print("\"grandTotal\":" + grandTotal + ",");
                        out.print("\"isEmpty\":" + items.isEmpty());
                        out.print("}");
                    }
                } else {
                    resp.sendRedirect(req.getContextPath() + "/cart?service=list");
                }
                break;
            }

            case "clear": {
                service.clear(userId);
                updateCartCount(session, 0);
                resp.sendRedirect(req.getContextPath() + "/cart?service=list");
                break;
            }

            // Hiển thị giỏ hàng
            case "list":
            default: {
                // Tự động xóa sản phẩm inactive khi list (đã được xử lý trong CartDAO.list())
                List<CartItem> list = service.list(userId);
                
                // Nếu có adjustQuantity=1, tự động giảm quantity xuống số lượng trong kho
                if ("1".equals(req.getParameter("adjustQuantity"))) {
                    Map<Long, CartItem> itemsNeedingAdjustment = checkoutService.findItemsNeedingQuantityAdjustment(list);
                    if (!itemsNeedingAdjustment.isEmpty()) {
                        ProductDAO pdao = new ProductDAO();
                        for (Map.Entry<Long, CartItem> entry : itemsNeedingAdjustment.entrySet()) {
                            Product product = pdao.findById(entry.getKey()).orElse(null);
                            if (product != null && product.getQuantity() != null && product.getQuantity() > 0) {
                                service.update(userId, entry.getKey(), product.getQuantity());
                            }
                        }
                        // Reload cart items sau khi điều chỉnh
                        list = service.list(userId);
                        req.getSession().setAttribute("cartSuccess", "Product quantities have been automatically adjusted to available stock.");
                    }
                }
                
                req.setAttribute("cartItems", list);
                // Cập nhật cart count sau khi đã xóa sản phẩm inactive
                updateCartCount(session, service.getTotalQuantity(userId));

                // Kiểm tra các sản phẩm có quantity trong cart > quantity trong kho (nhưng kho vẫn còn > 0)
                Map<Long, CartItem> itemsNeedingAdjustment = checkoutService.findItemsNeedingQuantityAdjustment(list);
                if (!itemsNeedingAdjustment.isEmpty()) {
                    // Lấy thông tin quantity trong kho cho từng sản phẩm
                    Map<Long, Integer> stockQuantities = new java.util.HashMap<>();
                    ProductDAO pdao = new ProductDAO();
                    for (Map.Entry<Long, CartItem> entry : itemsNeedingAdjustment.entrySet()) {
                        Product product = pdao.findById(entry.getKey()).orElse(null);
                        if (product != null) {
                            stockQuantities.put(entry.getKey(), product.getQuantity() != null ? product.getQuantity() : 0);
                        }
                    }
                    req.setAttribute("itemsNeedingAdjustment", itemsNeedingAdjustment);
                    req.setAttribute("stockQuantities", stockQuantities);
                }

                // Kiểm tra sản phẩm inactive và hết hàng
                boolean hasInactiveProducts = checkoutService.hasInactiveProducts(list);
                boolean hasOutOfStockProducts = checkoutService.hasOutOfStockProducts(list);
                req.setAttribute("hasInactiveProducts", hasInactiveProducts);
                req.setAttribute("hasOutOfStockProducts", hasOutOfStockProducts);

                // Forward đến /views/cart.jsp
                req.getRequestDispatcher("/views/cart.jsp").forward(req, resp);
                break;
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        doGet(req, resp);
    }

    private void writeJson(HttpServletResponse resp, boolean success, String message, int cartCount, boolean loginRequired)
            throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        try (PrintWriter out = resp.getWriter()) {
            out.print("{");
            out.print("\"success\":" + success + ",");
            out.print("\"message\":\"" + message.replace("\"", "\\\"") + "\",");
            out.print("\"cartCount\":" + cartCount + ",");
            out.print("\"loginRequired\":" + loginRequired);
            out.print("}");
        }
    }

    private void updateCartCount(HttpSession session, int cartCount) {
        if (session != null) {
            session.setAttribute("cartCount", cartCount);
        }
    }
}
