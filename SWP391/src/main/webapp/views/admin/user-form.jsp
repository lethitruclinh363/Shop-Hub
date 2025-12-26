<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>${user != null ? 'Edit User' : 'Create User'} • Admin</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <script src="https://cdn.tailwindcss.com"></script>
    <style>
        :root{ --bg:#f8f9fa; --surface:#ffffff; --ink:#2d3748; --muted:#4a5568; --primary:#667eea; --line:rgba(0,0,0,0.06); --radius:12px; }
        body{ background:var(--bg); color:var(--ink); font-family:sans-serif; padding:2rem; }
        .card{ background:var(--surface); padding:2rem; border-radius:var(--radius); max-width:600px; margin:0 auto; box-shadow:0 4px 6px -1px rgba(0,0,0,0.1); }
        .form-group{ margin-bottom:1rem; }
        .label{ display:block; margin-bottom:.5rem; font-weight:600; font-size:.9rem; }
        .input{ width:100%; padding:.75rem; border:1px solid var(--line); border-radius:8px; background:#f9fafb; }
        .input:focus{ outline:none; border-color:var(--primary); background:#fff; }
        .btn{ padding:.75rem 1.5rem; border-radius:8px; font-weight:600; cursor:pointer; border:none; }
        .btn-primary{ background:var(--primary); color:#fff; }
        .btn-muted{ background:#f3f4f6; color:var(--ink); text-decoration:none; display:inline-block; text-align:center;}
        .actions{ display:flex; gap:1rem; margin-top:2rem; }
    </style>
</head>
<body>

<div class="card">
    <h1 style="font-size:1.5rem; font-weight:800; margin-bottom:1.5rem;">
        ${user != null ? 'Edit User' : 'Create New User'}
    </h1>

    <form method="post">
        <div class="form-group">
            <label class="label">Username</label>
            <input class="input" name="username" value="${user.username}" required>
        </div>
        
        <c:if test="${user == null}">
            <div class="form-group">
                <label class="label">Password</label>
                <input class="input" type="password" name="password" required>
            </div>
        </c:if>

        <div class="form-group">
            <label class="label">Full Name</label>
            <input class="input" name="fullName" value="${user.fullName}" required>
        </div>

        <div class="form-group">
            <label class="label">Email</label>
            <input class="input" type="email" name="email" value="${user.email}" required>
        </div>

        <div class="form-group">
            <label class="label">Phone</label>
            <input class="input" name="phone" value="${user.phone}">
        </div>

        <div class="form-group">
            <label class="label">Role</label>
            <select class="input" name="roleName">
                <c:forEach var="role" items="${roles}">
                    <option value="${role.name}" ${user.role.name == role.name ? 'selected' : ''}>
                        ${role.name}
                    </option>
                </c:forEach>
                <!-- Fallback if no roles in DB yet -->
                <c:if test="${empty roles}">
                    <option value="CUSTOMER" ${user.role.name == 'CUSTOMER' ? 'selected' : ''}>CUSTOMER</option>
                    <option value="STAFF" ${user.role.name == 'STAFF' ? 'selected' : ''}>STAFF</option>
                    <option value="ADMIN" ${user.role.name == 'ADMIN' ? 'selected' : ''}>ADMIN</option>
                </c:if>
            </select>
        </div>

        <c:if test="${user != null}">
            <div class="form-group">
                <label class="label">Status</label>
                <select class="input" name="status">
                    <option value="1" ${user.status == 1 ? 'selected' : ''}>Active</option>
                    <option value="0" ${user.status == 0 ? 'selected' : ''}>Inactive</option>
                </select>
            </div>
        </c:if>

        <div class="actions">
            <button type="submit" class="btn btn-primary" style="flex:1;">Save User</button>
            <a href="<%=request.getContextPath()%>/admin/users" class="btn btn-muted" style="flex:1;">Cancel</a>
        </div>
    </form>
</div>

</body>
</html>
