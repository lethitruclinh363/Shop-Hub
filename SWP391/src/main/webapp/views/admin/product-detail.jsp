<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Admin • Product Details</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        :root{
            --bg:#f8f9fa;
            --surface:#ffffff;
            --ink:#2d3748;
            --muted:#4a5568;
            --primary:#667eea;
            --line: rgba(0,0,0,0.06);
            --radius:12px;
        }

        *{
            box-sizing:border-box;
        }
        html,body{
            height:100%;
        }
        body{
            margin:0;
            background:var(--bg);
            color:var(--ink);
            font-family:-apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
        }

        /* Header */
        header{
            position:sticky;
            top:0;
            z-index:50;
            background:var(--surface);
            color:var(--ink);
            box-shadow:0 2px 8px rgba(0,0,0,0.05);
        }
        .header-wrap{
            max-width:1200px;
            margin:0 auto;
            padding:1rem 1.25rem;
            display:flex;
            align-items:center;
            justify-content:space-between;
            gap:1rem;
        }
        .brand{
            font-weight:800;
            font-size:1.25rem;
            letter-spacing:.2px;
            display:flex;
            align-items:center;
            gap:.5rem;
        }
        .brand-accent{
            color:var(--primary);
        }
        .btn{
            border:none;
            border-radius:999px;
            padding:.45rem .9rem;
            font-weight:600;
            cursor:pointer;
            text-decoration:none;
            display:inline-flex;
            align-items:center;
            gap:.25rem;
            font-size:.85rem;
        }
        .btn-muted{
            background:#f3f4f6;
            color:var(--ink);
        }
        .btn-outline{
            background:transparent;
            color:var(--ink);
            border:1px solid var(--line);
            transition:all 0.2s ease;
        }
        .btn-outline:hover{
            background:#f9fafb;
            border-color:var(--primary);
        }
        .btn-primary{
            background:var(--primary);
            color:#fff;
            transition:all 0.2s ease;
        }
        .btn-primary:hover{
            background:#5568d3;
            transform:translateY(-1px);
            box-shadow:0 4px 6px rgba(102,126,234,0.3);
        }

        /* Layout */
        .shell{
            max-width:1200px;
            margin:0 auto;
            display:flex;
            gap:1.25rem;
            padding:1.25rem;
        }
        .sidebar{
            width:260px;
            min-width:260px;
            background:var(--surface);
            border:1px solid var(--line);
            border-radius:var(--radius);
            height:max(72vh, 600px);
            position:sticky;
            top:88px;
            padding:.75rem;
            transition:width 0.18s ease, min-width 0.18s ease, padding 0.18s ease;
        }
        .nav-link{
            display:flex;
            align-items:center;
            gap:.6rem;
            padding:.65rem .75rem;
            margin:.2rem 0;
            border-radius:10px;
            color:var(--muted);
            text-decoration:none;
            font-weight:600;
            white-space:nowrap;
        }
        .nav-icon{
            width:24px;
            display:inline-flex;
            align-items:center;
            justify-content:center;
            font-size:1rem;
        }
        .nav-label{
            flex:1;
        }
        .nav-link:hover{
            background:#f3f4f6;
            color:var(--ink);
        }
        .nav-link.active{
            background:#eef2ff;
            color:var(--primary);
        }
        .main{
            flex:1;
            min-width:0;
        }

        /* Sidebar collapsed */
        body.sidebar-collapsed .sidebar{
            width:72px;
            min-width:72px;
            padding:.6rem .35rem;
        }
        body.sidebar-collapsed .nav-label{
            display:none;
        }
        body.sidebar-collapsed .nav-link{
            justify-content:center;
        }
        body.sidebar-collapsed .sidebar-divider{
            margin:.4rem 0;
        }

        /* Cards */
        .card{
            background:var(--surface);
            border:1px solid var(--line);
            border-radius:var(--radius);
            padding:1.5rem;
        }

        /* Product Detail Styles */
        .product-header{
            display:flex;
            align-items:center;
            justify-content:space-between;
            margin-bottom:1.5rem;
        }
        .product-title{
            font-size:1.6rem;
            font-weight:800;
            margin:0;
        }
        .product-gallery{
            margin-bottom:1.5rem;
        }
        .main-img-container{
            width:100%;
            height:400px;
            border-radius:var(--radius);
            overflow:hidden;
            background:#f3f4f6;
            display:flex;
            align-items:center;
            justify-content:center;
            margin-bottom:1rem;
            border:1px solid var(--line);
        }
        .main-img{
            max-width:100%;
            max-height:100%;
            object-fit:contain;
        }
        .thumb-list{
            display:flex;
            gap:.5rem;
            overflow-x:auto;
            padding-bottom:.5rem;
        }
        .thumb-item{
            width:80px;
            height:80px;
            border:2px solid var(--line);
            border-radius:8px;
            cursor:pointer;
            display:flex;
            align-items:center;
            justify-content:center;
            flex-shrink:0;
            background:#f9fafb;
            transition:all 0.2s ease;
        }
        .thumb-item:hover{
            border-color:var(--primary);
        }
        .thumb-item.active{
            border-color:var(--primary);
            box-shadow:0 0 0 2px rgba(102,126,234,0.2);
        }
        .thumb-item img{
            max-width:90%;
            max-height:90%;
            object-fit:contain;
        }
        .info-section{
            margin-bottom:1.5rem;
        }
        .info-label{
            font-size:.75rem;
            text-transform:uppercase;
            letter-spacing:.04em;
            color:var(--muted);
            font-weight:600;
            margin-bottom:.5rem;
        }
        .info-value{
            font-size:1rem;
            color:var(--ink);
            font-weight:500;
        }
        .price-section{
            display:flex;
            align-items:baseline;
            gap:1rem;
            margin-bottom:1rem;
        }
        .current-price{
            font-size:1.8rem;
            font-weight:700;
            color:#dc2626;
        }
        .old-price{
            font-size:1rem;
            color:var(--muted);
            text-decoration:line-through;
        }
        .status-badge{
            display:inline-flex;
            align-items:center;
            padding:.25rem .75rem;
            border-radius:999px;
            font-size:.75rem;
            font-weight:600;
            gap:.35rem;
        }
        .status-active{
            background:#dcfce7;
            color:#166534;
        }
        .status-inactive{
            background:#fee2e2;
            color:#991b1b;
        }
        .status-in-stock{
            background:#dcfce7;
            color:#166534;
        }
        .status-low-stock{
            background:#fef3c7;
            color:#92400e;
        }
        .status-out-of-stock{
            background:#fee2e2;
            color:#991b1b;
        }
        .specs-table{
            width:100%;
            border-collapse:collapse;
        }
        .specs-table th{
            text-align:left;
            padding:.75rem;
            font-size:.75rem;
            text-transform:uppercase;
            letter-spacing:.04em;
            color:var(--muted);
            background:#f9fafb;
            border-bottom:1px solid var(--line);
            width:40%;
        }
        .specs-table td{
            padding:.75rem;
            border-bottom:1px solid var(--line);
            color:var(--ink);
        }
        .spec-group-title{
            font-weight:700;
            color:var(--primary);
            text-transform:uppercase;
            font-size:.75rem;
            letter-spacing:.04em;
            margin-top:1rem;
            margin-bottom:.5rem;
        }
        .description-box{
            background:#f9fafb;
            border-radius:8px;
            padding:1rem;
            white-space:pre-line;
            line-height:1.6;
        }

        @media (max-width: 900px){
            .shell{
                flex-direction:column;
            }
            .sidebar{
                position:static;
                width:100%;
                min-width:0;
                height:auto;
            }
        }
    </style>
