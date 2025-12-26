<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Admin • Spec Template Management</title>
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

        .card{background:var(--surface);border:1px solid var(--line);border-radius:var(--radius);padding:1.5rem;}
        .alert{padding:.75rem 1rem;border-radius:8px;margin-bottom:1rem;}
        .alert-success{background:#dcfce7;color:#065f46;border:1px solid #86efac;}
        .alert-error{background:#fee2e2;color:#991b1b;border:1px solid #fca5a5;}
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
        .badge.required{background:#fee2e2;color:#991b1b;}
        .badge.optional{background:#e0e7ff;color:#3730a3;}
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
        .form-input,.form-select{width:100%;padding:.6rem .9rem;border:1px solid var(--line);border-radius:8px;font-size:.9rem;background:#fff;}
        .form-input:focus,.form-select:focus{outline:none;border-color:var(--primary);box-shadow:0 0 0 1px rgba(102,126,234,0.25);}
        .form-checkbox{width:18px;height:18px;cursor:pointer;}

        @media (max-width: 900px){
            .shell{flex-direction:column;}
            .sidebar{position:static;width:100%;min-width:0;height:auto;}
        }
    </style>
</head>
<body>
<header>
    <div class="header-wrap">
        <div class="brand">
            <button id="sidebarToggle" type="button" class="btn btn-muted" style="padding:.35rem .6rem; border-radius:999px;">☰</button>
            <span>ShopHub <span class="brand-accent">Admin</span></span>
        </div>
        <div style="display:flex; align-items:center; gap:.6rem;">
            <a href="<%=request.getContextPath()%>/admin/categories" class="btn btn-outline">← Back to Categories</a>
            <a href="<%=request.getContextPath()%>/" class="btn btn-outline">Go to Site</a>
            <a href="<%=request.getContextPath()%>/logout" class="btn btn-muted">Logout</a>
        </div>
    </div>
</header>

<div class="shell">
    <!-- Sidebar -->
    <jsp:include page="common/sidebar.jsp">
        <jsp:param name="activeMenu" value="categories" />
    </jsp:include>

    <!-- Main -->
    <main class="main">
        <div style="display:flex; align-items:center; justify-content:space-between; margin-bottom:1.25rem; gap:.75rem;">
            <div>
                <h1 style="font-size:1.6rem; font-weight:800; margin:0 0 .25rem 0;">Spec Template Management</h1>
                <p style="color:var(--muted); margin:0;">Category: <strong>${category.name}</strong></p>
            </div>
            <div style="display:flex; align-items:center; gap:.5rem;">
                <a href="<%=request.getContextPath()%>/admin/categories" class="btn btn-muted">← Back</a>
                <button type="button" class="btn btn-primary" onclick="openCreateModal()">+ Add Attribute</button>
            </div>
        </div>

    <!-- Alerts -->
    <c:if test="${not empty success}">
        <div class="alert alert-success">${success}</div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-error">${error}</div>
    </c:if>

        <!-- Table -->
        <div class="card">
            <div class="table-wrap">
                <table>
                    <thead>
                    <tr>
                        <th style="width:150px;">Attribute Code</th>
                        <th>Attribute Name</th>
                        <th style="width:120px;">Data Type</th>
                        <th style="width:100px;">Unit</th>
                        <th style="width:120px;">Group Name</th>
                        <th style="width:100px;">Required</th>
                        <th style="width:100px;">Order</th>
                        <th style="width:150px; text-align:center;">Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:if test="${empty attributes}">
                        <tr>
                            <td colspan="8" style="text-align:center; color:var(--muted); padding:2rem;">
                                No spec template attributes found. Click "+ Add Attribute" to create one.
                            </td>
                        </tr>
                    </c:if>
                    <c:forEach var="attr" items="${attributes}">
                        <tr>
                            <td><strong>${attr.attributeCode}</strong></td>
                            <td>${attr.attributeName}</td>
                            <td><span style="background:#e0e7ff;color:#3730a3;padding:.2rem .5rem;border-radius:4px;font-size:.8rem;font-weight:600;">${attr.dataType}</span></td>
                            <td>${attr.unit != null ? attr.unit : '-'}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${empty attr.groupName}">-</c:when>
                                    <c:otherwise>${attr.groupName}</c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${attr.isRequired}">
                                        <span class="badge required">Required</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge optional">Optional</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td>${attr.displayOrder}</td>
                            <td class="actions-cell">
                                <button type="button" class="icon-btn edit edit-btn" title="Edit attribute" 
                                        data-code="${attr.attributeCode}" data-name="${attr.attributeName}" 
                                        data-type="${attr.dataType}" data-unit="${attr.unit != null ? attr.unit : ''}" 
                                        data-group="${attr.groupName != null ? attr.groupName : ''}"
                                        data-required="${attr.isRequired}" data-order="${attr.displayOrder}">✏️</button>
                                <button type="button" class="icon-btn delete delete-btn" title="Delete attribute" 
                                        data-code="${attr.attributeCode}" data-name="${attr.attributeName}">🗑</button>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </main>
</div>

<!-- Create Modal -->
<div id="createModal" class="modal">
    <div class="modal-content">
        <div class="modal-header">
            <h2 class="modal-title">Add Spec Template Attribute</h2>
            <button class="modal-close" onclick="closeModal('createModal')">&times;</button>
        </div>
        <form id="createForm" method="post" action="${pageContext.request.contextPath}/admin/categories/specs">
            <input type="hidden" name="specAction" value="create">
            <input type="hidden" name="categoryId" value="${category.id}">
            <div class="modal-body">
                <div class="form-group">
                    <label class="form-label" for="createGroupName">Group Name</label>
                    <div style="display: flex; gap: 0.5rem; align-items: flex-start;">
                        <c:if test="${not empty groupNames}">
                            <select class="form-select" id="createGroupNameSelect" 
                                    style="flex: 0 0 auto; width: auto; min-width: 150px;"
                                    onchange="document.getElementById('createGroupName').value = this.value;">
                                <option value="">-- Select from list --</option>
                                <c:forEach var="groupName" items="${groupNames}">
                                    <option value="${groupName}">${groupName}</option>
                                </c:forEach>
                            </select>
                        </c:if>
                        <input type="text" class="form-input" id="createGroupName" name="groupName" 
                               list="groupNameList" placeholder="<c:choose><c:when test='${not empty groupNames}'>Or enter a new group name</c:when><c:otherwise>Enter a new group name</c:otherwise></c:choose>" 
                               maxlength="100" autocomplete="off" style="flex: 1;">
                        <datalist id="groupNameList">
                            <c:forEach var="groupName" items="${groupNames}">
                                <option value="${groupName}">${groupName}</option>
                            </c:forEach>
                        </datalist>
                    </div>
                    <small style="color:var(--muted); font-size:.8rem;">
                        <c:choose>
                            <c:when test="${not empty groupNames}">
                                Select from ${fn:length(groupNames)} existing group names or enter a new one.
                            </c:when>
                            <c:otherwise>
                                Enter a new group name (this category has no groups yet).
                            </c:otherwise>
                        </c:choose>
                    </small>
                </div>
                <div class="form-group">
                    <label class="form-label" for="createCode">Attribute Code <span style="color:var(--danger);">*</span></label>
                    <input type="text" class="form-input" id="createCode" name="attributeCode" required 
                           pattern="[A-Za-z0-9_]+" placeholder="e.g., screen_size, ram, storage">
                    <small style="color:var(--muted); font-size:.8rem;">Only letters, numbers, and underscores</small>
                </div>
                <div class="form-group">
                    <label class="form-label" for="createName">Attribute Name <span style="color:var(--danger);">*</span></label>
                    <input type="text" class="form-input" id="createName" name="attributeName" required 
                           placeholder="e.g., Screen Size, RAM, Storage">
                </div>
                <div class="form-group">
                    <label class="form-label" for="createType">Data Type <span style="color:var(--danger);">*</span></label>
                    <select class="form-select" id="createType" name="dataType" required>
                        <option value="">Select data type</option>
                        <c:forEach var="type" items="${dataTypes}">
                            <option value="${type}">${type}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="form-group">
                    <label class="form-label" for="createUnit">Unit</label>
                    <input type="text" class="form-input" id="createUnit" name="unit" 
                           placeholder="e.g., inch, GB, kg, MHz">
                </div>
                <div class="form-group">
                    <label class="form-label" for="createRequired">
                        <input type="checkbox" class="form-checkbox" id="createRequired" name="isRequired" value="true">
                        Required field
                    </label>
                </div>
                <div class="form-group">
                    <label class="form-label" for="createOrder">Display Order</label>
                    <input type="number" class="form-input" id="createOrder" name="displayOrder" value="0" min="0">
                </div>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-outline" onclick="closeModal('createModal')">Cancel</button>
                <button type="submit" class="btn btn-primary">Create Attribute</button>
            </div>
        </form>
    </div>
</div>

<!-- Edit Modal -->
<div id="editModal" class="modal">
    <div class="modal-content">
        <div class="modal-header">
            <h2 class="modal-title">Edit Spec Template Attribute</h2>
            <button class="modal-close" onclick="closeModal('editModal')">&times;</button>
        </div>
        <form id="editForm" method="post" action="${pageContext.request.contextPath}/admin/categories/specs">
            <input type="hidden" name="specAction" value="update">
            <input type="hidden" name="categoryId" value="${category.id}">
            <input type="hidden" name="attributeCode" id="editCode">
            <div class="modal-body">
                <div class="form-group">
                    <label class="form-label">Attribute Code</label>
                    <input type="text" class="form-input" id="editCodeDisplay" readonly style="background:#f3f4f6;">
                    <small style="color:var(--muted); font-size:.8rem;">Code cannot be changed</small>
                </div>
                <div class="form-group">
                    <label class="form-label" for="editName">Attribute Name <span style="color:var(--danger);">*</span></label>
                    <input type="text" class="form-input" id="editName" name="attributeName" required>
                </div>
                <div class="form-group">
                    <label class="form-label" for="editType">Data Type <span style="color:var(--danger);">*</span></label>
                    <select class="form-select" id="editType" name="dataType" required>
                        <c:forEach var="type" items="${dataTypes}">
                            <option value="${type}">${type}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="form-group">
                    <label class="form-label" for="editUnit">Unit</label>
                    <input type="text" class="form-input" id="editUnit" name="unit">
                </div>
                <div class="form-group">
                    <label class="form-label" for="editGroupName">Group Name</label>
                    <input type="text" class="form-input" id="editGroupName" name="groupName" 
                           placeholder="e.g., Display, Performance, Storage" maxlength="100">
                    <small style="color:var(--muted); font-size:.8rem;">Optional: Group attributes together</small>
                </div>
                <div class="form-group">
                    <label class="form-label" for="editRequired">
                        <input type="checkbox" class="form-checkbox" id="editRequired" name="isRequired" value="true">
                        Required field
                    </label>
                </div>
                <div class="form-group">
                    <label class="form-label" for="editOrder">Display Order</label>
                    <input type="number" class="form-input" id="editOrder" name="displayOrder" min="0">
                </div>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-outline" onclick="closeModal('editModal')">Cancel</button>
                <button type="submit" class="btn btn-primary">Save Changes</button>
            </div>
        </form>
    </div>
</div>

<!-- Delete Modal -->
<div id="deleteModal" class="modal">
    <div class="modal-content">
        <div class="modal-header">
            <h2 class="modal-title">Delete Attribute</h2>
            <button class="modal-close" onclick="closeModal('deleteModal')">&times;</button>
        </div>
        <div class="modal-body">
            <p>Are you sure you want to delete attribute <strong id="deleteName">-</strong> (<code id="deleteCode">-</code>)?</p>
            <p style="color:var(--danger); margin-top:.5rem; font-size:.9rem;">This action cannot be undone.</p>
        </div>
        <div class="modal-footer">
            <button type="button" class="btn btn-outline" onclick="closeModal('deleteModal')">Cancel</button>
            <button type="button" class="btn btn-danger" onclick="confirmDelete()">Delete</button>
        </div>
    </div>
</div>

<script>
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

    function openCreateModal() {
        document.getElementById('createForm').reset();
        openModal('createModal');
    }

    let currentDeleteCode = null;
    function openDeleteModal(button) {
        currentDeleteCode = button.getAttribute('data-code');
        document.getElementById('deleteName').textContent = button.getAttribute('data-name');
        document.getElementById('deleteCode').textContent = currentDeleteCode;
        openModal('deleteModal');
    }

    function confirmDelete() {
        if (currentDeleteCode) {
            const form = document.createElement('form');
            form.method = 'POST';
            form.action = '${pageContext.request.contextPath}/admin/categories/specs';
            const actionInput = document.createElement('input');
            actionInput.type = 'hidden';
            actionInput.name = 'specAction';
            actionInput.value = 'delete';
            form.appendChild(actionInput);
            const categoryInput = document.createElement('input');
            categoryInput.type = 'hidden';
            categoryInput.name = 'categoryId';
            categoryInput.value = '${category.id}';
            form.appendChild(categoryInput);
            const codeInput = document.createElement('input');
            codeInput.type = 'hidden';
            codeInput.name = 'attributeCode';
            codeInput.value = currentDeleteCode;
            form.appendChild(codeInput);
            document.body.appendChild(form);
            form.submit();
        }
    }

    function openEditModal(button) {
        document.getElementById('editCode').value = button.getAttribute('data-code');
        document.getElementById('editCodeDisplay').value = button.getAttribute('data-code');
        document.getElementById('editName').value = button.getAttribute('data-name');
        document.getElementById('editType').value = button.getAttribute('data-type');
        document.getElementById('editUnit').value = button.getAttribute('data-unit') || '';
        document.getElementById('editGroupName').value = button.getAttribute('data-group') || '';
        document.getElementById('editRequired').checked = button.getAttribute('data-required') === 'true';
        document.getElementById('editOrder').value = button.getAttribute('data-order') || '0';
        openModal('editModal');
    }

    document.addEventListener('DOMContentLoaded', function() {
        document.querySelectorAll('.edit-btn').forEach(btn => {
            btn.addEventListener('click', function() { openEditModal(this); });
        });
        document.querySelectorAll('.delete-btn').forEach(btn => {
            btn.addEventListener('click', function() { openDeleteModal(this); });
        });

        const toggle = document.getElementById('sidebarToggle');
        if (toggle) {
            toggle.addEventListener('click', function () {
                document.body.classList.toggle('sidebar-collapsed');
            });
        }
    });
</script>
</body>
</html>

