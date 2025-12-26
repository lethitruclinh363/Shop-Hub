<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Admin • Settings</title>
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

        .card{
            background:var(--surface);
            border:1px solid var(--line);
            border-radius:var(--radius);
            padding:1.5rem;
            margin-bottom:1rem;
        }
        .card-title{
            font-size:1.1rem;
            font-weight:700;
            margin-bottom:.75rem;
        }
        .field-label{
            font-size:.9rem;
            color:var(--muted);
            margin-bottom:.15rem;
        }
        .field-value{
            font-weight:600;
        }

        @media (max-width: 900px){
            .shell{flex-direction:column;}
            .sidebar{position:static;width:100%;min-width:0;height:auto;}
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
          
            <a href="${pageContext.request.contextPath}/logout" class="btn btn-muted">Logout</a>
        </div>
    </div>
</header>

<div class="shell">
    <!-- Sidebar -->
    <jsp:include page="common/sidebar.jsp">
        <jsp:param name="activeMenu" value="settings"/>
    </jsp:include>

    <!-- Main -->
    <main class="main">
        <h1 style="font-size:1.6rem; font-weight:800; margin-bottom:1.25rem;">${isStaff ? 'Staff' : 'Admin'} Settings</h1>

        <!-- Admin profile card -->
        <div class="card">
            <div class="card-title">${isStaff ? 'Staff' : 'Admin'} Profile</div>
            <div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(220px,1fr));gap:1rem;">
                <div>
                    <div class="field-label">Full Name</div>
                    <div class="field-value">
                        <c:out value="${sessionScope.user != null ? sessionScope.user.fullName : (isStaff ? 'Staff' : 'Admin')}"/>
                    </div>
                </div>
                <div>
                    <div class="field-label">Email</div>
                    <div class="field-value">
                        <c:out value="${sessionScope.user != null ? sessionScope.user.email : '-'}"/>
                    </div>
                </div>
                <div>
                    <div class="field-label">Username</div>
                    <div class="field-value">
                        <c:out value="${sessionScope.user != null ? sessionScope.user.username : '-'}"/>
                    </div>
                </div>
                <div>
                    <div class="field-label">Role</div>
                    <div class="field-value">
                        <c:out value="${sessionScope.user != null && sessionScope.user.role != null ? sessionScope.user.role.name : 'ADMIN'}"/>
                    </div>
                </div>
            </div>
        </div>

        <!-- Security / change password -->
        <div class="card">
            <div class="card-title">Security</div>
            
            <c:if test="${not empty success}">
                <div style="padding: 10px; background-color: #d4edda; color: #155724; border-radius: 5px; margin-bottom: 15px;">
                    ${success}
                </div>
                <c:remove var="success" scope="request"/>
            </c:if>
            <c:if test="${not empty error}">
                <div style="padding: 10px; background-color: #f8d7da; color: #721c24; border-radius: 5px; margin-bottom: 15px;">
                    ${error}
                </div>
                <c:remove var="error" scope="request"/>
            </c:if>

            <p style="color:var(--muted); font-size:.9rem; margin-bottom:1rem;">
                Change your ${isStaff ? 'staff' : 'admin'} account password regularly to keep your account secure.
            </p>
            
            <form action="${pageContext.request.contextPath}/admin/settings" method="post" style="max-width: 400px;">
                <div style="margin-bottom: 1rem;">
                    <label style="display: block; margin-bottom: 0.5rem; font-size: 0.9rem; font-weight: 600;">Current Password</label>
                    <input type="password" name="currentPassword" required style="width: 100%; padding: 0.5rem; border: 1px solid var(--line); border-radius: 6px;">
                </div>
                <div style="margin-bottom: 1rem;">
                    <label style="display: block; margin-bottom: 0.5rem; font-size: 0.9rem; font-weight: 600;">New Password</label>
                    <input type="password" name="newPassword" required minlength="6" style="width: 100%; padding: 0.5rem; border: 1px solid var(--line); border-radius: 6px;">
                </div>
                <div style="margin-bottom: 1rem;">
                    <label style="display: block; margin-bottom: 0.5rem; font-size: 0.9rem; font-weight: 600;">Confirm Password</label>
                    <input type="password" name="confirmPassword" required style="width: 100%; padding: 0.5rem; border: 1px solid var(--line); border-radius: 6px;">
                </div>
                <button type="submit" class="btn btn-primary">Change Password</button>
            </form>
        </div>
    </main>
</div>

<script>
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