</head>
<body>

        <c:set var="currentUser" value="${sessionScope.user}" />
        <c:set var="isStaff" value="${currentUser != null && currentUser.role != null && currentUser.role.name == 'STAFF'}" />
        <header>
            <div class="header-wrap">
                <div class="brand">
                    <button id="sidebarToggle"
                            type="button"
                            class="btn btn-muted"
                            style="padding:.35rem .6rem; border-radius:999px;">
                ☰
            </button>
            <span>
                ShopHub <span class="brand-accent">${isStaff ? 'Staff' : 'Admin'}</span>
            </span>
        </div>
        <div style="display:flex; align-items:center; gap:.6rem;">
            <span style="color:var(--muted); font-weight:600;">
                Hello, ${isStaff ? 'Staff' : 'Admin'}
            </span>
            <a href="<%=request.getContextPath()%>/logout" class="btn btn-muted">
                Logout
            </a>
        </div>
    </div>
</header>

<div class="shell">
    <!-- Sidebar -->
    <jsp:include page="common/sidebar.jsp">
        <jsp:param name="activeMenu" value="products"/>
    </jsp:include>

    <!-- Main -->
    <main class="main">
        <c:if test="${product == null}">
            <div class="card">
                <div style="text-align:center; padding:3rem; color:var(--muted);">
                    <i class="fas fa-exclamation-circle" style="font-size:3rem; margin-bottom:1rem; opacity:0.3;"></i>
                    <h3>Product not found</h3>
                    <a href="<%=request.getContextPath()%>/admin/products" class="btn btn-primary" style="margin-top:1rem;">
                        Back to Products
                    </a>
                </div>
            </div>
        </c:if>

        <c:if test="${product != null}">
            <c:set var="p" value="${product}" />

            <!-- Header with Back Button -->
            <div class="product-header">
                <div>
                    <a href="<%=request.getContextPath()%>/admin/products" 
                       class="btn btn-outline" 
                       style="margin-bottom:.5rem;">
                        <i class="fas fa-arrow-left" style="margin-right:.25rem;"></i>Back to Products
                    </a>
                    <h1 class="product-title">${p.name}</h1>
                </div>
                <a href="<%=request.getContextPath()%>/admin/products/edit?id=${p.id}" class="btn btn-primary">
                    <i class="fas fa-edit" style="margin-right:.25rem;"></i>Edit Product
                </a>
            </div>

            <div style="display:grid; grid-template-columns:1fr 1fr; gap:1.25rem;">
                <!-- Left Column: Images -->
                <div class="card product-gallery">
                    <div class="main-img-container">
                        <c:choose>
                            <c:when test="${not empty images}">
                                <c:set var="mainImgUrl" value="${images[0].imageUrl}"/>
                                <c:if test="${fn:startsWith(mainImgUrl, '/')}">
                                    <c:set var="mainImgUrl" value="${pageContext.request.contextPath}${mainImgUrl}"/>
                                </c:if>
                                <img id="mainImage" src="${mainImgUrl}" class="main-img" alt="${p.name}"
                                     onerror="this.src='data:image/svg+xml,%3Csvg xmlns=\'http://www.w3.org/2000/svg\' width=\'400\' height=\'400\'%3E%3Crect fill=\'%23e2e8f0\' width=\'400\' height=\'400\'/%3E%3Ctext x=\'50%25\' y=\'50%25\' text-anchor=\'middle\' dy=\'.3em\' fill=\'%2394a3b8\' font-size=\'24\'%3ENo Image%3C/text%3E%3C/svg%3E';">
                            </c:when>
                            <c:otherwise>
                                <c:choose>
                                    <c:when test="${not empty p.thumbnailUrl}">
                                        <c:set var="imgUrl" value="${p.thumbnailUrl}"/>
                                        <c:if test="${fn:startsWith(imgUrl, '/')}">
                                            <c:set var="imgUrl" value="${pageContext.request.contextPath}${imgUrl}"/>
                                        </c:if>
                                        <img id="mainImage" src="${imgUrl}" class="main-img" alt="${p.name}"
                                             onerror="this.src='data:image/svg+xml,%3Csvg xmlns=\'http://www.w3.org/2000/svg\' width=\'400\' height=\'400\'%3E%3Crect fill=\'%23e2e8f0\' width=\'400\' height=\'400\'/%3E%3Ctext x=\'50%25\' y=\'50%25\' text-anchor=\'middle\' dy=\'.3em\' fill=\'%2394a3b8\' font-size=\'24\'%3ENo Image%3C/text%3E%3C/svg%3E';">
                                    </c:when>
                                    <c:otherwise>
                                        <div style="color:var(--muted);">
                                            <i class="fas fa-image" style="font-size:3rem;"></i>
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <c:if test="${not empty images}">
                        <div class="thumb-list">
                            <c:forEach items="${images}" var="img" varStatus="status">
                                <c:set var="thumbImgUrl" value="${img.imageUrl}"/>
                                <c:if test="${fn:startsWith(thumbImgUrl, '/')}">
                                    <c:set var="thumbImgUrl" value="${pageContext.request.contextPath}${thumbImgUrl}"/>
                                </c:if>
                                <div class="thumb-item ${status.first ? 'active' : ''}" onclick="changeImage(this, '${thumbImgUrl}')">
                                    <img src="${thumbImgUrl}" alt="thumb"
                                         onerror="this.src='data:image/svg+xml,%3Csvg xmlns=\'http://www.w3.org/2000/svg\' width=\'80\' height=\'80\'%3E%3Crect fill=\'%23e2e8f0\' width=\'80\' height=\'80\'/%3E%3Ctext x=\'50%25\' y=\'50%25\' text-anchor=\'middle\' dy=\'.3em\' fill=\'%2394a3b8\' font-size=\'12\'%3E%3F%3C/text%3E%3C/svg%3E';">
                                </div>
                            </c:forEach>
                        </div>
                    </c:if>
                </div>

                <!-- Right Column: Product Info -->
                <div class="card">
                    <!-- Price -->
                    <div class="price-section">
                        <c:choose>
                            <c:when test="${p.salePrice != null && p.salePrice < p.basePrice}">
                                <div class="current-price">
                                    <fmt:formatNumber value="${p.salePrice}" type="number" maxFractionDigits="0"/> ₫
                                </div>
                                <div class="old-price">
                                    <fmt:formatNumber value="${p.basePrice}" type="number" maxFractionDigits="0"/> ₫
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="current-price">
                                    <fmt:formatNumber value="${p.basePrice}" type="number" maxFractionDigits="0"/> ₫
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <!-- Product ID -->
                    <div class="info-section">
                        <div class="info-label">Product ID</div>
                        <div class="info-value">#${p.id}</div>
                    </div>

                    <!-- Category -->
                    <div class="info-section">
                        <div class="info-label">Category</div>
                        <div class="info-value">
                            <c:choose>
                                <c:when test="${not empty p.categoryName}">
                                    ${p.categoryName}
                                </c:when>
                                <c:otherwise>
                                    Category #${p.categoryId}
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>

                    <!-- Stock Status -->
                    <div class="info-section">
                        <div class="info-label">Stock</div>
                        <div>
                            <c:choose>
                                <c:when test="${p.quantity == null || p.quantity == 0}">
                                    <span class="status-badge status-out-of-stock">
                                        <i class="fas fa-times-circle"></i>Out of Stock
                                    </span>
                                </c:when>
                                <c:when test="${p.quantity > 0 && p.quantity < 5}">
                                    <span class="status-badge status-low-stock">
                                        <i class="fas fa-exclamation-triangle"></i>Low Stock (${p.quantity})
                                    </span>
                                </c:when>
                                <c:otherwise>
                                    <span class="status-badge status-in-stock">
                                        <i class="fas fa-check-circle"></i>In Stock (${p.quantity})
                                    </span>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>

                    <!-- Status -->
                    <div class="info-section">
                        <div class="info-label">Status</div>
                        <div>
                            <c:choose>
                                <c:when test="${p.status == 1}">
                                    <span class="status-badge status-active">
                                        <i class="fas fa-check-circle"></i>Active
                                    </span>
                                </c:when>
                                <c:otherwise>
                                    <span class="status-badge status-inactive">
                                        <i class="fas fa-times-circle"></i>Inactive
                                    </span>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>

                    <!-- Short Description -->
                    <c:if test="${not empty p.shortDesc}">
                        <div class="info-section">
                            <div class="info-label">Short Description</div>
                            <div class="info-value">${p.shortDesc}</div>
                        </div>
                    </c:if>
                </div>
            </div>

            <!-- Description -->
            <c:if test="${not empty p.description}">
                <div class="card" style="margin-top:1.25rem;">
                    <div class="info-label" style="margin-bottom:1rem;">Description</div>
                    <div class="description-box">${p.description}</div>
                </div>
            </c:if>

            <!-- Specifications -->
            <c:if test="${not empty specGroups}">
                <div class="card" style="margin-top:1.25rem;">
                    <div class="info-label" style="margin-bottom:1rem;">Technical Specifications</div>
                    <c:forEach items="${specGroups}" var="g">
                        <div class="spec-group-title">${g.name}</div>
                        <table class="specs-table">
                            <tbody>
                                <c:forEach items="${g.fields}" var="f">
                                    <c:set var="val" value="${specValues[f.code]}" />
                                    <tr>
                                        <th>${f.name}</th>
                                        <td>
                                            <c:choose>
                                                <c:when test="${val == null}">
                                                    N/A
                                                </c:when>
                                                <c:when test="${not empty val.valueText}">
                                                    ${val.valueText}
                                                    <c:if test="${not empty f.unit}">${f.unit}</c:if>
                                                </c:when>
                                                <c:when test="${not empty val.valueNumber}">
                                                    <c:choose>
                                                        <c:when test="${val.valueNumber == 0}">
                                                            N/A
                                                        </c:when>
                                                        <c:otherwise>
                                                            ${fn:replace(val.valueNumber.toString(), '.00', '')}
                                                            <c:if test="${not empty f.unit}">${f.unit}</c:if>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </c:when>
                                                <c:otherwise>
                                                    <c:choose>
                                                        <c:when test="${val.valueBool == true}">Yes</c:when>
                                                        <c:when test="${val.valueBool == false}">No</c:when>
                                                        <c:otherwise>N/A</c:otherwise>
                                                    </c:choose>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </c:forEach>
                </div>
            </c:if>
        </c:if>
    </main>
