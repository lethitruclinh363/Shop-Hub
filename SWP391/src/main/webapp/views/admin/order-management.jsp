<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Admin • Order Management</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <script src="https://cdn.tailwindcss.com"></script>
    <style>
        :root{
            --bg:#f8f9fa;
            --surface:#ffffff;
            --ink:#2d3748;
            --muted:#4a5568;
            --primary:#667eea;
            --danger:#ef4444;
            --warning:#f97316;
            --success:#10b981;
            --line: rgba(0,0,0,0.06);
            --radius:12px;
        }
        *{box-sizing:border-box;}
        html,body{height:100%;}
        body{
            margin:0;
            background:var(--bg);
            color:var(--ink);
            font-family:-apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
        }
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
        .brand-accent{color:var(--primary);}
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
        .btn-outline{background:transparent;color:var(--ink);border:1px solid var(--line);}
        .btn-muted{background:#f3f4f6;color:var(--ink);}
        .btn-primary{background:var(--primary);color:#fff;}
        .btn-danger{background:var(--danger);color:#fff;}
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
        .nav-link:hover{background:#f3f4f6;color:var(--ink);}
        .nav-link.active{background:#eef2ff;color:var(--primary);}
        .nav-icon{width:24px;display:inline-flex;align-items:center;justify-content:center;font-size:1rem;}
        .nav-label{flex:1;}
        .main{flex:1;min-width:0;}
        body.sidebar-collapsed .sidebar{width:72px;min-width:72px;padding:.6rem .35rem;}
        body.sidebar-collapsed .nav-label{display:none;}
        body.sidebar-collapsed .nav-link{justify-content:center;}
        body.sidebar-collapsed .sidebar-divider{margin:.4rem 0;}
        .card{background:var(--surface);border:1px solid var(--line);border-radius:var(--radius);}
        .toolbar{
            display:flex;
            align-items:center;
            gap:.75rem;
            background:var(--surface);
            border-radius:var(--radius);
            padding:.75rem 1rem;
            border:1px solid var(--line);
            margin-bottom:1rem;
        }
        .toolbar-left{display:flex;align-items:center;gap:.5rem;flex:1;flex-wrap:nowrap;}
        .toolbar-right{display:flex;align-items:center;gap:.5rem;flex-shrink:0;}
        .input,.select{
            border-radius:999px;
            border:1px solid var(--line);
            padding:.45rem .9rem;
            font-size:.9rem;
            background:#fff;
        }
        .input{min-width:260px;flex:1;}
        .select{min-width:150px;}
        .input:focus,.select:focus{outline:none;border-color:var(--primary);box-shadow:0 0 0 1px rgba(102,126,234,0.25);}
        .table-wrap{width:100%;overflow-x:auto;border-radius:var(--radius);}
        table{width:100%;border-collapse:collapse;font-size:.9rem;}
        thead th{
            text-align:left;
            padding:.6rem .75rem;
            font-size:.75rem;
            text-transform:uppercase;
            letter-spacing:.04em;
            color:var(--muted);
            background:#f9fafb;
            border-bottom:1px solid var(--line);
        }
        tbody td{padding:.75rem .75rem;border-bottom:1px solid var(--line);}
        tbody tr:hover{background:#f9f9f9;}
        .badge{
            display:inline-flex;
            align-items:center;
            padding:.18rem .5rem;
            border-radius:999px;
            font-size:.75rem;
            font-weight:600;
            margin-right:.25rem;
        }
        .badge.status-new{background:#eef2ff;color:#667eea;}
        .badge.status-processing{background:#fef3c7;color:#d97706;}
        .badge.status-shipping{background:#dbeafe;color:#2563eb;}
        .badge.status-delivered{background:#d1fae5;color:#059669;}
        .badge.status-completed{background:#d1fae5;color:#059669;}
        .badge.status-cancelled{background:#fee2e2;color:#dc2626;}
        .badge.payment-paid{background:#d1fae5;color:#059669;}
        .badge.payment-unpaid{background:#fee2e2;color:#dc2626;}
        .actions-cell{display:flex;align-items:center;justify-content:center;gap:.35rem;}
        .icon-btn{
            width:32px;
            height:32px;
            border-radius:999px;
            border:1px solid var(--line);
            background:#ffffff;
            display:inline-flex;
            align-items:center;
            justify-content:center;
            font-size:14px;
            cursor:pointer;
            padding:0;
            transition:background 0.15s ease, transform 0.1s ease, box-shadow 0.15s ease;
            text-decoration:none;
        }
        .icon-btn:hover{background:#f3f4f6;transform:translateY(-1px);box-shadow:0 1px 3px rgba(0,0,0,0.08);}
        .icon-btn.view{color:#2563eb;}
        .alert{padding:.75rem 1rem;border-radius:8px;margin-bottom:1rem;}
        .alert-success{background:#dcfce7;color:#065f46;border:1px solid #86efac;}
        .alert-error{background:#fee2e2;color:#991b1b;border:1px solid #fca5a5;}
        .stats-grid{
            display:grid;
            grid-template-columns:repeat(auto-fit, minmax(150px, 1fr));
            gap:1rem;
            margin-bottom:1.5rem;
        }
        .stat-card{
            background:var(--surface);
            border:1px solid var(--line);
            border-radius:var(--radius);
            padding:1rem;
        }
        .stat-value{
            font-size:1.5rem;
            font-weight:800;
            margin:.25rem 0;
        }
        .stat-label{
            font-size:.85rem;
            color:var(--muted);
        }
        @media (max-width: 900px){
            .shell{flex-direction:column;}
            .sidebar{position:static;width:100%;min-width:0;height:auto;}
        }
        @media (max-width: 768px){
            .toolbar{flex-direction:column;align-items:stretch;}
            .toolbar-left,.toolbar-right{width:100%;justify-content:flex-start;flex-wrap:wrap;}
            .input{min-width:0;width:100%;}
        }
    </style>
</head>
    <c:set var="currentUser" value="${sessionScope.user}" />
    <c:set var="isStaff" value="${currentUser != null && currentUser.role != null && currentUser.role.name == 'STAFF'}" />
<body>
<header>
    <div class="header-wrap">
        <div class="brand">
            <button id="sidebarToggle" type="button" class="btn btn-muted" style="padding:.35rem .6rem; border-radius:999px;">☰</button>
            <span>ShopHub <span class="brand-accent">${isStaff ? 'Staff' : 'Admin'}</span></span>
        </div>
        <div style="display:flex; align-items:center; gap:.6rem;">
            <span style="color:var(--muted); font-weight:600;">Hello, ${isStaff ? 'Staff' : 'Admin'}</span>
           
            <a href="${pageContext.request.contextPath}/logout" class="btn btn-muted">Logout</a>
        </div>
    </div>
</header>

<div class="shell">
    <!-- Sidebar -->
    <jsp:include page="common/sidebar.jsp">
        <jsp:param name="activeMenu" value="orders"/>
    </jsp:include>

    <!-- Main -->
    <main class="main">
        <h1 style="font-size:1.6rem; font-weight:800; margin-bottom:1rem;">Order Management</h1>

        <!-- Alerts -->
        <c:if test="${not empty success}">
            <div class="alert alert-success"><c:out value="${success}"/></div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alert alert-error"><c:out value="${error}"/></div>
        </c:if>

        <!-- Statistics -->
        <c:if test="${not empty statistics}">
            <div class="stats-grid">
                <div class="stat-card">
                    <div class="stat-label">Total Orders</div>
                    <div class="stat-value">${statistics.totalOrders}</div>
                </div>
                <div class="stat-card">
                    <div class="stat-label">New</div>
                    <div class="stat-value">${statistics.newOrders}</div>
                </div>
                <div class="stat-card">
                    <div class="stat-label">Processing</div>
                    <div class="stat-value">${statistics.processingOrders}</div>
                </div>
                <div class="stat-card">
                    <div class="stat-label">Shipping</div>
                    <div class="stat-value">${statistics.shippingOrders}</div>
                </div>
                <div class="stat-card">
                    <div class="stat-label">Delivered</div>
                    <div class="stat-value">${statistics.deliveredOrders}</div>
                </div>
            </div>
        </c:if>

        <!-- Toolbar -->
        <form class="toolbar" method="get" action="${pageContext.request.contextPath}/admin/orders/search">
            <div class="toolbar-left">
                <input class="input" type="text" name="keyword" value="${param.keyword}" placeholder="Search by order code, customer name or email...">
                <select class="select" name="status">
                    <option value="">All status</option>
                    <option value="1" ${param.status=='1' ? 'selected' : ''}>New</option>
                    <option value="2" ${param.status=='2' ? 'selected' : ''}>Processing</option>
                    <option value="3" ${param.status=='3' ? 'selected' : ''}>Shipping</option>
                    <option value="4" ${param.status=='4' ? 'selected' : ''}>Delivered</option>
                    <option value="5" ${param.status=='5' ? 'selected' : ''}>Completed</option>
                    <option value="0" ${param.status=='0' ? 'selected' : ''}>Cancelled</option>
                </select>
            </div>
            <div class="toolbar-right">
                <button class="btn btn-outline" type="submit">Search</button>
                <a class="btn btn-muted" href="${pageContext.request.contextPath}/admin/orders">Reset</a>
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/admin/orders/create">+ Create Order</a>
            </div>
        </form>

        <!-- Table -->
        <div class="card" style="margin-top:1rem;">
            <div class="table-wrap">
                <table>
                    <thead>
                    <tr>
                        <th style="width:120px;">Order Code</th>
                        <th>Customer</th>
                        <th style="width:140px;">Total Amount</th>
                        <th style="width:120px;">Status</th>
                        <th style="width:120px;">Payment</th>
                        <th style="width:160px;">Date</th>
                        <th style="width:100px; text-align:center;">Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:if test="${empty orders}">
                        <tr>
                            <td colspan="7" style="text-align:center; color:var(--muted); padding:3rem;">No orders found</td>
                        </tr>
                    </c:if>
                    <c:forEach var="order" items="${orders}">
                        <tr>
                            <td><strong><c:out value="${order.orderCode}"/></strong></td>
                            <td>
                                <c:choose>
                                    <c:when test="${not empty customerNames[order.customerId]}">
                                        <c:out value="${customerNames[order.customerId]}"/>
                                    </c:when>
                                    <c:otherwise>
                                        Customer #<c:out value="${order.customerId}"/>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <strong><c:out value="${order.finalAmount != null ? order.finalAmount : order.totalAmount}" /> VND</strong>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${order.status == 1}">
                                        <span class="badge status-new">New</span>
                                    </c:when>
                                    <c:when test="${order.status == 2}">
                                        <span class="badge status-processing">Processing</span>
                                    </c:when>
                                    <c:when test="${order.status == 3}">
                                        <span class="badge status-shipping">Shipping</span>
                                    </c:when>
                                    <c:when test="${order.status == 4}">
                                        <span class="badge status-delivered">Delivered</span>
                                    </c:when>
                                    <c:when test="${order.status == 5}">
                                        <span class="badge status-completed">Completed</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge status-cancelled">Cancelled</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${order.paymentStatus == 'PAID'}">
                                        <span class="badge payment-paid">Paid</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge payment-unpaid">Unpaid</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td><c:out value="${order.createdAt}"/></td>
                            <td class="actions-cell">
                                <a href="${pageContext.request.contextPath}/admin/orders/view?id=${order.id}" 
                                   class="icon-btn view" title="View details">🔍</a>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </main>
</div>

<script>
    const ctx = '${pageContext.request.contextPath}';
    const body = document.body;
    const toggleBtn = document.getElementById('sidebarToggle');

    if (localStorage.getItem('sidebar-collapsed') === 'true') {
        body.classList.add('sidebar-collapsed');
    }
    toggleBtn.addEventListener('click', () => {
        body.classList.toggle('sidebar-collapsed');
        localStorage.setItem('sidebar-collapsed', body.classList.contains('sidebar-collapsed'));
    });

    // Auto-hide success/error alerts after 5 seconds
    document.addEventListener('DOMContentLoaded', function() {
        const successAlert = document.querySelector('.alert.alert-success');
        const errorAlert = document.querySelector('.alert.alert-error');
        
        if (successAlert) {
            setTimeout(() => {
                successAlert.style.transition = 'opacity 0.5s ease-out';
                successAlert.style.opacity = '0';
                setTimeout(() => {
                    successAlert.style.display = 'none';
                }, 500);
            }, 5000); // Hide after 5 seconds
        }
        
        if (errorAlert) {
            setTimeout(() => {
                errorAlert.style.transition = 'opacity 0.5s ease-out';
                errorAlert.style.opacity = '0';
                setTimeout(() => {
                    errorAlert.style.display = 'none';
                }, 500);
            }, 7000); // Hide error after 7 seconds (longer for errors)
        }
    });
</script>
</body>
</html>
