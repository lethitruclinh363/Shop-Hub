<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="currentUser" value="${sessionScope.user}" />
<c:set var="isStaff" value="${currentUser != null && currentUser.role != null && currentUser.role.name == 'STAFF'}" />
<header>
    <div class="header-wrap">
        <div class="brand">
            <button id="sidebarToggle" type="button" class="btn btn-muted" style="padding:.35rem .6rem; border-radius:999px;">☰</button>
            <span>ShopHub <span class="brand-accent">${isStaff ? 'Staff' : 'Admin'}</span></span>
        </div>
        <div style="display:flex; align-items:center; gap:.6rem;">
            <span style="color:var(--muted); font-weight:600;">Hello, ${isStaff ? 'Staff' : 'Admin'}</span>
<!--            <a href="<%=request.getContextPath()%>/" class="btn btn-outline">Go to Site</a>-->
            <a href="<%=request.getContextPath()%>/logout" class="btn btn-muted">Logout</a>
        </div>
    </div>
</header>
