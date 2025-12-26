<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="cartCount" value="${sessionScope.cartCount != null ? sessionScope.cartCount : 0}" />

<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>${product != null ? product.name : 'Product Details'} - ShopHub</title>

    <!-- BOOTSTRAP 5 -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet"/>
    <!-- Bootstrap Icons -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">

    <style>
        body {
            background-color: #f4f6f8;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
        }

        .floating-alert {
            position: fixed;
            bottom: 16px;
            right: 16px;
            z-index: 1080;
            min-width: 260px;
            box-shadow: 0 6px 18px rgba(0,0,0,0.12);
            border-left: 4px solid #16a34a;
        }

        .breadcrumb-item a {
            text-decoration: none;
            color: #6c757d;
        }
        .breadcrumb-item.active {
            color: #212529;
            /*fw-bold*/
        }

        /* Product Gallery */
        .product-gallery {
            background: #fff;
            border-radius: 10px;
            padding: 20px;
            box-shadow: 0 1px 3px rgba(0,0,0,0.1);
        }
        .main-img-container {
            height: 400px;
            display: flex;
            align-items: center;
            justify-content: center;
            overflow: hidden;
            margin-bottom: 15px;
        }
        .main-img {
            max-height: 100%;
            max-width: 100%;
            object-fit: contain;
            transition: transform 0.3s;
        }
        .main-img:hover {
            transform: scale(1.05);
        }

        .thumb-list {
            display: flex;
            gap: 10px;
            overflow-x: auto;
            padding-bottom: 5px;
        }
        .thumb-item {
            width: 60px;
            height: 60px;
            border: 1px solid #ddd;
            border-radius: 5px;
            cursor: pointer;
            display: flex;
            align-items: center;
            justify-content: center;
            flex-shrink: 0;
        }
        .thumb-item img {
            max-width: 90%;
            max-height: 90%;
            object-fit: contain;
        }
        .thumb-item.active {
            border-color: #4f46e5;
            box-shadow: 0 0 0 1px #4f46e5;
        }

        /* Product Info */
        .product-info {
            background: #fff;
            border-radius: 10px;
            padding: 20px;
            box-shadow: 0 1px 3px rgba(0,0,0,0.1);
            height: 100%;
        }
        .product-title {
            font-size: 1.5rem;
            font-weight: 700;
            color: #333;
            margin-bottom: 10px;
        }
        .price-box {
            display: flex;
            align-items: baseline;
            gap: 15px;
            margin-bottom: 20px;
        }
        .current-price {
            font-size: 1.8rem;
            font-weight: 700;
            color: #4f46e5;
        }
        .old-price {
            font-size: 1rem;
            color: #777;
            text-decoration: line-through;
        }

        /* Variants */
        .variant-group {
            margin-bottom: 20px;
        }
        .variant-label {
            font-weight: 600;
            margin-bottom: 8px;
            display: block;
        }
        .variant-btn {
            border: 1px solid #ddd;
            background: #fff;
            color: #333;
            padding: 5px 15px;
            border-radius: 5px;
            margin-right: 10px;
            margin-bottom: 10px;
            text-decoration: none;
            display: inline-block;
            font-size: 0.9rem;
            transition: all 0.2s;
        }
        .variant-btn:hover {
            border-color: #4f46e5;
            color: #4f46e5;
        }
        .variant-btn.active {
            border-color: #4f46e5;
            background: #eef2ff;
            color: #4f46e5;
            font-weight: 600;
        }

        /* Promo Box */
        .promo-box {
            border: 1px solid #e0e7ff;
            background: #eef2ff;
            border-radius: 8px;
            padding: 15px;
            margin-bottom: 20px;
        }
        .promo-title {
            color: #4f46e5;
            font-weight: 700;
            display: flex;
            align-items: center;
            gap: 5px;
            margin-bottom: 10px;
        }
        .promo-list {
            list-style: none;
            padding: 0;
            margin: 0;
            font-size: 0.9rem;
        }
        .promo-list li {
            margin-bottom: 5px;
            display: flex;
            gap: 8px;
        }
        .promo-list li i {
            color: #16a34a;
        }

        /* Actions */
        .action-buttons {
            display: flex;
            gap: 10px;
            margin-bottom: 20px;
        }
        .btn-buy-now {
            background: #4f46e5;
            color: #fff;
            flex: 1;
            padding: 10px;
            border-radius: 5px;
            border: none;
            font-weight: 700;
            text-transform: uppercase;
        }
        .btn-buy-now:hover {
            background: #4338ca;
            color: #fff;
        }
        .btn-add-cart {
            border: 2px solid #4f46e5;
            color: #4f46e5;
            padding: 10px 20px;
            border-radius: 5px;
            background: #fff;
            font-weight: 600;
            display: flex;
            align-items: center;
            flex-direction: column;
            justify-content: center;
            font-size: 0.8rem;
        }
        .btn-add-cart i {
            font-size: 1.2rem;
        }
        .btn-add-cart:hover {
            background: #eef2ff;
        }

        /* Specs Table */
        .specs-box {
            background: #fff;
            border-radius: 10px;
            padding: 20px;
            box-shadow: 0 1px 3px rgba(0,0,0,0.1);
        }
        .specs-title {
            font-weight: 700;
            font-size: 1.2rem;
            margin-bottom: 15px;
            text-transform: uppercase;
        }
        .specs-table th {
            width: 40%;
            color: #555;
            font-weight: 500;
        }
        .specs-table td {
            color: #333;
        }

        /* Description */
        .desc-box {
            background: #fff;
            border-radius: 10px;
            padding: 20px;
            box-shadow: 0 1px 3px rgba(0,0,0,0.1);
            margin-top: 20px;
        }

        /* Mega Menu CSS */
        .hover-shadow:hover {
            box-shadow: 0 .5rem 1rem rgba(0,0,0,.15)!important;
            background-color: #fff !important;
            transition: all 0.2s;
        }
        #megaMenuTabs .list-group-item.active {
            background-color: #f8f9fa;
            color: #0d6efd;
            border-color: transparent;
            font-weight: bold;
        }
        #megaMenuTabs .list-group-item {
            border: none;
            padding: 0.75rem 1rem;
        }
        #megaMenuTabs .list-group-item:hover {
            background-color: #f1f3f5;
            color: #0d6efd;
        }

        /* Footer CSS */
        .footer-link {
            color: #9ca3af;
            text-decoration: none;
            font-size: 0.9rem;
        }
        .footer-link:hover {
            color: #e5e7eb;
        }

        .user-avatar {
            width: 45px;
            height: 45px;
            background-color: #ffffff !important;
            color: #4f46e5 !important;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 1.6rem;
            transition: all 0.3s ease;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
            cursor: pointer;
            border: 2px solid #e0e7ff;
        }
        .user-avatar:hover {
            transform: scale(1.1);
            box-shadow: 0 6px 16px rgba(0, 0, 0, 0.2);
            background-color: #f8fafc !important;
        }

        /* Review Section Styling */
        .review-section {
            background-color: #fff;
            border-radius: 12px;
            padding: 24px;
            box-shadow: 0 1px 3px rgba(0,0,0,0.1);
            margin-top: 24px;
        }
        .rating-summary {
            background-color: #f8fafc;
            border-radius: 12px;
            padding: 20px;
            text-align: center;
            margin-bottom: 24px;
            border: 1px solid #e2e8f0;
        }
        .rating-big {
            font-size: 3rem;
            font-weight: 800;
            color: #4f46e5;
            line-height: 1;
        }
        .rating-stars-big {
            font-size: 1.2rem;
            color: #fbbf24;
            margin: 8px 0;
        }
        .review-form-card {
            background-color: #fff;
            border: 1px solid #e2e8f0;
            border-radius: 12px;
            padding: 20px;
            margin-bottom: 24px;
            transition: all 0.3s ease;
        }
        .review-form-card:focus-within {
            border-color: #4f46e5;
            box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.1);
        }
        .review-item {
            padding: 20px 0;
            border-bottom: 1px solid #f1f5f9;
        }
        .review-item:last-child {
            border-bottom: none;
        }
        .reviewer-avatar {
            width: 48px;
            height: 48px;
            background-color: #e0e7ff;
            color: #4f46e5;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            font-weight: 700;
            font-size: 1.2rem;
            margin-right: 16px;
            flex-shrink: 0;
        }
        .review-content {
            flex-grow: 1;
        }
        .review-header {
            display: flex;
            justify-content: space-between;
            align-items: flex-start;
            margin-bottom: 8px;
        }
        .reviewer-name {
            font-weight: 600;
            color: #1e293b;
            margin-bottom: 2px;
        }
        .review-date {
            font-size: 0.85rem;
            color: #94a3b8;
        }
        .review-text {
            color: #334155;
            line-height: 1.6;
            margin-bottom: 12px;
        }
        .review-actions {
            display: flex;
            gap: 16px;
        }
        .action-btn {
            font-size: 0.9rem;
            color: #64748b;
            cursor: pointer;
            text-decoration: none;
            display: flex;
            align-items: center;
            gap: 6px;
            transition: color 0.2s;
        }
        .action-btn:hover {
            color: #4f46e5;
        }
        .action-btn.active {
            color: #4f46e5;
        }
        .reply-box {
            margin-left: 64px;
            margin-top: 16px;
            background-color: #f8fafc;
            border-radius: 8px;
            padding: 16px;
            border: 1px solid #f1f5f9;
        }
        .reply-item {
            padding-bottom: 12px;
            margin-bottom: 12px;
            border-bottom: 1px solid #e2e8f0;
        }
        .reply-item:last-child {
            border-bottom: none;
            padding-bottom: 0;
            margin-bottom: 0;
        }
        
        /* Star Rating Input */
        .star-rating {
            display: flex;
            flex-direction: row-reverse;
            justify-content: flex-end;
            gap: 5px;
        }
        .star-rating input {
            display: none;
        }
        .star-rating label {
            cursor: pointer;
            color: #ccc;
            font-size: 1.5rem;
            transition: color 0.2s;
        }
        .star-rating label:hover,
        .star-rating label:hover ~ label,
        .star-rating input:checked ~ label {
            color: #fbbf24;
        }
    </style>
