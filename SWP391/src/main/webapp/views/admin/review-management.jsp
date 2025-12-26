<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Review Management</title>
    <script src="https://cdn.tailwindcss.com"></script>
    <style>
        /* Reuse styles from user-management.jsp or define common styles */
        :root{--bg:#f8f9fa;--surface:#ffffff;--ink:#2d3748;--muted:#4a5568;--primary:#667eea;--line:rgba(0,0,0,0.06);--radius:12px;}
        *{box-sizing:border-box;}
        body{margin:0;background:var(--bg);color:var(--ink);font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,Oxygen,Ubuntu,Cantarell,sans-serif;height:100%;}
        header{position:sticky;top:0;z-index:50;background:var(--surface);box-shadow:0 2px 8px rgba(0,0,0,0.05);}
        .header-wrap{max-width:1200px;margin:0 auto;padding:1rem 1.25rem;display:flex;align-items:center;justify-content:space-between;}
        .brand{font-weight:800;font-size:1.25rem;}
        .shell{max-width:1200px;margin:0 auto;display:flex;gap:1.25rem;padding:1.25rem;}
        .sidebar{width:260px;min-width:260px;background:var(--surface);border:1px solid var(--line);border-radius:var(--radius);height:max(72vh,600px);position:sticky;top:88px;padding:.75rem;}
        .main{flex:1;min-width:0;}
        .card{background:var(--surface);border:1px solid var(--line);border-radius:var(--radius);overflow:hidden;}
        
        /* Table Styles */
        .table-wrap{overflow-x:auto;}
        table{width:100%;border-collapse:collapse;}
        th{text-align:left;padding:1rem;background:#f8f9fa;font-weight:600;font-size:.85rem;color:var(--muted);white-space:nowrap;}
        td{padding:1rem;border-top:1px solid var(--line);font-size:.9rem;}
        tr:hover td{background:#f8f9fa;}
        
        .badge{padding:.25rem .6rem;border-radius:99px;font-size:.75rem;font-weight:600;}
        .bg-green{background:#def7ec;color:#03543f;}
        .bg-red{background:#fde8e8;color:#9b1c1c;}
        .bg-yellow{background:#fef3c7;color:#92400e;}
        
        .nav-link{display:flex;align-items:center;gap:.6rem;padding:.65rem .75rem;margin:.2rem 0;border-radius:10px;color:var(--muted);text-decoration:none;font-weight:600;}
        .nav-link:hover{background:#f3f4f6;color:var(--ink);}
        .nav-link.active{background:#eef2ff;color:var(--primary);}
        .nav-icon{width:24px;display:flex;justify-content:center;}
        
        .btn-sm{padding:.25rem .5rem;font-size:.8rem;border-radius:6px;cursor:pointer;border:none;}
        .btn-danger{background:#fde8e8;color:#c81e1e;}
        .btn-success{background:#def7ec;color:#03543f;}
        .btn-secondary{background:#f3f4f6;color:#4b5563;}
    </style>
</head>
<body>
    <c:set var="currentUser" value="${sessionScope.user}" />
    <c:set var="isStaff" value="${currentUser != null && currentUser.role != null && currentUser.role.name == 'STAFF'}" />
    <header>
        <div class="header-wrap">
            <div class="brand">${isStaff ? 'Staff' : 'Admin'} Dashboard</div>
            <a href="${pageContext.request.contextPath}/logout" style="color:var(--primary);text-decoration:none;font-weight:600;">Logout</a>
        </div>
    </header>
    
    <div class="shell">
         <!-- Sidebar -->
    <jsp:include page="common/sidebar.jsp">
        <jsp:param name="activeMenu" value="reviews"/>
    </jsp:include>
        <main class="main">
            <div class="card">
                <div style="padding:1.5rem;border-bottom:1px solid var(--line);display:flex;justify-content:space-between;align-items:center;">
                    <h2 style="margin:0;font-size:1.25rem;">Review Management</h2>
                </div>
                
                <div class="table-wrap">
                    <table>
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Product</th>
                                <th>User</th>
                                <th>Rating</th>
                                <th>Comment</th>
                                <th>Date</th>
<!--                                <th>Status</th>-->
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="r" items="${reviews}">
                                <tr>
                                    <td>${r.id}</td>
                                    <td>
                                        <div style="font-weight:600;max-width:200px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;" title="${r.productName}">
                                            ${r.productName}
                                        </div>
                                    </td>
                                    <td>${r.userFullName}</td>
                                    <td>
                                        <span style="color:#fbbf24;">
                                            <c:forEach begin="1" end="${r.rating}">★</c:forEach>
                                        </span>
                                    </td>
                                    <td>
                                        <div style="max-width:250px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;" title="${r.comment}">
                                            ${r.comment}
                                        </div>
                                    </td>
                                    <td><fmt:formatDate value="${r.createdAt}" pattern="dd/MM/yyyy HH:mm"/></td>
                                    
                                    <td>
                                        <div style="display:flex;gap:0.5rem;">
                                            <c:if test="${r.status == 1}">
                                                <form action="${pageContext.request.contextPath}/admin/review" method="post" style="display:inline;">
                                                    <input type="hidden" name="action" value="hide">
                                                    <input type="hidden" name="id" value="${r.id}">
<!--                                                    <button type="submit" class="btn-sm btn-secondary" onclick="return confirm('Hide this review?')">Hide</button>-->
                                                </form>
                                            </c:if>
                                            <c:if test="${r.status != 1}">
                                                <form action="${pageContext.request.contextPath}/admin/review" method="post" style="display:inline;">
                                                    <input type="hidden" name="action" value="show">
                                                    <input type="hidden" name="id" value="${r.id}">
                                                    <button type="submit" class="btn-sm btn-success" onclick="return confirm('Show this review?')">Show</button>
                                                </form>
                                            </c:if>
                                            
                                            <form action="${pageContext.request.contextPath}/admin/review" method="post" style="display:inline;">
                                                <input type="hidden" name="action" value="delete">
                                                <input type="hidden" name="id" value="${r.id}">
                                                <button type="submit" class="btn-sm btn-danger" onclick="return confirm('Delete this review permanently?')">Delete</button>
                                            </form>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty reviews}">
                                <tr>
                                    <td colspan="8" style="text-align:center;padding:2rem;color:var(--muted);">No reviews found.</td>
                                </tr>
                            </c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </main>
    </div>
</body>
</html>
