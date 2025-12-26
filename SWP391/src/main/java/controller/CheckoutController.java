package controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.CartItem;
import model.User;
import service.AddressService;
import service.CheckoutService;
import service.CheckoutService.CheckoutForm;
import service.CheckoutService.CheckoutResult;
import utils.VnpayUtil;


/**
 * Controller for checkout process Handles /checkout route
 */
@WebServlet("/checkout")
public class CheckoutController extends HttpServlet {

    private CheckoutService checkoutService;
    private AddressService addressService;

    @Override
    public void init() throws ServletException {
        super.init();
        checkoutService = new CheckoutService();
        addressService = new AddressService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);

        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("user");
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        long customerId = user.getId();
        List<CartItem> allCartItems = checkoutService.getCartItems(customerId);

        if (allCartItems == null || allCartItems.isEmpty()) {
            session.setAttribute("cartError", "Your cart is empty.");
            response.sendRedirect(request.getContextPath() + "/cart?service=list");
            return;
        }

        // ⭐ KIỂM TRA NGHIÊM NGẶT: Nếu có BẤT KỲ sản phẩm nào không hợp lệ → CHẶN đơn
        List<String> validationErrors = checkoutService.validateCartStrict(allCartItems);
        
        // Tất cả sản phẩm đều hợp lệ, tiếp tục với toàn bộ cart items
        List<CartItem> cartItems = allCartItems;

        // Calculate totals
        BigDecimal totalAmount = checkoutService.calculateTotal(cartItems);
        BigDecimal shippingFee = checkoutService.getDefaultShippingFee();

        request.setAttribute("cartItems", cartItems);
        request.setAttribute("validationErrors", validationErrors);
        request.setAttribute("hasValidationErrors", !validationErrors.isEmpty());
        request.setAttribute("totalAmount", totalAmount);
        request.setAttribute("shippingFee", shippingFee);
        request.setAttribute("finalAmount", totalAmount.add(shippingFee));
        request.setAttribute("addresses", addressService.getAddressesByUserId(customerId, "CUSTOMER"));

        request.getRequestDispatcher("/views/checkout.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);

        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("user");
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        long customerId = user.getId();

        try {
            CheckoutForm form = new CheckoutForm();
            form.setReceiverName(request.getParameter("receiverName"));
            form.setReceiverPhone(request.getParameter("receiverPhone"));
            form.setShippingAddress(request.getParameter("shippingAddress")); // Từ hidden field
            form.setNote(request.getParameter("note"));
            form.setPaymentMethod(request.getParameter("paymentMethod"));
            form.setPromotionCode(request.getParameter("promotionCode"));

            String paymentMethod = form.getPaymentMethod();
            
            if ("COD".equalsIgnoreCase(paymentMethod)) {
                // COD: giảm stock và xóa cart ngay
                CheckoutResult result = checkoutService.checkoutCOD(customerId, form);
                
                session.setAttribute("cartCount", 0);
                session.setAttribute("success", "Order placed successfully! Order code: " + result.getOrderCode());
                response.sendRedirect(request.getContextPath() + "/my-orders/view?id=" + result.getOrderId());
            } else if ("VNPAY".equalsIgnoreCase(paymentMethod)) {
                // VNPAY: KHÔNG giảm stock, KHÔNG xóa cart
                CheckoutResult result = checkoutService.createOrderForVnpay(customerId, form);
                
                // Build VNPAY payment URL
                String ipAddr = VnpayUtil.getIpAddr(request);
                String orderInfo = "Thanh toan don hang " + result.getOrderCode();
                String returnUrl = request.getScheme() + "://" + request.getServerName() 
                    + (request.getServerPort() != 80 && request.getServerPort() != 443 ? ":" + request.getServerPort() : "")
                    + request.getContextPath() + "/vnpay/return";
                
                String paymentUrl = VnpayUtil.buildPaymentUrl(
                    String.valueOf(result.getOrderId()),
                    result.getOrderCode(),
                    result.getFinalAmount().longValue(),
                    orderInfo,
                    ipAddr,
                    returnUrl
                );
                
                if (paymentUrl != null) {
                    // Redirect to VNPAY
                    response.sendRedirect(paymentUrl);
                } else {
                    throw new Exception("Unable to create VNPAY payment URL. Please try again.");
                }
            } else {
                throw new Exception("Unavailable payment method.");
            }
        } catch (Exception e) {
            session.setAttribute("error", e.getMessage() != null
                    ? e.getMessage()
                    : "An error occurred while placing the order. Please try again.");
            response.sendRedirect(request.getContextPath() + "/checkout");
        }
    }
}