</head>
<body>

<!-- ========== NAVBAR ========== -->
<nav class="navbar navbar-expand-lg navbar-dark bg-primary">
    <div class="container">
        <a class="navbar-brand fw-bold" href="${ctx}/home">ShopHub</a>

        <!-- category toggle button (collapse) -->
        <button class="btn btn-outline-light ms-2 me-3"
                type="button"
                data-bs-toggle="collapse"
                data-bs-target="#categoryCollapse">
            ☰ Categories
        </button>

        <!-- SEARCH -->
        <form class="d-flex flex-grow-1" action="${ctx}/home" method="get">
            <input class="form-control me-2"
                   type="text"
                   name="q"
                   placeholder="Search for phones, laptops, accessories..."
                   value="${param.q}">
            <button class="btn btn-light" type="submit">Search</button>
        </form>

        <div class="ms-3 d-flex gap-2 align-items-center">
            <c:choose>
                <c:when test="${not empty sessionScope.user}">
                    <c:if test="${sessionScope.user.role != null && sessionScope.user.role.name == 'ADMIN'}">
                        <a class="btn btn-light btn-sm d-flex align-items-center gap-1 fw-bold me-2" href="${ctx}/admin" title="Trang quản trị" style="color: #4f46e5;">
                            <i class="bi bi-gear-fill"></i> Admin
                        </a>
                    </c:if>
                    <%-- User Avatar Icon --%>
                    <a class="d-flex align-items-center text-decoration-none" href="${ctx}/profile" title="Account: ${sessionScope.user.fullName}">
                        <div class="user-avatar">
                            <i class="bi bi-person-fill"></i>
                        </div>
                    </a>
                </c:when>
                <c:otherwise>
                    <a class="btn btn-outline-light" href="${ctx}/login">
                        <i class="bi bi-person"></i> Account
                    </a>
                </c:otherwise>
            </c:choose>
            <a class="btn btn-dark position-relative" href="${ctx}/cart">
                <i class="bi bi-cart3 me-1"></i> Cart
                <span id="cartCountBadge-detail"
                      class="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger ${cartCount == 0 ? 'd-none' : ''}">
                    ${cartCount}
                </span>
            </a>
        </div>
    </div>
