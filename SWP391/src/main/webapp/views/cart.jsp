<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="cartCount" value="${sessionScope.cartCount != null ? sessionScope.cartCount : 0}" />

<html>
    <head>
        <title>Your Cart</title>

        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap" rel="stylesheet">

        <style>
            body {
                font-family: 'Inter', 'Segoe UI', sans-serif;
                background: #f5f5f5;
                color: #1f2937;
            }
            .container-custom {
                width: 90%;
                margin: 32px auto 48px;
            }
            h2 {
                font-size: 26px;
                font-weight: 700;
                margin-bottom: 18px;
                color: #111827;
            }
            .cart-card {
                background: #ffffff;
                border-radius: 14px;
                box-shadow: 0 8px 24px rgba(0,0,0,0.12);
                padding: 16px;
                border: 1px solid #e5e7eb;
            }
            .item-row {
                border-bottom: 1px solid #e5e7eb;
                padding: 12px 0;
            }
            .item-row:last-child {
                border-bottom: none;
            }
            .prod-img {
                width: 92px;
                height: 92px;
                object-fit: cover;
                border-radius: 12px;
                background: #f3f4f6;
            }
            .prod-name a {
                color: #111827;
                font-size: 16px;
                font-weight: 700;
                text-decoration: none;
            }
            .prod-name a:hover {
                color: #2563eb;
            }
            .price-old {
                color: #9ca3af;
                text-decoration: line-through;
                font-size: 13px;
                margin-right: 6px;
            }
            .price-new {
                color: #dc2626;
                font-weight: 700;
                font-size: 16px;
            }
            .qty-wrap {
                display: inline-flex;
                align-items: center;
                background: #f9fafb;
                border: 1px solid #e5e7eb;
                border-radius: 14px;
                overflow: hidden;
            }
            .qty-wrap form {
                margin: 0;
                display: flex;
            }
            .qty-btn {
                width: 44px;
                height: 44px;
                border: none;
                background: #e5e7eb;
                color: #111827;
                font-weight: 700;
                font-size: 18px;
                padding: 0;
                line-height: 1;
            }
            .qty-btn:disabled {
                background: #f3f4f6;
                color: #9ca3af;
                cursor: not-allowed;
            }
            .qty-value {
                width: 48px;
                text-align: center;
                font-weight: 800;
                color: #111827;
                font-size: 18px;
                line-height: 44px;
            }
            .limit-note {
                color: #d97706;
                font-size: 12px;
                margin-left: 10px;
                font-weight: 600;
                white-space: nowrap;
            }
            .delete-link {
                color: #dc2626;
                font-weight: 600;
                text-decoration: none;
            }
            .delete-link:hover {
                text-decoration: underline;
            }
            .btn-link {
                color: #dc2626;
                font-weight: 600;
                text-decoration: none;
            }
            .btn-link:hover {
                text-decoration: underline;
            }
            .summary-card {
                background: #ffffff;
                border-radius: 14px;
                padding: 16px;
                border: 1px solid #e5e7eb;
                box-shadow: 0 8px 24px rgba(0,0,0,0.12);
            }
            .summary-row {
                display: flex;
                justify-content: space-between;
                margin-bottom: 8px;
                color: #374151;
                font-size: 15px;
            }
            .summary-total {
                font-size: 18px;
                font-weight: 800;
                color: #dc2626;
            }
            .btn-clear-cart {
                font-size: 13px;
                color: #dc2626;
                text-decoration: none;
                font-weight: 600;
            }
            .btn-clear-cart:hover {
                text-decoration: underline;
                color: #b91c1c;
            }
            .btn-checkout {
                display: block;
                width: 100%;
                padding: 12px 18px;
                background: linear-gradient(90deg, #fb7185, #fb923c);
                border: none;
                border-radius: 10px;
                color: #111827;
                font-weight: 800;
                font-size: 16px;
                text-align: center;
            }
            .btn-checkout:hover {
                filter: brightness(1.05);
            }
            .btn-continue {
                width: 100%;
                padding: 12px 18px;
                border-radius: 10px;
                font-weight: 700;
            }
            .empty-state {
                padding: 40px;
                background: #ffffff;
                border-radius: 14px;
                text-align: center;
                color: #374151;
                border: 1px solid #e5e7eb;
            }
            .item-row.unavailable {
                opacity: 0.5;
                background-color: #f9fafb;
                position: relative;
            }
            .unavailable-badge {
                background-color: #dc2626;
                color: white;
                padding: 4px 12px;
                border-radius: 6px;
                font-size: 12px;
                font-weight: 600;
                margin-top: 8px;
                display: inline-block;
            }
            .unavailable-message {
                color: #dc2626;
                font-size: 13px;
                font-weight: 600;
                margin-top: 4px;
            }
            .floating-alert {
                position: fixed;
                bottom: 16px;
                right: 16px;
                z-index: 1080;
                min-width: 260px;
                box-shadow: 0 6px 18px rgba(0,0,0,0.12);
                animation: slideInUp 0.3s ease-out;
            }
            .floating-alert.alert-success {
                border-left: 4px solid #16a34a;
            }
            .floating-alert.alert-danger {
                border-left: 4px solid #dc2626;
            }
            .floating-alert.alert-warning {
                border-left: 4px solid #d97706;
            }
            @keyframes slideInUp {
                from {
                    transform: translateY(100%);
                    opacity: 0;
                }
                to {
                    transform: translateY(0);
                    opacity: 1;
                }
            }
        </style>
    </head>

    <body>

        <!-- Navbar -->
        <nav class="navbar navbar-expand-lg navbar-dark bg-primary">
            <div class="container">
                <a class="navbar-brand fw-bold" href="${ctx}/home">ShopHub</a>

                <form class="d-flex flex-grow-1" action="${ctx}/home" method="get">
                    <input class="form-control me-2" type="text" name="q"
                           placeholder="Enter product name..." value="${param.q}">
                    <button class="btn btn-light" type="submit">Search</button>
                </form>

                <div class="ms-3 d-flex gap-2 align-items-center">
                    <c:choose>
                        <c:when test="${not empty sessionScope.user}">
                            <span class="text-white fw-bold me-2">Hello, ${sessionScope.user.fullName}</span>
                            <a class="btn btn-dark btn-sm" href="${ctx}/logout">Logout</a>
                        </c:when>
                        <c:otherwise>
                            <a class="btn btn-dark btn-sm" href="${ctx}/login">👤 Account</a>
                        </c:otherwise>
                    </c:choose>
                    <a class="btn btn-dark btn-sm position-relative" href="${ctx}/cart">
                        🛒 Cart
                        <span id="cartCountBadge-cart"
                              class="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger ${cartCount == 0 ? 'd-none' : ''}">
                            ${cartCount}
                        </span>
                    </a>
                </div>
            </div>
        </nav>

        <!-- Nội dung giỏ hàng chính -->
        <div class="container-custom">
            <h2>Your Cart</h2>

            <!-- Thông báo thành công / lỗi -->
            <c:if test="${not empty sessionScope.cartError}">
                <div class="alert alert-danger fw-bold">
                    ${sessionScope.cartError}
                </div>
                <c:remove var="cartError" scope="session"/>
            </c:if>

            <c:if test="${not empty sessionScope.cartSuccess}">
                <div class="alert alert-success fw-bold">
                    ${sessionScope.cartSuccess}
                </div>
                <c:remove var="cartSuccess" scope="session"/>
            </c:if>

            <!-- Giỏ hàng trống -->
            <c:if test="${empty cartItems}">
                <div class="empty-state">
                    <div class="mb-3 fw-bold">Your cart is empty.</div>
                    <a href="${ctx}/home" class="btn btn-primary">
                        Continue Shopping
                    </a>
                </div>
            </c:if>

            <!-- Giỏ hàng có sản phẩm -->
            <c:if test="${not empty cartItems}">
                <div class="row g-3">
                    <div class="col-lg-8">
                        <div class="cart-card">
                            <div class="d-flex justify-content-between align-items-center mb-2">
                                <span class="fw-semibold text-secondary">Products in cart</span>
                                <a href="${ctx}/cart?service=clear"
                                   class="btn-clear-cart"
                                   onclick="return confirm('Are you sure you want to remove all items from your cart?');">
                                    🗑 Clear All
                                </a>
                            </div>
                            <hr class="mt-1 mb-2" />
                            <c:set var="grandTotal" value="0"/>
                            <c:forEach var="item" items="${cartItems}">
                                <div class="item-row d-flex align-items-center gap-3 flex-wrap ${!item.available or !item.isActive ? 'unavailable' : ''}">
                                    <c:choose>
                                        <c:when test="${not empty item.imageUrl}">
                                            <c:choose>
                                                <c:when test="${fn:startsWith(item.imageUrl, 'http://') or fn:startsWith(item.imageUrl, 'https://')}">
                                                    <img src="${item.imageUrl}" class="prod-img" alt="${item.productName}"/>
                                                </c:when>
                                                <c:when test="${fn:startsWith(item.imageUrl, '/')}">
                                                    <img src="${ctx}${item.imageUrl}" class="prod-img" alt="${item.productName}"/>
                                                </c:when>
                                                <c:otherwise>
                                                    <img src="${ctx}/${item.imageUrl}" class="prod-img" alt="${item.productName}"/>
                                                </c:otherwise>
                                            </c:choose>
                                        </c:when>
                                        <c:otherwise>
                                            <img src="${ctx}/images/1.jpg" class="prod-img" alt="${item.productName}"/>
                                        </c:otherwise>
                                    </c:choose>

                                    <div class="flex-grow-1">
                                        <div class="prod-name mb-1">
                                            <a href="${ctx}/product-detail?id=${item.productId}">
                                                ${item.productName}
                                            </a>
                                        </div>
                                        
                                        <!-- Cảnh báo: Sản phẩm ngừng kinh doanh -->
                                        <c:if test="${!item.isActive}">
                                            <div class="alert alert-danger p-2 mt-2 mb-2" style="font-size: 13px;">
                                                <div class="d-flex align-items-center justify-content-between">
                                                    <span>
                                                        ⚠️ <strong>Product is no longer available</strong> - Please remove this product from your cart to continue checkout.
                                                    </span>
                                                </div>
                                            </div>
                                        </c:if>
                                        
                                        <!-- Cảnh báo: Sản phẩm hết hàng -->
                                        <c:if test="${item.isActive and (item.availableQuantity == null or item.availableQuantity == 0)}">
                                            <div class="alert alert-danger p-2 mt-2 mb-2" style="font-size: 13px;">
                                                <div class="d-flex align-items-center justify-content-between">
                                                    <span>
                                                        ⚠️ <strong>Product is out of stock</strong> - Please remove this product from your cart to continue checkout.
                                                    </span>
                                                </div>
                                            </div>
                                        </c:if>
                                        
                                        <c:if test="${item.available and item.isActive and item.availableQuantity != null and item.availableQuantity > 0}">
                                            <div class="d-flex align-items-center gap-2 mb-2">
                                                <c:choose>
                                                    <c:when test="${not empty item.salePrice and item.salePrice > 0}">
                                                        <span class="price-old">
                                                            <fmt:formatNumber value="${item.basePrice}" type="number" groupingUsed="true"/> ₫
                                                        </span>
                                                        <span class="price-new">
                                                            <fmt:formatNumber value="${item.salePrice}" type="number" groupingUsed="true"/> ₫
                                                        </span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="price-new">
                                                            <fmt:formatNumber value="${item.basePrice}" type="number" groupingUsed="true"/> ₫
                                                        </span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </div>

                                            <div class="d-flex align-items-center gap-3">
                                                <div class="qty-wrap">
                                                    <button type="button" class="qty-btn qty-decrease"
                                                            data-product-id="${item.productId}"
                                                            data-quantity="${item.quantity - 1}"
                                                                <c:if test="${item.quantity <= 1}">disabled</c:if>>-</button>

                                                    <span class="qty-value" id="qty-${item.productId}">${item.quantity}</span>

                                                    <button type="button" class="qty-btn qty-increase"
                                                            data-product-id="${item.productId}"
                                                            data-quantity="${item.quantity + 1}"
                                                                <c:if test="${item.quantity >= 5}">disabled</c:if>>+</button>
                                                </div>
                                                <span class="limit-note" id="limit-note-${item.productId}" style="display: ${item.quantity >= 5 ? 'inline' : 'none'};">⚠ Max 5 items</span>
                                            </div>
                                        </c:if>
                                        
                                        <!-- Cảnh báo: Số lượng trong giỏ > số lượng trong kho (nhưng kho > 0) -->
                                        <c:if test="${not empty itemsNeedingAdjustment and itemsNeedingAdjustment[item.productId] != null}">
                                            <c:set var="stockQty" value="${stockQuantities[item.productId]}"/>
                                            <div class="alert alert-warning p-2 mt-2 mb-0" style="font-size: 13px;">
                                                <div class="d-flex align-items-center justify-content-between">
                                                    <span>
                                                        ⚠️ You have <strong>${item.quantity}</strong> in cart, but only <strong>${stockQty}</strong> available in stock.
                                                    </span>
                                                    <a href="${ctx}/cart?service=update&productId=${item.productId}&quantity=${stockQty}&ajax=0" 
                                                       class="btn btn-sm btn-primary ms-2" 
                                                       style="font-size: 12px; padding: 2px 8px;">
                                                        Reduce to ${stockQty}
                                                    </a>
                                                </div>
                                            </div>
                                        </c:if>
                                    </div>

                                    <div class="text-end ms-auto" style="min-width:140px;">
                                        <c:if test="${item.available and item.isActive and item.availableQuantity != null and item.availableQuantity > 0}">
                                            <div class="text-secondary small">Subtotal</div>
                                            <div class="price-new" id="item-total-${item.productId}">
                                                <fmt:formatNumber value="${item.total}" type="number" groupingUsed="true"/> ₫
                                            </div>
                                        </c:if>
                                        <c:if test="${!item.isActive}">
                                            <div class="text-secondary small mb-2" style="color: #dc2626; font-weight: 600;">
                                                Discontinued
                                            </div>
                                        </c:if>
                                        <c:if test="${item.isActive and (item.availableQuantity == null or item.availableQuantity == 0)}">
                                            <div class="text-secondary small mb-2" style="color: #dc2626; font-weight: 600;">
                                                Out of Stock
                                            </div>
                                        </c:if>
                                        <button type="button" class="delete-link btn-link p-0 border-0 bg-transparent"
                                                data-product-id="${item.productId}"
                                                style="cursor: pointer;"
                                                onclick="deleteCartItem(${item.productId}); return false;">
                                            Remove
                                        </button>
                                    </div>
                                </div>

                                <c:if test="${item.available and item.isActive}">
                                    <c:set var="grandTotal" value="${grandTotal + item.total}"/>
                                </c:if>
                            </c:forEach>
                        </div>
                    </div>

                    <div class="col-lg-4">
                        <div class="summary-card">
                            <div class="summary-row">
                                <span>Subtotal</span>
                                <span id="summary-subtotal">
                                    <fmt:formatNumber value="${grandTotal}" type="number" groupingUsed="true"/> ₫
                                </span>
                            </div>
                            <div class="summary-row">
                                <span>Shipping</span>
                                <span>Free</span>
                            </div>
                            <hr class="text-secondary"/>
                            <div class="summary-row">
                                <span class="summary-total">Total</span>
                                <span class="summary-total" id="summary-total">
                                    <fmt:formatNumber value="${grandTotal}" type="number" groupingUsed="true"/> ₫
                                </span>
                            </div>
                            <div class="mt-3 d-grid gap-2">
                                <c:choose>
                                    <c:when test="${not empty itemsNeedingAdjustment or hasInactiveProducts or hasOutOfStockProducts}">
                                        <button type="button" class="btn-checkout" disabled style="opacity: 0.5; cursor: not-allowed;">
                                            <c:choose>
                                                <c:when test="${hasInactiveProducts}">
                                                    Checkout (Please remove discontinued products first)
                                                </c:when>
                                                <c:when test="${hasOutOfStockProducts}">
                                                    Checkout (Please remove out of stock products first)
                                                </c:when>
                                                <c:otherwise>
                                                    Checkout (Please handle quantity warnings first)
                                                </c:otherwise>
                                            </c:choose>
                                        </button>
                                    </c:when>
                                    <c:otherwise>
                                        <a href="${ctx}/checkout" class="btn-checkout">
                                            Checkout
                                        </a>
                                    </c:otherwise>
                                </c:choose>
                                <a href="${ctx}/home" class="btn btn-outline-primary btn-continue">
                                    Continue Shopping
                                </a>
                            </div>
                        </div>
                    </div>
                </div>

            </c:if>

        </div>

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
        <script>
            // Định dạng số với dấu phẩy
            function formatNumber(num) {
                return new Intl.NumberFormat('vi-VN').format(num);
            }

            // Hiển thị thông báo
            function showAlert(message, type) {
                // Xóa các alert cũ nếu có
                const existingAlerts = document.querySelectorAll('.floating-alert');
                existingAlerts.forEach(alert => alert.remove());
                
                const alertDiv = document.createElement('div');
                alertDiv.className = `alert alert-${type} floating-alert fw-bold`;
                alertDiv.textContent = message;
                document.body.appendChild(alertDiv);
                
                // Tự động ẩn sau 3 giây
                setTimeout(() => {
                    alertDiv.classList.add('fade', 'show');
                    alertDiv.style.opacity = '0';
                    alertDiv.style.transition = 'opacity 0.3s';
                    setTimeout(() => alertDiv.remove(), 300);
                }, 3000);
            }

            // Cập nhật số lượng
            function updateQuantity(productId, newQuantity) {
                const xhr = new XMLHttpRequest();
                xhr.open('GET', '${ctx}/cart?service=update&productId=' + productId + '&quantity=' + newQuantity + '&ajax=1', true);
                xhr.onreadystatechange = function() {
                    if (xhr.readyState === 4) {
                        if (xhr.status === 200) {
                            try {
                                const response = JSON.parse(xhr.responseText);
                                if (response.success) {
                                    // Cập nhật số lượng hiển thị
                                    document.getElementById('qty-' + productId).textContent = response.itemQuantity;
                                    
                                    // Cập nhật thành tiền
                                    document.getElementById('item-total-' + productId).textContent = formatNumber(response.itemTotal) + ' ₫';
                                    
                                    // Cập nhật tổng cộng
                                    document.getElementById('summary-subtotal').textContent = formatNumber(response.grandTotal) + ' ₫';
                                    document.getElementById('summary-total').textContent = formatNumber(response.grandTotal) + ' ₫';
                                    
                                    // Cập nhật nút +/-
                                    const decreaseBtn = document.querySelector('.qty-decrease[data-product-id="' + productId + '"]');
                                    const increaseBtn = document.querySelector('.qty-increase[data-product-id="' + productId + '"]');
                                    const limitNote = document.getElementById('limit-note-' + productId);
                                    
                                    if (response.itemQuantity <= 1) {
                                        decreaseBtn.disabled = true;
                                    } else {
                                        decreaseBtn.disabled = false;
                                    }
                                    
                                    if (response.itemQuantity >= 5) {
                                        increaseBtn.disabled = true;
                                        if (limitNote) limitNote.style.display = 'inline';
                                    } else {
                                        increaseBtn.disabled = false;
                                        if (limitNote) limitNote.style.display = 'none';
                                    }
                                    
                                    // Cập nhật data-quantity cho các nút
                                    decreaseBtn.setAttribute('data-quantity', response.itemQuantity - 1);
                                    increaseBtn.setAttribute('data-quantity', response.itemQuantity + 1);
                                    
                                    // Cập nhật cart count badge
                                    const badge = document.getElementById('cartCountBadge-cart');
                                    if (badge) {
                                        badge.textContent = response.cartCount;
                                        if (response.cartCount === 0) {
                                            badge.classList.add('d-none');
                                        } else {
                                            badge.classList.remove('d-none');
                                        }
                                    }
                                    
                                    // Kiểm tra xem còn cảnh báo số lượng, sản phẩm inactive và hết hàng nào không sau khi cập nhật
                                    const warningAlerts = document.querySelectorAll('.item-row .alert-warning');
                                    const dangerAlerts = document.querySelectorAll('.item-row .alert-danger');
                                    if (warningAlerts.length === 0 && dangerAlerts.length === 0) {
                                        // Không còn cảnh báo nào, enable lại nút đặt hàng
                                        const checkoutBtn = document.querySelector('.btn-checkout');
                                        if (checkoutBtn && checkoutBtn.disabled) {
                                            // Thay thế button bằng link ở đúng vị trí
                                            const newCheckoutLink = document.createElement('a');
                                            newCheckoutLink.href = '${ctx}/checkout';
                                            newCheckoutLink.className = 'btn-checkout';
                                            newCheckoutLink.textContent = 'Checkout';
                                            checkoutBtn.replaceWith(newCheckoutLink);
                                        }
                                    } else if (dangerAlerts.length > 0) {
                                        // Còn sản phẩm inactive hoặc hết hàng, cập nhật thông báo
                                        const checkoutBtn = document.querySelector('.btn-checkout');
                                        if (checkoutBtn && checkoutBtn.disabled) {
                                            // Kiểm tra xem có cảnh báo hết hàng không (text chứa "out of stock")
                                            const hasOutOfStock = Array.from(dangerAlerts).some(alert => 
                                                alert.textContent.includes('out of stock')
                                            );
                                            if (hasOutOfStock) {
                                                checkoutBtn.textContent = 'Checkout (Please remove out of stock products first)';
                                            } else {
                                                checkoutBtn.textContent = 'Checkout (Please remove discontinued products first)';
                                            }
                                        }
                                    }
                                } else {
                                    showAlert(response.message, 'danger');
                                }
                            } catch (e) {
                                console.error('Error parsing response:', e);
                                showAlert('An error occurred while updating', 'danger');
                            }
                        } else {
                            showAlert('An error occurred while updating', 'danger');
                        }
                    }
                };
                xhr.send();
            }

            // Xóa sản phẩm
            function deleteCartItem(productId) {
                if (!confirm('Are you sure you want to remove this product?')) {
                    return;
                }
                
                // Tìm item row trước khi xóa để có thể xóa khỏi DOM sau
                const deleteBtn = document.querySelector('[data-product-id="' + productId + '"].delete-link');
                const itemRow = deleteBtn ? deleteBtn.closest('.item-row') : null;
                
                const xhr = new XMLHttpRequest();
                xhr.open('GET', '${ctx}/cart?service=delete&productId=' + productId + '&ajax=1', true);
                xhr.onreadystatechange = function() {
                    if (xhr.readyState === 4) {
                        if (xhr.status === 200) {
                            try {
                                const response = JSON.parse(xhr.responseText);
                                if (response.success) {
                                    // Nếu giỏ hàng trống, reload trang
                                    if (response.isEmpty) {
                                        location.reload();
                                        return;
                                    }
                                    
                                    // Xóa item row khỏi DOM
                                    if (itemRow) {
                                        itemRow.remove();
                                    }
                                    
                                    // Cập nhật tổng cộng
                                    document.getElementById('summary-subtotal').textContent = formatNumber(response.grandTotal) + ' ₫';
                                    document.getElementById('summary-total').textContent = formatNumber(response.grandTotal) + ' ₫';
                                    
                                    // Cập nhật cart count badge
                                    const badge = document.getElementById('cartCountBadge-cart');
                                    if (badge) {
                                        badge.textContent = response.cartCount;
                                        if (response.cartCount === 0) {
                                            badge.classList.add('d-none');
                                        } else {
                                            badge.classList.remove('d-none');
                                        }
                                    }
                                    
                                    showAlert(response.message, 'success');
                                    
                                    // Kiểm tra nếu không còn item nào thì reload
                                    const remainingRows = document.querySelectorAll('.item-row');
                                    if (remainingRows.length === 0) {
                                        location.reload();
                                        return;
                                    }
                                    
                                    // Kiểm tra xem còn cảnh báo số lượng, sản phẩm inactive và hết hàng nào không sau khi xóa
                                    const warningAlerts = document.querySelectorAll('.item-row .alert-warning');
                                    const dangerAlerts = document.querySelectorAll('.item-row .alert-danger');
                                    if (warningAlerts.length === 0 && dangerAlerts.length === 0) {
                                        // Không còn cảnh báo nào, enable lại nút đặt hàng
                                        const checkoutBtn = document.querySelector('.btn-checkout');
                                        if (checkoutBtn && checkoutBtn.disabled) {
                                            // Thay thế button bằng link ở đúng vị trí
                                            const newCheckoutLink = document.createElement('a');
                                            newCheckoutLink.href = '${ctx}/checkout';
                                            newCheckoutLink.className = 'btn-checkout';
                                            newCheckoutLink.textContent = 'Checkout';
                                            checkoutBtn.replaceWith(newCheckoutLink);
                                        }
                                    } else if (dangerAlerts.length > 0) {
                                        // Còn sản phẩm inactive hoặc hết hàng, cập nhật thông báo
                                        const checkoutBtn = document.querySelector('.btn-checkout');
                                        if (checkoutBtn && checkoutBtn.disabled) {
                                            // Kiểm tra xem có cảnh báo hết hàng không (text chứa "out of stock")
                                            const hasOutOfStock = Array.from(dangerAlerts).some(alert => 
                                                alert.textContent.includes('out of stock')
                                            );
                                            if (hasOutOfStock) {
                                                checkoutBtn.textContent = 'Checkout (Please remove out of stock products first)';
                                            } else {
                                                checkoutBtn.textContent = 'Checkout (Please remove discontinued products first)';
                                            }
                                        }
                                    }
                                } else {
                                    showAlert(response.message, 'danger');
                                }
                            } catch (e) {
                                console.error('Error parsing response:', e);
                                showAlert('An error occurred while deleting', 'danger');
                            }
                        } else {
                            showAlert('An error occurred while deleting', 'danger');
                        }
                    }
                };
                xhr.send();
            }

            // Gắn sự kiện cho các nút +/-
            document.addEventListener('DOMContentLoaded', function() {
                document.querySelectorAll('.qty-decrease, .qty-increase').forEach(function(btn) {
                    btn.addEventListener('click', function(e) {
                        e.preventDefault();
                        e.stopPropagation();
                        const productId = this.getAttribute('data-product-id');
                        const newQuantity = parseInt(this.getAttribute('data-quantity'));
                        updateQuantity(productId, newQuantity);
                    });
                });
            });
        </script>

    </body>
</html>
