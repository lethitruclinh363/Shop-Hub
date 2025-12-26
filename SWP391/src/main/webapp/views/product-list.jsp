<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Products - ShopHub</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet"/>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    <!-- Reuse CSS from home.jsp + add a bit for the list -->
    <style>
        body {
            box-sizing: border-box;
            margin: 0;
            padding: 0;
            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
            background: #f8f9fa;
            color: #2d3748;
        }

        * { box-sizing: border-box; }

        header {
            background: #ffffff;
            padding: 1.5rem 2rem;
            box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
            position: sticky;
            top: 0;
            z-index: 100;
        }

        .header-content {
            max-width: 1200px;
            margin: 0 auto;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }

        .logo {
            font-size: 1.75rem;
            font-weight: 700;
            color: #2d3748;
        }

        nav {
            display: flex;
            gap: 2rem;
            align-items: center;
        }

        nav a {
            color: #4a5568;
            text-decoration: none;
            font-weight: 500;
            transition: color 0.3s ease;
        }

        nav a:hover { color: #2d3748; }

        main { padding: 3rem 2rem 4rem 2rem; }

        .container {
            max-width: 1200px;
            margin: 0 auto;
        }

        /* ===== Filter bar ===== */
        .products-header {
            display: flex;
            justify-content: space-between;
            align-items: flex-end;
            margin-bottom: 1.5rem;
            gap: 1.5rem;
            flex-wrap: wrap;
        }

        .products-header h1 {
            margin: 0;
            font-size: 2rem;
        }

        .products-header span {
            font-size: 0.95rem;
            color: #718096;
        }

        .filter-form {
            display: flex;
            flex-wrap: wrap;
            gap: 0.75rem;
            background: #ffffff;
            padding: 1rem 1.25rem;
            border-radius: 10px;
            box-shadow: 0 2px 8px rgba(0, 0, 0, 0.03);
            margin-bottom: 2rem;
        }

        .filter-form input[type="text"],
        .filter-form input[type="number"],
        .filter-form select {
            padding: 0.45rem 0.75rem;
            border-radius: 6px;
            border: 1px solid #cbd5e0;
            min-width: 150px;
            font-size: 0.9rem;
        }

        .filter-form button {
            padding: 0.5rem 1.2rem;
            border-radius: 999px;
            border: none;
            background: #667eea;
            color: #ffffff;
            font-size: 0.9rem;
            font-weight: 600;
            cursor: pointer;
        }

        .filter-form button:hover { background: #5a67d8; }

        .form-label { font-weight: 600; color: #2d3748; }
        .facet-title { font-weight: 700; color: #2d3748; }
        .facet-chips .chip {
            display: inline-block;
            padding: 0.35rem 0.7rem;
            border-radius: 20px;
            border: 1px solid #e2e8f0;
            background: #ffffff;
            color: #374151;
            text-decoration: none;
            font-size: 0.9rem;
            font-weight: 500;
            box-shadow: 0 1px 2px rgba(0,0,0,0.04);
        }
        .facet-chips .chip:hover {
            border-color: #a3bffa;
            background: #f8faff;
            color: #4f46e5;
        }
        .facet-chips .chip-active {
            border-color: #6a32d9;
            background: #f2ecff;
            color: #6a32d9;
        }

        /* ===== Product grid ===== */
        .product-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
            gap: 1.75rem;
        }

        .product-card {
            background: #ffffff;
            border-radius: 12px;
            padding: 1.4rem;
            box-shadow: 0 4px 10px rgba(0, 0, 0, 0.05);
            display: flex;
            flex-direction: column;
            transition: transform 0.2s ease, box-shadow 0.2s ease;
        }

        .product-card:hover {
            transform: translateY(-3px);
            box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
        }

        .product-image-wrapper {
            width: 100%;
            padding-top: 75%;
            border-radius: 10px;
            background: #edf2f7;
            margin-bottom: 1rem;
            position: relative;
            overflow: hidden;
        }

        .product-image-wrapper img {
            position: absolute;
            inset: 0;
            width: 100%;
            height: 100%;
            object-fit: contain;
        }

        .product-name {
            font-size: 1.05rem;
            font-weight: 600;
            margin: 0 0 0.5rem 0;
            color: #2d3748;
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
            overflow: hidden;
            min-height: 2.6rem;
        }

        .product-price {
            font-weight: 700;
            color: #4f46e5;
            margin-bottom: 0.25rem;
        }
        .inactive-badge {
            display: inline-block;
            background: #ef4444;
            color: #ffffff;
            font-size: 0.75rem;
            border-radius: 999px;
            padding: 2px 8px;
            margin-bottom: 6px;
        }

        .product-base-price {
            font-size: 0.9rem;
            color: #a0aec0;
            text-decoration: line-through;
            margin-left: 0.5rem;
        }

        .product-desc {
            font-size: 0.9rem;
            color: #4a5568;
            flex: 1;
            margin-bottom: 0.75rem;
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
            overflow: hidden;
            min-height: 2.4rem;
        }

        .product-actions {
            display: flex;
            justify-content: space-between;
            align-items: center;
        }

        .btn-details {
            padding: 0.4rem 1.1rem;
            border-radius: 999px;
            border: none;
            background: #667eea;
            color: #ffffff;
            font-size: 0.85rem;
            font-weight: 600;
            cursor: pointer;
            text-decoration: none;
        }

        .btn-details:hover { background: #5a67d8; }

        .home-link {
            color:#6a32d9;
            font-weight:600;
            text-decoration:none;
        }
        .home-link:hover { color:#5a2cc3; }

        .product-tag {
            font-size: 0.7rem;
            text-transform: uppercase;
            letter-spacing: .05em;
            color: #718096;
        }

        /* ===== Pagination ===== */
        .pagination {
            margin-top: 2.5rem;
            display: flex;
            justify-content: center;
            gap: 0.4rem;
            flex-wrap: wrap;
        }

        .pagination a,
        .pagination span {
            min-width: 34px;
            text-align: center;
            padding: 0.4rem 0.7rem;
            border-radius: 8px;
            font-size: 0.9rem;
            text-decoration: none;
            border: 1px solid #e2e8f0;
            color: #4a5568;
        }

        .pagination a:hover { background: #edf2f7; }

        .pagination .active {
            background: #667eea;
            color: #ffffff;
            border-color: #667eea;
        }

        .pagination .disabled {
            opacity: 0.4;
            cursor: default;
        }

        @media (max-width: 768px) {
            main { padding: 2rem 1rem 3rem 1rem; }
            .products-header {
                flex-direction: column;
                align-items: flex-start;
            }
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
    </style>
</head>
<body>

<c:set var="ctx" value="${pageContext.request.contextPath}" />
<fmt:setLocale value="en_US"/>

<nav class="navbar navbar-expand-lg navbar-dark bg-primary">
    <div class="container">
        <a class="navbar-brand fw-bold" href="${ctx}/home">ShopHub</a>

        <button class="btn btn-outline-light ms-2 me-3" type="button" data-bs-toggle="collapse" data-bs-target="#categoryCollapse">
            ☰ Categories
        </button>

        <form class="d-flex flex-grow-1" action="${ctx}/home" method="get">
            <input class="form-control me-2" type="text" name="q" placeholder="Search phones, laptops, accessories..." value="${param.q}">
            <button class="btn btn-light" type="submit">Search</button>
        </form>

        <div class="ms-3 d-flex gap-2 align-items-center">
            <c:choose>
                <c:when test="${not empty sessionScope.user}">
                    <c:if test="${sessionScope.user.role != null && sessionScope.user.role.name == 'ADMIN'}">
                        <a class="btn btn-light btn-sm d-flex align-items-center gap-1 fw-bold me-2" href="${ctx}/admin" title="Admin Dashboard" style="color: #4f46e5;">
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
                <span id="cartCountBadge-products"
                      class="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger ${sessionScope.cartCount == null || sessionScope.cartCount == 0 ? 'd-none' : ''}">
                    ${sessionScope.cartCount}
                </span>
            </a>
        </div>
    </div>
</nav>

<div class="bg-primary">
    <div class="container d-flex flex-wrap align-items-center gap-3">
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

<div class="collapse bg-white border-bottom shadow-sm" id="categoryCollapse" style="position: absolute; width: 100%; z-index: 999; left: 0;">
    <div class="container py-4">
        <div class="row">
            <div class="col-md-3 border-end">
                <div class="list-group list-group-flush" id="megaMenuTabs" role="tablist">
                    <c:forEach var="c" items="${categories}" varStatus="status">
                        <a class="list-group-item list-group-item-action d-flex justify-content-between align-items-center ${status.first ? 'active' : ''}"
                           id="list-cat-${c.id}-list" data-bs-toggle="list" href="#list-cat-${c.id}" role="tab" aria-controls="list-cat-${c.id}">
                            <span class="fw-semibold">${c.name}</span>
                            <span class="small">›</span>
                        </a>
                    </c:forEach>
                    <c:if test="${empty categories}">
                        <div class="p-2 text-muted">Categories are being updated...</div>
                    </c:if>
                </div>
            </div>
            <div class="col-md-9">
                <div class="tab-content ps-3" id="nav-tabContent">
                    <c:forEach var="c" items="${categories}" varStatus="status">
                        <div class="tab-pane fade ${status.first ? 'show active' : ''}" id="list-cat-${c.id}" role="tabpanel" aria-labelledby="list-cat-${c.id}-list">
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

<main>
    <div class="container">
        <div class="products-header">
            <nav aria-label="breadcrumb" class="my-2">
                <ol class="breadcrumb mb-0 small">
                    <li class="breadcrumb-item">
                        <a href="${ctx}/home"><i class="bi bi-house-door-fill"></i> Home </a>
                    </li>
                    <c:if test="${not empty currentCategory}">
                        <li class="breadcrumb-item">
                            <a href="${ctx}/products?categoryId=${currentCategory.id}">${currentCategory.name}</a>
                        </li>
                    </c:if>
                    <c:if test="${not empty currentBrand}">
                        <li class="breadcrumb-item">
                            <a href="${ctx}/products?categoryId=${currentCategory != null ? currentCategory.id : ''}&brandId=${currentBrand.id}">${currentBrand.name}</a>
                        </li>
                    </c:if>
                    <c:if test="${not empty currentSeries}">
                        <li class="breadcrumb-item">
                            <a href="${ctx}/products?categoryId=${currentCategory != null ? currentCategory.id : ''}&brandId=${currentBrand != null ? currentBrand.id : ''}&seriesId=${currentSeries.id}">${currentSeries.name}</a>
                        </li>
                    </c:if>
                </ol>
            </nav>
            <div>
                <c:if test="${totalProducts > 0}">There are ${totalProducts} products</c:if>
                <c:if test="${empty totalProducts || totalProducts == 0}">No products available yet</c:if>
            </div>
        </div>

        <div class="row g-3">
            <div class="col-md-3">
                <div class="card shadow-sm" style="position:sticky; top:1rem; max-height: calc(100vh - 2rem); overflow-y: auto;">
                    <div class="card-body">
                        <form method="get" action="${ctx}/products" class="small">
                            <input type="hidden" name="categoryId" value="${selectedCateId}"/>
                            <input type="hidden" name="brandId" value="${selectedBrandId}"/>

                            <div class="mb-2">
                                <label class="form-label">Price range</label>
                                <div class="d-flex gap-2">
                                    <c:choose>
                                        <c:when test="${selectedCateId == 1}">
                                            <input type="number" class="form-control form-control-sm" name="minPrice" placeholder="000000" value="${empty currentMinPrice ? 5490000 : currentMinPrice}" min="5490000" max="18990000"/>
                                            <input type="number" class="form-control form-control-sm" name="maxPrice" placeholder="000000" value="${empty currentMaxPrice ? 18990000 : currentMaxPrice}" min="5490000" max="18990000"/>
                                        </c:when>
                                        <c:when test="${selectedCateId == 2}">
                                            <input type="number" class="form-control form-control-sm" name="minPrice" placeholder="000000" value="${empty currentMinPrice ? 6790000 : currentMinPrice}" min="6790000" max="18599000"/>
                                            <input type="number" class="form-control form-control-sm" name="maxPrice" placeholder="000000" value="${empty currentMaxPrice ? 18599000 : currentMaxPrice}" min="6790000" max="18599000"/>
                                        </c:when>
                                        <c:when test="${selectedCateId == 3}">
                                            <input type="number" class="form-control form-control-sm" name="minPrice" placeholder="000000" value="${empty currentMinPrice ? 16490000 : currentMinPrice}" min="16490000" max="46990000"/>
                                            <input type="number" class="form-control form-control-sm" name="maxPrice" placeholder="000000" value="${empty currentMaxPrice ? 46990000 : currentMaxPrice}" min="16490000" max="46990000"/>
                                        </c:when>
                                        <c:when test="${selectedCateId == 4}">
                                            <input type="number" class="form-control form-control-sm" name="minPrice" placeholder="000000" value="${empty currentMinPrice ? 99000 : currentMinPrice}" min="99000" max="4490000"/>
                                            <input type="number" class="form-control form-control-sm" name="maxPrice" placeholder="000000" value="${empty currentMaxPrice ? 4490000 : currentMaxPrice}" min="99000" max="4490000"/>
                                        </c:when>
                                        <c:otherwise>
                                            <input type="number" class="form-control form-control-sm" name="minPrice" placeholder="${priceMin}" value="${currentMinPrice}" min="0"/>
                                            <input type="number" class="form-control form-control-sm" name="maxPrice" placeholder="${priceMax}" value="${currentMaxPrice}" min="0"/>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </div>

                            <c:if test="${not empty facets}">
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
                            </c:if>

                            <div class="d-flex gap-2">
                                <button class="btn btn-primary btn-sm" type="submit">Filter</button>
                                <a class="btn btn-outline-secondary btn-sm" href="${ctx}/products?categoryId=${selectedCateId}&brandId=${selectedBrandId}">Clear</a>
                            </div>
                        </form>

                        <c:if test="${not empty brandsForCategory}">
                            <div class="mt-3">
                                <div>Brands</div>
                                <div class="d-flex flex-wrap gap-2 mt-1">
                                    <a href="${ctx}/products?categoryId=${selectedCateId}"
                                       class="btn btn-sm ${empty selectedBrandId ? 'btn-primary' : 'btn-outline-primary'} rounded-pill px-3">All</a>
                                    <c:forEach var="b" items="${brandsForCategory}">
                                        <a href="${ctx}/products?categoryId=${selectedCateId}&brandId=${b.id}"
                                           class="btn btn-sm ${selectedBrandId == b.id ? 'btn-primary' : 'btn-outline-primary'} rounded-pill px-3">${b.name}</a>
                                    </c:forEach>
                                </div>
                            </div>
                        </c:if>

                        <c:if test="${not empty facets}">
                            <div class="mt-3">
                                <c:forEach var="entry" items="${facets}">
                                    <div class="facet-title mt-1">
                                        ${facetNames[entry.key] != null ? facetNames[entry.key] : entry.key}:
                                    </div>
                                    <div class="facet-chips d-flex flex-wrap gap-2 mt-1">
                                        <c:forEach var="v" items="${entry.value}">
                                            <a class="chip ${currentAttrCode == entry.key && currentAttrValue == v ? 'chip-active' : ''}"
                                               href="${ctx}/products?categoryId=${selectedCateId}&brandId=${selectedBrandId}&attrCode=${entry.key}&attrValue=${v}">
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
                            <c:when test="${not empty keyword}">Results: "${keyword}"</c:when>
                            <c:otherwise>${currentCategory != null ? currentCategory.name : 'Product List'}</c:otherwise>
                        </c:choose>
                    </h2>
                    <span class="badge bg-secondary">${totalProducts} products</span>
                </div>

                <c:if test="${not empty brandsForCategory}">
                    <div class="mb-3">
                        <div class="d-flex flex-wrap gap-2">
                            <a href="${ctx}/products?categoryId=${selectedCateId}"
                               class="btn btn-sm ${empty selectedBrandId ? 'btn-primary' : 'btn-outline-primary'} rounded-pill px-3">All</a>
                            <c:forEach var="b" items="${brandsForCategory}">
                                <a href="${ctx}/products?categoryId=${selectedCateId}&brandId=${b.id}"
                                   class="btn btn-sm ${selectedBrandId == b.id ? 'btn-primary' : 'btn-outline-primary'} rounded-pill px-3">${b.name}</a>
                            </c:forEach>
                        </div>
                    </div>
                </c:if>

                <c:if test="${not empty seriesList}">
                    <div class="mb-3">
                        <div class="d-flex flex-wrap gap-2">
                            <a href="${ctx}/products?categoryId=${selectedCateId}&brandId=${selectedBrandId}"
                               class="btn btn-sm ${empty selectedSeriesId ? 'btn-primary' : 'btn-outline-primary'} rounded-pill px-3">All</a>
                            <c:forEach var="s" items="${seriesList}">
                                <a href="${ctx}/products?categoryId=${selectedCateId}&brandId=${selectedBrandId}&seriesId=${s.id}"
                                   class="btn btn-sm ${selectedSeriesId == s.id ? 'btn-primary' : 'btn-outline-primary'} rounded-pill px-3">${s.name}</a>
                            </c:forEach>
                        </div>
                    </div>
                </c:if>

                <c:if test="${not empty selectedBrandId and empty selectedSeriesId and not empty seriesList}">
                    <div class="mb-3">
                        <h3 class="h6">Choose a product line of ${currentBrand.name}</h3>
                    </div>
                    <div class="row g-3">
                        <c:forEach var="s" items="${seriesList}">
                            <div class="col-12 col-sm-6 col-md-4 col-lg-3">
                                <a class="card h-100 shadow-sm text-decoration-none" href="${ctx}/products?categoryId=${selectedCateId}&brandId=${selectedBrandId}&seriesId=${s.id}">
                                    <div class="card-body d-flex flex-column">
                                        <div class="product-image-wrapper mb-2" style="padding-top:56%; background:#f1f1f1; border-radius:10px;"></div>
                                        <h5 class="product-name mb-0">${s.name}</h5>
                                    </div>
                                </a>
                            </div>
                        </c:forEach>
                        <c:if test="${empty seriesList}">
                            <div class="alert alert-info mb-0">No series available for this brand.</div>
                        </c:if>
                    </div>
                </c:if>

                <c:if test="${empty selectedBrandId or not empty selectedSeriesId}">
                    <div class="row g-3">
                        <c:forEach var="p" items="${products}">
                            <div class="col-12 col-sm-6 col-md-4 col-lg-3">
                                <div class="card h-100 shadow-sm" onclick="window.location='${ctx}/product-detail?id=${p.id}'" style="cursor:pointer;">
                                    <c:choose>
                                        <c:when test="${not empty p.thumbnailUrl}">
                                            <img src="${p.thumbnailUrl}" class="card-img-top img-fluid" style="object-fit:contain;height:230px;background:#f1f1f1;" alt="${p.name}"/>
                                        </c:when>
                                        <c:otherwise>
                                            <img src="https://via.placeholder.com/500x230?text=No+Image" class="card-img-top img-fluid" style="object-fit:contain;height:230px;background:#f1f1f1;" alt="${p.name}"/>
                                        </c:otherwise>
                                    </c:choose>
                                    <div class="card-body d-flex flex-column">
                                        <h5 class="product-name mb-1">${p.name}</h5>
                                        <c:if test="${p.status != 1}">
                                            <span class="inactive-badge">Discontinued</span>
                                        </c:if>
                                        <div class="mb-1" style="display:flex;flex-direction:column;line-height:1.2;">
                                            <c:choose>
                                                <c:when test="${not empty p.salePrice and p.salePrice > 0}">
                                                    <div class="product-base-price"><fmt:formatNumber value="${p.basePrice}" type="number" groupingUsed="true" maxFractionDigits="0"/>đ</div>
                                                    <div class="product-price"><fmt:formatNumber value="${p.salePrice}" type="number" groupingUsed="true" maxFractionDigits="0"/>đ</div>
                                                </c:when>
                                                <c:otherwise>
                                                    <div class="product-price"><fmt:formatNumber value="${p.basePrice}" type="number" groupingUsed="true" maxFractionDigits="0"/>đ</div>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>
                                        <c:if test="${p.status == 1 and (p.quantity == null or p.quantity <= 0)}">
                                            <span class="inactive-badge">Out of Stock</span>
                                        </c:if>
                                        <p class="product-desc">
                                            <c:out value="${p.shortDesc != null ? p.shortDesc : 'No description available'}"/>
                                        </p>
                                    </div>
                                </div>
                            </div>
                        </c:forEach>
                        <c:if test="${empty products}">
                            <div class="alert alert-info mb-0">No matching products found.</div>
                        </c:if>
                    </div>
                </c:if>

                <c:if test="${totalPage > 1}">
                    <div class="pagination">
                        <c:choose>
                            <c:when test="${currentPage > 1}">
                                <a href="${ctx}/products?page=${currentPage - 1}&categoryId=${selectedCateId}&brandId=${selectedBrandId}&seriesId=${selectedSeriesId}&q=${keyword}&sort=${sort}&minPrice=${currentMinPrice}&maxPrice=${currentMaxPrice}&attrCode=${currentAttrCode}&attrValue=${currentAttrValue}">«</a>
                            </c:when>
                            <c:otherwise>
                                <span class="disabled">«</span>
                            </c:otherwise>
                        </c:choose>

                        <c:forEach begin="1" end="${totalPage}" var="i">
                            <c:choose>
                                <c:when test="${currentPage == i}">
                                    <span class="active">${i}</span>
                                </c:when>
                                <c:otherwise>
                                    <a href="${ctx}/products?page=${i}&categoryId=${selectedCateId}&brandId=${selectedBrandId}&seriesId=${selectedSeriesId}&q=${keyword}&sort=${sort}&minPrice=${currentMinPrice}&maxPrice=${currentMaxPrice}&attrCode=${currentAttrCode}&attrValue=${currentAttrValue}">${i}</a>
                                </c:otherwise>
                            </c:choose>
                        </c:forEach>

                        <c:choose>
                            <c:when test="${currentPage < totalPage}">
                                <a href="${ctx}/products?page=${currentPage + 1}&categoryId=${selectedCateId}&brandId=${selectedBrandId}&seriesId=${selectedSeriesId}&q=${keyword}&sort=${sort}&minPrice=${currentMinPrice}&maxPrice=${currentMaxPrice}&attrCode=${currentAttrCode}&attrValue=${currentAttrValue}">»</a>
                            </c:when>
                            <c:otherwise>
                                <span class="disabled">»</span>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </c:if>
            </div>
        </div>
    </div>
</main>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