</nav>

<c:if test="${param.added == '1'}">
    <div class="alert alert-success floating-alert" id="addedAlert">
        ✅ Added to cart successfully.
    </div>
</c:if>

<c:if test="${param.error == 'out'}">
    <div class="alert alert-danger floating-alert" id="stockOutAlert">
        ❌ Product is out of stock!
    </div>
</c:if>

<c:if test="${param.error == 'max'}">
    <div class="alert alert-warning floating-alert" id="maxAlert">
        ⚠️ You can only buy up to 5 of this product!
    </div>
</c:if>

<c:if test="${param.error == 'outofstock'}">
    <div class="alert alert-warning floating-alert" id="maxAlert">
        ⚠️ You can only buy up to the available stock quantity for this product!
    </div>
</c:if>

<!-- ========== QUICK LINKS BELOW NAV ========== -->
<div class="bg-primary">
    <div class="container d-flex flex-wrap align-items-center gap-3">
        <!-- Categories -->
        <ul class="nav nav-pills small py-1">
            <c:forEach var="c" items="${categories}">
                <li class="nav-item">
                    <a class="nav-link text-light" href="${ctx}/products?categoryId=${c.id}">${c.name}</a>
                </li>
            </c:forEach>
            <c:if test="${empty categories}">
                <li class="nav-item">
                    <span class="nav-link text-light">Categories are being updated…</span>
                </li>
            </c:if>
        </ul>
    </div>
</div>

