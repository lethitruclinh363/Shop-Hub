<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<c:set var="ctx" value="${pageContext.request.contextPath}" />
<fmt:setLocale value="vi_VN"/>
<c:set var="cartCount" value="${sessionScope.cartCount != null ? sessionScope.cartCount : 0}" />

<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>ShopHub - Home Page</title>

    <!-- BOOTSTRAP 5 CDN -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet"/>

    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    <style>
        body { background-color: #f5f5f5; }

        .floating-alert {
            position: fixed;
            bottom: 16px;
            right: 16px;
            z-index: 1080;
            min-width: 260px;
            box-shadow: 0 6px 18px rgba(0,0,0,0.12);
            border-left: 4px solid #16a34a;
        }

        .hero-banner {
            background: linear-gradient(90deg, #312e81, #7c3aed);
            color: #fff;
            border-radius: 0.75rem;
        }

        .hero-banner h1 { font-size: 1.7rem; }

        .product-name {
            font-size: 0.95rem;
            font-weight: 600;
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
            overflow: hidden;
            min-height: 2.4rem;
        }

        .product-price { color: #4f46e5; font-weight: 700; }

        .product-price-old {
            font-size: 0.8rem;
            color: #9ca3af;
            text-decoration: line-through;
        }

        .product-short {
            font-size: 0.85rem;
            color: #4b5563;
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
            overflow: hidden;
            min-height: 2.2rem;
        }

        .footer-link {
            color: #9ca3af;
            text-decoration: none;
            font-size: 0.9rem;
        }
        .footer-link:hover { color: #e5e7eb; }

        .home-link {
            color: #6a32d9;
            font-weight: 600;
            text-decoration: none;
        }
        .home-link:hover { color: #5a2cc3; }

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
    </style>
</head>

<body class="d-flex flex-column min-vh-100">

<!-- ========== NAVBAR ========== -->
<nav class="navbar navbar-expand-lg navbar-dark bg-primary">
    <div class="container">
        <a class="navbar-brand fw-bold" href="${ctx}/home">ShopHub</a>

        <!-- Category toggle (collapse) -->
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
                    <a class="d-flex align-items-center text-decoration-none" href="${ctx}/profile" title="Tài khoản: ${sessionScope.user.fullName}">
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
                <span id="cartCountBadge-home"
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
        ❌ The product is out of stock!
    </div>
</c:if>

<c:if test="${param.error == 'max'}">
    <div class="alert alert-warning floating-alert" id="maxAlert">
        ⚠️ You can only purchase up to 5 of this product!
    </div>
</c:if>

<main class="flex-grow-1">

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

<c:if test="${empty param.q}">
    <div class="container py-2">
        <nav aria-label="breadcrumb">
            <ol class="breadcrumb">
                <li class="breadcrumb-item">
                    <a href="${ctx}/home" class="home-link"><i class="bi bi-house-fill"></i> Home</a>
                </li>
                <li class="breadcrumb-item d-none"></li>
                <c:if test="${not empty currentCategory}">
                    <li class="breadcrumb-item">
                        <a href="${ctx}/products?categoryId=${currentCategory.id}">${currentCategory.name}</a>
                    </li>
                </c:if>
                <c:if test="${not empty currentBrand}">
                    <li class="breadcrumb-item">
                        <a href="${ctx}/products?categoryId=${currentCategory.id}&brandId=${currentBrand.id}">${currentBrand.name}</a>
                    </li>
                </c:if>
                <c:if test="${not empty currentSeries}">
                    <li class="breadcrumb-item active" aria-current="page">
                        <a href="${ctx}/products?categoryId=${currentCategory.id}&brandId=${currentBrand.id}&seriesId=${currentSeries.id}">
                            ${currentSeries.name}
                        </a>
                    </li>
                </c:if>
            </ol>
        </nav>
    </div>
</c:if>

<!-- ========== CATEGORY PANEL (MEGA MENU) ========== -->
<div class="collapse bg-white border shadow-sm" id="categoryCollapse"
     style="position: fixed; top: 64px; left: 50%; transform: translateX(-50%); width: 1000px; max-width: 95%; z-index: 1050; border-radius: 12px; box-shadow: 0 10px 30px rgba(0,0,0,.15); max-height: 70vh; overflow: auto;">
    <div class="container py-4">
        <div class="row">
            <!-- Left: Categories -->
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

            <!-- Right: Brands -->
            <div class="col-md-9">
                <div class="tab-content ps-3" id="nav-tabContent">
                    <c:forEach var="c" items="${categories}" varStatus="status">
                        <div class="tab-pane fade ${status.first ? 'show active' : ''}"
                             id="list-cat-${c.id}"
                             role="tabpanel"
                             aria-labelledby="list-cat-${c.id}-list">

                            <div class="d-flex justify-content-between align-items-center mb-3 border-bottom pb-2">
                                <h5 class="fw-bold text-dark m-0">Brands for ${c.name}</h5>
                                <a href="${ctx}/products?categoryId=${c.id}" class="text-decoration-none small fw-bold">
                                    View all ${c.name} &rarr;
                                </a>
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

<style>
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
</style>

<!-- ========== BANNER ========== -->
<div class="container my-4">
    <div class="hero-banner p-3 p-md-4 d-flex justify-content-between align-items-center">
        <div>
            <h1 class="mb-2">Tet 2026 Promotion</h1>
            <p class="mb-0">Buy phones & laptops — Save up to 3,000,000₫, 0% installment*</p>
        </div>
        <div class="fs-1">📱💻</div>
    </div>
</div>

<!-- ========== BRAND LIST (FILTER) ========== -->
<c:if test="${not empty param.categoryId and not empty brandsForCategory}">
    <div class="container mb-4">
        <h5 class="fw-bold mb-3 text-secondary">Choose a brand:</h5>
        <div class="d-flex flex-wrap gap-2">
            <a href="${ctx}/products?categoryId=${param.categoryId}"
               class="btn btn-sm ${empty param.brandId ? 'btn-primary' : 'btn-outline-primary'} rounded-pill px-3">All</a>
            <c:forEach var="b" items="${brandsForCategory}">
                <a href="${ctx}/products?categoryId=${param.categoryId}&brandId=${b.id}"
                   class="btn btn-sm ${param.brandId == b.id ? 'btn-primary' : 'btn-outline-primary'} rounded-pill px-3">${b.name}</a>
            </c:forEach>
        </div>
    </div>
</c:if>

<c:if test="${not empty param.categoryId and not empty param.brandId and not empty seriesList}">
    <div class="container mb-4">
        <h5 class="fw-bold mb-3 text-secondary">Choose a product series:</h5>
        <div class="d-flex flex-wrap gap-2">
            <a href="${ctx}/products?categoryId=${param.categoryId}&brandId=${param.brandId}"
               class="btn btn-sm ${empty param.seriesId ? 'btn-primary' : 'btn-outline-primary'} rounded-pill px-3">All</a>
            <c:forEach var="s" items="${seriesList}">
                <a href="${ctx}/products?categoryId=${param.categoryId}&brandId=${param.brandId}&seriesId=${s.id}"
                   class="btn btn-sm ${param.seriesId == s.id ? 'btn-primary' : 'btn-outline-primary'} rounded-pill px-3">${s.name}</a>
            </c:forEach>
        </div>
    </div>
</c:if>

<!-- NOTE: Keeping your existing filter + product rendering logic intact.
     Only translated visible Vietnamese texts below. -->
<c:if test="${not empty param.categoryId}">
    <div class="container mb-4">
        <div class="row g-3">
            <div class="col-md-3">
                <div class="card shadow-sm sticky-top" style="top:1rem;">
                    <div class="card-body">
                        <h6 class="fw-bold mb-2">Filters</h6>

                        <form method="get" action="${ctx}/home" class="small">
                            <input type="hidden" name="categoryId" value="${param.categoryId}"/>
                            <input type="hidden" name="brandId" value="${param.brandId}"/>

                            <div class="mb-2">
                                <label class="form-label">Price range</label>
                                <div class="d-flex gap-2">
                                    <c:choose>
                                        <c:when test="${param.categoryId == 1}">
                                            <input type="number" class="form-control form-control-sm" name="minPrice" placeholder="000000"
                                                   value="${empty currentMinPrice ? 5490000 : currentMinPrice}" min="5490000" max="18990000"/>
                                            <input type="number" class="form-control form-control-sm" name="maxPrice" placeholder="000000"
                                                   value="${empty currentMaxPrice ? 18990000 : currentMaxPrice}" min="5490000" max="18990000"/>
                                        </c:when>
                                        <c:when test="${param.categoryId == 2}">
                                            <input type="number" class="form-control form-control-sm" name="minPrice" placeholder="000000"
                                                   value="${empty currentMinPrice ? 6790000 : currentMinPrice}" min="6790000" max="18599000"/>
                                            <input type="number" class="form-control form-control-sm" name="maxPrice" placeholder="000000"
                                                   value="${empty currentMaxPrice ? 18599000 : currentMaxPrice}" min="6790000" max="18599000"/>
                                        </c:when>
                                        <c:when test="${param.categoryId == 3}">
                                            <input type="number" class="form-control form-control-sm" name="minPrice" placeholder="000000"
                                                   value="${empty currentMinPrice ? 16490000 : currentMinPrice}" min="16490000" max="46990000"/>
                                            <input type="number" class="form-control form-control-sm" name="maxPrice" placeholder="000000"
                                                   value="${empty currentMaxPrice ? 46990000 : currentMaxPrice}" min="16490000" max="46990000"/>
                                        </c:when>
                                        <c:when test="${param.categoryId == 4}">
                                            <input type="number" class="form-control form-control-sm" name="minPrice" placeholder="000000"
                                                   value="${empty currentMinPrice ? 99000 : currentMinPrice}" min="99000" max="4490000"/>
                                            <input type="number" class="form-control form-control-sm" name="maxPrice" placeholder="000000"
                                                   value="${empty currentMaxPrice ? 4490000 : currentMaxPrice}" min="99000" max="4490000"/>
                                        </c:when>
                                        <c:otherwise>
                                            <input type="number" class="form-control form-control-sm" name="minPrice" placeholder="${priceMin}"
                                                   value="${currentMinPrice}" min="0"/>
                                            <input type="number" class="form-control form-control-sm" name="maxPrice" placeholder="${priceMax}"
                                                   value="${currentMaxPrice}" min="0"/>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </div>

                            <div class="mb-2">
                                <label class="form-label">Attributes</label>
                                <select name="attrCode" class="form-select form-select-sm">
                                    <option value="">-- select --</option>
                                    <c:forEach var="entry" items="${facets}">
                                        <option value="${entry.key}" ${currentAttrCode == entry.key ? 'selected' : ''}>
                                            ${facetNames[entry.key] != null ? facetNames[entry.key] : entry.key}
                                        </option>
                                    </c:forEach>
                                </select>

                                <c:if test="${not empty currentAttrCode}">
                                    <select name="attrValue" class="form-select form-select-sm mt-2">
                                        <c:forEach var="v" items="${facets[currentAttrCode]}">
                                            <option value="${v}" ${currentAttrValue == v ? 'selected' : ''}>${v}</option>
                                        </c:forEach>
                                    </select>
                                </c:if>
                            </div>

                            <div class="d-flex gap-2">
                                <button class="btn btn-primary btn-sm" type="submit">Apply</button>
                                <a class="btn btn-outline-secondary btn-sm"
                                   href="${ctx}/products?categoryId=${param.categoryId}&brandId=${param.brandId}">Clear</a>
                            </div>
                        </form>

                        <c:if test="${not empty facets}">
                            <div class="mt-3">
                                <c:forEach var="entry" items="${facets}">
                                    <div class="mt-1">${facetNames[entry.key] != null ? facetNames[entry.key] : entry.key}:</div>
                                    <div class="d-flex flex-wrap gap-2 mt-1">
                                        <c:forEach var="v" items="${entry.value}">
                                            <a class="badge bg-light text-dark border"
                                               href="${ctx}/products?categoryId=${param.categoryId}&brandId=${param.brandId}&attrCode=${entry.key}&attrValue=${v}">
                                                ${v}
                                            </a>
                                        </c:forEach>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:if>
                    </div>
                </div>
            </div>

            <div class="col-md-9">
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <h2 class="h5 m-0">
                        <c:choose>
                            <c:when test="${not empty param.q}">Search results: "${param.q}"</c:when>
                            <c:when test="${not empty param.brandId}">Product List</c:when>
                            <c:otherwise>New Products</c:otherwise>
                        </c:choose>
                    </h2>
                    <c:if test="${not empty param.brandId or not empty param.categoryId}">
                        <span class="badge bg-secondary">${totalProducts} products</span>
                    </c:if>
                </div>

                <div class="row g-3">
                    <c:forEach var="p" items="${latestProducts}">
                        <div class="col-12 col-sm-6 col-md-4 col-lg-3">
                            <div class="card h-100 shadow-sm" onclick="window.location='${ctx}/product-detail?id=${p.id}'" style="cursor:pointer;">
                                <c:choose>
                                    <c:when test="${not empty p.thumbnailUrl}">
                                        <img src="${p.thumbnailUrl}" class="card-img-top img-fluid"
                                             style="object-fit:contain;height:230px;background:#f1f1f1;" alt="${p.name}"/>
                                    </c:when>
                                    <c:otherwise>
                                        <img src="https://via.placeholder.com/500x230?text=No+Image" class="card-img-top img-fluid"
                                             style="object-fit:contain;height:230px;background:#f1f1f1;" alt="${p.name}"/>
                                    </c:otherwise>
                                </c:choose>

                                <div class="card-body d-flex flex-column">
                                    <h5 class="product-name mb-1">${p.name}</h5>

                                    <c:if test="${p.status == 1 and p.quantity != null and p.quantity > 0}">
                                        <div class="mb-1" style="display:flex;flex-direction:column;line-height:1.2;">
                                            <c:choose>
                                                <c:when test="${not empty p.salePrice and p.salePrice > 0}">
                                                    <div class="product-price-old text-muted text-decoration-line-through">
                                                        <fmt:formatNumber value="${p.basePrice}" type="number" groupingUsed="true" maxFractionDigits="0"/>đ
                                                    </div>
                                                    <div class="product-price">
                                                        <fmt:formatNumber value="${p.salePrice}" type="number" groupingUsed="true" maxFractionDigits="0"/>đ
                                                    </div>
                                                </c:when>
                                                <c:otherwise>
                                                    <div class="product-price">
                                                        <fmt:formatNumber value="${p.basePrice}" type="number" groupingUsed="true" maxFractionDigits="0"/>đ
                                                    </div>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>
                                    </c:if>

                                    <p class="product-short mb-2">
                                        <c:out value="${p.shortDesc != null ? p.shortDesc : 'No description yet'}"/>
                                    </p>

                                    <div class="mt-auto d-flex justify-content-between align-items-center">
                                        <small class="text-muted">In stock: ${p.quantity}</small>
                                        <div class="d-flex gap-2">
                                            <a class="btn btn-sm btn-primary" href="${ctx}/product-detail?id=${p.id}" onclick="event.stopPropagation()">Details</a>
                                            <a class="btn btn-sm btn-success" href="${ctx}/cart?service=add&productId=${p.id}" onclick="event.stopPropagation()">Add</a>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </c:forEach>

                    <c:if test="${empty latestProducts}">
                        <div class="col-12">
                            <div class="alert alert-info mb-0">No products available.</div>
                        </div>
                    </c:if>
                </div>

                <c:if test="${totalPages > 1}">
                    <nav class="mt-4">
                        <ul class="pagination justify-content-center">
                            <c:forEach begin="1" end="${totalPages}" var="i">
                                <li class="page-item ${currentPage == i ? 'active' : ''}">
                                    <a class="page-link"
                                       href="${ctx}/home?q=${currentKeyword}&categoryId=${currentCategoryId}&brandId=${currentBrandId}&seriesId=${currentSeriesId}&page=${i}">
                                        ${i}
                                    </a>
                                </li>
                            </c:forEach>
                        </ul>
                    </nav>
                </c:if>
            </div>
        </div>
    </div>
</c:if>

<!-- ========== HOME PRODUCT LIST (NO CATEGORY SELECTED) ========== -->
<c:if test="${empty param.categoryId}">
    <div class="container mb-4">
        <div class="d-flex justify-content-between align-items-center mb-3">
            <h2 class="h5 m-0">
                <c:choose>
                    <c:when test="${not empty param.q}">Search results: "${param.q}"</c:when>
                    <c:otherwise>New Products</c:otherwise>
                </c:choose>
            </h2>
        </div>

        <div class="row g-3">
            <c:forEach var="p" items="${latestProducts}">
                <div class="col-12 col-sm-6 col-md-4 col-lg-3">
                    <div class="card h-100 shadow-sm" onclick="window.location='${ctx}/product-detail?id=${p.id}'" style="cursor:pointer;">
                        <c:choose>
                            <c:when test="${not empty p.thumbnailUrl}">
                                <img src="${p.thumbnailUrl}" class="card-img-top img-fluid"
                                     style="object-fit:contain;height:230px;background:#f1f1f1;" alt="${p.name}"/>
                            </c:when>
                            <c:otherwise>
                                <img src="https://via.placeholder.com/500x230?text=No+Image" class="card-img-top img-fluid"
                                     style="object-fit:contain;height:230px;background:#f1f1f1;" alt="${p.name}"/>
                            </c:otherwise>
                        </c:choose>

                        <div class="card-body d-flex flex-column">
                            <h5 class="product-name mb-1">${p.name}</h5>

                            <c:if test="${p.status == 1 and p.quantity != null and p.quantity > 0}">
                                <div class="mb-1" style="display:flex;flex-direction:column;line-height:1.2;">
                                    <c:choose>
                                        <c:when test="${not empty p.salePrice and p.salePrice > 0}">
                                            <div class="product-price-old text-muted text-decoration-line-through">
                                                <fmt:formatNumber value="${p.basePrice}" type="number" groupingUsed="true" maxFractionDigits="0"/>đ
                                            </div>
                                            <div class="product-price">
                                                <fmt:formatNumber value="${p.salePrice}" type="number" groupingUsed="true" maxFractionDigits="0"/>đ
                                            </div>
                                        </c:when>
                                        <c:otherwise>
                                            <div class="product-price">
                                                <fmt:formatNumber value="${p.basePrice}" type="number" groupingUsed="true" maxFractionDigits="0"/>đ
                                            </div>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </c:if>

                            <p class="product-short mb-2">
                                <c:out value="${p.shortDesc != null ? p.shortDesc : 'No description yet'}"/>
                            </p>

                            <div class="mt-auto d-flex justify-content-between align-items-center">
                                <!-- Buttons commented out in your original -->
                            </div>
                        </div>
                    </div>
                </div>
            </c:forEach>

            <c:if test="${empty latestProducts}">
                <div class="col-12">
                    <div class="alert alert-info mb-0">No products available.</div>
                </div>
            </c:if>
        </div>

        <c:if test="${totalPages > 1}">
            <nav class="mt-4">
                <ul class="pagination justify-content-center">
                    <c:choose>
                        <c:when test="${currentPage > 1}">
                            <li class="page-item">
                                <a class="page-link" href="${ctx}/home?q=${currentKeyword}&page=${currentPage - 1}">«</a>
                            </li>
                        </c:when>
                        <c:otherwise>
                            <li class="page-item disabled"><span class="page-link">«</span></li>
                        </c:otherwise>
                    </c:choose>

                    <c:forEach begin="1" end="${totalPages}" var="i">
                        <li class="page-item ${currentPage == i ? 'active' : ''}">
                            <a class="page-link" href="${ctx}/home?q=${currentKeyword}&page=${i}">${i}</a>
                        </li>
                    </c:forEach>

                    <c:choose>
                        <c:when test="${currentPage < totalPages}">
                            <li class="page-item">
                                <a class="page-link" href="${ctx}/home?q=${currentKeyword}&page=${currentPage + 1}">»</a>
                            </li>
                        </c:when>
                        <c:otherwise>
                            <li class="page-item disabled"><span class="page-link">»</span></li>
                        </c:otherwise>
                    </c:choose>
                </ul>
            </nav>
        </c:if>
    </div>
</c:if>

</main>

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

<!-- BOOTSTRAP JS -->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script>
    // Auto-hide toast alerts after 3 seconds (if any)
    (function(){
        function autoHide(id) {
            var el = document.getElementById(id);
            if(!el) return;
            setTimeout(function () {
                el.classList.add('fade', 'show');
                el.style.opacity = '0';
                setTimeout(function(){ el.remove(); }, 300);
            }, 3000);
        }

        autoHide('addedAlert');
        autoHide('stockOutAlert');
        autoHide('maxAlert');
    })();

    (function(){
        var panel = document.getElementById('categoryCollapse');
        var btn = document.querySelector('[data-bs-target="#categoryCollapse"]');
        document.addEventListener('click', function(e){
            if(!panel.classList.contains('show')) return;
            if(panel.contains(e.target)) return;
            if(btn && btn.contains(e.target)) return;
            var collapse = bootstrap.Collapse.getOrCreateInstance(panel);
            collapse.hide();
        });
    })();
</script>
</body>
</html>
