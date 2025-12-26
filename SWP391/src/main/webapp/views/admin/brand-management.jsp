<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Admin • Brand Management</title>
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
            transition:all 0.2s ease;
        }
        .btn-outline{background:transparent;color:var(--ink);border:1px solid var(--line);}
        .btn-outline:hover{background:#f9fafb;border-color:var(--primary);}
        .btn-muted{background:#f3f4f6;color:var(--ink);}
        .btn-primary{background:var(--primary);color:#fff;}
        .btn-primary:hover{background:#5568d3;transform:translateY(-1px);box-shadow:0 4px 6px rgba(102,126,234,0.3);}
        .btn-danger{background:var(--danger);color:#fff;}
        .btn-danger:hover{background:#dc2626;}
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
        .badge.products{background:#eef2ff;color:#3730a3;}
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
        }
        .icon-btn:hover{background:#f3f4f6;transform:translateY(-1px);box-shadow:0 1px 3px rgba(0,0,0,0.08);}
        .icon-btn.view{color:#2563eb;}
        .icon-btn.edit{color:#16a34a;}
        .icon-btn.delete{color:#dc2626;}
        .modal{display:none;position:fixed;top:0;left:0;width:100%;height:100%;background:rgba(0,0,0,0.5);z-index:1000;align-items:center;justify-content:center;}
        .modal.active{display:flex;}
        .modal-content{background:var(--surface);border-radius:var(--radius);padding:2rem;max-width:600px;width:90%;max-height:90vh;overflow-y:auto;box-shadow:0 20px 25px -5px rgba(0,0,0,0.1);}
        .modal-header{display:flex;align-items:center;justify-content:space-between;margin-bottom:1.5rem;}
        .modal-title{font-size:1.5rem;font-weight:800;margin:0;}
        .modal-close{background:none;border:none;font-size:1.5rem;cursor:pointer;color:var(--muted);padding:0;width:32px;height:32px;display:flex;align-items:center;justify-content:center;border-radius:6px;}
        .modal-close:hover{background:#f3f4f6;color:var(--ink);}
        .modal-body{margin-bottom:1.5rem;}
        .modal-footer{display:flex;gap:.5rem;justify-content:flex-end;}
        .form-group{margin-bottom:1rem;}
        .form-label{display:block;font-weight:600;margin-bottom:.4rem;font-size:.9rem;color:var(--muted);}
        .form-input,.form-select,.form-textarea{width:100%;padding:.6rem .9rem;border:1px solid var(--line);border-radius:8px;font-size:.9rem;background:#fff;}
        .form-input:focus,.form-select:focus,.form-textarea:focus{outline:none;border-color:var(--primary);box-shadow:0 0 0 1px rgba(102,126,234,0.25);}
        .form-textarea{min-height:80px;resize:vertical;}
        .alert{padding:.75rem 1rem;border-radius:8px;margin-bottom:1rem;}
        .alert-success{background:#dcfce7;color:#065f46;border:1px solid #86efac;}
        .alert-error{background:#fee2e2;color:#991b1b;border:1px solid #fca5a5;}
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
           
            <a href="<%=request.getContextPath()%>/logout" class="btn btn-muted">Logout</a>
        </div>
    </div>
</header>

<div class="shell">
    <!-- Sidebar -->
    <jsp:include page="common/sidebar.jsp">
        <jsp:param name="activeMenu" value="brands"/>
    </jsp:include>

    <!-- Main -->
    <main class="main">
        <h1 style="font-size:1.6rem; font-weight:800; margin-bottom:1rem;">Brand Management</h1>

        <!-- Alerts -->
        <c:if test="${not empty success}">
            <div class="alert alert-success"><c:out value="${success}"/></div>
        </c:if>
        <c:if test="${not empty sessionScope.success}">
            <div class="alert alert-success"><c:out value="${sessionScope.success}"/></div>
            <c:remove var="success" scope="session"/>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alert alert-error"><c:out value="${error}"/></div>
        </c:if>
        <c:if test="${not empty sessionScope.error}">
            <div class="alert alert-error"><c:out value="${sessionScope.error}"/></div>
            <c:remove var="error" scope="session"/>
        </c:if>

        <!-- Toolbar filter -->
        <form class="toolbar" method="get" action="${pageContext.request.contextPath}/admin/brands">
            <div class="toolbar-left">
                <input class="input" type="text" name="keyword" value="${param.keyword}" placeholder="Search brand name">
            </div>
            <div class="toolbar-right">
                <button class="btn btn-outline" type="submit">Search</button>
                <a class="btn btn-muted" href="${pageContext.request.contextPath}/admin/brands">Reset</a>
                <button type="button" class="btn btn-primary" onclick="openCreateModal()">+ Create Brand</button>
            </div>
        </form>

        <!-- Table -->
        <div class="card" style="margin-top:1rem;">
            <div class="table-wrap">
                <table>
                    <thead>
                    <tr>
                        <th style="width:72px;">ID</th>
                        <th>Name</th>
                        <th>Description</th>
                        <th style="width:120px;">Logo</th>
                        <th style="width:100px;">Products</th>
                        <th style="width:150px;">Created Date</th>
                        <th style="width:150px; text-align:center;">Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:if test="${empty brands}">
                        <tr>
                            <td colspan="7" style="text-align:center; color:var(--muted);">No brands found</td>
                        </tr>
                    </c:if>
                    <c:forEach var="brand" items="${brands}">
                        <tr>
                            <td>${brand.id}</td>
                            <td><strong><c:out value="${brand.name}"/></strong></td>
                            <td>
                                <c:choose>
                                    <c:when test="${not empty brand.description}">
                                        <c:out value="${brand.description}"/>
                                    </c:when>
                                    <c:otherwise>
                                        <span style="color:var(--muted);">-</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${not empty brand.logoUrl}">
                                        <img src="<c:out value="${brand.logoUrl}"/>" alt="<c:out value="${brand.name}"/>" 
                                             style="width:40px;height:40px;object-fit:contain;border-radius:4px;">
                                    </c:when>
                                    <c:otherwise>
                                        <span style="color:var(--muted);">-</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <c:set var="productCount" value="${productCounts[brand.id]}" />
                                <span class="badge products">
                                    <c:choose>
                                        <c:when test="${not empty productCount}">
                                            ${productCount}
                                        </c:when>
                                        <c:otherwise>0</c:otherwise>
                                    </c:choose>
                                </span>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${not empty brand.createdAt}">
                                        ${brand.createdAt}
                                    </c:when>
                                    <c:otherwise>
                                        <span style="color:var(--muted);">-</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td class="actions-cell">
                                <button type="button" class="icon-btn view view-details-btn" title="View details" 
                                        data-id="${brand.id}" data-name="<c:out value="${brand.name}"/>" 
                                        data-description="<c:out value="${brand.description != null ? brand.description : ''}"/>"
                                        data-logourl="<c:out value="${brand.logoUrl != null ? brand.logoUrl : ''}"/>"
                                        data-createdat="${brand.createdAt}">🔍</button>
                                <button type="button" class="icon-btn edit edit-btn" title="Edit brand" 
                                        data-id="${brand.id}" data-name="<c:out value="${brand.name}"/>" 
                                        data-description="<c:out value="${brand.description != null ? brand.description : ''}"/>"
                                        data-logourl="<c:out value="${brand.logoUrl != null ? brand.logoUrl : ''}"/>">✏️</button>
                                <button type="button" class="icon-btn delete delete-btn" title="Delete brand" 
                                        data-id="${brand.id}" data-name="<c:out value="${brand.name}"/>">🗑</button>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </main>
</div>

<!-- View Details Modal -->
<div id="viewModal" class="modal">
    <div class="modal-content">
        <div class="modal-header">
            <h2 class="modal-title">Brand Details</h2>
            <button class="modal-close" onclick="closeModal('viewModal')">&times;</button>
        </div>
        <div class="modal-body">
            <div style="display:flex; padding:.75rem 0; border-bottom:1px solid var(--line);">
                <div style="font-weight:600; width:140px; color:var(--muted); font-size:.9rem;">ID:</div>
                <div style="flex:1; color:var(--ink);" id="viewId">-</div>
            </div>
            <div style="display:flex; padding:.75rem 0; border-bottom:1px solid var(--line);">
                <div style="font-weight:600; width:140px; color:var(--muted); font-size:.9rem;">Name:</div>
                <div style="flex:1; color:var(--ink);" id="viewName">-</div>
            </div>
            <div style="display:flex; padding:.75rem 0; border-bottom:1px solid var(--line);">
                <div style="font-weight:600; width:140px; color:var(--muted); font-size:.9rem;">Description:</div>
                <div style="flex:1; color:var(--ink);" id="viewDescription">-</div>
            </div>
            <div style="display:flex; padding:.75rem 0; border-bottom:1px solid var(--line);">
                <div style="font-weight:600; width:140px; color:var(--muted); font-size:.9rem;">Logo URL:</div>
                <div style="flex:1; color:var(--ink);" id="viewLogoUrl">-</div>
            </div>
            <div style="display:flex; padding:.75rem 0; border-bottom:1px solid var(--line);">
                <div style="font-weight:600; width:140px; color:var(--muted); font-size:.9rem;">Created Date:</div>
                <div style="flex:1; color:var(--ink);" id="viewCreatedAt">-</div>
            </div>
        </div>
        <div class="modal-footer">
            <button type="button" class="btn btn-outline" onclick="closeModal('viewModal')">Close</button>
        </div>
    </div>
</div>

<!-- Edit Modal -->
<div id="editModal" class="modal">
    <div class="modal-content">
        <div class="modal-header">
            <h2 class="modal-title">Edit Brand</h2>
            <button class="modal-close" onclick="closeModal('editModal')">&times;</button>
        </div>
        <form id="editForm" method="post" action="${pageContext.request.contextPath}/admin/brands">
            <input type="hidden" name="action" value="update">
            <input type="hidden" name="id" id="editId">
            <div class="modal-body">
                <div class="form-group">
                    <label class="form-label" for="editName">Name <span style="color:var(--danger);">*</span></label>
                    <input type="text" class="form-input" id="editName" name="name" required>
                </div>
                <div class="form-group">
                    <label class="form-label" for="editDescription">Description</label>
                    <textarea class="form-textarea" id="editDescription" name="description" placeholder="Brand description (optional)"></textarea>
                </div>
                <div class="form-group">
                    <label class="form-label" for="editLogoUrl">Logo URL</label>
                    <input type="text" class="form-input" id="editLogoUrl" name="logoUrl" placeholder="https://example.com/logo.png">
                </div>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-outline" onclick="closeModal('editModal')">Cancel</button>
                <button type="submit" class="btn btn-primary">Save Changes</button>
            </div>
        </form>
    </div>
</div>

<!-- Create Modal -->
<div id="createModal" class="modal">
    <div class="modal-content">
        <div class="modal-header">
            <h2 class="modal-title">Create New Brand</h2>
            <button class="modal-close" onclick="closeModal('createModal')">&times;</button>
        </div>
        <form id="createForm" method="post" action="${pageContext.request.contextPath}/admin/brands">
            <input type="hidden" name="action" value="create">
            <div class="modal-body">
                <div class="form-group">
                    <label class="form-label" for="createName">Name <span style="color:var(--danger);">*</span></label>
                    <input type="text" class="form-input" id="createName" name="name" required>
                </div>
                <div class="form-group">
                    <label class="form-label" for="createDescription">Description</label>
                    <textarea class="form-textarea" id="createDescription" name="description" placeholder="Brand description (optional)"></textarea>
                </div>
                <div class="form-group">
                    <label class="form-label" for="createLogoUrl">Logo URL</label>
                    <input type="text" class="form-input" id="createLogoUrl" name="logoUrl" placeholder="https://example.com/logo.png">
                </div>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-outline" onclick="closeModal('createModal')">Cancel</button>
                <button type="submit" class="btn btn-primary">Create Brand</button>
            </div>
        </form>
    </div>
</div>

<!-- Delete Modal -->
<div id="deleteModal" class="modal">
    <div class="modal-content">
        <div class="modal-header">
            <h2 class="modal-title">Delete Brand</h2>
            <button class="modal-close" onclick="closeModal('deleteModal')">&times;</button>
        </div>
        <div class="modal-body">
            <p>Are you sure you want to delete brand <strong id="deleteName">-</strong>?</p>
            <p style="color:var(--danger); margin-top:.5rem; font-size:.9rem;">This action cannot be undone. Make sure the brand has no products associated with it.</p>
        </div>
        <div class="modal-footer">
            <button type="button" class="btn btn-outline" onclick="closeModal('deleteModal')">Cancel</button>
            <button type="button" class="btn btn-danger" onclick="confirmDelete()">Delete</button>
        </div>
    </div>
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

    function openModal(modalId) {
        document.getElementById(modalId).classList.add('active');
        document.body.style.overflow = 'hidden';
    }
    function closeModal(modalId) {
        document.getElementById(modalId).classList.remove('active');
        document.body.style.overflow = '';
    }
    document.querySelectorAll('.modal').forEach(modal => {
        modal.addEventListener('click', (e) => {
            if (e.target === modal) closeModal(modal.id);
        });
    });

    function openViewModal(button) {
        const id = button.getAttribute('data-id');
        const name = button.getAttribute('data-name');
        const description = button.getAttribute('data-description');
        const logoUrl = button.getAttribute('data-logourl');
        const createdAt = button.getAttribute('data-createdat');

        document.getElementById('viewId').textContent = id;
        document.getElementById('viewName').textContent = name;
        document.getElementById('viewDescription').textContent = description || '-';
        document.getElementById('viewLogoUrl').textContent = logoUrl || '-';
        document.getElementById('viewCreatedAt').textContent = createdAt || '-';
        openModal('viewModal');
    }

    let currentEditId = null;
    function openEditModal(button) {
        currentEditId = button.getAttribute('data-id');
        document.getElementById('editId').value = currentEditId;
        document.getElementById('editName').value = button.getAttribute('data-name');
        document.getElementById('editDescription').value = button.getAttribute('data-description') || '';
        document.getElementById('editLogoUrl').value = button.getAttribute('data-logourl') || '';
        openModal('editModal');
    }

    let currentDeleteId = null;
    function openDeleteModal(button) {
        currentDeleteId = button.getAttribute('data-id');
        document.getElementById('deleteName').textContent = button.getAttribute('data-name');
        openModal('deleteModal');
    }

    function openCreateModal() {
        document.getElementById('createForm').reset();
        openModal('createModal');
    }

    function confirmDelete() {
        if (currentDeleteId) {
            const form = document.createElement('form');
            form.method = 'POST';
            form.action = ctx + '/admin/brands';
            const actionInput = document.createElement('input');
            actionInput.type = 'hidden';
            actionInput.name = 'action';
            actionInput.value = 'delete';
            form.appendChild(actionInput);
            const idInput = document.createElement('input');
            idInput.type = 'hidden';
            idInput.name = 'id';
            idInput.value = currentDeleteId;
            form.appendChild(idInput);
            document.body.appendChild(form);
            form.submit();
        }
    }

    document.addEventListener('DOMContentLoaded', function() {
        document.querySelectorAll('.view-details-btn').forEach(btn => {
            btn.addEventListener('click', function() { openViewModal(this); });
        });
        document.querySelectorAll('.edit-btn').forEach(btn => {
            btn.addEventListener('click', function() { openEditModal(this); });
        });
        document.querySelectorAll('.delete-btn').forEach(btn => {
            btn.addEventListener('click', function() { openDeleteModal(this); });
        });
    });
</script>
</body>
</html>

