<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Admin • Customer Management</title>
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
            --danger:#ef4444;
            --warning:#f97316;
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
        .btn-primary{
            background:var(--primary);
            color:#fff;
        }
        .btn-danger{
            background:var(--danger);
            color:#fff;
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
        .nav-link:hover{
            background:#f3f4f6;
            color:var(--ink);
        }
        .nav-link.active{
            background:#eef2ff;
            color:var(--primary);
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

        /* Toolbar */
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
        .toolbar-left{
            display:flex;
            align-items:center;
            gap:.5rem;
            flex:1;
            flex-wrap:nowrap;
        }
        .toolbar-right{
            display:flex;
            align-items:center;
            gap:.5rem;
            flex-shrink:0;
        }
        .input{
            border-radius:999px;
            border:1px solid var(--line);
            padding:.45rem .9rem;
            font-size:.9rem;
            background:#fff;
            min-width:260px;
            flex:1;
        }
        .input:focus{
            outline:none;
            border-color:var(--primary);
            box-shadow:0 0 0 1px rgba(102,126,234,0.25);
        }

        /* Table */
        .table-wrap{
            width:100%;
            overflow-x:auto;
            border-radius:var(--radius);
        }
        table{
            width:100%;
            border-collapse:collapse;
            font-size:.9rem;
        }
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
        tbody td{
            padding:.75rem .75rem;
            border-bottom:1px solid var(--line);
        }
        tbody tr:hover{
            background:#f9fafb;
        }

        /* Actions cell: icon buttons */
        .actions-cell{
            display:flex;
            align-items:center;
            justify-content:center;
            gap:.35rem;
        }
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
        .icon-btn:hover{
            background:#f3f4f6;
            transform:translateY(-1px);
            box-shadow:0 1px 3px rgba(0,0,0,0.08);
        }
        .icon-btn.view{
            color:#2563eb;
        }
        .icon-btn.edit{
            color:#16a34a;
        }
        .icon-btn.delete{
            color:#dc2626;
        }

        /* Modal */
        .modal{
            display:none;
            position:fixed;
            top:0;
            left:0;
            width:100%;
            height:100%;
            background:rgba(0,0,0,0.5);
            z-index:1000;
            align-items:center;
            justify-content:center;
        }
        .modal.active{
            display:flex;
        }
        .modal-content{
            background:var(--surface);
            border-radius:var(--radius);
            padding:2rem;
            max-width:600px;
            width:90%;
            max-height:90vh;
            overflow-y:auto;
            box-shadow:0 20px 25px -5px rgba(0,0,0,0.1);
        }
        .modal-header{
            display:flex;
            align-items:center;
            justify-content:space-between;
            margin-bottom:1.5rem;
        }
        .modal-title{
            font-size:1.5rem;
            font-weight:800;
            margin:0;
        }
        .modal-close{
            background:none;
            border:none;
            font-size:1.5rem;
            cursor:pointer;
            color:var(--muted);
            padding:0;
            width:32px;
            height:32px;
            display:flex;
            align-items:center;
            justify-content:center;
            border-radius:6px;
        }
        .modal-close:hover{
            background:#f3f4f6;
            color:var(--ink);
        }
        .modal-body{
            margin-bottom:1.5rem;
        }
        .modal-footer{
            display:flex;
            gap:.5rem;
            justify-content:flex-end;
        }
        .form-group{
            margin-bottom:1rem;
        }
        .form-label{
            display:block;
            font-weight:600;
            margin-bottom:.4rem;
            font-size:.9rem;
            color:var(--muted);
        }
        .form-input,
        .form-select{
            width:100%;
            padding:.6rem .9rem;
            border:1px solid var(--line);
            border-radius:8px;
            font-size:.9rem;
            background:#fff;
            font-family:inherit;
        }
        .form-input:focus,
        .form-select:focus{
            outline:none;
            border-color:var(--primary);
            box-shadow:0 0 0 1px rgba(102,126,234,0.25);
        }
        .info-row{
            display:flex;
            padding:.75rem 0;
            border-bottom:1px solid var(--line);
        }
        .info-row:last-child{
            border-bottom:none;
        }
        .info-label{
            font-weight:600;
            width:140px;
            color:var(--muted);
            font-size:.9rem;
        }
        .info-value{
            flex:1;
            color:var(--ink);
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
        }
        @media (max-width: 768px){
            .toolbar{
                flex-direction:column;
                align-items:stretch;
            }
            .toolbar-left,
            .toolbar-right{
                width:100%;
                justify-content:flex-start;
                flex-wrap:wrap;
            }
            .input{
                min-width:0;
                width:100%;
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
                ShopHub <span class="brand-accent">Admin</span>
            </span>
        </div>
        <div style="display:flex; align-items:center; gap:.6rem;">
            <span style="color:var(--muted); font-weight:600;">
                Hello, Admin
            </span>
            <a href="<%=request.getContextPath()%>/" class="btn btn-outline">
                Go to Site
            </a>
            <a href="<%=request.getContextPath()%>/logout" class="btn btn-muted">
                Logout
            </a>
        </div>
    </div>
</header>

<div class="shell">
    <!-- Sidebar -->
    <jsp:include page="common/sidebar.jsp">
        <jsp:param name="activeMenu" value="users"/>
    </jsp:include>

    <!-- Main -->
    <main class="main">
        <h1 style="font-size:1.6rem; font-weight:800; margin-bottom:1rem;">
            Customer Management
        </h1>

        <!-- Success/Error Messages -->
        <c:if test="${not empty sessionScope.success}">
            <div style="background:#dcfce7; color:#065f46; padding:.75rem 1rem; border-radius:8px; margin-bottom:1rem;">
                ${sessionScope.success}
            </div>
            <c:remove var="success" scope="session"/>
        </c:if>
        <c:if test="${not empty sessionScope.error}">
            <div style="background:#fee2e2; color:#991b1b; padding:.75rem 1rem; border-radius:8px; margin-bottom:1rem;">
                ${sessionScope.error}
            </div>
            <c:remove var="error" scope="session"/>
        </c:if>

        <!-- Toolbar filter -->
        <form class="toolbar" method="get"
              action="${pageContext.request.contextPath}/admin/customers">
            <div class="toolbar-left">
                <input class="input" type="text" name="q"
                       value="${param.q}" placeholder="Search name / phone / email">
            </div>
            <div class="toolbar-right">
                <button class="btn btn-outline" type="submit">Filter</button>
                <a class="btn btn-muted" href="${pageContext.request.requestURI}">Reset</a>
                <button type="button" class="btn btn-primary" onclick="openCreateModal()">+ Create Customer</button>
            </div>
        </form>

        <!-- Customer Table -->
        <div class="card" style="margin-top:1rem;">
            <div class="table-wrap">
                <table>
                    <thead>
                    <tr>
                        <th style="width:72px;">ID</th>
                        <th style="width:80px;">User ID</th>
                        <th>Full Name</th>
                        <th>Email</th>
                        <th>Phone</th>
                        <th style="width:100px;">Gender</th>
                        <th style="width:150px; text-align:center;">Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:if test="${empty customerList}">
                        <tr>
                            <td colspan="7" style="text-align:center; color:var(--muted);">
                                No customers found
                            </td>
                        </tr>
                    </c:if>

                    <c:forEach var="c" items="${customerList}">
                        <tr>
                            <td>${c.id}</td>
                            <td>${c.userId}</td>
                            <td><strong>${c.fullName}</strong></td>
                            <td>${c.email}</td>
                            <td>${c.phone}</td>
                            <td>${c.gender != null ? c.gender : '-'}</td>
                            <td class="actions-cell">
                                <!-- View details icon -->
                                <button type="button"
                                        class="icon-btn view view-details-btn"
                                        title="View details"
                                        aria-label="View details"
                                        data-id="${c.id}"
                                        data-userid="${c.userId}"
                                        data-fullname="${c.fullName}"
                                        data-email="${c.email}"
                                        data-phone="${c.phone}"
                                        data-gender="${c.gender != null ? c.gender : ''}"
                                        data-createdat="<c:if test='${c.createdAt != null}'>${c.createdAt}</c:if>">
                                    🔍
                                </button>

                                <!-- Edit icon -->
                                <button type="button"
                                        class="icon-btn edit edit-btn"
                                        title="Edit customer"
                                        aria-label="Edit customer"
                                        data-id="${c.id}"
                                        data-fullname="${c.fullName}"
                                        data-email="${c.email}"
                                        data-phone="${c.phone}"
                                        data-gender="${c.gender != null ? c.gender : ''}">
                                    ✏️
                                </button>

                                <!-- Delete icon -->
                                <button type="button"
                                        class="icon-btn delete delete-btn"
                                        title="Delete customer"
                                        aria-label="Delete customer"
                                        data-id="${c.id}"
                                        data-fullname="${c.fullName}">
                                    🗑
                                </button>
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
            <h2 class="modal-title">Customer Details</h2>
            <button class="modal-close" onclick="closeModal('viewModal')">&times;</button>
        </div>
        <div class="modal-body">
            <div class="info-row">
                <div class="info-label">ID:</div>
                <div class="info-value" id="viewId">-</div>
            </div>
            <div class="info-row">
                <div class="info-label">User ID:</div>
                <div class="info-value" id="viewUserId">-</div>
            </div>
            <div class="info-row">
                <div class="info-label">Full Name:</div>
                <div class="info-value" id="viewFullName">-</div>
            </div>
            <div class="info-row">
                <div class="info-label">Email:</div>
                <div class="info-value" id="viewEmail">-</div>
            </div>
            <div class="info-row">
                <div class="info-label">Phone:</div>
                <div class="info-value" id="viewPhone">-</div>
            </div>
            <div class="info-row">
                <div class="info-label">Gender:</div>
                <div class="info-value" id="viewGender">-</div>
            </div>
            <div class="info-row">
                <div class="info-label">Created At:</div>
                <div class="info-value" id="viewCreatedAt">-</div>
            </div>
        </div>
        <div class="modal-footer">
            <button type="button" class="btn btn-outline" onclick="closeModal('viewModal')">Close</button>
        </div>
    </div>
</div>

<!-- Create Customer Modal -->
<div id="createModal" class="modal">
    <div class="modal-content">
        <div class="modal-header">
            <h2 class="modal-title">Create New Customer</h2>
            <button class="modal-close" onclick="closeModal('createModal')">&times;</button>
        </div>
        <form id="createForm" method="post" action="${pageContext.request.contextPath}/admin/customers/create">
            <div class="modal-body">
                <div class="form-group">
                    <label class="form-label" for="createUserId">User ID <span style="color:var(--danger);">*</span></label>
                    <input type="number" class="form-input" id="createUserId" name="userId" required min="1">
                </div>
                <div class="form-group">
                    <label class="form-label" for="createFullName">Full Name <span style="color:var(--danger);">*</span></label>
                    <input type="text" class="form-input" id="createFullName" name="fullName" required>
                </div>
                <div class="form-group">
                    <label class="form-label" for="createEmail">Email <span style="color:var(--danger);">*</span></label>
                    <input type="email" class="form-input" id="createEmail" name="email" required>
                </div>
                <div class="form-group">
                    <label class="form-label" for="createPhone">Phone</label>
                    <input type="text" class="form-input" id="createPhone" name="phone">
                </div>
                <div class="form-group">
                    <label class="form-label" for="createGender">Gender</label>
                    <select class="form-select" id="createGender" name="gender">
                        <option value="">Select gender</option>
                        <option value="M">Male</option>
                        <option value="F">Female</option>
                        <option value="Other">Other</option>
                    </select>
                </div>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-outline" onclick="closeModal('createModal')">Cancel</button>
                <button type="submit" class="btn btn-primary">Create Customer</button>
            </div>
        </form>
    </div>
</div>

<!-- Edit Modal -->
<div id="editModal" class="modal">
    <div class="modal-content">
        <div class="modal-header">
            <h2 class="modal-title">Edit Customer</h2>
            <button class="modal-close" onclick="closeModal('editModal')">&times;</button>
        </div>
        <form id="editForm" method="post" action="${pageContext.request.contextPath}/admin/customers/update">
            <input type="hidden" name="id" id="editId">
            <div class="modal-body">
                <div class="form-group">
                    <label class="form-label" for="editFullName">Full Name <span style="color:var(--danger);">*</span></label>
                    <input type="text" class="form-input" id="editFullName" name="fullName" required>
                </div>
                <div class="form-group">
                    <label class="form-label" for="editEmail">Email <span style="color:var(--danger);">*</span></label>
                    <input type="email" class="form-input" id="editEmail" name="email" required>
                </div>
                <div class="form-group">
                    <label class="form-label" for="editPhone">Phone</label>
                    <input type="text" class="form-input" id="editPhone" name="phone">
                </div>
                <div class="form-group">
                    <label class="form-label" for="editGender">Gender</label>
                    <select class="form-select" id="editGender" name="gender">
                        <option value="">Select gender</option>
                        <option value="M">Male</option>
                        <option value="F">Female</option>
                        <option value="Other">Other</option>
                    </select>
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
            <h2 class="modal-title">Delete Customer</h2>
            <button class="modal-close" onclick="closeModal('deleteModal')">&times;</button>
        </div>
        <div class="modal-body">
            <p>Are you sure you want to delete customer <strong id="deleteFullName">-</strong>?</p>
            <p style="color:var(--danger); margin-top:.5rem; font-size:.9rem;">This action cannot be undone.</p>
        </div>
        <div class="modal-footer">
            <button type="button" class="btn btn-outline" onclick="closeModal('deleteModal')">Cancel</button>
            <button type="button" class="btn btn-danger" onclick="confirmDelete()">Delete</button>
        </div>
    </div>
</div>

<script>
    const ctx = '${pageContext.request.contextPath}';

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

    // Modal functions
    function openModal(modalId) {
        document.getElementById(modalId).classList.add('active');
        document.body.style.overflow = 'hidden';
    }

    function closeModal(modalId) {
        document.getElementById(modalId).classList.remove('active');
        document.body.style.overflow = '';
    }

    // Close modal when clicking outside
    document.querySelectorAll('.modal').forEach(modal => {
        modal.addEventListener('click', (e) => {
            if (e.target === modal) {
                closeModal(modal.id);
            }
        });
    });

    // View Details Modal
    function openViewModal(button) {
        document.getElementById('viewId').textContent = button.getAttribute('data-id');
        document.getElementById('viewUserId').textContent = button.getAttribute('data-userid');
        document.getElementById('viewFullName').textContent = button.getAttribute('data-fullname');
        document.getElementById('viewEmail').textContent = button.getAttribute('data-email');
        document.getElementById('viewPhone').textContent = button.getAttribute('data-phone') || '-';
        document.getElementById('viewGender').textContent = button.getAttribute('data-gender') || '-';
        document.getElementById('viewCreatedAt').textContent = button.getAttribute('data-createdat') || '-';
        openModal('viewModal');
    }

    // Edit Modal
    function openEditModal(button) {
        document.getElementById('editId').value = button.getAttribute('data-id');
        document.getElementById('editFullName').value = button.getAttribute('data-fullname');
        document.getElementById('editEmail').value = button.getAttribute('data-email');
        document.getElementById('editPhone').value = button.getAttribute('data-phone') || '';
        document.getElementById('editGender').value = button.getAttribute('data-gender') || '';
        openModal('editModal');
    }

    // Delete Modal
    let currentDeleteId = null;
    function openDeleteModal(button) {
        currentDeleteId = button.getAttribute('data-id');
        document.getElementById('deleteFullName').textContent = button.getAttribute('data-fullname');
        openModal('deleteModal');
    }

    function confirmDelete() {
        if (currentDeleteId) {
            const form = document.createElement('form');
            form.method = 'POST';
            form.action = ctx + '/admin/customers/delete';

            const idInput = document.createElement('input');
            idInput.type = 'hidden';
            idInput.name = 'id';
            idInput.value = currentDeleteId;
            form.appendChild(idInput);

            document.body.appendChild(form);
            form.submit();
        }
    }

    // Create Modal
    function openCreateModal() {
        document.getElementById('createForm').reset();
        openModal('createModal');
    }

    // Attach event listeners
    document.addEventListener('DOMContentLoaded', function() {
        document.querySelectorAll('.view-details-btn').forEach(btn => {
            btn.addEventListener('click', function() {
                openViewModal(this);
            });
        });

        document.querySelectorAll('.edit-btn').forEach(btn => {
            btn.addEventListener('click', function() {
                openEditModal(this);
            });
        });

        document.querySelectorAll('.delete-btn').forEach(btn => {
            btn.addEventListener('click', function() {
                openDeleteModal(this);
            });
        });
    });
</script>
</body>
</html>