</div>

<script>
    // Giữ trạng thái thu gọn sidebar
    const body = document.body;
    const toggleBtn = document.getElementById('sidebarToggle');

    if (localStorage.getItem('sidebar-collapsed') === 'true') {
        body.classList.add('sidebar-collapsed');
    }

    toggleBtn.addEventListener('click', () => {
        body.classList.toggle('sidebar-collapsed');
        localStorage.setItem('sidebar-collapsed',
            body.classList.contains('sidebar-collapsed'));
    });

    // Change main image when thumbnail is clicked
    function changeImage(element, src) {
        const mainImg = document.getElementById('mainImage');
        if (mainImg) {
            mainImg.src = src;
            // Add error handler for main image
            mainImg.onerror = function() {
                this.src = 'data:image/svg+xml,%3Csvg xmlns=\'http://www.w3.org/2000/svg\' width=\'400\' height=\'400\'%3E%3Crect fill=\'%23e2e8f0\' width=\'400\' height=\'400\'/%3E%3Ctext x=\'50%25\' y=\'50%25\' text-anchor=\'middle\' dy=\'.3em\' fill=\'%2394a3b8\' font-size=\'24\'%3ENo Image%3C/text%3E%3C/svg%3E';
            };
        }
        document.querySelectorAll('.thumb-item').forEach(el => el.classList.remove('active'));
        element.classList.add('active');
    }
</script>
</body>
</html>
