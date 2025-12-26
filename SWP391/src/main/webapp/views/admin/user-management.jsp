<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="en">

    <head>
        <meta charset="UTF-8">
        <title>User Management</title>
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
            .input, .select{
                border-radius:999px;
                border:1px solid var(--line);
                padding:.45rem .9rem;
                font-size:.9rem;
                background:#fff;
            }
            .input{
                min-width:260px;
                flex:1;
            }
            .select{
                min-width:150px;
            }
            .input:focus, .select:focus{
                outline:none;
                border-color:var(--primary);
                box-shadow:0 0 0 1px rgba(102,126,234,0.25);
            }
            .table-wrap {
                width: 100%;
                overflow-x: auto;
                border-radius: var(--radius);
                position: relative;
            }
            .table-wrap table {
                table-layout: fixed;
                width: 100%;
                min-width: 1000px;
            }

            .table-wrap th,
            .table-wrap td {
                white-space: nowrap;
                overflow: hidden;
                text-overflow: ellipsis;
            }

            .col-id {
                width: 60px;
                min-width: 60px;
            }
            .col-username {
                width: 150px;
                min-width: 150px;
            }
            .col-fullname {
                width: 160px;
                min-width: 160px;
            }
            .col-email {
                width: 200px;
                min-width: 200px;
            }
            .col-role {
                width: 120px;
                min-width: 120px;
                text-align:center;
            }
            .col-status {
                width: 120px;
                min-width: 120px;
                text-align:center;
            }
            .col-actions {
                width: 140px;
                min-width: 140px;
                text-align: center;
                position: sticky;
                right: 0;
                background: white;
                z-index: 10;
                box-shadow: -2px 0 8px rgba(0, 0, 0, 0.05);
                padding-left: 0.5rem;
                padding-right: 0.5rem;
            }
            
            .table-wrap thead .col-actions {
                background: white;
                z-index: 11;
            }
            
            .table-wrap tbody tr:hover .col-actions {
                background: #f9fafb;
            }
            
            .table-wrap tbody tr .col-actions {
                transition: background-color 0.2s ease;
            }
            
            /* Đảm bảo action buttons không bị cắt */
            .col-actions .action-buttons {
                justify-content: center;
                padding: 0;
            }

            .action-buttons {
                display: flex;
                justify-content: center;
                gap: 0.5rem;
                flex-wrap: nowrap;
            }
            .action-buttons a {
                white-space: nowrap;
            }
            .action-btn {
                width: 32px;
                height: 32px;
                border: 1.5px solid;
                border-radius: 6px;
                cursor: pointer;
                display: inline-flex;
                align-items: center;
                justify-content: center;
                background: transparent;
                transition: all 0.2s ease;
                position: relative;
                padding: 0;
            }
            .action-btn svg {
                width: 16px;
                height: 16px;
                stroke-width: 2;
            }
            .action-btn.view-btn {
                border-color: #3b82f6;
                color: #3b82f6;
            }
            .action-btn.view-btn:hover {
                background: #3b82f6;
                color: white;
                transform: translateY(-1px);
                box-shadow: 0 2px 6px rgba(59, 130, 246, 0.3);
            }
            .action-btn.edit-btn {
                border-color: #eab308;
                color: #eab308;
            }
            .action-btn.edit-btn:hover {
                background: #eab308;
                color: white;
                transform: translateY(-1px);
                box-shadow: 0 2px 6px rgba(234, 179, 8, 0.3);
            }
            .action-btn.status-btn {
                border-color: #6b7280;
                color: #6b7280;
            }
            .action-btn.status-btn:hover {
                background: #6b7280;
                color: white;
                transform: translateY(-1px);
                box-shadow: 0 2px 6px rgba(107, 114, 128, 0.3);
            }
            .action-btn.status-btn.activate-btn {
                border-color: #10b981;
                color: #10b981;
            }
            .action-btn.status-btn.activate-btn:hover {
                background: #10b981;
                color: white;
                box-shadow: 0 2px 6px rgba(16, 185, 129, 0.3);
            }
            .action-btn:active {
                transform: translateY(0);
            }
            /* Alerts */
            .alert {
                padding: 0.85rem 1rem;
                border-radius: 10px;
                font-weight: 600;
                margin-bottom: 1rem;
                display: flex;
                align-items: center;
                gap: 0.6rem;
                border: 1px solid transparent;
            }
            .alert-error {
                background: #fef2f2;
                color: #b91c1c;
                border-color: #fecdd3;
            }
            .alert-success {
                background: #ecfdf3;
                color: #047857;
                border-color: #bbf7d0;
            }
            .alert-icon {
                font-size: 1.1rem;
            }
            .modal {
                display: none;
                position: fixed;
                top: 0;
                left: 0;
                width: 100%;
                height: 100%;
                background: rgba(0,0,0,0.5);
                z-index: 1000;
                align-items: center;
                justify-content: center;
            }

            .modal.active {
                display: flex;
            }

            .modal-content {
                background: #fff;
                border-radius: var(--radius);
                padding: 2rem;
                max-width: 600px;
                width: 95%;
                max-height: 90vh;
                overflow-y: auto;
            }

            .modal-header {
                display: flex;
                align-items: center;
                justify-content: space-between;
                margin-bottom: 1.5rem;
                padding-bottom: 1rem;
                border-bottom: 2px solid #f3f4f6;
            }

            .modal-header.status {
                justify-content: center;
                position: relative;
            }

            .modal-header.status .modal-close {
                position: absolute;
                right: 0;
                top: 0;
            }

            .modal-title {
                font-size: 1.5rem;
                font-weight: 700;
                color: #1f2937;
                display: flex;
                align-items: center;
                gap: 0.75rem;
                margin: 0;
            }

            .modal-title-icon {
                width: 40px;
                height: 40px;
                border-radius: 10px;
                display: flex;
                align-items: center;
                justify-content: center;
                flex-shrink: 0;
            }

            .modal-title-icon.view {
                background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
                color: #3b82f6;
            }

            .modal-title-icon.edit {
                background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
                color: #eab308;
            }

            .modal-title-icon svg {
                width: 20px;
                height: 20px;
                stroke-width: 2.5;
            }

            .modal-close {
                background: none;
                border: none;
                font-size: 1.5rem;
                cursor: pointer;
                color: #9ca3af;
                padding: 0;
                width: 32px;
                height: 32px;
                display: flex;
                align-items: center;
                justify-content: center;
                border-radius: 6px;
                transition: all 0.2s ease;
            }

            .modal-close:hover {
                background: #f3f4f6;
                color: #374151;
            }

            .form-group {
                margin-bottom: 1rem;
                position: relative;
            }

            .form-label {
                display: block;
                font-weight: 600;
                margin-bottom: .4rem;
            }

            .form-input, .form-select {
                width: 100%;
                padding: .6rem .9rem;
                border: 1px solid var(--line);
                border-radius: 8px;
                font-size: .9rem;
                transition: border-color 0.2s ease;
            }
            
            .form-input:focus, .form-select:focus {
                outline: none;
                border-color: var(--primary);
                box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.1);
            }
            
            .form-input.error, .form-select.error {
                border-color: #dc2626 !important;
                border-width: 2px !important;
                background-color: #fef2f2 !important;
                box-shadow: 0 0 0 3px rgba(220, 38, 38, 0.1) !important;
            }
            
            .form-hint {
                font-size: 0.8rem;
                color: #6b7280;
                margin-top: 0.25rem;
                margin-bottom: 0.5rem;
                font-style: italic;
            }
            
            .error-message {
                color: #b45309;
                font-size: 0.85rem;
                margin-top: 0.5rem;
                display: none;
                padding: 0.6rem 0.75rem;
                background-color: #fffbeb;
                border: 1px solid #fcd34d;
                border-radius: 6px;
                position: relative;
                box-shadow: 0 2px 4px rgba(0,0,0,0.1);
            }
            
            .error-message::before {
                content: '';
                position: absolute;
                top: -6px;
                left: 20px;
                width: 0;
                height: 0;
                border-left: 6px solid transparent;
                border-right: 6px solid transparent;
                border-bottom: 6px solid #fcd34d;
            }
            
            .error-message::after {
                content: '⚠';
                margin-right: 0.5rem;
                font-size: 1rem;
            }
            
            .error-message.show {
                display: block;
            }
            
            /* Confirm Modal (Deactivate/Activate) */
            .modal.active .modal-content {
                animation: modalSlideIn 0.3s ease-out;
            }
            
            @keyframes modalSlideIn {
                from {
                    opacity: 0;
                    transform: translateY(-20px) scale(0.95);
                }
                to {
                    opacity: 1;
                    transform: translateY(0) scale(1);
                }
            }

            .modal-danger .modal-content {
                border: none;
                box-shadow: 0 10px 25px rgba(0, 0, 0, 0.15);
            }

            .modal-icon-wrapper {
                width: 64px;
                height: 64px;
                border-radius: 50%;
                display: flex;
                align-items: center;
                justify-content: center;
                margin: 0 auto 1.5rem;
                flex-shrink: 0;
            }

            .modal-icon-wrapper.deactivate {
                background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
                color: #dc2626;
            }

            .modal-icon-wrapper.activate {
                background: linear-gradient(135deg, #d1fae5 0%, #a7f3d0 100%);
                color: #10b981;
            }

            .modal-icon-wrapper svg {
                width: 32px;
                height: 32px;
                stroke-width: 2;
            }

            .modal-title {
                font-size: 1.5rem !important;
                font-weight: 700;
                margin-bottom: 0.5rem;
                text-align: center;
                color: #1f2937;
            }

            .modal-body-text {
                font-size: 1rem;
                color: #6b7280;
                line-height: 1.6;
                text-align: center;
                margin-bottom: 0;
            }

            .status-body {
                padding: 2rem 2.5rem 1.5rem;
                display: flex;
                flex-direction: column;
                align-items: center;
                gap: 1.25rem;
                border-top: 1px solid #e5e7eb;
                border-bottom: 1px solid #f3f4f6;
            }

            .modal-footer {
                display: flex;
                gap: 0.75rem;
                justify-content: flex-end;
                margin-top: 2rem;
                padding-top: 1.5rem;
                border-top: 1px solid #e5e7eb;
            }

            .modal-footer.status {
                justify-content: center;
            }

            .btn-cancel {
                padding: 0.65rem 1.5rem;
                border-radius: 8px;
                background: white;
                font-weight: 600;
                color: #374151;
                border: 1.5px solid #e5e7eb;
                cursor: pointer;
                transition: all 0.2s ease;
                font-size: 0.9rem;
            }

            .btn-cancel:hover {
                background: #f9fafb;
                border-color: #d1d5db;
                transform: translateY(-1px);
                box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
            }

            .btn-cancel:active {
                transform: translateY(0);
            }

            .btn-danger {
                padding: 0.65rem 1.5rem;
                border-radius: 8px;
                font-weight: 600;
                background: linear-gradient(135deg, #dc2626 0%, #b91c1c 100%);
                color: white;
                border: none;
                cursor: pointer;
                transition: all 0.2s ease;
                font-size: 0.9rem;
                box-shadow: 0 2px 4px rgba(220, 38, 38, 0.2);
            }

            .btn-danger:hover {
                background: linear-gradient(135deg, #b91c1c 0%, #991b1b 100%);
                transform: translateY(-1px);
                box-shadow: 0 4px 8px rgba(220, 38, 38, 0.3);
            }

            .btn-danger:active {
                transform: translateY(0);
            }

            .btn-success {
                padding: 0.65rem 1.5rem;
                border-radius: 8px;
                font-weight: 600;
                background: linear-gradient(135deg, #10b981 0%, #059669 100%);
                color: white;
                border: none;
                cursor: pointer;
                transition: all 0.2s ease;
                font-size: 0.9rem;
                box-shadow: 0 2px 4px rgba(16, 185, 129, 0.2);
            }

            .btn-success:hover {
                background: linear-gradient(135deg, #059669 0%, #047857 100%);
                transform: translateY(-1px);
                box-shadow: 0 4px 8px rgba(16, 185, 129, 0.3);
            }

            .btn-success:active {
                transform: translateY(0);
            }

            /* Detail Row Styling */
            .detail-row {
                display: flex;
                padding: 1rem 0;
                border-bottom: 1px solid #f3f4f6;
                transition: background-color 0.2s ease;
            }

            .detail-row:hover {
                background-color: #f9fafb;
                margin: 0 -2rem;
                padding-left: 2rem;
                padding-right: 2rem;
            }

            .detail-label {
                font-weight: 600;
                width: 140px;
                color: #6b7280;
                font-size: 0.9rem;
                flex-shrink: 0;
            }

            .detail-value {
                flex: 1;
                color: #1f2937;
                font-size: 0.95rem;
                word-break: break-word;
            }

            /* Address styles */
            textarea.form-input {
                resize: vertical;
                min-height: 80px;
                font-family: inherit;
            }

            /* Tabs */
            .tabs {
                display: flex;
                gap: 0.5rem;
                margin-bottom: 1.5rem;
                border-bottom: 2px solid var(--line);
                padding-bottom: 0;
            }

            .tab {
                padding: 0.75rem 1.5rem;
                background: transparent;
                border: none;
                border-bottom: 3px solid transparent;
                color: var(--muted);
                font-weight: 600;
                font-size: 0.95rem;
                cursor: pointer;
                transition: all 0.2s ease;
                position: relative;
                bottom: -2px;
            }

            .tab:hover {
                color: var(--ink);
                background: rgba(102, 126, 234, 0.05);
            }

            .tab.active {
                color: var(--primary);
                border-bottom-color: var(--primary);
                background: rgba(102, 126, 234, 0.05);
            }

            .tab-count {
                margin-left: 0.5rem;
                padding: 0.15rem 0.5rem;
                background: rgba(0, 0, 0, 0.1);
                border-radius: 12px;
                font-size: 0.85rem;
                font-weight: 700;
            }

            .tab.active .tab-count {
                background: var(--primary);
                color: white;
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
<!--                    <a href="<%=request.getContextPath()%>/" class="btn btn-outline">
                        Go to Site
                    </a>-->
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


            <!-- MAIN CONTENT -->
            <main class="main">

                <h1 class="text-3xl font-bold mb-6">User Management</h1>

                <!-- Tabs -->
                <c:if test="${isStaff == null || !isStaff}">
                <div class="tabs">
                    <c:url var="allUrl" value="/admin/user/list">
                        <c:if test="${not empty param.search}">
                            <c:param name="search" value="${param.search}"/>
                        </c:if>
                        <c:if test="${not empty param.status}">
                            <c:param name="status" value="${param.status}"/>
                        </c:if>
                    </c:url>
                    <c:url var="staffUrl" value="/admin/user/list">
                        <c:param name="type" value="staff"/>
                        <c:if test="${not empty param.search}">
                            <c:param name="search" value="${param.search}"/>
                        </c:if>
                        <c:if test="${not empty param.status}">
                            <c:param name="status" value="${param.status}"/>
                        </c:if>
                    </c:url>
                    <c:url var="customerUrl" value="/admin/user/list">
                        <c:param name="type" value="customer"/>
                        <c:if test="${not empty param.search}">
                            <c:param name="search" value="${param.search}"/>
                        </c:if>
                        <c:if test="${not empty param.status}">
                            <c:param name="status" value="${param.status}"/>
                        </c:if>
                    </c:url>
                    
                    <a href="${allUrl}" class="tab ${empty type ? 'active' : ''}">
                        All Users
                    </a>
                    <a href="${staffUrl}" class="tab ${type == 'staff' ? 'active' : ''}">
                        Staff
                    </a>
                    <a href="${customerUrl}" class="tab ${type == 'customer' ? 'active' : ''}">
                        Customer
                    </a>
                </div>
                </c:if>

                <c:set var="errorMsg" value="${empty param.error ? flashError : param.error}" />
                <c:set var="successMsg" value="${empty param.success ? flashSuccess : param.success}" />

                <c:if test="${not empty errorMsg}">
                    <div class="alert alert-error">
                        <span class="alert-icon">⚠</span>
                        <span>${fn:escapeXml(errorMsg)}</span>
                    </div>
                </c:if>
                <c:if test="${not empty successMsg}">
                    <div class="alert alert-success">
                        <span class="alert-icon">✔</span>
                        <span>
                            <c:choose>
                                <c:when test="${successMsg == 'create'}">
                                    User created successfully.
                                </c:when>
                                <c:when test="${successMsg == 'update'}">
                                    User updated successfully.
                                </c:when>
                                <c:when test="${successMsg == 'deactivate'}">
                                    User deactivated successfully.
                                </c:when>
                                <c:when test="${successMsg == 'activate' or successMsg == 'reactivate'}">
                                    User activated successfully.
                                </c:when>
                                <c:otherwise>
                                    ${fn:escapeXml(successMsg)}
                                </c:otherwise>
                            </c:choose>
                        </span>
                    </div>
                </c:if>

                <!-- SEARCH BOX -->
                <div class="card mb-5">
                    <form method="GET" class="toolbar">
                        <c:if test="${not empty type}">
                            <input type="hidden" name="type" value="${type}"/>
                        </c:if>

                        <div class="toolbar-left">
                            <input type="text" name="search" value="${param.search}"
                                   placeholder="Search username, email…"
                                   class="input"/>

                            <select name="status" class="select">
                                <option value="">All Status</option>
                                <option value="1" ${param.status=='1'?'selected':''}>Active</option>
                                <option value="0" ${param.status=='0'?'selected':''}>Inactive</option>
                            </select>
                        </div>

                        <div class="toolbar-right">
                            <button class="btn btn-outline" type="submit">Search</button>

                            <c:url var="resetUrl" value="/admin/user/list">
                                <c:if test="${not empty type}">
                                    <c:param name="type" value="${type}"/>
                                </c:if>
                            </c:url>
                            <a href="${resetUrl}"
                               class="btn btn-muted">Reset</a>

                            <c:if test="${isStaff == null || !isStaff}">
                                <button type="button" class="btn btn-primary" onclick="openCreateUserModal()">+ Create User</button>
                            </c:if>

                        </div>

                    </form>
                </div>


                <!-- TABLE -->
                <div class="card">
                    <div class="table-wrap">
                        <table class="w-full text-left">
                            <thead>
                                <tr class="border-b">
                                    <th class="p-3 col-id">ID</th>
                                    <th class="p-3 col-username">Username</th>
                                    <th class="p-3 col-fullname">Full Name</th>
                                    <th class="p-3 col-email">Email</th>
                                    <th class="p-3 col-role">Role</th>
                                    <th class="p-3 col-status">Status</th>
                                    <th class="p-3 col-actions">Actions</th>
                                </tr>
                            </thead>

                            <tbody>
                                <c:forEach var="u" items="${users}">
                                    <tr class="border-b hover:bg-gray-50">
                                        <td class="p-3 col-id">${u.id}</td>
                                        <td class="p-3 col-username">${u.username}</td>
                                        <td class="p-3 col-fullname">${u.fullName}</td>
                                        <td class="p-3 col-email">${u.email}</td>
                                        <td class="p-3 col-role">
                                            <span class="px-3 py-1 text-white rounded text-sm
                                                  ${u.role != null && u.role.name=='ADMIN'?'bg-purple-600':
                                                    u.role != null && u.role.name=='STAFF'?'bg-blue-600':'bg-green-600'}">
                                                      ${u.role != null ? u.role.name : ''}
                                                  </span>
                                            </td>

                                            <td class="p-3 col-status">
                                                <span class="px-3 py-1 text-white rounded text-sm
                                                      ${u.status==1?'bg-green-600':'bg-red-600'}">
                                                    ${u.status==1?'Active':'Inactive'}
                                                </span>
                                            </td>

                                            <td class="p-3 col-actions">
                                                <div class="action-buttons">
                                                    <button type="button" class="action-btn view-btn"
                                                            title="View"
                                                            data-id="${u.id}"
                                                            data-username="${u.username}"
                                                            data-fullname="${u.fullName}"
                                                            data-email="${u.email}"
                                                            data-phone="${u.phone}"
                                                            data-role="${u.role != null ? u.role.name : ''}"
                                                            data-status="${u.status}">
                                                        <svg fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                                                            <path stroke-linecap="round" stroke-linejoin="round" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"></path>
                                                            <path stroke-linecap="round" stroke-linejoin="round" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z"></path>
                                                        </svg>
                                                    </button>

                                                    <c:if test="${isStaff == null || !isStaff}">
                                                        <button type="button" class="action-btn edit-btn"
                                                                title="Edit"
                                                                data-id="${u.id}"
                                                                data-username="${u.username}"
                                                                data-fullname="${u.fullName}"
                                                                data-email="${u.email}"
                                                                data-phone="${u.phone}"
                                                                data-role="${u.role != null ? u.role.name : ''}"
                                                                data-status="${u.status}">
                                                            <svg fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                                                                <path stroke-linecap="round" stroke-linejoin="round" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"></path>
                                                            </svg>
                                                        </button>
                                                        <c:choose>
                                                            <c:when test="${u.status == 1}">
                                                                <button type="button"
                                                                        class="action-btn status-btn"
                                                                        title="Deactivate"
                                                                        data-id="${u.id}"
                                                                        data-action="soft"
                                                                        data-name="${u.username}">
                                                                    <svg fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                                                                        <path stroke-linecap="round" stroke-linejoin="round" d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z"></path>
                                                                    </svg>
                                                                </button>
                                                            </c:when>
                                                            <c:otherwise>
                                                                <button type="button"
                                                                        class="action-btn status-btn activate-btn"
                                                                        title="Activate"
                                                                        data-id="${u.id}"
                                                                        data-action="reactivate"
                                                                        data-name="${u.username}">
                                                                    <svg fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                                                                        <path stroke-linecap="round" stroke-linejoin="round" d="M8 11V7a4 4 0 118 0m-4 8v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2z"></path>
                                                                    </svg>
                                                                </button>
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </c:if>

                                                </div>
                                            </td>

                                        </tr>
                                    </c:forEach>
                                </tbody>

                            </table>
                        </div>
                    </div>

                    <!-- Pagination -->
                    <c:if test="${totalPages > 1}">
                        <div class="card mt-4" style="padding: 1rem;">
                            <div style="display: flex; align-items: center; justify-content: space-between; flex-wrap: wrap; gap: 1rem;">
                                <div style="color: var(--muted); font-size: 0.9rem;">
                                    Trang ${currentPage} / ${totalPages}
                                </div>
                                <div style="display: flex; gap: 0.5rem; align-items: center; flex-wrap: wrap;">
                                    <!-- First Page -->
                                    <c:if test="${currentPage > 1}">
                                        <c:url var="firstPageUrl" value="/admin/user/list">
                                            <c:param name="page" value="1"/>
                                            <c:if test="${not empty param.search}">
                                                <c:param name="search" value="${param.search}"/>
                                            </c:if>
                                            <c:if test="${not empty param.role}">
                                                <c:param name="role" value="${param.role}"/>
                                            </c:if>
                                            <c:if test="${not empty param.status}">
                                                <c:param name="status" value="${param.status}"/>
                                            </c:if>
                                            <c:if test="${not empty type}">
                                                <c:param name="type" value="${type}"/>
                                            </c:if>
                                        </c:url>
                                        <a href="${firstPageUrl}"
                                           class="btn btn-outline" style="padding: 0.4rem 0.7rem; font-size: 0.85rem;">
                                            ««
                                        </a>
                                    </c:if>
                                    
                                    <!-- Previous Page -->
                                    <c:if test="${currentPage > 1}">
                                        <c:url var="prevPageUrl" value="/admin/user/list">
                                            <c:param name="page" value="${currentPage - 1}"/>
                                            <c:if test="${not empty param.search}">
                                                <c:param name="search" value="${param.search}"/>
                                            </c:if>
                                            <c:if test="${not empty param.role}">
                                                <c:param name="role" value="${param.role}"/>
                                            </c:if>
                                            <c:if test="${not empty param.status}">
                                                <c:param name="status" value="${param.status}"/>
                                            </c:if>
                                            <c:if test="${not empty type}">
                                                <c:param name="type" value="${type}"/>
                                            </c:if>
                                        </c:url>
                                        <a href="${prevPageUrl}"
                                           class="btn btn-outline" style="padding: 0.4rem 0.7rem; font-size: 0.85rem;">
                                            «
                                        </a>
                                    </c:if>
                                    
                                    <!-- Page Numbers -->
                                    <c:forEach var="i" begin="${currentPage > 3 ? currentPage - 2 : 1}" 
                                               end="${currentPage + 2 < totalPages ? currentPage + 2 : totalPages}">
                                        <c:choose>
                                            <c:when test="${i == currentPage}">
                                                <span class="btn" style="background: var(--primary); color: white; padding: 0.4rem 0.7rem; font-size: 0.85rem; cursor: default;">
                                                    ${i}
                                                </span>
                                            </c:when>
                                            <c:otherwise>
                                                <c:url var="pageUrl" value="/admin/user/list">
                                                    <c:param name="page" value="${i}"/>
                                                    <c:if test="${not empty param.search}">
                                                        <c:param name="search" value="${param.search}"/>
                                                    </c:if>
                                                    <c:if test="${not empty param.role}">
                                                        <c:param name="role" value="${param.role}"/>
                                                    </c:if>
                                                    <c:if test="${not empty param.status}">
                                                        <c:param name="status" value="${param.status}"/>
                                                    </c:if>
                                                    <c:if test="${not empty type}">
                                                        <c:param name="type" value="${type}"/>
                                                    </c:if>
                                                </c:url>
                                                <a href="${pageUrl}"
                                                   class="btn btn-outline" style="padding: 0.4rem 0.7rem; font-size: 0.85rem;">
                                                    ${i}
                                                </a>
                                            </c:otherwise>
                                        </c:choose>
                                    </c:forEach>
                                    
                                    <!-- Next Page -->
                                    <c:if test="${currentPage < totalPages}">
                                        <c:url var="nextPageUrl" value="/admin/user/list">
                                            <c:param name="page" value="${currentPage + 1}"/>
                                            <c:if test="${not empty param.search}">
                                                <c:param name="search" value="${param.search}"/>
                                            </c:if>
                                            <c:if test="${not empty param.role}">
                                                <c:param name="role" value="${param.role}"/>
                                            </c:if>
                                            <c:if test="${not empty param.status}">
                                                <c:param name="status" value="${param.status}"/>
                                            </c:if>
                                            <c:if test="${not empty type}">
                                                <c:param name="type" value="${type}"/>
                                            </c:if>
                                        </c:url>
                                        <a href="${nextPageUrl}"
                                           class="btn btn-outline" style="padding: 0.4rem 0.7rem; font-size: 0.85rem;">
                                            »
                                        </a>
                                    </c:if>
                                    
                                    <!-- Last Page -->
                                    <c:if test="${currentPage < totalPages}">
                                        <c:url var="lastPageUrl" value="/admin/user/list">
                                            <c:param name="page" value="${totalPages}"/>
                                            <c:if test="${not empty param.search}">
                                                <c:param name="search" value="${param.search}"/>
                                            </c:if>
                                            <c:if test="${not empty param.role}">
                                                <c:param name="role" value="${param.role}"/>
                                            </c:if>
                                            <c:if test="${not empty param.status}">
                                                <c:param name="status" value="${param.status}"/>
                                            </c:if>
                                            <c:if test="${not empty type}">
                                                <c:param name="type" value="${type}"/>
                                            </c:if>
                                        </c:url>
                                        <a href="${lastPageUrl}"
                                           class="btn btn-outline" style="padding: 0.4rem 0.7rem; font-size: 0.85rem;">
                                            »»
                                        </a>
                                    </c:if>
                                </div>
                            </div>
                        </div>
                    </c:if>

                    <!-- View User Modal -->
                    <div id="viewUserModal" class="modal">
                        <div class="modal-content" style="max-width: 560px;">
                            <div class="modal-header">
                                <h2 class="modal-title">
                                    <span class="modal-title-icon view">
                                        <svg fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                                            <path stroke-linecap="round" stroke-linejoin="round" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"></path>
                                        </svg>
                                    </span>
                                    User Details
                                </h2>
                                <button class="modal-close" onclick="closeModal('viewUserModal')">&times;</button>
                            </div>

                            <div class="modal-body" style="padding: 0;">
                                <div class="detail-row">
                                    <div class="detail-label">ID</div>
                                    <div class="detail-value" id="v-id">-</div>
                                </div>

                                <div class="detail-row">
                                    <div class="detail-label">Username</div>
                                    <div class="detail-value" id="v-username">-</div>
                                </div>

                                <div class="detail-row">
                                    <div class="detail-label">Full Name</div>
                                    <div class="detail-value" id="v-fullname">-</div>
                                </div>

                                <div class="detail-row">
                                    <div class="detail-label">Email</div>
                                    <div class="detail-value" id="v-email">-</div>
                                </div>

                                <div class="detail-row">
                                    <div class="detail-label">Phone</div>
                                    <div class="detail-value" id="v-phone">-</div>
                                </div>

                                <div class="detail-row">
                                    <div class="detail-label">Role</div>
                                    <div class="detail-value" id="v-role">-</div>
                                </div>

                                <div class="detail-row">
                                    <div class="detail-label">Status</div>
                                    <div class="detail-value" id="v-status">-</div>
                                </div>

                                <!-- Addresses Section -->
                                <div id="addresses-section" class="detail-row" style="border-bottom: none; flex-direction: column; align-items: flex-start; padding-top: 1.5rem;">
                                    <div style="display: flex; justify-content: space-between; align-items: center; width: 100%; margin-bottom: 1rem;">
                                        <div class="detail-label" style="width: auto; margin: 0;">Addresses</div>
                                        <button type="button" class="btn" style="background: var(--primary); color: white; padding: 0.4rem 0.8rem; font-size: 0.85rem;" onclick="openCreateAddressModal()">
                                            + Add Address
                                        </button>
                                    </div>
                                    <div id="v-addresses" style="width: 100%;">
                                        <div style="color: var(--muted); font-style: italic;">Loading addresses...</div>
                                    </div>
                                </div>

                            </div>
                        </div>
                    </div>
                    <!-- Edit User Modal -->
                    <div id="editUserModal" class="modal">
                        <div class="modal-content" style="max-width: 560px;">
                            <div class="modal-header">
                                <h2 class="modal-title">
                                    <span class="modal-title-icon edit">
                                        <svg fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                                            <path stroke-linecap="round" stroke-linejoin="round" d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"></path>
                                        </svg>
                                    </span>
                                    Edit User
                                </h2>
                                <button class="modal-close" onclick="closeModal('editUserModal')">&times;</button>
                            </div>

                            <form id="editUserForm" method="post" action="${pageContext.request.contextPath}/admin/user/update" novalidate>
                                <input type="hidden" name="id" id="e-id">
                                <div class="form-group">
                                    <label class="form-label">Username *</label>
                                    <input type="text" name="username" id="e-username" class="form-input" required readonly>
                                </div>
                                <div class="modal-body">

                                    <div class="form-group">
                                        <label class="form-label">Full Name *</label>
                                        <div class="form-hint">Letters and spaces only; no numbers or special characters</div>
                                        <input type="text" name="fullName" id="e-fullname" class="form-input" 
                                               placeholder="e.g., John Smith">
                                        <div class="error-message" id="e-fullname-error"></div>
                                    </div>

                                    <div class="form-group">
                                        <label class="form-label">Email *</label>
                                        <div class="form-hint">Must be an @gmail.com email address</div>
                                        <input type="email" name="email" id="e-email" class="form-input">
                                        <div class="error-message" id="e-email-error"></div>
                                    </div>

                                    <div class="form-group">
                                        <label class="form-label">Phone *</label>
                                        <div class="form-hint">Enter 10 digits starting with 0 (e.g., 0123456789)</div>
                                        <input type="text" name="phone" id="e-phone" class="form-input" 
                                               placeholder="0123456789" maxlength="10">
                                        <div class="error-message" id="e-phone-error"></div>
                                    </div>

                                </div>

                                <div class="modal-footer">
                                    <button type="button" class="btn btn-outline" onclick="closeModal('editUserModal')">Cancel</button>
                                    <button type="submit" class="btn btn-primary">Save Changes</button>
                                </div>
                            </form>

                        </div>
                    </div>
                    <!-- Create User Modal -->
                    <div id="createUserModal" class="modal">
                        <div class="modal-content">
                            <div class="modal-header">
                                <h2 class="modal-title">Create New User</h2>
                                <button class="modal-close" onclick="closeModal('createUserModal')">&times;</button>
                            </div>

                            <form id="createUserForm" method="post" action="${pageContext.request.contextPath}/admin/user/create" novalidate>
                                <div class="modal-body">

                                    <div class="form-group">
                                        <label class="form-label">Username *</label>
                                        <div class="form-hint">Only letters, numbers, underscores (_) and hyphens (-); no other special characters</div>
                                        <input type="text" name="username" id="c-username" class="form-input" 
                                               placeholder="e.g., username_123"
                                               value="${fn:escapeXml(param.username)}">
                                        <div class="error-message" id="c-username-error"></div>
                                    </div>

                                    <div class="form-group">
                                        <label class="form-label">Full Name *</label>
                                        <div class="form-hint">Letters and spaces only; no numbers or special characters</div>
                                        <input type="text" name="fullName" id="c-fullname" class="form-input" 
                                               placeholder="e.g., John Smith"
                                               value="${fn:escapeXml(param.fullName)}">
                                        <div class="error-message" id="c-fullname-error"></div>
                                    </div>

                                    <div class="form-group">
                                        <label class="form-label">Email *</label>
                                        <div class="form-hint">Must be an @gmail.com email address</div>
                                        <input type="email" name="email" id="c-email" class="form-input" 
                                               placeholder="example@gmail.com"
                                               value="${fn:escapeXml(param.email)}">
                                        <div class="error-message" id="c-email-error"></div>
                                    </div>

                                    <div class="form-group">
                                        <label class="form-label">Phone *</label>
                                        <div class="form-hint">Enter 10 digits starting with 0 (e.g., 0123456789)</div>
                                        <input type="text" name="phone" id="c-phone" class="form-input" 
                                               placeholder="0123456789" maxlength="10"
                                               value="${fn:escapeXml(param.phone)}">
                                        <div class="error-message" id="c-phone-error"></div>
                                    </div>

                                    <div class="form-group">
                                        <label class="form-label">Role *</label>
                                        <div class="form-hint">Please select a role for this user</div>
                                        <select name="role" id="c-role" class="form-select">
                                            <option value="">-- Select Role --</option>
                                            <option value="CUSTOMER" ${param.role=='CUSTOMER'?'selected':''}>Customer</option>
                                            <option value="STAFF" ${param.role=='STAFF'?'selected':''}>Staff</option>
                                        </select>
                                        <div class="error-message" id="c-role-error"></div>
                                    </div>
                                    <input type="hidden" name="status" value="1">
                                </div>

                                <div class="modal-footer">
                                    <button type="button" class="btn btn-outline" onclick="closeModal('createUserModal')">Cancel</button>
                                    <button type="submit" class="btn btn-primary">Create User</button>
                                </div>
                            </form>
                        </div>
                    </div>
                    <!-- Modal Deactivate / Activate -->
                    <div id="statusModal" class="modal modal-danger">
                        <div class="modal-content" style="max-width: 480px;">

                            <div class="modal-header status">
                                <button class="modal-close" onclick="closeModal('statusModal')">&times;</button>
                            </div>

                            <div class="modal-body status-body">
                                <div class="modal-icon-wrapper" id="statusModalIcon">
                                    <!-- Icon will be inserted by JavaScript -->
                                </div>
                                <h2 class="modal-title" id="statusModalTitle">Confirm Action</h2>
                                <p id="statusModalMessage" class="modal-body-text"></p>
                            </div>

                            <div class="modal-footer status">
                                <button type="button" class="btn-cancel" onclick="closeModal('statusModal')">Cancel</button>
                                <button type="button" class="btn-danger" id="statusConfirmBtn">Confirm</button>
                            </div>
                        </div>
                    </div>

                    <!-- Address Management Modals -->
                    <!-- Create/Edit Address Modal -->
                    <div id="addressModal" class="modal">
                        <div class="modal-content" style="max-width: 600px;">
                            <div class="modal-header">
                                <h2 class="modal-title" id="addressModalTitle">Add Address</h2>
                                <button class="modal-close" onclick="closeModal('addressModal')">&times;</button>
                            </div>

                            <form id="addressForm" method="POST" action="${pageContext.request.contextPath}/admin/user/address" novalidate>
                                <input type="hidden" name="action" id="addressAction" value="create">
                                <input type="hidden" name="id" id="addressId">
                                <input type="hidden" name="userId" id="addressUserId">
                                <input type="hidden" name="userType" id="addressUserType">
                                <input type="hidden" name="type" id="addressType" value="${type}">

                                <div class="modal-body">
                                    <div class="form-group">
                                        <label class="form-label">Receiver Name *</label>
                                        <div class="form-hint">Letters and spaces only; no numbers or special characters</div>
                                        <input type="text" name="receiverName" id="addressReceiverName" class="form-input" 
                                               placeholder="e.g., John Smith">
                                        <div class="error-message" id="addressReceiverName-error"></div>
                                    </div>

                                    <div class="form-group">
                                        <label class="form-label">Receiver Phone *</label>
                                        <div class="form-hint">Enter 10 digits starting with 0 (e.g., 0123456789)</div>
                                        <input type="text" name="receiverPhone" id="addressReceiverPhone" class="form-input" 
                                               placeholder="0123456789" maxlength="10">
                                        <div class="error-message" id="addressReceiverPhone-error"></div>
                                    </div>

                                    <div class="form-group">
                                        <label class="form-label">Address Details *</label>
                                        <div class="form-hint">Detailed address</div>
                                        <textarea name="addressDetails" id="addressDetails" class="form-input" rows="3" 
                                                  placeholder="e.g., 12 Nguyen Trai St, District 5, Ho Chi Minh City"></textarea>
                                        <div class="error-message" id="addressDetails-error"></div>
                                    </div>

                                    <div class="form-group">
                                        <label style="display: flex; align-items: center; gap: 0.5rem; cursor: pointer;">
                                            <input type="checkbox" name="isDefault" id="addressIsDefault" value="true">
                                            <span>Set as default address</span>
                                        </label>
                                    </div>
                                </div>

                                <div class="modal-footer">
                                    <button type="button" class="btn btn-outline" onclick="closeModal('addressModal')">Cancel</button>
                                    <button type="submit" class="btn btn-primary" id="addressSubmitBtn">Add Address</button>
                                </div>
                            </form>
                        </div>
                    </div>

                    <!-- Delete Address Confirmation Modal -->
                    <div id="deleteAddressModal" class="modal modal-danger">
                        <div class="modal-content" style="max-width: 480px;">
                            <div class="modal-header status">
                                <button class="modal-close" onclick="closeModal('deleteAddressModal')">&times;</button>
                            </div>

                            <div class="modal-body status-body">
                                <div class="modal-icon-wrapper deactivate">
                                    <svg fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                                        <path stroke-linecap="round" stroke-linejoin="round" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"></path>
                                    </svg>
                                </div>
                                <h2 class="modal-title">Delete Address</h2>
                                <p class="modal-body-text">Are you sure you want to delete this address? This action cannot be undone.</p>
                            </div>

                            <div class="modal-footer status">
                                <button type="button" class="btn-cancel" onclick="closeModal('deleteAddressModal')">Cancel</button>
                                <button type="button" class="btn-danger" id="deleteAddressConfirmBtn">Delete</button>
                            </div>
                        </div>
                    </div>

                </main>

            </div>
            <script>
                document.addEventListener("DOMContentLoaded", function () {

                    /* ===============================
                     SIDEBAR TOGGLE
                     =============================== */
                    const sidebarToggle = document.getElementById('sidebarToggle');
                    sidebarToggle?.addEventListener('click', () => {
                        document.body.classList.toggle('sidebar-collapsed');
                    });

                    // Nếu có param open=create thì tự mở modal tạo user
                    const openParam = "${param.open}";
                    const serverErrorField = "${param.errorField}";
                    const serverErrorMsg = "${param.errorMsg}";
                    const successParam = "${param.success}";
                    const pageSuccessMsg = "${successMsg}";

                    if (openParam && openParam === "create") {
                        openCreateUserModal();

                        // Hiển thị lỗi server trả về ngay trong form Create
                        if (serverErrorField && serverErrorMsg) {
                            const fieldMap = {
                                "username": "c-username",
                                "fullname": "c-fullname",
                                "email": "c-email",
                                "phone": "c-phone",
                                "role": "c-role"
                            };
                            const target = fieldMap[serverErrorField] || "c-username";
                            showError(target, serverErrorMsg);
                        }
                    }

                    // Ẩn alert success sau 5 giây
                    if (pageSuccessMsg || successParam) {
                        const successAlert = document.querySelector('.alert.alert-success');
                        if (successAlert) {
                            setTimeout(() => {
                                successAlert.style.display = 'none';
                            }, 5000);
                        }
                    }

                    // Reset form create khi tạo thành công
                    if (successParam === "create" || pageSuccessMsg === "create") {
                        const createForm = document.getElementById("createUserForm");
                        if (createForm) {
                            createForm.reset();
                        }
                    }


                    /* ===============================
                     MODAL OPEN/CLOSE
                     =============================== */
                    function openCreateUserModal() {
                        document.getElementById("createUserForm").reset();
                        clearAllErrors('c');
                        document.getElementById("createUserModal").classList.add("active");
                        document.body.style.overflow = "hidden";
                    }
                    window.openCreateUserModal = openCreateUserModal;

                    function openModal(id) {
                        document.getElementById(id).classList.add("active");
                        document.body.style.overflow = "hidden";
                    }
                    window.openModal = openModal;

                    function closeModal(id) {
                        document.getElementById(id).classList.remove("active");
                        document.body.style.overflow = "";
                    }
                    window.closeModal = closeModal;

                    document.querySelectorAll(".modal").forEach(modal => {
                        modal.addEventListener("click", e => {
                            if (e.target === modal)
                                closeModal(modal.id);
                        });
                    });


                    /* ===============================
                     VIEW USER
                     =============================== */
                    let currentUserId = null;
                    let currentUserType = null;

                    document.querySelectorAll(".view-btn").forEach(btn => {
                        btn.addEventListener("click", () => {
                            const userId = btn.dataset.id;
                            const userRole = btn.dataset.role;
                            
                            document.getElementById("v-id").textContent = userId;
                            document.getElementById("v-username").textContent = btn.dataset.username;
                            document.getElementById("v-fullname").textContent = btn.dataset.fullname;
                            document.getElementById("v-email").textContent = btn.dataset.email;
                            document.getElementById("v-phone").textContent = btn.dataset.phone;
                            document.getElementById("v-role").textContent = userRole;
                            document.getElementById("v-status").textContent =
                                    btn.dataset.status == "1" ? "Active" : "Inactive";

                            // Lưu thông tin user hiện tại để quản lý địa chỉ
                            currentUserId = userId;
                            currentUserType = userRole;

                            // Ẩn/hiện phần Addresses dựa trên role
                            const addressesSection = document.getElementById("addresses-section");
                            if (userRole === "ADMIN" || userRole === "STAFF") {
                                // Ẩn phần Addresses cho Admin và Staff
                                addressesSection.style.display = "none";
                            } else {
                                // Hiện phần Addresses cho Customer và load địa chỉ
                                addressesSection.style.display = "flex";
                                loadAddresses(userId, userRole);
                            }

                            openModal("viewUserModal");
                        });
                    });

                    /* ===============================
                     ADDRESS MANAGEMENT
                     =============================== */
                    function loadAddresses(userId, userType) {
                        const addressesContainer = document.getElementById("v-addresses");
                        addressesContainer.innerHTML = '<div style="color: var(--muted); font-style: italic;">Loading addresses...</div>';

                        const url = '<%=request.getContextPath()%>/admin/user/address?userId=' + userId + '&userType=' + userType;
                        console.log('Loading addresses from:', url);

                        fetch(url)
                            .then(response => {
                                console.log('Response status:', response.status);
                                if (!response.ok) {
                                    throw new Error('HTTP error! status: ' + response.status);
                                }
                                const contentType = response.headers.get("content-type");
                                if (!contentType || !contentType.includes("application/json")) {
                                    return response.text().then(text => {
                                        console.error('Expected JSON but got:', contentType, text);
                                        throw new Error('Server returned non-JSON response: ' + text.substring(0, 100));
                                    });
                                }
                                return response.json();
                            })
                            .then(data => {
                                console.log('Received data:', data);
                                // Kiểm tra nếu có error property
                                if (data.error) {
                                    throw new Error(data.error);
                                }
                                // Đảm bảo data là array
                                const addresses = Array.isArray(data) ? data : [];
                                
                                if (addresses.length === 0) {
                                    addressesContainer.innerHTML = '<div style="color: var(--muted); font-style: italic;">No addresses found.</div>';
                                    return;
                                }

                                let html = '<div style="display: flex; flex-direction: column; gap: 0.75rem; width: 100%;">';
                                addresses.forEach(addr => {
                                    const isDefault = addr.isDefault ? '<span style="background: #10b981; color: white; padding: 0.2rem 0.5rem; border-radius: 4px; font-size: 0.75rem; margin-left: 0.5rem;">Default</span>' : '';
                                    const defaultButton = !addr.isDefault ? '<button type="button" onclick="setDefaultAddress(' + addr.id + ')" style="margin-top: 0.5rem; background: transparent; color: var(--primary); border: 1px solid var(--primary); padding: 0.3rem 0.6rem; border-radius: 4px; cursor: pointer; font-size: 0.85rem;">Set as Default</button>' : '';
                                    html += '<div style="border: 1px solid var(--line); border-radius: 8px; padding: 0.75rem; background: #f9fafb;">' +
                                        '<div style="display: flex; justify-content: space-between; align-items: start; margin-bottom: 0.5rem;">' +
                                        '<div style="font-weight: 600; color: var(--ink);">' + escapeHtml(addr.receiverName) + ' ' + isDefault + '</div>' +
                                        '<div style="display: flex; gap: 0.5rem;">' +
                                        '<button type="button" onclick="editAddress(' + addr.id + ', \'' + escapeHtml(addr.receiverName) + '\', \'' + escapeHtml(addr.receiverPhone) + '\', \'' + escapeHtml(addr.addressDetails) + '\', ' + addr.isDefault + ')" ' +
                                        'style="background: #eab308; color: white; border: none; padding: 0.3rem 0.6rem; border-radius: 4px; cursor: pointer; font-size: 0.85rem;">Edit</button>' +
                                        '<button type="button" onclick="deleteAddress(' + addr.id + ')" ' +
                                        'style="background: #dc2626; color: white; border: none; padding: 0.3rem 0.6rem; border-radius: 4px; cursor: pointer; font-size: 0.85rem;">Delete</button>' +
                                        '</div>' +
                                        '</div>' +
                                        '<div style="color: var(--muted); font-size: 0.9rem; margin-bottom: 0.25rem;">📞 ' + escapeHtml(addr.receiverPhone) + '</div>' +
                                        '<div style="color: var(--ink); font-size: 0.9rem;">📍 ' + escapeHtml(addr.addressDetails) + '</div>' +
                                        defaultButton +
                                        '</div>';
                                });
                                html += '</div>';
                                addressesContainer.innerHTML = html;
                            })
                            .catch(error => {
                                console.error('Error loading addresses:', error);
                                addressesContainer.innerHTML = '<div style="color: #dc2626; padding: 0.5rem; background: #fef2f2; border-radius: 4px;">Error loading addresses: ' + escapeHtml(error.message) + '</div>';
                            });
                    }

                    function escapeHtml(text) {
                        if (!text) return '';
                        const div = document.createElement('div');
                        div.textContent = text;
                        return div.innerHTML.replace(/'/g, "&#39;");
                    }

                    function openCreateAddressModal() {
                        document.getElementById("addressModalTitle").textContent = "Add Address";
                        document.getElementById("addressAction").value = "create";
                        document.getElementById("addressId").value = "";
                        document.getElementById("addressUserId").value = currentUserId;
                        document.getElementById("addressUserType").value = currentUserType;
                        document.getElementById("addressReceiverName").value = "";
                        document.getElementById("addressReceiverPhone").value = "";
                        document.getElementById("addressDetails").value = "";
                        document.getElementById("addressIsDefault").checked = false;
                        document.getElementById("addressSubmitBtn").textContent = "Add Address";
                        clearAddressErrors();
                        openModal("addressModal");
                    }
                    window.openCreateAddressModal = openCreateAddressModal;

                    function editAddress(id, receiverName, receiverPhone, addressDetails, isDefault) {
                        document.getElementById("addressModalTitle").textContent = "Edit Address";
                        document.getElementById("addressAction").value = "update";
                        document.getElementById("addressId").value = id;
                        document.getElementById("addressUserId").value = currentUserId;
                        document.getElementById("addressUserType").value = currentUserType;
                        document.getElementById("addressReceiverName").value = receiverName;
                        document.getElementById("addressReceiverPhone").value = receiverPhone;
                        document.getElementById("addressDetails").value = addressDetails;
                        document.getElementById("addressIsDefault").checked = isDefault;
                        document.getElementById("addressSubmitBtn").textContent = "Update Address";
                        clearAddressErrors();
                        openModal("addressModal");
                    }
                    window.editAddress = editAddress;

                    function deleteAddress(id) {
                        window.deleteAddressId = id;
                        openModal("deleteAddressModal");
                    }
                    window.deleteAddress = deleteAddress;

                    document.getElementById("deleteAddressConfirmBtn").addEventListener("click", () => {
                        if (!window.deleteAddressId) return;

                        const form = document.createElement("form");
                        form.method = "POST";
                        form.action = "<%=request.getContextPath()%>/admin/user/address";
                        
                        const actionInput = document.createElement("input");
                        actionInput.type = "hidden";
                        actionInput.name = "action";
                        actionInput.value = "delete";
                        
                        const idInput = document.createElement("input");
                        idInput.type = "hidden";
                        idInput.name = "id";
                        idInput.value = window.deleteAddressId;
                        
                        const typeInput = document.createElement("input");
                        typeInput.type = "hidden";
                        typeInput.name = "type";
                        typeInput.value = "${type}";
                        
                        form.appendChild(actionInput);
                        form.appendChild(idInput);
                        form.appendChild(typeInput);
                        document.body.appendChild(form);
                        form.submit();
                    });

                    function setDefaultAddress(addressId) {
                        const form = document.createElement("form");
                        form.method = "POST";
                        form.action = "<%=request.getContextPath()%>/admin/user/address";
                        
                        const actionInput = document.createElement("input");
                        actionInput.type = "hidden";
                        actionInput.name = "action";
                        actionInput.value = "setDefault";
                        
                        const userIdInput = document.createElement("input");
                        userIdInput.type = "hidden";
                        userIdInput.name = "userId";
                        userIdInput.value = currentUserId;
                        
                        const userTypeInput = document.createElement("input");
                        userTypeInput.type = "hidden";
                        userTypeInput.name = "userType";
                        userTypeInput.value = currentUserType;
                        
                        const addressIdInput = document.createElement("input");
                        addressIdInput.type = "hidden";
                        addressIdInput.name = "addressId";
                        addressIdInput.value = addressId;
                        
                        const typeInput = document.createElement("input");
                        typeInput.type = "hidden";
                        typeInput.name = "type";
                        typeInput.value = "${type}";
                        
                        form.appendChild(actionInput);
                        form.appendChild(userIdInput);
                        form.appendChild(userTypeInput);
                        form.appendChild(addressIdInput);
                        form.appendChild(typeInput);
                        document.body.appendChild(form);
                        form.submit();
                    }
                    window.setDefaultAddress = setDefaultAddress;

                    // Address form validation
                    function clearAddressErrors() {
                        ['addressReceiverName', 'addressReceiverPhone', 'addressDetails'].forEach(id => {
                            const input = document.getElementById(id);
                            const errorDiv = document.getElementById(id + '-error');
                            if (input) input.classList.remove('error');
                            if (errorDiv) {
                                errorDiv.classList.remove('show');
                                errorDiv.textContent = '';
                            }
                        });
                    }

                    document.getElementById('addressForm').addEventListener('submit', function(e) {
                        e.preventDefault();
                        clearAddressErrors();

                        const receiverName = document.getElementById('addressReceiverName').value.trim();
                        const receiverPhone = document.getElementById('addressReceiverPhone').value.trim();
                        const addressDetails = document.getElementById('addressDetails').value.trim();

                        let hasError = false;

                        // Validate Receiver Name
                        const receiverNameError = validateReceiverName(receiverName);
                        if (receiverNameError) {
                            showAddressError('addressReceiverName', receiverNameError);
                            hasError = true;
                        }

                        // Validate Receiver Phone (giống Phone)
                        const receiverPhoneError = validatePhone(receiverPhone);
                        if (receiverPhoneError) {
                            showAddressError('addressReceiverPhone', receiverPhoneError);
                            hasError = true;
                        }

                        // Validate Address Details (only check empty)
                        if (!addressDetails) {
                            showAddressError('addressDetails', 'Detailed address is required.');
                            hasError = true;
                        }

                        if (!hasError) {
                            this.submit();
                        }
                    });

                    function showAddressError(inputId, message) {
                        const input = document.getElementById(inputId);
                        const errorDiv = document.getElementById(inputId + '-error');
                        if (input) {
                            input.classList.add('error');
                        }
                        if (errorDiv) {
                            errorDiv.textContent = message;
                            errorDiv.classList.add('show');
                        }
                    }
                    
                    function clearAddressError(inputId) {
                        const input = document.getElementById(inputId);
                        const errorDiv = document.getElementById(inputId + '-error');
                        if (input) {
                            input.classList.remove('error');
                        }
                        if (errorDiv) {
                            errorDiv.classList.remove('show');
                            errorDiv.textContent = '';
                        }
                    }

                    // Phone input: chỉ cho phép nhập số
                    const addressPhoneInput = document.getElementById('addressReceiverPhone');
                    if (addressPhoneInput) {
                        addressPhoneInput.addEventListener('input', function(e) {
                            // Chỉ giữ lại số
                            this.value = this.value.replace(/[^0-9]/g, '');
                        });
                        addressPhoneInput.addEventListener('keypress', function(e) {
                            // Chỉ cho phép nhập số
                            if (!/[0-9]/.test(e.key) && e.key !== 'Backspace' && e.key !== 'Delete' && e.key !== 'Tab') {
                                e.preventDefault();
                            }
                        });
                    }

                    // Clear errors on input cho address form
                    ['addressReceiverName', 'addressReceiverPhone', 'addressDetails'].forEach(id => {
                        const input = document.getElementById(id);
                        if (input) {
                            input.addEventListener('input', function() {
                                // Clear error when user starts typing again
                                clearAddressError(id);
                            });
                        }
                    });


                    /* ===============================
                     EDIT USER
                     =============================== */
                    document.querySelectorAll(".edit-btn").forEach(btn => {
                        btn.addEventListener("click", () => {
                            document.getElementById("e-id").value = btn.dataset.id;
                            document.getElementById("e-username").value = btn.dataset.username;
                            document.getElementById("e-fullname").value = btn.dataset.fullname;
                            document.getElementById("e-email").value = btn.dataset.email;
                            document.getElementById("e-phone").value = btn.dataset.phone || '';
                            
                            clearAllErrors('e');
                            openModal("editUserModal");
                        });
                    });


                    /* ===============================
                     ACTIVATE / DEACTIVATE USER
                     =============================== */

                    let statusUserId = null;
                    let statusAction = null;

                    // event delegation fix closest()
                    document.addEventListener("click", function (e) {
                        const btn = e.target.closest(".status-btn");
                        if (!btn)
                            return;

                        statusUserId = btn.dataset.id;
                        statusAction = btn.dataset.action;

                        const isDeactivate = statusAction === "soft";
                        const iconWrapper = document.getElementById("statusModalIcon");
                        const confirmBtn = document.getElementById("statusConfirmBtn");

                        // Update title
                        document.getElementById("statusModalTitle").textContent =
                                isDeactivate ? "Deactivate User" : "Activate User";

                        // Update message
                        document.getElementById("statusModalMessage").textContent =
                                isDeactivate
                                ? "Are you sure you want to deactivate this user? This action will prevent them from accessing their account."
                                : "Are you sure you want to activate this user? They will be able to access their account again.";

                        // Update icon
                        if (isDeactivate) {
                            iconWrapper.className = "modal-icon-wrapper deactivate";
                            iconWrapper.innerHTML = `
                                <svg fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                                    <path stroke-linecap="round" stroke-linejoin="round" d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z"></path>
                                </svg>
                            `;
                            confirmBtn.className = "btn-danger";
                            confirmBtn.textContent = "Deactivate";
                        } else {
                            iconWrapper.className = "modal-icon-wrapper activate";
                            iconWrapper.innerHTML = `
                                <svg fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
                                    <path stroke-linecap="round" stroke-linejoin="round" d="M8 11V7a4 4 0 118 0m-4 8v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2z"></path>
                                </svg>
                            `;
                            confirmBtn.className = "btn-success";
                            confirmBtn.textContent = "Activate";
                        }

                        openModal("statusModal");
                    });

                    // submit confirm
                    document.getElementById("statusConfirmBtn").addEventListener("click", () => {
                        console.log("Submitting status change - User ID:", statusUserId, "Action:", statusAction);
                        
                        if (!statusUserId || !statusAction) {
                            alert("Error: Missing user ID or action. Please try again.");
                            return;
                        }
                        
                        const form = document.createElement("form");
                        form.method = "POST";
                        form.action = "<%= request.getContextPath()%>/admin/user/status";
                        
                        const idInput = document.createElement("input");
                        idInput.type = "hidden";
                        idInput.name = "id";
                        idInput.value = statusUserId;
                        
                        const actionInput = document.createElement("input");
                        actionInput.type = "hidden";
                        actionInput.name = "action";
                        actionInput.value = statusAction;
                        
                        form.appendChild(idInput);
                        form.appendChild(actionInput);
                        document.body.appendChild(form);
                        
                        console.log("Form action:", form.action);
                        console.log("Form data - id:", idInput.value, "action:", actionInput.value);
                        
                        form.submit();
                    });

                    /* ===============================
                     FORM VALIDATION
                     =============================== */
                    
                    // Validation functions
                    function validateUsername(username) {
                        if (!username || username.trim() === '') {
                            return 'Username is required.';
                        }
                        if (!/^[a-zA-Z0-9_-]+$/.test(username.trim())) {
                            return 'Username may only include letters, numbers, underscores, and hyphens.';
                        }
                        return '';
                    }
                    
                    function validateFullName(fullName) {
                        if (!fullName || fullName.trim() === '') {
                            return 'Full name is required.';
                        }
                        if (!/^[a-zA-ZÀ-ỹ\s]+$/.test(fullName.trim())) {
                            return 'Full name may only include letters and spaces.';
                        }
                        return '';
                    }
                    
                    function validateEmail(email) {
                        if (!email || email.trim() === '') {
                            return 'Email is required.';
                        }
                        const emailLower = email.trim().toLowerCase();
                        if (!emailLower.endsWith('@gmail.com') || !/^[a-zA-Z0-9._-]+@gmail\.com$/.test(emailLower)) {
                            return 'Email must use the @gmail.com format.';
                        }
                        return '';
                    }
                    
                    function validatePhone(phone) {
                        if (!phone || phone.trim() === '') {
                            return 'Phone number is required.';
                        }
                        const phoneTrimmed = phone.trim();
                        // Digits only
                        if (!/^\d+$/.test(phoneTrimmed)) {
                            return 'Phone number must contain digits only.';
                        }
                        // Must be 10 digits starting with 0
                        if (!/^0[0-9]{9}$/.test(phoneTrimmed)) {
                            return 'Phone number must be 10 digits and start with 0.';
                        }
                        return '';
                    }
                    
                    function validateRole(role) {
                        if (!role || role.trim() === '') {
                            return 'Role is required. Please select one.';
                        }
                        return '';
                    }
                    
                    function validateReceiverName(receiverName) {
                        if (!receiverName || receiverName.trim() === '') {
                            return 'Receiver name is required.';
                        }
                        if (!/^[a-zA-ZÀ-ỹ\s]+$/.test(receiverName.trim())) {
                            return 'Receiver name may only include letters and spaces.';
                        }
                        return '';
                    }
                    
                    function showError(inputId, message) {
                        const input = document.getElementById(inputId);
                        const errorDiv = document.getElementById(inputId + '-error');
                        if (input) {
                            input.classList.add('error');
                        }
                        if (errorDiv) {
                            errorDiv.textContent = message;
                            errorDiv.classList.add('show');
                        }
                    }
                    
                    function clearError(inputId) {
                        const input = document.getElementById(inputId);
                        const errorDiv = document.getElementById(inputId + '-error');
                        if (input) {
                            input.classList.remove('error');
                        }
                        if (errorDiv) {
                            errorDiv.classList.remove('show');
                            errorDiv.textContent = '';
                        }
                    }
                    
                    function clearAllErrors(prefix) {
                        ['username', 'fullname', 'email', 'phone', 'role'].forEach(field => {
                            clearError(prefix + '-' + field);
                        });
                    }
                    
                    // Validate Create User Form
                    document.getElementById('createUserForm').addEventListener('submit', function(e) {
                        e.preventDefault();
                        
                        clearAllErrors('c');
                        
                        const username = document.getElementById('c-username').value;
                        const fullName = document.getElementById('c-fullname').value;
                        const email = document.getElementById('c-email').value;
                        const phone = document.getElementById('c-phone').value;
                        const role = document.getElementById('c-role').value;
                        
                        let hasError = false;
                        
                        const usernameError = validateUsername(username);
                        if (usernameError) {
                            showError('c-username', usernameError);
                            hasError = true;
                        }
                        
                        const fullNameError = validateFullName(fullName);
                        if (fullNameError) {
                            showError('c-fullname', fullNameError);
                            hasError = true;
                        }
                        
                        const emailError = validateEmail(email);
                        if (emailError) {
                            showError('c-email', emailError);
                            hasError = true;
                        }
                        
                        const phoneError = validatePhone(phone);
                        if (phoneError) {
                            showError('c-phone', phoneError);
                            hasError = true;
                        }
                        
                        const roleError = validateRole(role);
                        if (roleError) {
                            showError('c-role', roleError);
                            hasError = true;
                        }
                        
                        if (!hasError) {
                            this.submit();
                        }
                    });
                    
                    // Validate Update User Form
                    document.getElementById('editUserForm').addEventListener('submit', function(e) {
                        e.preventDefault();
                        
                        clearAllErrors('e');
                        
                        const fullName = document.getElementById('e-fullname').value;
                        const email = document.getElementById('e-email').value;
                        const phone = document.getElementById('e-phone').value;
                        
                        let hasError = false;
                        
                        const fullNameError = validateFullName(fullName);
                        if (fullNameError) {
                            showError('e-fullname', fullNameError);
                            hasError = true;
                        }
                        
                        const emailError = validateEmail(email);
                        if (emailError) {
                            showError('e-email', emailError);
                            hasError = true;
                        }
                        
                        const phoneError = validatePhone(phone);
                        if (phoneError) {
                            showError('e-phone', phoneError);
                            hasError = true;
                        }
                        
                        if (!hasError) {
                            this.submit();
                        }
                    });
                    
                    // Clear errors on input (optional - allows user to type freely)
                    ['c-username', 'c-fullname', 'c-email', 'c-phone', 'c-role', 
                     'e-fullname', 'e-email', 'e-phone'].forEach(id => {
                        const input = document.getElementById(id);
                        if (input) {
                            input.addEventListener('input', function() {
                                // Clear error when user starts typing again
                                clearError(id);
                            });
                        }
                    });
                    
                    // Phone input: chỉ cho phép nhập số
                    ['c-phone', 'e-phone'].forEach(id => {
                        const phoneInput = document.getElementById(id);
                        if (phoneInput) {
                            phoneInput.addEventListener('input', function(e) {
                                // Chỉ giữ lại số
                                this.value = this.value.replace(/[^0-9]/g, '');
                            });
                            phoneInput.addEventListener('keypress', function(e) {
                                // Chỉ cho phép nhập số
                                if (!/[0-9]/.test(e.key) && e.key !== 'Backspace' && e.key !== 'Delete' && e.key !== 'Tab') {
                                    e.preventDefault();
                                }
                            });
                        }
                    });

                });
            </script>
        </body>
    </html>