<!-- ========== CATEGORY PANEL (MEGA MENU) ========== -->
<div class="collapse bg-white border-bottom shadow-sm" id="categoryCollapse" style="position: absolute; width: 100%; z-index: 999; left: 0;">
    <div class="container py-4">
        <div class="row">
            <!-- Left column: Category list -->
            <div class="col-md-3 border-end">
                <div class="list-group list-group-flush" id="megaMenuTabs" role="tablist">
                    <c:forEach var="c" items="${categories}" varStatus="status">
                        <a class="list-group-item list-group-item-action d-flex justify-content-between align-items-center ${status.first ? 'active' : ''}"
                           id="list-cat-${c.id}-list"
                           data-bs-toggle="list"
                           href="#list-cat-${c.id}"
                           role="tab"
                           aria-controls="list-cat-${c.id}">
                            <span class="fw-semibold">${c.name}</span>
                            <span class="small">›</span>
                        </a>
                    </c:forEach>
                    <c:if test="${empty categories}">
                        <div class="p-2 text-muted">Categories are being updated...</div>
                    </c:if>
                </div>
            </div>

            <!-- Right column: Details (Brands) -->
            <div class="col-md-9">
                <div class="tab-content ps-3" id="nav-tabContent">
                    <c:forEach var="c" items="${categories}" varStatus="status">
                        <div class="tab-pane fade ${status.first ? 'show active' : ''}"
                             id="list-cat-${c.id}"
                             role="tabpanel"
                             aria-labelledby="list-cat-${c.id}-list">

                            <div class="d-flex justify-content-between align-items-center mb-3 border-bottom pb-2">
                                <h5 class="fw-bold text-dark m-0">Brands for ${c.name}</h5>
                                <a href="${ctx}/products?categoryId=${c.id}" class="text-decoration-none small fw-bold">View all ${c.name} &rarr;</a>
                            </div>

                            <div class="row g-3">
                                <c:set var="brands" value="${categoryBrands[c.id]}" />
                                <c:if test="${not empty brands}">
                                    <c:forEach var="b" items="${brands}">
                                        <div class="col-6 col-sm-4 col-md-3 col-lg-2">
                                            <a href="${ctx}/products?categoryId=${c.id}&brandId=${b.id}"
                                               class="d-block text-center text-decoration-none p-2 border rounded bg-light text-dark h-100 hover-shadow">
                                                <div class="small fw-semibold">${b.name}</div>
                                            </a>
                                        </div>
                                    </c:forEach>
                                </c:if>
                                <c:if test="${empty brands}">
                                    <div class="text-muted small">No brands available for this category yet.</div>
                                </c:if>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </div>
        </div>
    </div>
</div>

