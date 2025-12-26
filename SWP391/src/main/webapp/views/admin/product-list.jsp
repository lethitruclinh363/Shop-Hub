<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Admin • Product Management</title>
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
        .btn-search{
            background:#10b981;
            color:#fff;
            border:none;
            transition:all 0.2s ease;
        }
        .btn-search:hover{
            background:#059669;
            transform:translateY(-1px);
            box-shadow:0 4px 6px rgba(16,185,129,0.3);
        }
        .btn-reset{
            background:#6b7280;
            color:#fff;
            border:none;
            transition:all 0.2s ease;
        }
        .btn-reset:hover{
            background:#4b5563;
            transform:translateY(-1px);
            box-shadow:0 4px 6px rgba(107,114,128,0.3);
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
        }

        /* Toolbar */
        .toolbar{
            display:flex;
            align-items:center;
            gap:.75rem;
            background:var(--surface);
            border-radius:var(--radius);
            padding:.75rem 1rem;
            border:1px solid var(--line);
            margin-bottom:1rem;
            flex-wrap:wrap;
        }
        .toolbar-left{
            display:flex;
            align-items:center;
            gap:.5rem;
            flex:1;
            flex-wrap:wrap;
        }
        .toolbar-right{
            display:flex;
            align-items:center;
            gap:.5rem;
            flex-shrink:0;
        }
        .input,
        .select{
            border-radius:8px;
            border:1px solid var(--line);
            padding:.45rem .9rem;
            font-size:.9rem;
            background:#fff;
        }
        .input{
            min-width:200px;
            flex:1;
        }
        .select{
            min-width:150px;
        }
        .input:focus,
        .select:focus{
            outline:none;
            border-color:var(--primary);
            box-shadow:0 0 0 1px rgba(102,126,234,0.25);
        }

        /* Table */
        .table-wrap{
            width:100%;
            overflow-x:auto;
            border-radius:var(--radius);
        }
        table{
            width:100%;
            border-collapse:collapse;
            font-size:.9rem;
        }
        thead th{
            text-align:left;
            padding:.75rem;
            font-size:.75rem;
            text-transform:uppercase;
            letter-spacing:.04em;
            color:var(--muted);
            background:#f9fafb;
            border-bottom:1px solid var(--line);
        }
        tbody td{
            padding:.75rem;
            border-bottom:1px solid var(--line);
        }
        tbody tr:hover{
            background:#f9fafb;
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
        @media (max-width: 768px){
            .toolbar{
                flex-direction:column;
                align-items:stretch;
            }
            .toolbar-left,
            .toolbar-right{
                width:100%;
                justify-content:flex-start;
                flex-wrap:wrap;
            }
            .input{
                min-width:0;
                width:100%;
            }
        }

        /* Modal */
        .modal{
            display:none;
            position:fixed;
            top:0;
            left:0;
            width:100%;
            height:100%;
            background:rgba(0,0,0,0.5);
            z-index:1000;
            align-items:center;
            justify-content:center;
        }
        .modal.active{
            display:flex;
        }
        .modal-content{
            background:var(--surface);
            border-radius:var(--radius);
            padding:2rem;
            max-width:900px;
            width:90%;
            max-height:90vh;
            overflow-y:auto;
            box-shadow:0 20px 25px -5px rgba(0,0,0,0.1);
        }
        .modal-header{
            display:flex;
            align-items:center;
            justify-content:space-between;
            margin-bottom:1.5rem;
        }
        .modal-title{
            font-size:1.5rem;
            font-weight:800;
            margin:0;
        }
        .modal-close{
            background:none;
            border:none;
            font-size:1.5rem;
            cursor:pointer;
            color:var(--muted);
            padding:0;
            width:32px;
            height:32px;
            display:flex;
            align-items:center;
            justify-content:center;
            border-radius:6px;
        }
        .modal-close:hover{
            background:#f3f4f6;
            color:var(--ink);
        }
        .category-grid{
            display:grid;
            grid-template-columns:repeat(auto-fill, minmax(250px, 1fr));
            gap:1rem;
            margin-top:1.5rem;
        }
        .category-card{
            background:#fff;
            border:2px solid var(--line);
            border-radius:var(--radius);
            padding:1.25rem;
            cursor:pointer;
            transition:all 0.2s ease;
            text-align:left;
        }
        .category-card:hover{
            border-color:var(--primary);
            box-shadow:0 4px 6px rgba(0,0,0,0.1);
            transform:translateY(-2px);
        }
        .category-card.selected{
            border-color:var(--primary);
            background:#eef2ff;
        }
        .category-icon{
            width:56px;
            height:56px;
            border-radius:12px;
            display:flex;
            align-items:center;
            justify-content:center;
            font-size:1.6rem;
            margin-bottom:.75rem;
            border:1px solid var(--line);
            box-shadow:0 6px 12px rgba(0,0,0,0.08);
            background:#eef2ff;
            color:#4f46e5;
        }
        .category-name{
            font-weight:700;
            font-size:1rem;
            color:var(--ink);
            margin-bottom:.5rem;
        }
        .modal-footer{
            display:flex;
            gap:.5rem;
            justify-content:flex-end;
            margin-top:1.5rem;
            padding-top:1.5rem;
            border-top:1px solid var(--line);
        }
    </style>
</head>
    <c:set var="currentUser" value="${sessionScope.user}" />
    <c:set var="isStaff" value="${currentUser != null && currentUser.role != null && currentUser.role.name == 'STAFF'}" />
<body>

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
        <div style="display:flex; align-items:center; justify-content:space-between; margin-bottom:1.5rem;">
            <h1 style="font-size:1.6rem; font-weight:800; margin:0;">
                Product Management
            </h1>
            <button type="button" class="btn btn-primary" onclick="openCategoryModal()">
                <i class="fas fa-plus" style="margin-right:.25rem;"></i>Add Product
            </button>
        </div>

        <c:if test="${not empty flashMessage}">
            <div style="background:#dcfce7; border:1px solid #86efac; color:#166534; padding:.75rem 1rem; border-radius:var(--radius); margin-bottom:1rem; display:flex; align-items:center; gap:.5rem;">
                <i class="fas fa-check-circle"></i>
                <span>${flashMessage}</span>
            </div>
        </c:if>

        <!-- Toolbar filter -->
        <form class="toolbar" method="get" action="${pageContext.request.contextPath}/admin/products">
            <div class="toolbar-left">
                <input class="input" type="text" name="keyword" value="${keyword}" placeholder="Search product name...">
                <select class="select" name="categoryId">
                    <option value="">All Categories</option>
                    <c:forEach var="cat" items="${categories}">
                        <option value="${cat.id}" <c:if test="${cat.id == categoryId}">selected</c:if>>
                            ${cat.name}
                        </option>
                    </c:forEach>
                </select>
                <select class="select" name="status">
                    <option value="">All Status</option>
                    <option value="1" <c:if test="${status == 1}">selected</c:if>>Active</option>
                    <option value="0" <c:if test="${status == 0}">selected</c:if>>Inactive</option>
                </select>
            </div>
            <div class="toolbar-right">
                <button class="btn btn-search" type="submit">
                    <i class="fas fa-search" style="margin-right:.25rem;"></i>Search
                </button>
                <a href="${pageContext.request.contextPath}/admin/products" class="btn btn-reset">
                    <i class="fas fa-redo" style="margin-right:.25rem;"></i>Reset
                </a>
            </div>
        </form>

        <!-- Products Table -->
        <div class="card" style="margin-top:1rem;">
            <div class="table-wrap">
                <table>
                    <thead>
                    <tr>
                        <th style="width:250px;">Product</th>
                        <th>Category</th>
                        <th>Price</th>
                        <th>Stock</th>
                        <th>Status</th>
                        <th style="width:180px; text-align:center;">Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="p" items="${products}">
                        <tr>
                            <td>
                                <div style="display:flex; align-items:center; gap:.75rem;">
                                    <div style="flex-shrink:0; width:64px; height:64px; border-radius:8px; overflow:hidden; background:#f3f4f6; border:1px solid var(--line);">
                                        <c:choose>
                                            <c:when test="${not empty p.thumbnailUrl}">
                                                <c:set var="imgUrl" value="${p.thumbnailUrl}"/>
                                                <c:if test="${fn:startsWith(imgUrl, '/')}">
                                                    <c:set var="imgUrl" value="${pageContext.request.contextPath}${imgUrl}"/>
                                                </c:if>
                                                <img src="${imgUrl}" alt="${p.name}" 
                                                     style="width:100%; height:100%; object-fit:cover;"
                                                     onerror="this.src='data:image/svg+xml,%3Csvg xmlns=\'http://www.w3.org/2000/svg\' width=\'64\' height=\'64\'%3E%3Crect fill=\'%23e2e8f0\' width=\'64\' height=\'64\'/%3E%3Ctext x=\'50%25\' y=\'50%25\' text-anchor=\'middle\' dy=\'.3em\' fill=\'%2394a3b8\' font-size=\'24\'%3E%3F%3C/text%3E%3C/svg%3E';">
                                            </c:when>
                                            <c:otherwise>
                                                <div style="width:100%; height:100%; display:flex; align-items:center; justify-content:center; color:var(--muted);">
                                                    <i class="fas fa-image"></i>
                                                </div>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                    <div style="flex:1; min-width:0;">
                                        <div style="font-weight:600; color:var(--ink);">${p.name}</div>
                                    </div>
                                </div>
                            </td>
                            <td>
                                <span style="display:inline-flex; align-items:center; padding:.18rem .5rem; border-radius:999px; font-size:.75rem; font-weight:600; background:#dbeafe; color:#1e40af;">
                                    <c:choose>
                                        <c:when test="${not empty p.categoryName}">
                                            ${p.categoryName}
                                        </c:when>
                                        <c:otherwise>
                                            Category #${p.categoryId}
                                        </c:otherwise>
                                    </c:choose>
                                </span>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${p.salePrice != null}">
                                        <div style="display:flex; flex-direction:column;">
                                            <span style="font-size:.9rem; font-weight:600; color:#dc2626;">
                                                <c:set var="salePrice" value="${p.salePrice}"/>
                                                <fmt:formatNumber value="${salePrice}" type="number" maxFractionDigits="0"/> ₫
                                            </span>
                                            <span style="font-size:.75rem; color:var(--muted); text-decoration:line-through;">
                                                <c:set var="basePrice" value="${p.basePrice}"/>
                                                <fmt:formatNumber value="${basePrice}" type="number" maxFractionDigits="0"/> ₫
                                            </span>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <span style="font-size:.9rem; font-weight:600; color:var(--ink);">
                                            <c:set var="basePrice" value="${p.basePrice}"/>
                                            <fmt:formatNumber value="${basePrice}" type="number" maxFractionDigits="0"/> ₫
                                        </span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${p.quantity == null || p.quantity == 0}">
                                        <span style="display:inline-flex; align-items:center; padding:.25rem .75rem; border-radius:6px; font-size:.8rem; font-weight:600; background:#fee2e2; color:#991b1b; border:1px solid #fecaca;">
                                            <i class="fas fa-times-circle" style="margin-right:.35rem;"></i>Out of Stock
                                        </span>
                                    </c:when>
                                    <c:when test="${p.quantity > 0 && p.quantity < 5}">
                                        <span style="display:inline-flex; align-items:center; padding:.25rem .75rem; border-radius:6px; font-size:.8rem; font-weight:600; background:#fef3c7; color:#92400e; border:1px solid #fde68a;">
                                            <i class="fas fa-exclamation-triangle" style="margin-right:.35rem;"></i>${p.quantity} left
                                        </span>
                                    </c:when>
                                    <c:when test="${p.quantity >= 5 && p.quantity < 20}">
                                        <span style="display:inline-flex; align-items:center; padding:.25rem .75rem; border-radius:6px; font-size:.8rem; font-weight:600; background:#dbeafe; color:#1e40af; border:1px solid #bfdbfe;">
                                            <i class="fas fa-info-circle" style="margin-right:.35rem;"></i>${p.quantity} left
                                        </span>
                                    </c:when>
                                    <c:otherwise>
                                        <span style="display:inline-flex; align-items:center; padding:.25rem .75rem; border-radius:6px; font-size:.8rem; font-weight:600; background:#dcfce7; color:#166534; border:1px solid #bbf7d0;">
                                            <i class="fas fa-check-circle" style="margin-right:.35rem;"></i>In Stock (${p.quantity})
                                        </span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${p.status == 1}">
                                        <span style="display:inline-flex; align-items:center; padding:.18rem .5rem; border-radius:999px; font-size:.75rem; font-weight:600; background:#dcfce7; color:#166534;">
                                            <i class="fas fa-check-circle" style="margin-right:.25rem;"></i>Active
                                        </span>
                                    </c:when>
                                    <c:otherwise>
                                        <span style="display:inline-flex; align-items:center; padding:.18rem .5rem; border-radius:999px; font-size:.75rem; font-weight:600; background:#fee2e2; color:#991b1b;">
                                            <i class="fas fa-times-circle" style="margin-right:.25rem;"></i>Inactive
                                        </span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td style="text-align:center;">
                                <div style="display:flex; align-items:center; justify-content:center; gap:.35rem;">
                                    <a href="${pageContext.request.contextPath}/admin/products/view?id=${p.id}"
                                       style="width:32px; height:32px; border-radius:999px; border:1px solid var(--line); background:#ffffff; display:inline-flex; align-items:center; justify-content:center; color:#059669; cursor:pointer; text-decoration:none; transition:background 0.15s ease;"
                                       onmouseover="this.style.background='#ecfdf5'"
                                       onmouseout="this.style.background='#ffffff'"
                                       title="View details">
                                        <i class="fas fa-eye" style="font-size:14px;"></i>
                                    </a>
                                    <a href="${pageContext.request.contextPath}/admin/products/edit?id=${p.id}"
                                       style="width:32px; height:32px; border-radius:999px; border:1px solid var(--line); background:#ffffff; display:inline-flex; align-items:center; justify-content:center; color:#2563eb; cursor:pointer; text-decoration:none; transition:background 0.15s ease;"
                                       onmouseover="this.style.background='#eff6ff'"
                                       onmouseout="this.style.background='#ffffff'"
                                       title="Edit">
                                        <i class="fas fa-edit" style="font-size:14px;"></i>
                                    </a>
                                    <!-- Toggle Product Availability: separate feature from Update Product -->
                                    <!-- Active (status=1) = ON/BẬT (can be purchased), Inactive (status=0) = OFF/TẮT (cannot be purchased but still visible) -->
                                    <form method="post" action="${pageContext.request.contextPath}/admin/products" style="display:inline;">
                                        <input type="hidden" name="action" value="toggleAvailability">
                                        <input type="hidden" name="id" value="${p.id}">
                                        <button type="submit"
                                                style="width:32px; height:32px; border-radius:999px; border:1px solid var(--line); background:#ffffff; display:inline-flex; align-items:center; justify-content:center; color:#${p.status == 1 ? '16a34a' : 'd97706'}; cursor:pointer; transition:background 0.15s ease;"
                                                onmouseover="this.style.background='${p.status == 1 ? '#f0fdf4' : '#fffbeb'}'"
                                                onmouseout="this.style.background='#ffffff'"
                                                title="${p.status == 1 ? 'Set to Inactive (Turn OFF - product still visible but cannot be purchased)' : 'Set to Active (Turn ON - product can be purchased)'}">
                                            <i class="fas fa-${p.status == 1 ? 'toggle-on' : 'toggle-off'}" style="font-size:15px;"></i>
                                        </button>
                                    </form>
                                    <!-- Delete functionality removed: Products are never physically deleted -->
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty products}">
                        <tr>
                            <td colspan="6" style="text-align:center; color:var(--muted); padding:2rem;">
                                <div style="display:flex; flex-direction:column; align-items:center; justify-content:center; color:var(--muted);">
                                    <i class="fas fa-inbox" style="font-size:2rem; margin-bottom:.5rem;"></i>
                                    <p>No products found</p>
                                </div>
                            </td>
                        </tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </main>
