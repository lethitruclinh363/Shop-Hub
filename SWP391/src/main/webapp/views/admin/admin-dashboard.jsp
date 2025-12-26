<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!doctype html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <title>Admin • Dashboard</title>
        <meta name="viewport" content="width=device-width, initial-scale=1.0">

        <!-- Tailwind nếu homepage đang dùng -->
        <script src="https://cdn.tailwindcss.com"></script>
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
            .btn-outline{
                background:transparent;
                color:var(--ink);
                border:1px solid var(--line);
            }
            .btn-muted{
                background:#f3f4f6;
                color:var(--ink);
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

            /* Hero / Welcome */
            .welcome-card{
                padding:2rem 2.25rem;
                margin-bottom:1.25rem;
                background:linear-gradient(135deg, #667eea 0%, #764ba2 100%);
                color:#fff;
                border:none;
                position:relative;
                overflow:hidden;
            }
            .welcome-card::after{
                content:"";
                position:absolute;
                inset:auto -80px -80px auto;
                width:220px;
                height:220px;
                background:rgba(255,255,255,0.08);
                border-radius:999px;
            }
            .welcome-title{
                font-size:2rem;
                font-weight:800;
                margin:0 0 .5rem 0;
            }
            .welcome-sub{
                margin:0;
                max-width:520px;
                opacity:.95;
            }

            /* Stats */
            .stats-grid{
                display:grid;
                grid-template-columns:repeat(4, minmax(160px,1fr));
                gap:1rem;
            }
            .stat{
                display:flex;
                align-items:center;
                gap:1rem;
                padding:1rem 1.1rem;
            }
            .stat .icon{
                width:42px;
                height:42px;
                border-radius:10px;
                background:#eef2ff;
                color:var(--primary);
                display:grid;
                place-items:center;
                font-weight:800;
            }
            .stat .label{
                font-size:.85rem;
                color:var(--muted);
            }
            .stat .value{
                font-size:1.25rem;
                font-weight:800;
            }
            .stat .hint{
                font-size:.75rem;
                color:var(--muted);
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
                .stats-grid{
                    grid-template-columns:repeat(2, minmax(0,1fr));
                }
            }
            @media (max-width: 600px){
                .stats-grid{
                    grid-template-columns:1fr;
                }
            }
        </style>
    </head>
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
                        ShopHub <span class="brand-accent">${isStaff != null && isStaff ? 'Staff' : 'Admin'}</span>
                    </span>
                </div>
                <div style="display:flex; align-items:center; gap:.6rem;">
                    <span style="color:var(--muted); font-weight:600;">
                        Hello, ${isStaff != null && isStaff ? 'Staff' : 'Admin'}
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
                <jsp:param name="activeMenu" value="home"/>
            </jsp:include>

    <!-- Main -->
    <main class="main">
        <!-- Welcome -->
        <div class="card welcome-card">
            <h1 class="welcome-title">Welcome to ${isStaff != null && isStaff ? 'Staff' : 'Admin'} Dashboard</h1>
            <p class="welcome-sub">
                <c:choose>
                    <c:when test="${isStaff != null && isStaff}">
                        From here you can manage products, orders, reports, and reviews for ShopHub. Choose an item on the left sidebar to get started.
                    </c:when>
                    <c:otherwise>
                        From here you can manage users, products, orders, reports, and system settings for ShopHub. Choose an item on the left sidebar to get started.
                    </c:otherwise>
                </c:choose>
            </p>
        </div>

        <!-- Stats -->
        <div class="stats-grid">
            <div class="card stat">
                <div class="icon">👤</div>
                <div>
                    <div class="label">Total Users</div>
                    <div class="value">
                        <%= request.getAttribute("statTotalUsers") != null ? request.getAttribute("statTotalUsers") : "0"%>
                    </div>
                    <div class="hint">Total accounts in the system</div>
                </div>
            </div>
            <div class="card stat">
                <div class="icon">✅</div>
                <div>
                    <div class="label">Active Users</div>
                    <div class="value">
                        <%= request.getAttribute("statActive") != null ? request.getAttribute("statActive") : "0"%>
                    </div>
                    <div class="hint">Currently active</div>
                </div>
            </div>
            <div class="card stat">
                <div class="icon">🕒</div>
                <div>
                    <div class="label">New (7 days)</div>
                    <div class="value">
                        <%= request.getAttribute("statNew7d") != null ? request.getAttribute("statNew7d") : "0"%>
                    </div>
                    <div class="hint">Newly created accounts</div>
                </div>
            </div>
            <div class="card stat">
                <div class="icon">🛍️</div>
                <div>
                    <div class="label">Orders (7 days)</div>
                    <div class="value">
                        <%= request.getAttribute("statOrders7d") != null ? request.getAttribute("statOrders7d") : "0"%>
                    </div>
                    <div class="hint">Recent orders</div>
                </div>
            </div>
        </div>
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
        </script>
    </body>
</html>
