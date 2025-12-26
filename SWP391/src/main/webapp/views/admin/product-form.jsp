<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Admin • Create/Edit Product</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <script src="https://cdn.tailwindcss.com"></script>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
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
            transition:all 0.2s ease;
        }
        .btn-muted{
            background:#f3f4f6;
            color:var(--ink);
        }
        .btn-outline{
            background:transparent;
            color:var(--ink);
            border:1px solid var(--line);
        }
        .btn-outline:hover{
            background:#f9fafb;
            border-color:var(--primary);
        }
        .btn-primary{
            background:var(--primary);
            color:#fff;
        }
        .btn-primary:hover{
            background:#5568d3;
            transform:translateY(-1px);
            box-shadow:0 4px 6px rgba(102,126,234,0.3);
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
            padding:1.5rem;
        }

        /* Form Styles */
        .form-header{
            display:flex;
            align-items:center;
            justify-content:space-between;
            margin-bottom:1.5rem;
        }
        .form-title{
            font-size:1.6rem;
            font-weight:800;
            margin:0;
        }
        .form-group{
            margin-bottom:1.25rem;
        }
        .form-label{
            display:block;
            font-size:.875rem;
            font-weight:600;
            color:var(--muted);
            margin-bottom:.5rem;
        }
        .form-label .required{
            color:#dc2626;
        }
        .form-input,
        .form-select,
        .form-textarea{
            width:100%;
            border-radius:8px;
            border:1px solid var(--line);
            padding:.5rem .75rem;
            font-size:.9rem;
            background:#fff;
            font-family:inherit;
        }
        .form-input:focus,
        .form-select:focus,
        .form-textarea:focus{
            outline:none;
            border-color:var(--primary);
            box-shadow:0 0 0 1px rgba(102,126,234,0.25);
        }
        .form-input.error,
        .form-select.error,
        .form-textarea.error{
            border-color:#dc2626;
        }
        .form-textarea{
            resize:vertical;
        }
        .form-grid{
            display:grid;
            grid-template-columns:repeat(auto-fit, minmax(250px, 1fr));
            gap:1rem;
        }
        .error-message{
            background:#fee2e2;
            border:1px solid #fecaca;
            color:#991b1b;
            padding:.75rem 1rem;
            border-radius:var(--radius);
            margin-bottom:1rem;
        }
        .success-message{
            background:#dcfce7;
            border:1px solid #86efac;
            color:#166534;
            padding:.75rem 1rem;
            border-radius:var(--radius);
            margin-bottom:1rem;
        }

        /* Image Preview */
        .image-preview-section{
            margin-top:1rem;
        }
        .image-preview-header{
            background:#dcfce7;
            border:1px solid #86efac;
            border-radius:8px;
            padding:.75rem 1rem;
            margin-bottom:1rem;
        }
        .image-preview-grid{
            display:flex;
            flex-wrap:wrap;
            gap:.75rem;
        }
        .image-preview-item{
            position:relative;
            border:2px solid var(--line);
            border-radius:8px;
            background:#f9fafb;
            padding:.5rem;
        }
        .image-preview-img{
            width:96px;
            height:96px;
            border-radius:6px;
            object-fit:cover;
            border:1px solid var(--line);
            background:#f3f4f6;
        }
        .image-thumbnail-badge{
            position:absolute;
            top:.5rem;
            right:.5rem;
            background:var(--primary);
            color:#fff;
            font-size:.625rem;
            padding:.25rem .5rem;
            border-radius:4px;
            font-weight:600;
        }
        .image-actions{
            margin-top:.5rem;
            display:flex;
            flex-direction:column;
            gap:.25rem;
        }
        .image-action-label{
            display:flex;
            align-items:center;
            gap:.35rem;
            font-size:.75rem;
            cursor:pointer;
        }
        .image-action-btn{
            width:100%;
            font-size:.75rem;
            padding:.35rem .5rem;
            border-radius:6px;
            border:none;
            cursor:pointer;
            font-weight:600;
        }
        .btn-delete{
            background:#dc2626;
            color:#fff;
        }
        .btn-delete:hover{
            background:#b91c1c;
        }

        /* Spec Groups */
        .spec-group{
            border:1px solid var(--line);
            border-radius:var(--radius);
            background:#f9fafb;
            overflow:hidden;
            margin-bottom:1rem;
        }
        .spec-group-header{
            display:flex;
            align-items:center;
            justify-content:space-between;
            padding:1rem;
            background:#f3f4f6;
            cursor:pointer;
            font-weight:700;
            color:var(--ink);
        }
        .spec-group-content{
            padding:1rem;
        }
        .spec-group-content.hidden{
            display:none;
        }
        .spec-field{
            display:grid;
            grid-template-columns:1fr 1fr;
            gap:1rem;
            align-items:center;
            margin-bottom:1rem;
        }
        .spec-field:last-child{
            margin-bottom:0;
        }
        .spec-field-label{
            font-size:.875rem;
            color:var(--ink);
        }
        .spec-field-label .unit{
            color:var(--muted);
        }
        .spec-checkbox-label{
            display:inline-flex;
            align-items:center;
            gap:.5rem;
            font-size:.875rem;
            cursor:pointer;
        }

        /* Form Actions */
        .form-actions{
            display:flex;
            justify-content:flex-end;
            gap:.75rem;
            padding-top:1.5rem;
            border-top:1px solid var(--line);
            margin-top:1.5rem;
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
            .form-grid{
                grid-template-columns:1fr;
            }
            .spec-field{
                grid-template-columns:1fr;
            }
        }
    </style>
