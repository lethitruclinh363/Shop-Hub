<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="cartCount" value="${sessionScope.cartCount != null ? sessionScope.cartCount : 0}" />

<%
    java.util.List<model.Category> cats = (java.util.List<model.Category>) request.getAttribute("categories");
    if (cats == null) {
        dao.CategoryDAO cdao = new dao.CategoryDAO();
        try {
            cats = cdao.findAll();
        } catch (java.sql.SQLException e) {
        }
        if (cats != null) {
            request.setAttribute("categories", cats);
        }
    }
%>

<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${pageTitle != null ? pageTitle : 'ShopHub'}"/></title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet"/>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap" rel="stylesheet">

    <link rel="stylesheet" href="${ctx}/assets/css/app.css"/>
    <style>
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
    <c:if test="${not empty pageStylePath}">
        <link rel="stylesheet" href="${ctx}${pageStylePath}"/>
    </c:if>
</head>

<body class="d-flex flex-column min-vh-100">

<c:if test="${param.added == '1'}">
    <div class="alert alert-success text-center floating-alert" id="addedAlert">
        ✅ Đã thêm vào giỏ hàng thành công.
    </div>
</c:if>

<!-- NAVBAR -->
<nav class="navbar navbar-expand-lg navbar-dark bg-primary">
    <div class="container">
        <a class="navbar-brand fw-bold" href="${ctx}/home">ShopHub</a>

        <!-- nút toggle danh mục (collapse) -->
        <button class="btn btn-outline-light ms-2 me-3"
                type="button"
                data-bs-toggle="collapse"
                data-bs-target="#categoryCollapse">
            ☰ Danh mục
        </button>

        <!-- SEARCH -->
        <form class="d-flex flex-grow-1" action="${ctx}/home" method="get">
            <input class="form-control me-2"
                   type="text"
                   name="q"
                   placeholder="Nhập tên điện thoại, laptop, phụ kiện... cần tìm"
                   value="${param.q}">
            <button class="btn btn-light" type="submit">Tìm</button>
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
                        <i class="bi bi-person"></i> Tài khoản
                    </a>
                </c:otherwise>
            </c:choose>

            <a class="btn btn-dark position-relative" href="${ctx}/cart">
                <i class="bi bi-cart3 me-1"></i> Cart
                <span id="cartCountBadge"
                      class="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger ${cartCount == 0 ? 'd-none' : ''}">
                    ${cartCount}
                </span>
            </a>
        </div>
    </div>
</nav>

<!-- QUICK LINKS -->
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
                    <span class="nav-link text-light">Đang cập nhật danh mục…</span>
                </li>
            </c:if>
        </ul>
    </div>
</div>
