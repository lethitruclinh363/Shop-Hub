<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%
    String ctx = request.getContextPath();
%>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>ShopHub - Products</title>
    <fmt:setLocale value="en_US"/>
    <style>
        /* You can copy the full CSS for header, quick-links, product-card, footer from home.jsp */
        /* Below is only the additional styling for the products page */

        body {
            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
            background: #f5f5f5;
        }

        /* small purple hero */
        .sub-hero {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: #fff;
            margin-top: 4px;
        }
        .sub-hero-inner {
            max-width: 1200px;
            margin: 0 auto;
            padding: 10px 16px;
            font-size: 15px;
        }

        .section-block {
            max-width: 1200px;
            margin: 16px auto;
            padding: 0 16px;
        }

        .filter-row {
            background: #ffffff;
            border-radius: 8px;
            padding: 10px;
            margin-bottom: 12px;
            display: flex;
            flex-wrap: wrap;
            gap: 8px;
            align-items: center;
        }

        .filter-row input,
        .filter-row select {
            padding: 6px 8px;
            font-size: 13px;
        }

        .filter-row button {
            padding: 6px 12px;
            border-radius: 4px;
            border: none;
            background: #667eea;
            color: #fff;
            font-size: 13px;
            cursor: pointer;
        }

        .product-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(210px, 1fr));
            gap: 12px;
        }

        .product-card {
            background: #fff;
            border-radius: 8px;
            padding: 10px;
            display: flex;
            flex-direction: column;
            box-shadow: 0 2px 6px rgba(0,0,0,0.06);
        }

        .product-img {
            width: 100%;
            padding-top: 75%;
            position: relative;
            background: #f3f4f6;
            border-radius: 6px;
            margin-bottom: 8px;
            overflow: hidden;
        }
        .product-img img {
            position: absolute;
            inset: 0;
            width: 100%;
            height: 100%;
            object-fit: contain;
        }
        .product-name {
            font-size: 14px;
            font-weight: 600;
            margin-bottom: 4px;
        }
        .product-price {
            color: #4f46e5;
            font-weight: 700;
            font-size: 15px;
            margin-bottom: 2px;
        }
        .product-price-old {
            font-size: 12px;
            color: #9ca3af;
            text-decoration: line-through;
            margin-left: 4px;
        }
        .product-short {
            font-size: 12px;
            color: #4b5563;
            margin: 6px 0 8px 0;
            flex: 1;
        }
        .product-actions {
            display: flex;
            justify-content: space-between;
            align-items: center;
            font-size: 12px;
        }
        .btn-detail {
            text-decoration: none;
            padding: 4px 10px;
            border-radius: 999px;
            background: #e11b22;
            color: #fff;
            font-size: 12px;
        }

        .pagination {
            margin-top: 14px;
            text-align: center;
            font-size: 13px;
        }

        .pagination a,
        .pagination span {
            display: inline-block;
            padding: 4px 8px;
            margin: 0 2px;
            text-decoration: none;
        }

        .pagination .current {
            background: #667eea;
            color: #fff;
            border-radius: 4px;
        }
    </style>
</head>
<body>

<jsp:include page="home-header-fragment.jsp" flush="true"/>
<!-- Or simply copy the full red header + quick-links from home.jsp here -->

<div class="sub-hero">
    <div class="sub-hero-inner">
        Product list · You can filter by category, brand, price...
    </div>
</div>

<div class="section-block">

    <!-- FILTER FORM -->
    <form class="filter-row" method="get" action="<%=ctx%>/products">
        <input type="text" name="q" placeholder="Search..."
               value="${q != null ? q : ''}" style="flex:1;min-width:160px;">

        <select name="categoryId">
            <option value="">All categories</option>
            <c:forEach var="c" items="${categories}">
                <option value="${c.id}"
                    <c:if test="${selectedCategoryId != null && selectedCategoryId == c.id}">
                        selected
                    </c:if>>
                    ${c.name}
                </option>
            </c:forEach>
        </select>

        <select name="brandId">
            <option value="">All brands</option>
            <c:forEach var="b" items="${brands}">
                <option value="${b.id}"
                    <c:if test="${selectedBrandId != null && selectedBrandId == b.id}">
                        selected
                    </c:if>>
                    ${b.name}
                </option>
            </c:forEach>
        </select>

        <select name="sort">
            <option value="new" <c:if test="${sort == null || sort == 'new'}">selected</c:if>>Newest</option>
            <option value="price_asc" <c:if test="${sort == 'price_asc'}">selected</c:if>>Price: Low → High</option>
            <option value="price_desc" <c:if test="${sort == 'price_desc'}">selected</c:if>>Price: High → Low</option>
        </select>

        <button type="submit">Filter</button>
    </form>

    <!-- PRODUCT GRID -->
    <div class="product-grid">
        <c:forEach var="p" items="${products}">
            <div class="product-card">
                <div class="product-img">
                    <img src="${p.thumbnailUrl != null ? p.thumbnailUrl : (ctx + '/images/placeholder.png')}"
                         alt="${p.name}">
                </div>

                <div class="product-name">${p.name}</div>

                <div class="mb-1" style="display:flex;flex-direction:column;line-height:1.2;">
                    <c:choose>
                        <c:when test="${not empty p.salePrice and p.salePrice > 0}">
                            <div class="product-price-old">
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

                <div class="product-short">
                    <c:out value="${p.shortDesc != null ? p.shortDesc : 'No description available'}"/>
                </div>

                <div class="product-actions">
                    <span>In stock: ${p.quantity}</span>
                    <a class="btn-detail" href="<%=ctx%>/product-detail?id=${p.id}">View Details</a>
                </div>
            </div>
        </c:forEach>

        <c:if test="${empty products}">
            No products found.
        </c:if>
    </div>

    <!-- PAGINATION -->
    <c:if test="${totalPages > 1}">
        <div class="pagination">
            <c:forEach var="i" begin="1" end="${totalPages}">
                <c:choose>
                    <c:when test="${i == currentPage}">
                        <span class="current">${i}</span>
                    </c:when>
                    <c:otherwise>
                        <a href="<%=ctx%>/products?page=${i}&q=${fn:escapeXml(q)}&categoryId=${selectedCategoryId}&brandId=${selectedBrandId}&sort=${sort}">
                            ${i}
                        </a>
                    </c:otherwise>
                </c:choose>
            </c:forEach>
        </div>
    </c:if>
</div>

<jsp:include page="home-footer-fragment.jsp" flush="true"/>
<!-- Or copy footer from home.jsp -->

</body>
</html>