</head>
<body>

<c:set var="currentUser" value="${sessionScope.user}" />
<c:set var="isStaff" value="${currentUser != null && currentUser.role != null && currentUser.role.name == 'STAFF'}" />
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
                ShopHub <span class="brand-accent">${isStaff ? 'Staff' : 'Admin'}</span>
            </span>
        </div>
        <div style="display:flex; align-items:center; gap:.6rem;">
            <span style="color:var(--muted); font-weight:600;">
                Hello, ${isStaff ? 'Staff' : 'Admin'}
            </span>
            <a href="<%=request.getContextPath()%>/logout" class="btn btn-muted">
                Logout
            </a>
        </div>
    </div>
</header>

<div class="shell">
    <!-- Sidebar -->
    <aside class="sidebar">
        <nav>
            <a class="nav-link" href="<%=request.getContextPath()%>/admin">
                <span class="nav-icon">🏠</span>
                <span class="nav-label">Home</span>
            </a>
            <a class="nav-link" href="<%=request.getContextPath()%>/admin/users">
                <span class="nav-icon">👤</span>
                <span class="nav-label">Users</span>
            </a>
            <a class="nav-link" href="<%=request.getContextPath()%>/admin/roles">
                <span class="nav-icon">🛡️</span>
                <span class="nav-label">Roles</span>
            </a>

            <div class="sidebar-divider" style="height:1px; background:var(--line); margin:.6rem 0;"></div>

            <a class="nav-link" href="<%=request.getContextPath()%>/admin/categories">
                <span class="nav-icon">📁</span>
                <span class="nav-label">Categories</span>
            </a>
            <a class="nav-link ${activeMenu == 'brands' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/brands">
                <span class="nav-icon">🏷️</span><span class="nav-label">Brands</span>
            </a>
            <a class="nav-link active" href="<%=request.getContextPath()%>/admin/products">
                <span class="nav-icon">📦</span>
                <span class="nav-label">Products</span>
            </a>
            <a class="nav-link" href="<%=request.getContextPath()%>/admin/orders">
                <span class="nav-icon">🧾</span>
                <span class="nav-label">Orders</span>
            </a>
            <a class="nav-link" href="<%=request.getContextPath()%>/admin/reports">
                <span class="nav-icon">📊</span>
                <span class="nav-label">Reports</span>
            </a>
            <a class="nav-link" href="<%=request.getContextPath()%>/admin/settings">
                <span class="nav-icon">⚙️</span>
                <span class="nav-label">Settings</span>
            </a>
        </nav>
    </aside>

    <!-- Main -->
    <main class="main">
        <div class="form-header">
            <div>
                <a href="<%=request.getContextPath()%>/admin/products" 
                   class="btn btn-outline" 
                   style="margin-bottom:.5rem;">
                    <i class="fas fa-arrow-left" style="margin-right:.25rem;"></i>Back to Products
                </a>
                <h1 class="form-title">
                    <c:choose>
                        <c:when test="${product == null}">
                            Create Product
                        </c:when>
                        <c:otherwise>
                            Edit Product #${product.id}
                        </c:otherwise>
                    </c:choose>
                </h1>
            </div>
        </div>

        <c:if test="${not empty error}">
            <div class="error-message">
                <i class="fas fa-exclamation-circle" style="margin-right:.5rem;"></i>${error}
            </div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/admin/products" enctype="multipart/form-data"
              class="card" id="productForm" onsubmit="return validateForm()">
            <input type="hidden" name="action" value="${product == null ? "create" : "update"}">
            <c:if test="${product != null}">
                <input type="hidden" name="id" value="${product.id}">
            </c:if>

            <div class="form-grid">
                <div class="form-group">
                    <label class="form-label">
                        Product Name <span class="required">*</span>
                    </label>
                    <input type="text" name="name" id="productName" value="${product != null ? product.name : ''}" required
                           class="form-input">
                </div>
                <div class="form-group">
                    <label class="form-label">Category</label>
                    <select name="categoryId" id="categorySelect" class="form-select">
                        <option value="">-- Select category --</option>
                        <c:forEach var="cat" items="${categories}">
                            <option value="${cat.id}" <c:if test="${cat.id == selectedCategoryId}">selected</c:if>>
                                ${cat.name}
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="form-group">
                    <label class="form-label">
                        Brand <span class="required">*</span>
                    </label>
                    <select name="brandId" id="brandSelect" required class="form-select">
                        <option value="">-- Select brand --</option>
                        <option value="__NEW__">+ Create new brand</option>
                        <c:forEach var="brand" items="${brands}">
                            <option value="${brand.id}" <c:if test="${product != null && product.brandId != null && product.brandId == brand.id}">selected</c:if>>
                                ${brand.name}
                            </option>
                        </c:forEach>
                    </select>
                    <div id="newBrandInput" style="display:none; margin-top:.5rem;">
                        <input type="text" name="newBrandName" id="newBrandName" 
                               placeholder="Enter new brand name"
                               class="form-input">
                        <p style="font-size:.75rem; color:var(--muted); margin-top:.25rem;">New brand will be created automatically when saving product</p>
                    </div>
                </div>
                <div class="form-group">
                    <label class="form-label">
                        Base Price <span class="required">*</span>
                    </label>
                    <input type="number" step="0.01" name="basePrice" id="basePrice" value="${product != null && product.basePrice != null ? product.basePrice : ''}" required min="0"
                           class="form-input">
                </div>
                <div class="form-group">
                    <label class="form-label">Sale Price</label>
                    <input type="number" step="0.01" name="salePrice" id="salePrice" min="0"
                           value="${product != null && product.salePrice != null ? product.salePrice : ''}"
                           class="form-input">
                </div>
                <div class="form-group">
                    <label class="form-label">Quantity</label>
                    <input type="number" name="quantity" value="${product != null && product.quantity != null ? product.quantity : ''}" min="0"
                           class="form-input">
                </div>
                <!-- Status field removed: 
                     - Create: All new products are created with default status = "Active" (status = 1)
                     - Update: Product status cannot be changed via update. Use "Toggle Product Availability" feature instead.
                     - ON = Active (can be purchased), OFF = Inactive (cannot be purchased but still visible)
                -->
            </div>

            <div class="form-group">
                <label class="form-label">Short Description</label>
                <textarea name="shortDesc" rows="2" class="form-textarea">${product != null && product.shortDesc != null ? product.shortDesc : ''}</textarea>
            </div>
            <div class="form-group">
                <label class="form-label">Description</label>
                <textarea name="description" rows="4" class="form-textarea">${product != null && product.description != null ? product.description : ''}</textarea>
            </div>

            <div class="form-group">
                <label class="form-label">
                    Product Images <span class="required">*</span>
                    <span style="font-size:.75rem; color:var(--muted); font-weight:normal;">(Hold Ctrl to select multiple files)</span>
                </label>
                <input type="file" name="images" id="imageInput" multiple accept="image/*"
                       class="form-input">
 
                <!-- Preview ảnh đã chọn (mới) -->
                <div id="imagePreview" class="image-preview-section" style="display:none;">
                    <div class="image-preview-header">
                        <p style="font-size:.875rem; font-weight:600; margin:0;">
                            <i class="fas fa-check-circle" style="margin-right:.5rem;"></i>
                            <span id="imageCount">0</span> images selected and will be uploaded:
                        </p>
                    </div>
                    <div id="previewContainer" class="image-preview-grid"></div>
                </div>
                
                <!-- Ảnh hiện tại (khi edit) -->
                <c:if test="${not empty images}">
                    <div style="margin-top:1rem;">
                        <p style="font-size:.875rem; color:var(--muted); margin-bottom:.75rem; font-weight:600;">Current Images:</p>
                        <div class="image-preview-grid">
                            <c:forEach var="img" items="${images}" varStatus="status">
                                <div class="image-preview-item" data-image-id="${img.id}">
                                    <div style="position:relative;">
                                        <c:choose>
                                            <c:when test="${fn:startsWith(img.imageUrl, '/')}">
                                                <img src="${pageContext.request.contextPath}${img.imageUrl}" alt="image" class="image-preview-img">
                                            </c:when>
                                            <c:otherwise>
                                                <img src="${img.imageUrl}" alt="image" class="image-preview-img">
                                            </c:otherwise>
                                        </c:choose>
                                        <c:if test="${img.isThumbnail}">
                                            <div class="image-thumbnail-badge">Thumb</div>
                                        </c:if>
                                    </div>
                                    <div class="image-actions">
                                        <label class="image-action-label">
                                            <input type="radio" name="thumbnailImageId" value="${img.id}" ${img.isThumbnail ? 'checked' : ''} 
                                                   class="thumbnail-radio" data-original-thumbnail="${img.isThumbnail ? 'true' : 'false'}" onchange="updateThumbnailDisplay()">
                                            <span>Set as thumbnail</span>
                                        </label>
                                        <button type="button" class="image-action-btn btn-delete delete-image-btn" 
                                                data-image-id="${img.id}" onclick="deleteImage(this)">
                                            Delete
                                        </button>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                        <input type="hidden" name="deletedImageIds" id="deletedImageIds" value="">
                    </div>
                </c:if>
            </div>

            <div class="form-group">
                <h3 style="font-size:1.125rem; font-weight:700; margin-bottom:1rem;">Specifications</h3>

                <c:forEach var="group" items="${specGroups}">
                    <div class="spec-group">
                        <div class="spec-group-header group-toggle">
                            <div>${group.name}</div>
                            <span style="font-size:.75rem; color:var(--primary);">Collapse / Expand</span>
                        </div>
                        <div class="spec-group-content">
                            <c:forEach var="field" items="${group.fields}">
                                <div class="spec-field">
                                    <label class="spec-field-label">
                                        ${field.name}
                                        <c:if test="${not empty field.unit}"><span class="unit">(${field.unit})</span></c:if>
                                        <c:if test="${field.required}"><span class="required">*</span></c:if>
                                    </label>
                                    <div>
                                        <c:set var="valueObj" value="${specValues[field.code]}"/>
                                        <c:choose>
                                            <c:when test="${field.dataType == 'number' || field.dataType == 'NUMBER'}">
                                                <input type="number" step="0.01" name="spec_${field.code}" id="spec_${field.code}"
                                                       value="${valueObj != null ? (valueObj.valueNumber != null ? valueObj.valueNumber : valueObj.valueText) : ''}"
                                                       <c:if test="${field.required}">required</c:if>
                                                       class="form-input spec-input"
                                                       data-required="${field.required}" data-field-name="${field.name}">
                                            </c:when>
                                            <c:when test="${field.dataType == 'bool' || field.dataType == 'BOOL' || field.dataType == 'boolean' || field.dataType == 'BOOLEAN'}">
                                                <label class="spec-checkbox-label">
                                                    <input type="checkbox" name="spec_${field.code}" id="spec_${field.code}"
                                                           class="spec-input" data-required="${field.required}" data-field-name="${field.name}"
                                                           <c:if test="${valueObj != null && valueObj.valueBool != null && valueObj.valueBool}">checked</c:if>>
                                                    <span>Yes / No</span>
                                                </label>
                                            </c:when>
                                            <c:otherwise>
                                                <input type="text" name="spec_${field.code}" id="spec_${field.code}"
                                                       value="${valueObj != null ? valueObj.valueText : ''}"
                                                       <c:if test="${field.required}">required</c:if>
                                                       class="form-input spec-input"
                                                       data-required="${field.required}" data-field-name="${field.name}">
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </div>
                </c:forEach>
            </div>

            <div class="form-actions">
                <a href="${pageContext.request.contextPath}/admin/products" class="btn btn-outline">
                    Cancel
                </a>
                <button type="submit" class="btn btn-primary">
                    ${product == null ? "Create Product" : "Save Changes"}
                </button>
            </div>
        </form>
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

    // Toggle spec groups
    document.querySelectorAll('.group-toggle').forEach(function (toggle) {
        toggle.addEventListener('click', function () {
            const content = toggle.nextElementSibling;
            content.classList.toggle('hidden');
        });
    });

    // Category change handler
    const catSelect = document.getElementById('categorySelect');
    const isEdit = "${product != null ? 'true' : 'false'}" === "true";
    if (catSelect) {
        catSelect.addEventListener('change', function () {
            const selected = this.value;
            const url = new URL(window.location.href);
            url.searchParams.set('categoryId', selected);
            if (isEdit) {
                url.searchParams.set('action', 'edit');
                url.searchParams.set('id', '${product != null ? product.id : ""}');
            } else {
                url.searchParams.set('action', 'create');
            }
            window.location.href = url.toString();
        });
    }

    // Brand select handler
    const brandSelect = document.getElementById('brandSelect');
    const newBrandInput = document.getElementById('newBrandInput');
    const newBrandName = document.getElementById('newBrandName');
    
    if (brandSelect && newBrandInput && newBrandName) {
        brandSelect.addEventListener('change', function() {
            if (this.value === '__NEW__') {
                newBrandInput.style.display = 'block';
                newBrandName.required = true;
                newBrandName.focus();
            } else {
                newBrandInput.style.display = 'none';
                newBrandName.required = false;
                newBrandName.value = '';
            }
        });
    }

    // Handle deleting images
    let deletedImageIds = [];
    function deleteImage(button) {
        const imageId = button.getAttribute('data-image-id');
        if (confirm('Are you sure you want to delete this image?')) {
            deletedImageIds.push(imageId);
            document.getElementById('deletedImageIds').value = deletedImageIds.join(',');
            const imageContainer = button.closest('.image-preview-item');
            if (imageContainer) {
                imageContainer.style.display = 'none';
            }
        }
    }

    // Validation
    function validateForm() {
        const errors = [];
        
        const productName = document.getElementById('productName');
        if (!productName || !productName.value || productName.value.trim() === '') {
            errors.push('Product name is required');
            if (productName) productName.classList.add('error');
        } else if (productName) productName.classList.remove('error');
        
        const categorySelect = document.getElementById('categorySelect');
        if (!categorySelect || !categorySelect.value || categorySelect.value.trim() === '') {
            errors.push('Category is required');
            if (categorySelect) categorySelect.classList.add('error');
        } else if (categorySelect) categorySelect.classList.remove('error');
        
        const basePrice = document.getElementById('basePrice');
        let basePriceValue = null;
        if (!basePrice || !basePrice.value || basePrice.value.trim() === '' || isNaN(parseFloat(basePrice.value)) || parseFloat(basePrice.value) < 0) {
            errors.push('Base price is required and must be >= 0');
            if (basePrice) basePrice.classList.add('error');
        } else if (basePrice) {
            basePrice.classList.remove('error');
            basePriceValue = parseFloat(basePrice.value);
        }

        // Validate sale price: optional, but if entered must be >= 0 and <= base price
        const salePrice = document.getElementById('salePrice');
        if (salePrice && salePrice.value && salePrice.value.trim() !== '') {
            const salePriceNumber = parseFloat(salePrice.value);
            if (isNaN(salePriceNumber) || salePriceNumber < 0) {
                errors.push('Sale price must be a non-negative number');
                salePrice.classList.add('error');
            } else if (basePriceValue !== null && salePriceNumber > basePriceValue) {
                errors.push('Sale price cannot be greater than base price');
                salePrice.classList.add('error');
            } else {
                salePrice.classList.remove('error');
            }
        } else if (salePrice) {
            // Empty sale price is allowed (no discount)
            salePrice.classList.remove('error');
        }
        
        const brandSelect = document.getElementById('brandSelect');
        if (!brandSelect || !brandSelect.value || brandSelect.value.trim() === '') {
            errors.push('Brand is required');
            if (brandSelect) brandSelect.classList.add('error');
        } else {
            if (brandSelect.value === '__NEW__') {
                const newBrandName = document.getElementById('newBrandName');
                if (!newBrandName || !newBrandName.value || newBrandName.value.trim() === '') {
                    errors.push('Please enter new brand name');
                    if (newBrandName) newBrandName.classList.add('error');
                } else if (newBrandName) newBrandName.classList.remove('error');
            }
            if (brandSelect) brandSelect.classList.remove('error');
        }
        
        const requiredSpecs = document.querySelectorAll('.spec-input[data-required="true"]');
        requiredSpecs.forEach(input => {
            const fieldName = input.getAttribute('data-field-name');
            let isEmpty = false;
            
            if (input.type === 'checkbox') {
                isEmpty = false;
            } else {
                isEmpty = !input.value || input.value.trim() === '';
            }
            
            if (isEmpty) {
                errors.push(`Specification "${fieldName}" is required`);
                input.classList.add('error');
            } else {
                input.classList.remove('error');
            }
        });
        
        if (!validateImages()) {
            return false;
        }
        
        if (errors.length > 0) {
            const errorMessage = 'Please fill in all required fields:\n\n' + errors.join('\n');
            alert(errorMessage);
            
            const firstError = document.querySelector('.error');
            if (firstError) {
                firstError.scrollIntoView({ behavior: 'smooth', block: 'center' });
                firstError.focus();
            }
            
            return false;
        }
        
        return true;
    }
    
    function validateImages() {
        const isEdit = "${product != null ? 'true' : 'false'}" === "true";
        const imageInput = document.getElementById('imageInput');
        const deletedIdsInput = document.getElementById('deletedImageIds');
        const deletedIds = deletedIdsInput && deletedIdsInput.value ? deletedIdsInput.value.split(',').filter(id => id.trim() !== '') : [];
        
        if (isEdit) {
            const existingImageContainers = document.querySelectorAll('.image-preview-item[data-image-id]');
            let visibleExistingImages = 0;
            existingImageContainers.forEach(container => {
                if (container.style.display !== 'none' && container.querySelector('.thumbnail-radio')) {
                    visibleExistingImages++;
                }
            });
            
            const newFiles = imageInput ? imageInput.files : null;
            const newImagesCount = newFiles ? newFiles.length : 0;
            const totalImages = visibleExistingImages + newImagesCount;
            
            if (totalImages === 0) {
                alert('Product must have at least 1 image. Please add new images or keep at least 1 existing image.');
                return false;
            }
            
            let originalThumbnailId = null;
            const originalThumbnailRadios = document.querySelectorAll('.thumbnail-radio[data-original-thumbnail="true"]');
            const hasOriginalThumbnail = originalThumbnailRadios.length > 0;
            if (hasOriginalThumbnail) {
                originalThumbnailId = originalThumbnailRadios[0].value;
            }
            
            if (originalThumbnailId && deletedIds.includes(originalThumbnailId)) {
                const selectedThumbnail = document.querySelector('input[name="thumbnailImageId"]:checked');
                if (!selectedThumbnail || selectedThumbnail.value === originalThumbnailId) {
                    alert('Current thumbnail has been deleted. Please select another image as thumbnail before saving.');
                    return false;
                }
            }
            
            const selectedThumbnail = document.querySelector('input[name="thumbnailImageId"]:checked');
            if (!selectedThumbnail) {
                if (hasOriginalThumbnail && originalThumbnailId && !deletedIds.includes(originalThumbnailId)) {
                    // OK, keep original
                } else {
                    alert('Please select at least 1 image as thumbnail.');
                    return false;
                }
            }
        } else {
            const newFiles = imageInput ? imageInput.files : null;
            if (!newFiles || newFiles.length === 0) {
                alert('Product must have at least 1 image. Please select at least 1 image.');
                if (imageInput) imageInput.focus();
                return false;
            }
        }
        
        return true;
    }

    function updateThumbnailDisplay() {
        document.querySelectorAll('.thumbnail-radio-new').forEach(r => r.checked = false);
        document.querySelectorAll('#previewContainer .image-thumbnail-badge').forEach(b => b.remove());
        
        const radios = document.querySelectorAll('.thumbnail-radio');
        radios.forEach(radio => {
            const container = radio.closest('.image-preview-item');
            if (container) {
                const badge = container.querySelector('.image-thumbnail-badge');
                if (badge) badge.remove();
                if (radio.checked) {
                    const badge = document.createElement('div');
                    badge.className = 'image-thumbnail-badge';
                    badge.textContent = 'Thumb';
                    container.querySelector('div[style*="position:relative"]').appendChild(badge);
                }
            }
        });
    }

    function updateNewThumbnail() {
        document.querySelectorAll('.thumbnail-radio').forEach(r => r.checked = false);
        document.querySelectorAll('.image-preview-item[data-image-id] .image-thumbnail-badge').forEach(b => b.remove());
        
        const radios = document.querySelectorAll('.thumbnail-radio-new');
        radios.forEach(radio => {
            const container = radio.closest('.image-preview-item');
            if (container) {
                const badge = container.querySelector('.image-thumbnail-badge');
                if (badge) badge.remove();
                if (radio.checked) {
                    const badge = document.createElement('div');
                    badge.className = 'image-thumbnail-badge';
                    badge.textContent = 'Thumb';
                    container.querySelector('div[style*="position:relative"]').appendChild(badge);
                }
            }
        });
    }

    // Image preview
    const imageInput = document.getElementById('imageInput');
    const imagePreview = document.getElementById('imagePreview');
    const previewContainer = document.getElementById('previewContainer');
    const imageCount = document.getElementById('imageCount');
    let currentFiles = [];
    
    if (imageInput) {
        imageInput.addEventListener('change', function(e) {
            const files = Array.from(e.target.files);
            currentFiles = files.filter(f => f.type.startsWith('image/'));
            previewContainer.innerHTML = '';
            
            if (currentFiles.length > 0) {
                imageCount.textContent = currentFiles.length;
                imagePreview.style.display = 'block';
                
                currentFiles.forEach((file, index) => {
                    const reader = new FileReader();
                    reader.onload = function(e) {
                        const container = document.createElement('div');
                        container.className = 'image-preview-item';
                        container.setAttribute('data-file-name', file.name);
                        
                        const imgDiv = document.createElement('div');
                        imgDiv.style.position = 'relative';
                        
                        const img = document.createElement('img');
                        img.src = e.target.result;
                        img.className = 'image-preview-img';
                        img.alt = file.name;
                        
                        imgDiv.appendChild(img);
                        container.appendChild(imgDiv);
                        
                        const actions = document.createElement('div');
                        actions.className = 'image-actions';
                        
                        const label = document.createElement('label');
                        label.className = 'image-action-label';
                        const radio = document.createElement('input');
                        radio.type = 'radio';
                        radio.name = 'thumbnailImageId';
                        radio.value = 'new_' + index;
                        radio.id = 'thumbnailNew' + index;
                        radio.className = 'thumbnail-radio-new';
                        radio.addEventListener('change', updateNewThumbnail);
                        label.appendChild(radio);
                        const span = document.createElement('span');
                        span.textContent = 'Set as thumbnail';
                        label.appendChild(span);
                        actions.appendChild(label);
                        
                        const deleteBtn = document.createElement('button');
                        deleteBtn.type = 'button';
                        deleteBtn.className = 'image-action-btn btn-delete';
                        deleteBtn.textContent = 'Delete';
                        deleteBtn.onclick = function() {
                            if (confirm('Are you sure you want to delete this image?')) {
                                const fileName = container.getAttribute('data-file-name');
                                currentFiles = currentFiles.filter(f => f.name !== fileName);
                                const dt = new DataTransfer();
                                currentFiles.forEach(f => dt.items.add(f));
                                imageInput.files = dt.files;
                                container.remove();
                                imageCount.textContent = currentFiles.length;
                                if (currentFiles.length === 0) {
                                    imagePreview.style.display = 'none';
                                } else {
                                    const remainingRadios = document.querySelectorAll('.thumbnail-radio-new');
                                    remainingRadios.forEach((r, idx) => {
                                        r.value = 'new_' + idx;
                                        r.id = 'thumbnailNew' + idx;
                                    });
                                    if (radio.checked && currentFiles.length > 0) {
                                        const firstRadio = document.querySelector('.thumbnail-radio-new');
                                        if (firstRadio) {
                                            firstRadio.checked = true;
                                            updateNewThumbnail();
                                        }
                                    }
                                }
                            }
                        };
                        actions.appendChild(deleteBtn);
                        
                        container.appendChild(actions);
                        previewContainer.appendChild(container);
                    };
                    reader.readAsDataURL(file);
                });
            } else {
                imagePreview.style.display = 'none';
            }
        });
    }
</script>
</body>
</html>
