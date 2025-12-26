<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<aside class="sidebar">
<nav>
    <c:set var="currentUser" value="${sessionScope.user}" />
    <c:set var="isStaff" value="${currentUser != null && currentUser.role != null && currentUser.role.name == 'STAFF'}" />
    
    <a class="nav-link ${activeMenu == 'home' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin"><span class="nav-icon">🏠</span><span class="nav-label">Home</span></a>
    <c:if test="${!isStaff}">
        <a class="nav-link ${activeMenu == 'users' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/user/list"><span class="nav-icon">👤</span><span class="nav-label">Users</span></a>
        <a class="nav-link ${activeMenu == 'roles' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/roles"><span class="nav-icon">🛡️</span><span class="nav-label">Roles</span></a>
    </c:if>
    <c:if test="${isStaff}">
        <a class="nav-link ${activeMenu == 'users' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/user/customers"><span class="nav-icon">👤</span><span class="nav-label">Customers</span></a>
    </c:if>
    <div class="sidebar-divider" style="height:1px; background:var(--line); margin:.6rem 0;"></div>
    <a class="nav-link ${activeMenu == 'categories' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/categories"><span class="nav-icon">📁</span><span class="nav-label">Categories</span></a>
    <a class="nav-link ${activeMenu == 'brands' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/brands"><span class="nav-icon">🏷️</span><span class="nav-label">Brands</span></a>
    <a class="nav-link ${activeMenu == 'products' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/products"><span class="nav-icon">📦</span><span class="nav-label">Products</span></a>
    <a class="nav-link ${activeMenu == 'reviews' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/review"><span class="nav-icon">💬</span><span class="nav-label">Reviews</span></a>
    <a class="nav-link ${activeMenu == 'orders' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/orders"><span class="nav-icon">🧾</span><span class="nav-label">Orders</span></a>
    <a class="nav-link ${activeMenu == 'reports' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/reports"><span class="nav-icon">📊</span><span class="nav-label">Reports</span></a>
    <a class="nav-link ${activeMenu == 'settings' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/settings"><span class="nav-icon">⚙️</span><span class="nav-label">Settings</span></a>
</nav>
</aside>

