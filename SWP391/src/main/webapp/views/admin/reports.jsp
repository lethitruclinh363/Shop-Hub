<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="Admin • Reports" />
<c:set var="activeMenu" value="reports" />

<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title><c:out value="${pageTitle}" /></title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="${ctx}/assets/css/admin.css"/>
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
            <a href="${ctx}/" class="btn btn-outline">Go to Site</a>
            <a href="${ctx}/logout" class="btn btn-muted">Logout</a>
        </div>
    </div>
</header>

<div class="shell">
    <jsp:include page="common/sidebar.jsp">
        <jsp:param name="activeMenu" value="reports"/>
    </jsp:include>

    <main class="main">

    <!-- Page header -->
    <div class="card" style="margin-bottom: 1.25rem; padding: 1.25rem;">
        <div style="display:flex; align-items:flex-start; justify-content:space-between; gap:1rem; flex-wrap:wrap;">
            <div>
                <h1 style="margin:0; font-size:1.35rem; font-weight:800; letter-spacing:-.02em;">Reports &amp; Analytics</h1>
                <p style="margin:.35rem 0 0; color:var(--muted);">
                    Monitor orders, revenue and payment performance in one place.
                </p>
            </div>

            <!-- Quick filter -->
            <form action="${ctx}/admin/reports" method="get" style="display:flex; gap:.5rem; align-items:center; flex-wrap:wrap;">
                <span style="color:var(--muted); font-weight:700; font-size:.9rem;">Range</span>
                <select name="range" class="btn btn-outline" style="padding:.45rem .7rem;">
                    <option value="7"  ${param.range == '7'  ? 'selected' : ''}>Last 7 days</option>
                    <option value="30" ${param.range == '30' ? 'selected' : ''}>Last 30 days</option>
                    <option value="90" ${param.range == '90' ? 'selected' : ''}>Last 90 days</option>
                </select>
                <button type="submit" class="btn btn-muted" style="padding:.45rem .85rem;">Apply</button>
            </form>
        </div>
    </div>

    <c:set var="summary" value="${reportSummary}" />
    <c:set var="totalOrders" value="${summary.totalOrders != null ? summary.totalOrders : 0}" />
    <c:set var="paidOrders" value="${summary.paidOrders != null ? summary.paidOrders : 0}" />
    <c:set var="cancelOrders" value="${summary.cancelledOrders != null ? summary.cancelledOrders : 0}" />

    <!-- Rates -->
    <c:set var="paidRate" value="${totalOrders > 0 ? (paidOrders * 100.0 / totalOrders) : 0}" />
    <c:set var="cancelRate" value="${totalOrders > 0 ? (cancelOrders * 100.0 / totalOrders) : 0}" />

    <!-- Stats grid -->
    <div class="stats-grid" style="margin-bottom:1rem;">
        <div class="card stat" style="position:relative; overflow:hidden;">
            <div style="position:absolute; inset:0; background:linear-gradient(135deg, rgba(99,102,241,.18), rgba(16,185,129,.12));"></div>
            <div style="position:relative; display:flex; gap:.9rem; align-items:center;">
                <div class="icon" style="width:46px; height:46px; border-radius:14px; display:grid; place-items:center; background:rgba(99,102,241,.18); font-size:1.35rem;">🧾</div>
                <div>
                    <div class="label">Total Orders</div>
                    <div class="value"><c:out value="${totalOrders}" /></div>
                    <div class="hint">All orders in the system</div>
                </div>
            </div>
        </div>

        <div class="card stat" style="position:relative; overflow:hidden;">
            <div style="position:absolute; inset:0; background:linear-gradient(135deg, rgba(245,158,11,.18), rgba(239,68,68,.10));"></div>
            <div style="position:relative; display:flex; gap:.9rem; align-items:center;">
                <div class="icon" style="width:46px; height:46px; border-radius:14px; display:grid; place-items:center; background:rgba(245,158,11,.18); font-size:1.35rem;">💰</div>
                <div>
                    <div class="label">Total Revenue</div>
                    <div class="value">
                        <c:out value="${summary.totalRevenue != null ? summary.totalRevenue : 0}" />
                    </div>
                    <div class="hint">Paid orders only</div>
                </div>
            </div>
        </div>

        <div class="card stat" style="position:relative; overflow:hidden;">
            <div style="position:absolute; inset:0; background:linear-gradient(135deg, rgba(16,185,129,.18), rgba(59,130,246,.10));"></div>
            <div style="position:relative; display:flex; gap:.9rem; align-items:center;">
                <div class="icon" style="width:46px; height:46px; border-radius:14px; display:grid; place-items:center; background:rgba(16,185,129,.18); font-size:1.35rem;">✅</div>
                <div>
                    <div class="label">Paid Orders</div>
                    <div class="value"><c:out value="${paidOrders}" /></div>
                    <div class="hint">Payment status = PAID</div>
                </div>
            </div>
        </div>

        <div class="card stat" style="position:relative; overflow:hidden;">
            <div style="position:absolute; inset:0; background:linear-gradient(135deg, rgba(239,68,68,.16), rgba(148,163,184,.10));"></div>
            <div style="position:relative; display:flex; gap:.9rem; align-items:center;">
                <div class="icon" style="width:46px; height:46px; border-radius:14px; display:grid; place-items:center; background:rgba(239,68,68,.16); font-size:1.35rem;">❌</div>
                <div>
                    <div class="label">Cancelled Orders</div>
                    <div class="value"><c:out value="${cancelOrders}" /></div>
                    <div class="hint">Order status = Cancelled</div>
                </div>
            </div>
        </div>
    </div>

    <!-- Secondary stats -->
    <div class="stats-grid" style="margin-bottom:1.25rem;">
        <div class="card stat">
            <div class="icon" style="width:46px; height:46px; border-radius:14px; display:grid; place-items:center; background:rgba(148,163,184,.14); font-size:1.35rem;">📆</div>
            <div>
                <div class="label">Orders (Last 7 days)</div>
                <div class="value"><c:out value="${summary.orders7d != null ? summary.orders7d : 0}" /></div>
                <div class="hint">Recent order volume</div>
            </div>
        </div>

        <div class="card stat">
            <div class="icon" style="width:46px; height:46px; border-radius:14px; display:grid; place-items:center; background:rgba(148,163,184,.14); font-size:1.35rem;">📈</div>
            <div>
                <div class="label">Revenue (Last 7 days)</div>
                <div class="value"><c:out value="${summary.revenue7d != null ? summary.revenue7d : 0}" /></div>
                <div class="hint">Paid orders in last 7 days</div>
            </div>
        </div>
    </div>

    <!-- Rates card -->
    <div class="card" style="padding:1.15rem; margin-bottom:1.25rem;">
        <div style="display:flex; align-items:center; justify-content:space-between; gap:1rem; flex-wrap:wrap;">
            <div>
                <div style="font-weight:800; font-size:1.05rem;">Payment &amp; Cancellation Rates</div>
                <div style="color:var(--muted); font-size:.9rem; margin-top:.2rem;">
                    Quick health indicators for the shop
                </div>
            </div>
            <div style="display:flex; gap:.5rem; flex-wrap:wrap;">
                <span class="btn btn-outline" style="pointer-events:none; padding:.35rem .65rem;">
                    Paid rate: <strong style="margin-left:.25rem;"><fmt:formatNumber value="${paidRate}" maxFractionDigits="1"/>%</strong>
                </span>
                <span class="btn btn-outline" style="pointer-events:none; padding:.35rem .65rem;">
                    Cancel rate: <strong style="margin-left:.25rem;"><fmt:formatNumber value="${cancelRate}" maxFractionDigits="1"/>%</strong>
                </span>
            </div>
        </div>

        <div style="margin-top:.9rem; display:grid; gap:.7rem;">
            <div>
                <div style="display:flex; justify-content:space-between; color:var(--muted); font-size:.85rem;">
                    <span>Paid</span><span><fmt:formatNumber value="${paidRate}" maxFractionDigits="1"/>%</span>
                </div>
                <div style="height:10px; border-radius:999px; background:rgba(148,163,184,.20); overflow:hidden;">
                    <div style="height:100%; width:${paidRate}%; background:rgba(16,185,129,.75);"></div>
                </div>
            </div>

            <div>
                <div style="display:flex; justify-content:space-between; color:var(--muted); font-size:.85rem;">
                    <span>Cancelled</span><span><fmt:formatNumber value="${cancelRate}" maxFractionDigits="1"/>%</span>
                </div>
                <div style="height:10px; border-radius:999px; background:rgba(148,163,184,.20); overflow:hidden;">
                    <div style="height:100%; width:${cancelRate}%; background:rgba(239,68,68,.70);"></div>
                </div>
            </div>
        </div>
    </div>

    <!-- Table -->
    <div class="card quick-links" style="padding:1.15rem;">
        <div style="display:flex; align-items:center; justify-content:space-between; gap:1rem; flex-wrap:wrap;">
            <div>
                <div class="quick-title" style="margin:0; font-weight:800;">Daily revenue</div>
                <div style="color:var(--muted); font-size:.9rem; margin-top:.25rem;">Revenue breakdown by day</div>
            </div>
            <a class="btn btn-outline" href="${ctx}/admin/orders" style="padding:.45rem .8rem;">View orders</a>
        </div>

        <div style="overflow-x:auto; margin-top:.9rem;">
            <table class="admin-table" style="width:100%; border-collapse:separate; border-spacing:0; font-size:.92rem;">
                <thead>
                <tr>
                    <th style="text-align:left; padding:.7rem .7rem; border-bottom:1px solid var(--line); position:sticky; top:0; background:var(--surface); z-index:1;">
                        Date
                    </th>
                    <th style="text-align:right; padding:.7rem .7rem; border-bottom:1px solid var(--line); position:sticky; top:0; background:var(--surface); z-index:1;">
                        Orders
                    </th>
                    <th style="text-align:right; padding:.7rem .7rem; border-bottom:1px solid var(--line); position:sticky; top:0; background:var(--surface); z-index:1;">
                        Revenue
                    </th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${dailyStats}" var="row" varStatus="st">
                    <tr style="${st.index % 2 == 0 ? 'background:rgba(148,163,184,.06);' : ''}">
                        <td style="padding:.65rem .7rem; border-bottom:1px solid var(--line);">
                            <c:out value="${row.date}" />
                        </td>
                        <td style="padding:.65rem .7rem; border-bottom:1px solid var(--line); text-align:right; font-variant-numeric: tabular-nums;">
                            <c:out value="${row.orderCount}" />
                        </td>
                        <td style="padding:.65rem .7rem; border-bottom:1px solid var(--line); text-align:right; font-variant-numeric: tabular-nums;">
                            <c:out value="${row.revenue}" />
                        </td>
                    </tr>
                </c:forEach>

                <c:if test="${empty dailyStats}">
                    <tr>
                        <td colspan="3" style="padding:1rem; text-align:center; color:var(--muted);">
                            No data available.
                        </td>
                    </tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>

</main>
</div>

<script>
    const body = document.body;
    const toggleBtn = document.getElementById('sidebarToggle');
    if (localStorage.getItem('sidebar-collapsed') === 'true') {
        body.classList.add('sidebar-collapsed');
    }
    if (toggleBtn) {
        toggleBtn.addEventListener('click', () => {
            body.classList.toggle('sidebar-collapsed');
            localStorage.setItem('sidebar-collapsed', body.classList.contains('sidebar-collapsed'));
        });
    }
</script>
</body>
</html>

