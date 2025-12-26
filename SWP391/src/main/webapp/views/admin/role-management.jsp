<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Admin • Role Management</title>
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

        /* Layout for role list + form */
        .layout-grid {
            display: grid;
            grid-template-columns: minmax(0, 1.6fr) minmax(320px, 0.9fr);
            gap: 1.5rem;
            align-items: flex-start;
        }
        @media (max-width: 900px) {
            .layout-grid {
                grid-template-columns: 1fr;
            }
        }

        table{ width:100%; border-collapse:collapse; }
        th, td{ padding:.75rem 1rem; text-align:left; border-bottom:1px solid var(--line); }
        th{
            background:#f9fafb;
            font-size:.75rem;
            text-transform:uppercase;
            letter-spacing:0.05em;
            color:var(--muted);
            font-weight:600;
        }
        tbody tr:hover{
            background:#f9fafb;
        }

        /* View-only styles (no form/actions needed) */
        .empty-row{
            text-align:center;
            padding:3rem;
            color:var(--muted);
            font-size:.95rem;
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
<!--            <a href="<%=request.getContextPath()%>/" class="btn btn-outline">Go to Site</a>-->
            <a href="<%=request.getContextPath()%>/logout" class="btn btn-muted">Logout</a>
        </div>
    </div>
</header>

<div class="shell">
    <!-- Sidebar -->
    <jsp:include page="common/sidebar.jsp">
        <jsp:param name="activeMenu" value="roles" />
    </jsp:include>

    <!-- Main -->
    <main class="main">
        <h1 style="font-size:1.6rem; font-weight:800; margin-bottom:1.25rem;">Role Management</h1>

        <div class="card">
            <table>
                <thead>
                <tr>
                    <th style="width:72px;">ID</th>
                    <th>Name</th>
                    <th>Description</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="r" items="${roles}">
                    <tr>
                        <td>${r.id}</td>
                        <td><strong>${r.name}</strong></td>
                        <td>${r.description}</td>
                    </tr>
                </c:forEach>
                <c:if test="${empty roles}">
                    <tr>
                        <td colspan="3" class="empty-row">
                            No roles found.
                        </td>
                    </tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </main>
</div>

<script>
    // simple sidebar toggle like other admin pages
    (function () {
        const toggle = document.getElementById('sidebarToggle');
        if (!toggle) return;
        toggle.addEventListener('click', function () {
            document.body.classList.toggle('sidebar-collapsed');
        });
    })();
</script>
</body>
</html>