</div>

<!-- Category Selection Modal -->
<div id="categoryModal" class="modal">
    <div class="modal-content">
        <div class="modal-header">
            <div>
                <h2 class="modal-title">Select Product Category</h2>
            </div>
            <button class="modal-close" onclick="closeCategoryModal()">&times;</button>
        </div>
        <div class="modal-body">
            <c:choose>
                <c:when test="${empty categories}">
                    <div style="text-align:center; padding:2rem; color:var(--muted);">
                        <i class="fas fa-inbox" style="font-size:3rem; margin-bottom:1rem; opacity:0.3;"></i>
                        <p>No categories found. Please add a category first.</p>
                    </div>
                </c:when>
                <c:otherwise>
            <div class="category-grid">
                <c:forEach var="cat" items="${categories}">
                    <c:set var="categoryIcon" value="fa-box"/>
                    <c:set var="iconBgColor" value="#eef2ff"/>
                    <c:set var="iconTextColor" value="#667eea"/>
                    
                    <c:choose>
                        <c:when test="${fn:containsIgnoreCase(cat.name, 'điện thoại') || fn:containsIgnoreCase(cat.name, 'phone') || fn:containsIgnoreCase(cat.name, 'mobile') || fn:containsIgnoreCase(cat.name, 'smartphone')}">
                            <c:set var="categoryIcon" value="fa-mobile-alt"/>
                            <c:set var="iconBgColor" value="#dbeafe"/>
                            <c:set var="iconTextColor" value="#2563eb"/>
                        </c:when>
                        <c:when test="${fn:containsIgnoreCase(cat.name, 'laptop') || fn:containsIgnoreCase(cat.name, 'máy tính')}">
                            <c:set var="categoryIcon" value="fa-laptop"/>
                            <c:set var="iconBgColor" value="#f3e8ff"/>
                            <c:set var="iconTextColor" value="#9333ea"/>
                        </c:when>
                        <c:when test="${fn:containsIgnoreCase(cat.name, 'tai nghe') || fn:containsIgnoreCase(cat.name, 'headphone') || fn:containsIgnoreCase(cat.name, 'earphone')}">
                            <c:set var="categoryIcon" value="fa-headphones"/>
                            <c:set var="iconBgColor" value="#dcfce7"/>
                            <c:set var="iconTextColor" value="#16a34a"/>
                        </c:when>
                        <c:when test="${fn:containsIgnoreCase(cat.name, 'phụ kiện') || fn:containsIgnoreCase(cat.name, 'accessory') || fn:containsIgnoreCase(cat.name, 'accessories')}">
                            <c:set var="categoryIcon" value="fa-puzzle-piece"/>
                            <c:set var="iconBgColor" value="#fef3c7"/>
                            <c:set var="iconTextColor" value="#d97706"/>
                        </c:when>
                        <c:when test="${fn:containsIgnoreCase(cat.name, 'electronics')}">
                            <c:set var="categoryIcon" value="fa-microchip"/>
                            <c:set var="iconBgColor" value="#e0e7ff"/>
                            <c:set var="iconTextColor" value="#6366f1"/>
                        </c:when>
                    </c:choose>
                    
                    <div class="category-card" data-category-id="${cat.id}">
                        <div class="category-icon" data-bg="${iconBgColor}" data-color="${iconTextColor}">
                            <i class="fas ${categoryIcon}"></i>
                        </div>
                        <div class="category-name">${cat.name}</div>
                    </div>
                </c:forEach>
            </div>
                </c:otherwise>
            </c:choose>
        </div>
        <div class="modal-footer">
            <button type="button" class="btn btn-outline" onclick="closeCategoryModal()">Cancel</button>
            <button type="button" class="btn btn-primary" id="continueBtn" onclick="continueToForm()" disabled>
                Continue →
            </button>
        </div>
    </div>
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

    // Category Modal Functions
    let selectedCategoryId = null;

    function openCategoryModal() {
        document.getElementById('categoryModal').classList.add('active');
        document.body.style.overflow = 'hidden';
        selectedCategoryId = null;
        document.querySelectorAll('.category-card').forEach(card => {
            card.classList.remove('selected');
        });
        document.getElementById('continueBtn').disabled = true;
    }

    function closeCategoryModal() {
        document.getElementById('categoryModal').classList.remove('active');
        document.body.style.overflow = '';
        selectedCategoryId = null;
    }

    function selectCategory(categoryId, element) {
        // Remove selected class from all cards
        document.querySelectorAll('.category-card').forEach(card => {
            card.classList.remove('selected');
        });
        // Add selected class to clicked card
        element.classList.add('selected');
        selectedCategoryId = categoryId;
        
        // Enable continue button
        document.getElementById('continueBtn').disabled = false;
    }
    
    function continueToForm() {
        if (selectedCategoryId) {
            const contextPath = '<%=request.getContextPath()%>';
            window.location.href = contextPath + '/admin/products/create?categoryId=' + selectedCategoryId;
        }
    }
    // Close modal when clicking outside
    document.getElementById('categoryModal').addEventListener('click', function(e) {
        if (e.target === this) {
            closeCategoryModal();
        }
    });
    // Close modal with Escape key
    document.addEventListener('keydown', function(e) {
        if (e.key === 'Escape') {
            closeCategoryModal();
        }
    });
    // Set icon colors after page load
    document.addEventListener('DOMContentLoaded', function() {
        // Set icon colors
        document.querySelectorAll('.category-icon[data-bg]').forEach(function(icon) {
            const bg = icon.getAttribute('data-bg') || '#eef2ff';
            const color = icon.getAttribute('data-color') || '#4f46e5';
            icon.style.background = bg;
            icon.style.color = color;
        });
        // Delegate click for category cards
        document.querySelectorAll('.category-card').forEach(function(card) {
            card.addEventListener('click', function() {
                const id = this.getAttribute('data-category-id');
                if (id) {
                    selectCategory(id, this);
                }
            });
        });
    });
</script>
</body>
</html>