<!-- ========== MAIN CONTENT ========== -->
<div class="container my-3">

    <c:if test="${product == null}">
        <div class="alert alert-danger text-center my-5">
            <h4>Không tìm thấy sản phẩm!</h4>
            <a href="${ctx}/home" class="btn btn-primary mt-2">Quay lại trang chủ</a>
        </div>
    </c:if>

    <c:if test="${product != null}">
        <c:set var="p" value="${product}" />

        <!-- Breadcrumb -->
        <nav aria-label="breadcrumb" class="my-3">
            <ol class="breadcrumb mb-0 small">
                <li class="breadcrumb-item"><a href="${ctx}/home"><i class="bi bi-house-door-fill"></i> Trang chủ</a></li>
                <c:if test="${category != null}">
                    <li class="breadcrumb-item">
                        <a href="${ctx}/products?categoryId=${category.id}">${category.name}</a>
                    </li>
                </c:if>
                <c:if test="${brand != null}">
                    <li class="breadcrumb-item">
                        <a href="${ctx}/products?categoryId=${category != null ? category.id : ''}&brandId=${brand.id}">${brand.name}</a>
                    </li>
                </c:if>
                <c:if test="${series != null}">
                    <li class="breadcrumb-item">
                        <a href="${ctx}/products?categoryId=${category != null ? category.id : ''}&brandId=${brand.id}&seriesId=${series.id}">${series.name}</a>
                    </li>
                </c:if>
                <li class="breadcrumb-item active" aria-current="page">${p.name}</li>
            </ol>
        </nav>

        <!-- Product Title -->
        <div class="border-bottom pb-2 mb-3">
            <h1 class="product-title m-0">${p.name}</h1>
        </div>

        <div class="row g-3">
            <!-- LEFT COLUMN: IMAGES -->
            <div class="col-lg-7 col-md-12">
                <div class="product-gallery">
                    <div class="main-img-container">
                        <!-- Default to thumbnail if images list is empty -->
                        <c:choose>
                            <c:when test="${not empty images}">
                                <img id="mainImage" src="${images[0].imageUrl}" class="main-img" alt="${p.name}">
                            </c:when>
                            <c:otherwise>
                                <img id="mainImage" src="${p.thumbnailUrl != null ? p.thumbnailUrl : 'https://placehold.co/600x400?text=No+Image'}" class="main-img" alt="${p.name}">
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <!-- Thumbnails -->
                    <c:if test="${not empty images}">
                        <div class="thumb-list">
                            <c:forEach items="${images}" var="img" varStatus="status">
                                <div class="thumb-item ${status.first ? 'active' : ''}" onclick="changeImage(this, '${img.imageUrl}')">
                                    <img src="${img.imageUrl}" alt="thumb">
                                </div>
                            </c:forEach>
                        </div>
                    </c:if>

                    <!-- Highlights / Short Description -->
                    <div class="mt-4 p-3 bg-light rounded">
                        <h6 class="fw-bold text-primary"><i class="bi bi-stars"></i> Highlights</h6>
                        <div class="small text-secondary">
                            ${p.shortDesc != null ? p.shortDesc : 'Highlights are being updated...'}
                        </div>
                    </div>
                </div>

                <!-- Full Description -->
                <div class="desc-box">
                    <h5 class="fw-bold mb-3">Detailed Description</h5>
                    <div class="content">
                        ${p.description != null ? p.description : 'Description is being updated...'}
                    </div>
                </div>
            </div>

            <!-- RIGHT COLUMN: INFO & SPECS -->
            <div class="col-lg-5 col-md-12">
                <div class="product-info">
                    <!-- Price -->
                    <div class="price-box">
                        <c:if test="${p.status == 1 and p.quantity != null and p.quantity > 0}">
                            <c:choose>
                                <c:when test="${p.salePrice != null && p.salePrice < p.basePrice}">
                                    <div class="current-price">
                                        <fmt:formatNumber value="${p.salePrice}" type="currency" currencySymbol="₫" maxFractionDigits="0"/>
                                    </div>
                                    <div class="old-price">
                                        <fmt:formatNumber value="${p.basePrice}" type="currency" currencySymbol="₫" maxFractionDigits="0"/>
                                    </div>
                                </c:when>
                                <c:otherwise>
                                    <div class="current-price">
                                        <fmt:formatNumber value="${p.basePrice}" type="currency" currencySymbol="₫" maxFractionDigits="0"/>
                                    </div>
                                </c:otherwise>
                            </c:choose>
                        </c:if>
                    </div>

                    <c:if test="${p.status != 1}">
                        <div class="mt-2 small" style="color:#ef4444;font-weight:600;">Product discontinued</div>
                    </c:if>

                    <c:if test="${p.status == 1}">
                        <div class="promo-box">
                            <div class="promo-title"><i class="bi bi-gift-fill"></i> Promotions</div>
                            <ul class="promo-list">
                                <li><i class="bi bi-check-circle-fill"></i> Extra 5% off when paying via Kredivo</li>
                                <li><i class="bi bi-check-circle-fill"></i> Free 12-month VIP warranty package</li>
                                <li><i class="bi bi-check-circle-fill"></i> Trade-in bonus up to 2,000,000₫</li>
                            </ul>
                        </div>
                    </c:if>

                    <!-- Action Buttons -->
                    <div class="action-buttons">
                        <c:choose>
                            <c:when test="${p.status == 1}">
                                <c:choose>
                                    <c:when test="${p.quantity != null and p.quantity > 0}">
                                        <a href="${ctx}/cart?service=add&productId=${p.id}" class="btn-add-cart text-decoration-none">
                                            <i class="bi bi-cart-plus"></i>
                                            <span>Add to Cart</span>
                                        </a>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="btn-add-cart text-decoration-none" style="border-color:#6b7280;color:#6b7280;cursor:not-allowed;">
                                            <i class="bi bi-x-octagon"></i>
                                            <span>Out of Stock</span>
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                            </c:when>
                            <c:otherwise>
                                <div class="btn-add-cart text-decoration-none" style="border-color:#ef4444;color:#ef4444;cursor:not-allowed;">
                                    <i class="bi bi-slash-circle"></i>
                                    <span>Product discontinued</span>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <!-- Technical Specs Table -->
                    <div class="specs-box mt-3 border-top pt-3 shadow-none">
                        <div class="specs-title fs-6">Technical Specifications</div>
                        <c:choose>
                            <c:when test="${not empty specGroups}">
                                <c:forEach items="${specGroups}" var="g">
                                    <div class="mb-2">
                                        <div class="fw-bold text-primary text-uppercase small">${g.name}</div>
                                        <table class="table table-striped table-sm specs-table">
                                            <tbody>
                                                <c:forEach items="${g.items}" var="s">
                                                    <tr>
                                                        <th>${s.attributeName}</th>
                                                        <td>
                                                            <c:choose>
                                                                <c:when test="${not empty s.valueText}">
                                                                    ${s.valueText} <c:if test="${not empty s.unit}">${s.unit}</c:if>
                                                                </c:when>
                                                                <c:when test="${not empty s.valueNumber}">
                                                                    <c:choose>
                                                                        <c:when test="${s.valueNumber == 0}">
                                                                            Updating
                                                                        </c:when>
                                                                        <c:otherwise>
                                                                            ${fn:replace(s.valueNumber.toString(), '.00', '')} <c:if test="${not empty s.unit}">${s.unit}</c:if>
                                                                        </c:otherwise>
                                                                    </c:choose>
                                                                </c:when>
                                                                <c:otherwise>${s.valueBool ? 'Yes' : 'No'}</c:otherwise>
                                                            </c:choose>
                                                        </td>
                                                    </tr>
                                                </c:forEach>
                                            </tbody>
                                        </table>
                                    </div>
                                </c:forEach>
                            </c:when>
                            <c:when test="${not empty specs}">
                                <table class="table table-striped table-sm specs-table">
                                    <tbody>
                                                <c:forEach items="${specs}" var="s">
                                                    <tr>
                                                        <th>${s.attributeName}</th>
                                                        <td>${s.valueText != null ? s.valueText : s.valueNumber}</td>
                                                    </tr>
                                                </c:forEach>
                                    </tbody>
                                </table>
                            </c:when>
                            <c:otherwise>
                                <p class="text-muted small">Specifications are being updated...</p>
                            </c:otherwise>
                        </c:choose>

                        <!-- Modal Trigger for Full Specs (Optional) -->
                        <div class="text-center mt-2">
                            <button class="btn btn-outline-secondary btn-sm w-100" data-bs-toggle="modal" data-bs-target="#specsModal">
                                View full specifications <i class="bi bi-chevron-down"></i>
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- REVIEWS SECTION -->
        <div class="row mt-4">
            <div class="col-12">
                <div class="review-section">
                    <h4 class="fw-bold mb-4">Customer Reviews (${reviewCount})</h4>

                    <!-- Display Session Message if exists -->
                    <c:if test="${not empty sessionScope.reviewMsg}">
                        <div class="alert alert-${sessionScope.reviewMsgType} alert-dismissible fade show" role="alert">
                            ${sessionScope.reviewMsg}
                            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                        </div>
                        <% session.removeAttribute("reviewMsg"); session.removeAttribute("reviewMsgType"); %>
                    </c:if>

                    <div class="row mb-5">
                        <div class="col-md-4">
                            <div class="rating-summary h-100 d-flex flex-column justify-content-center">
                                <div class="rating-big">${averageRating}</div>
                                <div class="rating-stars-big">
                                    <c:forEach begin="1" end="5" var="i">
                                        <c:choose>
                                            <c:when test="${averageRating >= i}">
                                                <i class="bi bi-star-fill"></i>
                                            </c:when>
                                            <c:when test="${averageRating >= i - 0.5}">
                                                <i class="bi bi-star-half"></i>
                                            </c:when>
                                            <c:otherwise>
                                                <i class="bi bi-star"></i>
                                            </c:otherwise>
                                        </c:choose>
                                    </c:forEach>
                                </div>
                                <div class="text-muted small">Based on ${reviewCount} reviews</div>
                            </div>
                        </div>
                        <div class="col-md-8">
                             <div class="p-3 border rounded h-100 d-flex flex-column justify-content-center bg-light">
                                 <div class="d-flex align-items-center mb-2">
                                     <span class="small fw-bold me-2" style="width:30px">5 <i class="bi bi-star-fill text-warning"></i></span>
                                     <div class="progress flex-grow-1" style="height: 8px;">
                                         <div class="progress-bar bg-warning" role="progressbar" style="width: ${percent5}%"></div>
                                     </div>
                                     <span class="small text-muted ms-2">${percent5}%</span>
                                 </div>
                                 <div class="d-flex align-items-center mb-2">
                                     <span class="small fw-bold me-2" style="width:30px">4 <i class="bi bi-star-fill text-warning"></i></span>
                                     <div class="progress flex-grow-1" style="height: 8px;">
                                         <div class="progress-bar bg-warning" role="progressbar" style="width: ${percent4}%"></div>
                                     </div>
                                     <span class="small text-muted ms-2">${percent4}%</span>
                                 </div>
                                 <div class="d-flex align-items-center mb-2">
                                     <span class="small fw-bold me-2" style="width:30px">3 <i class="bi bi-star-fill text-warning"></i></span>
                                     <div class="progress flex-grow-1" style="height: 8px;">
                                         <div class="progress-bar bg-warning" role="progressbar" style="width: ${percent3}%"></div>
                                     </div>
                                     <span class="small text-muted ms-2">${percent3}%</span>
                                 </div>
                                 <div class="d-flex align-items-center mb-2">
                                     <span class="small fw-bold me-2" style="width:30px">2 <i class="bi bi-star-fill text-warning"></i></span>
                                     <div class="progress flex-grow-1" style="height: 8px;">
                                         <div class="progress-bar bg-warning" role="progressbar" style="width: ${percent2}%"></div>
                                     </div>
                                     <span class="small text-muted ms-2">${percent2}%</span>
                                 </div>
                                 <div class="d-flex align-items-center">
                                     <span class="small fw-bold me-2" style="width:30px">1 <i class="bi bi-star-fill text-warning"></i></span>
                                     <div class="progress flex-grow-1" style="height: 8px;">
                                         <div class="progress-bar bg-warning" role="progressbar" style="width: ${percent1}%"></div>
                                     </div>
                                     <span class="small text-muted ms-2">${percent1}%</span>
                                 </div>
                             </div>
                        </div>
                    </div>

                    <!-- Review Form -->
                    <c:if test="${not empty sessionScope.user}">
                        <c:choose>
                            <c:when test="${hasPurchased}">
                                <div class="review-form-card">
                                    <h5 class="fw-bold mb-3">Write a Review</h5>
                                    <form action="${ctx}/product-detail" method="post">
                                        <input type="hidden" name="action" value="review">
                                        <input type="hidden" name="id" value="${p.id}">

                                        <div class="mb-3">
                                            <label class="form-label fw-semibold">Your Rating</label>
                                            <div class="star-rating">
                                                <input type="radio" id="star5" name="rating" value="5" required /><label for="star5" title="5 stars"><i class="bi bi-star-fill"></i></label>
                                                <input type="radio" id="star4" name="rating" value="4" /><label for="star4" title="4 stars"><i class="bi bi-star-fill"></i></label>
                                                <input type="radio" id="star3" name="rating" value="3" /><label for="star3" title="3 stars"><i class="bi bi-star-fill"></i></label>
                                                <input type="radio" id="star2" name="rating" value="2" /><label for="star2" title="2 stars"><i class="bi bi-star-fill"></i></label>
                                                <input type="radio" id="star1" name="rating" value="1" /><label for="star1" title="1 star"><i class="bi bi-star-fill"></i></label>
                                            </div>
                                        </div>
                                        <div class="mb-3">
                                            <label class="form-label fw-semibold">Your Review</label>
                                            <textarea name="comment" class="form-control border-secondary-subtle" rows="3" required placeholder="What did you like or dislike?"></textarea>
                                        </div>
                                        <div class="text-end">
                                            <button type="submit" class="btn btn-primary px-4 fw-semibold">Post Review</button>
                                        </div>
                                    </form>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="alert alert-info border text-center py-4 mb-4">
                                    <p class="mb-0"><i class="bi bi-info-circle me-2"></i> You must purchase this product to write a review.</p>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </c:if>
                    <c:if test="${empty sessionScope.user}">
                        <div class="alert alert-light border text-center py-4 mb-4">
                            <p class="mb-2">Please log in to write a review.</p>
                            <a href="${ctx}/login" class="btn btn-outline-primary btn-sm">Log In Now</a>
                        </div>
                    </c:if>

                    <!-- Reviews List -->
                    <div class="review-list">
                        <c:forEach items="${reviews}" var="r">
                            <div class="review-item d-flex">
                                <div class="reviewer-avatar">
                                    ${fn:substring(r.userFullName, 0, 1)}
                                </div>
                                <div class="review-content">
                                    <div class="review-header">
                                        <div>
                                            <div class="reviewer-name">${r.userFullName}</div>
                                            <div class="text-warning" style="font-size: 0.9rem;">
                                                <c:forEach begin="1" end="${r.rating}">
                                                    <i class="bi bi-star-fill"></i>
                                                </c:forEach>
                                                <c:forEach begin="${r.rating + 1}" end="5">
                                                    <i class="bi bi-star"></i>
                                                </c:forEach>
                                            </div>
                                        </div>
                                        <div class="review-date">
                                            <fmt:formatDate value="${r.createdAt}" pattern="MMM dd, yyyy"/>
                                        </div>
                                    </div>

                                    <div class="review-text">
                                        ${r.comment}
                                    </div>

                                    <!-- Actions: Like, Reply -->
                                    <div class="review-actions">
                                        <a href="javascript:void(0)" onclick="submitLike(${r.id}, ${p.id})" class="action-btn ${r.likedByCurrentUser ? 'active' : ''}">
                                            <i class="bi bi-hand-thumbs-up${r.likedByCurrentUser ? '-fill' : ''}"></i> Helpful (${r.likeCount})
                                        </a>
                                        <c:if test="${not empty sessionScope.user}">
                                            <a href="javascript:void(0)" class="action-btn" onclick="toggleReplyForm(${r.id})">
                                                <i class="bi bi-chat"></i> Reply
                                            </a>
                                        </c:if>
                                    </div>

                                    <!-- Reply Form -->
                                    <div id="reply-form-${r.id}" class="mt-3 d-none">
                                        <form action="${ctx}/product-detail" method="post" class="d-flex gap-2">
                                            <input type="hidden" name="action" value="reply">
                                            <input type="hidden" name="productId" value="${p.id}">
                                            <input type="hidden" name="reviewId" value="${r.id}">
                                            <input type="text" name="comment" class="form-control form-control-sm" placeholder="Write a reply..." required>
                                            <button class="btn btn-primary btn-sm" type="submit">Send</button>
                                        </form>
                                    </div>

                                    <!-- Replies -->
                                    <c:if test="${not empty r.replies}">
                                        <div class="reply-box">
                                            <c:forEach items="${r.replies}" var="reply">
                                                <div class="reply-item">
                                                    <div class="d-flex justify-content-between mb-1">
                                                        <span class="fw-bold small text-dark">${reply.userFullName}</span>
                                                        <small class="text-muted" style="font-size: 0.75rem"><fmt:formatDate value="${reply.createdAt}" pattern="MMM dd, yyyy"/></small>
                                                    </div>
                                                    <div class="small text-secondary text-break">${reply.comment}</div>
                                                </div>
                                            </c:forEach>
                                        </div>
                                    </c:if>
                                </div>
                            </div>
                        </c:forEach>

                        <c:if test="${empty reviews}">
                            <div class="text-center py-5">
                                <div class="text-muted mb-3"><i class="bi bi-chat-square-text" style="font-size: 3rem; opacity: 0.3;"></i></div>
                                <h6 class="text-secondary">No reviews yet</h6>
                                <p class="text-muted small">Be the first to share your thoughts about this product!</p>
                            </div>
                        </c:if>
                    </div>
                </div>
            </div>
        </div>
    </c:if>
