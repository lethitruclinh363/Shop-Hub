<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Admin • Create Order</title>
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
        .card{background:var(--surface);border:1px solid var(--line);border-radius:var(--radius);padding:1.5rem;margin-bottom:1rem;}
        .form-group{margin-bottom:1.25rem;}
        .form-label{
            display:block;
            font-weight:600;
            margin-bottom:.5rem;
            color:var(--ink);
            font-size:.9rem;
        }
        .form-input, .form-select, .form-textarea{
            width:100%;
            padding:.65rem .85rem;
            border:1px solid var(--line);
            border-radius:8px;
            font-size:.9rem;
            transition:all 0.15s ease;
            font-family:inherit;
        }
        .form-input:focus, .form-select:focus, .form-textarea:focus{
            outline:none;
            border-color:var(--primary);
            box-shadow:0 0 0 3px rgba(102,126,234,0.1);
        }
        .form-textarea{
            min-height:80px;
            resize:vertical;
        }
        .product-row{
            display:grid;
            grid-template-columns:2fr 1fr auto;
            gap:1rem;
            align-items:end;
            margin-bottom:1rem;
            padding:1rem;
            background:#f9fafb;
            border-radius:8px;
            border:1px solid var(--line);
        }
        .alert{
            padding:.75rem 1rem;
            border-radius:8px;
            margin-bottom:1.25rem;
        }
        .alert-success{
            background:#dcfce7;
            color:#065f46;
            border:1px solid #86efac;
        }
        .alert-error{
            background:#fee2e2;
            color:#991b1b;
            border:1px solid #fca5a5;
        }
        .section-title{
            font-size:1.25rem;
            font-weight:700;
            margin-bottom:1rem;
            padding-bottom:.5rem;
            border-bottom:2px solid var(--line);
        }
        @media (max-width: 900px){
            .shell{flex-direction:column;}
            .sidebar{position:static;width:100%;min-width:0;height:auto;}
        }
        @media (max-width: 768px){
            .product-row{grid-template-columns:1fr;gap:.75rem;}
            .product-row button{width:100%;}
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
            <div style="display:flex;align-items:center;gap:.6rem;">
                <span style="color:var(--muted);font-weight:600;">Hello, Admin</span>
                <a href="${pageContext.request.contextPath}/admin/orders" class="btn btn-outline">← Back to Orders</a>
                <a href="${pageContext.request.contextPath}/" class="btn btn-outline">Go to Site</a>
                <a href="${pageContext.request.contextPath}/logout" class="btn btn-muted">Logout</a>
            </div>
        </div>
    </header>

    <div class="shell">
        <jsp:include page="common/sidebar.jsp">
            <jsp:param name="activeMenu" value="orders" />
        </jsp:include>

        <main class="main">
            <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:1rem;gap:.75rem;">
                <h1 style="font-size:1.6rem;font-weight:800;margin:0;">Create New Order</h1>
                <a href="${pageContext.request.contextPath}/admin/orders" class="btn btn-muted">← Back to Orders</a>
            </div>

            <c:if test="${not empty sessionScope.success}">
                <div class="alert alert-success">
                    ${sessionScope.success}
                    <c:remove var="success" scope="session"/>
                </div>
            </c:if>

            <c:if test="${not empty sessionScope.error}">
                <div class="alert alert-error">
                    ${sessionScope.error}
                    <c:remove var="error" scope="session"/>
                </div>
            </c:if>

            <form method="POST" action="${pageContext.request.contextPath}/admin/orders/create" id="createOrderForm">
                <div class="card">
                    <!-- Customer Selection -->
                    <div class="form-group">
                        <label class="form-label" for="customerId">Customer (Optional - Leave blank for walk-in)</label>
                        <select class="form-select" id="customerId" name="customerId">
                            <option value="">-- Select Customer (Optional) --</option>
                            <c:forEach var="customer" items="${customers}">
                                <option value="${customer.id}">
                                    ${customer.fullName != null && !empty customer.fullName ? customer.fullName : customer.username}
                                    <c:if test="${not empty customer.email}"> (${customer.email})</c:if>
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <!-- Address Selection (shown when customer selected) -->
                    <div class="form-group" id="addressSelectionGroup" style="display:none;">
                        <label class="form-label" for="addressId">Select Address (Optional)</label>
                        <select class="form-select" id="addressId" name="addressId">
                            <option value="">-- Use Default Address --</option>
                        </select>
                        <small style="color:var(--muted);font-size:.85rem;margin-top:.25rem;display:block;">
                            Select an address to auto-fill shipping information, or leave as default.
                        </small>
                    </div>

                    <!-- Products Section -->
                    <div class="form-group">
                        <label class="form-label">Products</label>
                        <div id="productsContainer">
                            <div class="product-row">
                                <select class="form-select" name="productId" required>
                                    <option value="">-- Select Product --</option>
                                    <c:forEach var="product" items="${products}">
                                        <option value="${product.id}" data-price="${product.salePrice != null ? product.salePrice : product.basePrice}" data-stock="${product.quantity}">
                                            ${product.name} - 
                                            <c:choose>
                                                <c:when test="${product.salePrice != null}">
                                                    ${product.salePrice} VND
                                                </c:when>
                                                <c:otherwise>
                                                    ${product.basePrice} VND
                                                </c:otherwise>
                                            </c:choose>
                                            (Stock: ${product.quantity})
                                        </option>
                                    </c:forEach>
                                </select>
                                <input type="number" class="form-input" name="quantity" placeholder="Quantity" min="1" required>
                                <button type="button" class="btn btn-danger" onclick="removeProductRow(this)" style="display:none;">Remove</button>
                            </div>
                        </div>
                        <button type="button" class="btn btn-outline" onclick="addProductRow()" style="margin-top:.5rem;">+ Add Product</button>
                    </div>
                </div>

                <!-- Shipping Information -->
                <div class="card">
                    <h2 class="section-title">Shipping Information</h2>
                    
                    <div class="form-group">
                        <label class="form-label" for="receiverName">Receiver Name *</label>
                        <input type="text" class="form-input" id="receiverName" name="receiverName" required>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="receiverPhone">Receiver Phone *</label>
                        <input type="text" class="form-input" id="receiverPhone" name="receiverPhone" required>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="shippingAddress">Shipping Address *</label>
                        <textarea class="form-textarea" id="shippingAddress" name="shippingAddress" required></textarea>
                    </div>
                </div>

                <!-- Payment Information -->
                <div class="card">
                    <h2 class="section-title">Payment Information</h2>
                    
                    <div class="form-group">
                        <label class="form-label" for="paymentMethod">Payment Method *</label>
                        <select class="form-select" id="paymentMethod" name="paymentMethod" required>
                            <option value="COD">COD (Cash on Delivery)</option>
                            <option value="CASH">Cash (At Counter)</option>
                            <option value="BANK_TRANSFER">Bank Transfer</option>
                            <option value="VNPAY">VNPay</option>
                        </select>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="paymentStatus">Payment Status *</label>
                        <select class="form-select" id="paymentStatus" name="paymentStatus" required>
                            <option value="UNPAID">Unpaid</option>
                            <option value="PAID">Paid</option>
                        </select>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="discountAmount">Discount Amount (VND)</label>
                        <input type="number" class="form-input" id="discountAmount" name="discountAmount" min="0" step="1000" value="0">
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="shippingFee">Shipping Fee (VND)</label>
                        <input type="number" class="form-input" id="shippingFee" name="shippingFee" min="0" step="1000" value="30000">
                    </div>

                    <div class="form-group" id="transactionCodeGroup" style="display:none;">
                        <label class="form-label" for="transactionCode">Transaction Code (For Bank Transfer only)</label>
                        <input type="text" class="form-input" id="transactionCode" name="transactionCode" placeholder="Only for Bank Transfer">
                    </div>
                </div>

                <!-- Note -->
                <div class="card">
                    <div class="form-group">
                        <label class="form-label" for="note">Note (Optional)</label>
                        <textarea class="form-textarea" id="note" name="note" placeholder="Additional notes..."></textarea>
                    </div>
                </div>

                <!-- Submit Buttons -->
                <div style="display:flex;gap:1rem;margin-top:1rem;">
                    <button type="submit" class="btn btn-primary">Create Order</button>
                    <a href="${pageContext.request.contextPath}/admin/orders" class="btn btn-outline">Cancel</a>
                </div>
            </form>
        </main>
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

        function addProductRow() {
            const container = document.getElementById('productsContainer');
            const firstRow = container.querySelector('.product-row');
            const newRow = firstRow.cloneNode(true);
            
            // Reset values
            newRow.querySelector('select').selectedIndex = 0;
            newRow.querySelector('input[type="number"]').value = '';
            
            // Show remove button
            newRow.querySelector('button').style.display = 'block';
            
            container.appendChild(newRow);
        }

        function removeProductRow(button) {
            const container = document.getElementById('productsContainer');
            if (container.children.length > 1) {
                button.closest('.product-row').remove();
            }
        }

        // VNPAY Payment Method Handler
        const paymentMethodSelect = document.getElementById('paymentMethod');
        const paymentStatusSelect = document.getElementById('paymentStatus');
        const transactionCodeGroup = document.getElementById('transactionCodeGroup');
        const transactionCodeInput = document.getElementById('transactionCode');

        function handlePaymentMethodChange() {
            const paymentMethod = paymentMethodSelect.value;
            
            if (paymentMethod === 'VNPAY') {
                // Force UNPAID và disable PAID option
                paymentStatusSelect.value = 'UNPAID';
                const paidOption = paymentStatusSelect.querySelector('option[value="PAID"]');
                if (paidOption) {
                    paidOption.disabled = true;
                }
                // Ẩn transactionCode
                transactionCodeGroup.style.display = 'none';
                transactionCodeInput.required = false;
                transactionCodeInput.value = '';
            } else {
                // Enable lại PAID option cho các method khác
                const paidOption = paymentStatusSelect.querySelector('option[value="PAID"]');
                if (paidOption) {
                    paidOption.disabled = false;
                }
                // Hiển thị transactionCode chỉ khi BANK_TRANSFER
                if (paymentMethod === 'BANK_TRANSFER') {
                    transactionCodeGroup.style.display = 'block';
                    transactionCodeInput.required = true;
                } else {
                    transactionCodeGroup.style.display = 'none';
                    transactionCodeInput.required = false;
                    transactionCodeInput.value = '';
                }
            }
        }

        // Initialize on page load
        handlePaymentMethodChange();
        
        // Listen for changes
        paymentMethodSelect.addEventListener('change', handlePaymentMethodChange);

        // Customer selection handler for auto-fill
        const customerSelect = document.getElementById('customerId');
        const addressSelect = document.getElementById('addressId');
        const addressSelectionGroup = document.getElementById('addressSelectionGroup');
        const receiverNameInput = document.getElementById('receiverName');
        const receiverPhoneInput = document.getElementById('receiverPhone');
        const shippingAddressInput = document.getElementById('shippingAddress');

        // Track if fields were manually edited
        let fieldsManuallyEdited = {
            receiverName: false,
            receiverPhone: false,
            shippingAddress: false
        };

        // Listen for manual edits
        receiverNameInput.addEventListener('input', () => {
            fieldsManuallyEdited.receiverName = true;
        });
        receiverPhoneInput.addEventListener('input', () => {
            fieldsManuallyEdited.receiverPhone = true;
        });
        shippingAddressInput.addEventListener('input', () => {
            fieldsManuallyEdited.shippingAddress = true;
        });

        // Customer selection change handler
        customerSelect.addEventListener('change', function() {
            const customerId = this.value;
            
            // Clear fields if no customer selected
            if (!customerId || customerId === '') {
                clearShippingFields();
                addressSelectionGroup.style.display = 'none';
                addressSelect.innerHTML = '<option value="">-- Use Default Address --</option>';
                return;
            }
            
            // Fetch customer addresses via AJAX
            fetch(ctx + '/admin/orders/customer-address?customerId=' + customerId)
                .then(response => {
                    if (!response.ok) {
                        throw new Error('Failed to fetch customer addresses');
                    }
                    return response.json();
                })
                .then(data => {
                    // Populate address dropdown if multiple addresses
                    if (data.addresses && data.addresses.length > 1) {
                        addressSelect.innerHTML = '<option value="">-- Use Default Address --</option>';
                        data.addresses.forEach(addr => {
                            const option = document.createElement('option');
                            option.value = addr.id;
                            const addressPreview = addr.addressDetails ? 
                                (addr.addressDetails.length > 50 ? addr.addressDetails.substring(0, 50) + '...' : addr.addressDetails) : 
                                '';
                            option.textContent = addr.receiverName + ' - ' + addressPreview + (addr.isDefault ? ' (Default)' : '');
                            if (addr.isDefault) {
                                option.selected = true;
                            }
                            addressSelect.appendChild(option);
                        });
                        addressSelectionGroup.style.display = 'block';
                    } else {
                        addressSelectionGroup.style.display = 'none';
                    }
                    
                    // Auto-fill from default address or customer info
                    if (data.defaultAddress) {
                        // Use default address
                        if (!fieldsManuallyEdited.receiverName) {
                            receiverNameInput.value = data.defaultAddress.receiverName || '';
                        }
                        if (!fieldsManuallyEdited.receiverPhone) {
                            receiverPhoneInput.value = data.defaultAddress.receiverPhone || '';
                        }
                        if (!fieldsManuallyEdited.shippingAddress) {
                            shippingAddressInput.value = data.defaultAddress.addressDetails || '';
                        }
                    } else if (data.customer) {
                        // Fallback to customer info if no address
                        if (!fieldsManuallyEdited.receiverName) {
                            receiverNameInput.value = data.customer.fullName || '';
                        }
                        if (!fieldsManuallyEdited.receiverPhone) {
                            receiverPhoneInput.value = data.customer.phone || '';
                        }
                        if (!fieldsManuallyEdited.shippingAddress) {
                            shippingAddressInput.value = '';
                        }
                    }
                })
                .catch(error => {
                    console.error('Error fetching customer addresses:', error);
                    // Don't show error to user, just don't auto-fill
                });
        });

        // Address selection change handler
        addressSelect.addEventListener('change', function() {
            const addressId = this.value;
            if (!addressId || addressId === '') {
                // Reset to default address
                const customerId = customerSelect.value;
                if (customerId) {
                    customerSelect.dispatchEvent(new Event('change'));
                }
                return;
            }
            
            // Fetch selected address details
            const customerId = customerSelect.value;
            fetch(ctx + '/admin/orders/customer-address?customerId=' + customerId)
                .then(response => response.json())
                .then(data => {
                    const selectedAddress = data.addresses.find(addr => addr.id == addressId);
                    if (selectedAddress) {
                        if (!fieldsManuallyEdited.receiverName) {
                            receiverNameInput.value = selectedAddress.receiverName || '';
                        }
                        if (!fieldsManuallyEdited.receiverPhone) {
                            receiverPhoneInput.value = selectedAddress.receiverPhone || '';
                        }
                        if (!fieldsManuallyEdited.shippingAddress) {
                            shippingAddressInput.value = selectedAddress.addressDetails || '';
                        }
                    }
                })
                .catch(error => {
                    console.error('Error fetching address details:', error);
                });
        });

        function clearShippingFields() {
            if (!fieldsManuallyEdited.receiverName) {
                receiverNameInput.value = '';
            }
            if (!fieldsManuallyEdited.receiverPhone) {
                receiverPhoneInput.value = '';
            }
            if (!fieldsManuallyEdited.shippingAddress) {
                shippingAddressInput.value = '';
            }
            // Reset manual edit flags when customer cleared
            fieldsManuallyEdited = {
                receiverName: false,
                receiverPhone: false,
                shippingAddress: false
            };
        }

        // Validate form before submit
        document.getElementById('createOrderForm').addEventListener('submit', function(e) {
            const productSelects = document.querySelectorAll('select[name="productId"]');
            const quantities = document.querySelectorAll('input[name="quantity"]');
            
            let hasValidProduct = false;
            for (let i = 0; i < productSelects.length; i++) {
                if (productSelects[i].value && quantities[i].value && parseInt(quantities[i].value) > 0) {
                    hasValidProduct = true;
                    break;
                }
            }
            
            if (!hasValidProduct) {
                e.preventDefault();
                alert('Please add at least one product with quantity > 0');
                return false;
            }

            // Validate VNPAY + PAID combination
            const paymentMethod = paymentMethodSelect.value;
            const paymentStatus = paymentStatusSelect.value;
            
            if (paymentMethod === 'VNPAY' && paymentStatus === 'PAID') {
                e.preventDefault();
                alert('VNPAY orders must be UNPAID. Payment will be processed via VNPAY gateway.');
                return false;
            }
        });
    </script>
</body>
</html>