</div>

<!-- ========== FOOTER ========== -->
<footer class="bg-dark text-light mt-4 pt-4 pb-3">
    <div class="container">
        <div class="row small">
            <div class="col-md-4 mb-3">
                <h6 class="fw-bold">About ShopHub</h6>
                <a href="#" class="footer-link d-block mb-1">About Us</a>
                <a href="#" class="footer-link d-block mb-1">Careers</a>
                <a href="#" class="footer-link d-block mb-1">Promotions</a>
            </div>
            <div class="col-md-4 mb-3">
                <h6 class="fw-bold">Customer Support</h6>
                <a href="#" class="footer-link d-block mb-1">Shopping Guide</a>
                <a href="#" class="footer-link d-block mb-1">Warranty Policy</a>
                <a href="#" class="footer-link d-block mb-1">Return & Refund Policy</a>
            </div>
            <div class="col-md-4 mb-3">
                <h6 class="fw-bold">Contact</h6>
                <a href="#" class="footer-link d-block mb-1">Hotline: 1800 xxxx</a>
                <a href="#" class="footer-link d-block mb-1">Email: support@shophub.vn</a>
            </div>
        </div>

        <div class="text-center text-secondary mt-2 small">
            © 2025 ShopHub. All rights reserved.
        </div>
    </div>
</footer>

<!-- Full Specs Modal -->
<div class="modal fade" id="specsModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-dialog-scrollable">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title fw-bold">Detailed Technical Specifications</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body">
                <c:choose>
                    <c:when test="${not empty specGroups}">
                        <c:forEach items="${specGroups}" var="g">
                            <div class="mb-2">
                                <div class="fw-bold text-primary text-uppercase small">${g.name}</div>
                                <table class="table table-striped table-sm">
                                    <tbody>
                                        <c:forEach items="${g.items}" var="s">
                                            <tr>
                                                <th style="width: 35%">${s.attributeName}</th>
                                                <td>
                                                    <c:choose>
                                                        <c:when test="${not empty s.valueText}">
                                                            ${s.valueText} <c:if test="${not empty s.unit}">${s.unit}</c:if>
                                                        </c:when>
                                                        <c:when test="${not empty s.valueNumber}">
                                                            <c:choose>
                                                                <c:when test="${s.valueNumber == 0}">
                                                                    Updating
                                                                </c:when>
                                                                <c:otherwise>
                                                                    ${fn:replace(s.valueNumber.toString(), '.00', '')} <c:if test="${not empty s.unit}">${s.unit}</c:if>
                                                                </c:otherwise>
                                                            </c:choose>
                                                        </c:when>
                                                        <c:otherwise>${s.valueBool ? 'Yes' : 'No'}</c:otherwise>
                                                    </c:choose>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </c:forEach>
                    </c:when>
                    <c:when test="${not empty specs}">
                        <table class="table table-striped">
                            <tbody>
                                <c:forEach items="${specs}" var="s">
                                    <tr>
                                        <th style="width: 35%">${s.attributeName}</th>
                                        <td>${s.valueText != null ? s.valueText : s.valueNumber}</td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </c:when>
                </c:choose>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script>
    // Auto-hide floating alerts after 3 seconds (if any)
    (function () {
        function autoHide(id) {
            const el = document.getElementById(id);
            if (!el) return;
            setTimeout(() => {
                el.classList.add('fade', 'show');
                el.style.opacity = '0';
                setTimeout(() => el.remove(), 300);
            }, 3000);
        }

        autoHide('addedAlert');
        autoHide('stockOutAlert');
        autoHide('maxAlert');
    })();

    function changeImage(element, src) {
        // Update main image
        document.getElementById('mainImage').src = src;

        // Update active class on thumbnails
        document.querySelectorAll('.thumb-item').forEach(el => el.classList.remove('active'));
        element.classList.add('active');
    }

    function toggleReplyForm(reviewId) {
        var form = document.getElementById('reply-form-' + reviewId);
        if (form.classList.contains('d-none')) {
            form.classList.remove('d-none');
        } else {
            form.classList.add('d-none');
        }
    }

    function submitLike(reviewId, productId) {
        var form = document.createElement('form');
        form.method = 'POST';
        form.action = '${ctx}/product-detail';

        var inputAction = document.createElement('input');
        inputAction.type = 'hidden';
        inputAction.name = 'action';
        inputAction.value = 'like';
        form.appendChild(inputAction);

        var inputReview = document.createElement('input');
        inputReview.type = 'hidden';
        inputReview.name = 'reviewId';
        inputReview.value = reviewId;
        form.appendChild(inputReview);

        var inputProduct = document.createElement('input');
        inputProduct.type = 'hidden';
        inputProduct.name = 'productId';
        inputProduct.value = productId;
        form.appendChild(inputProduct);

        document.body.appendChild(form);
        form.submit();
    }
</script>

</body>
</html>
