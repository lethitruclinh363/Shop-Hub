<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Checkout - ShopHub</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet"/>
    <style>
        body {
            background-color: #f5f5f5;
            font-family: 'Segoe UI', sans-serif;
        }
        .checkout-container {
            max-width: 1200px;
            margin: 2rem auto;
            padding: 0 1rem;
        }
        .card {
            border: none;
            border-radius: 12px;
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
            margin-bottom: 1.5rem;
        }
        .form-label {
            font-weight: 600;
            margin-bottom: 0.5rem;
        }
        .form-control {
            border-radius: 8px;
            padding: 0.6rem;
        }
        .btn-checkout {
            background: #667eea;
            color: white;
            padding: 0.75rem 2rem;
            border-radius: 8px;
            border: none;
            font-weight: 600;
        }
        .btn-checkout:hover:not(:disabled) {
            background: #5568d3;
        }
        .btn-checkout:disabled {
            background: #9ca3af;
            cursor: not-allowed;
            opacity: 0.6;
        }
        .alert {
            border-radius: 8px;
        }
        .user-avatar {
            width: 45px;
            height: 45px;
            background-color: #ffffff !important;
            color: #4f46e5 !important;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 1.6rem;
            transition: all 0.3s ease;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
            cursor: pointer;
            border: 2px solid #e0e7ff;
        }
        .user-avatar:hover {
            transform: scale(1.1);
            box-shadow: 0 6px 16px rgba(0, 0, 0, 0.2);
            background-color: #f8fafc !important;
        }
    </style>
</head>
<body class="d-flex flex-column min-vh-100">

<!-- NAVBAR (sync with home.jsp) -->
<nav class="navbar navbar-expand-lg navbar-dark bg-primary">
    <div class="container">
        <a class="navbar-brand fw-bold" href="${ctx}/home">ShopHub</a>

        <!-- Category toggle (collapse) -->
        <button class="btn btn-outline-light ms-2 me-3"
                type="button"
                data-bs-toggle="collapse"
                data-bs-target="#categoryCollapse">
            ☰ Categories
        </button>

        <!-- SEARCH -->
        <form class="d-flex flex-grow-1" action="${ctx}/home" method="get">
            <input class="form-control me-2"
                   type="text"
                   name="q"
                   placeholder="Search for phones, laptops, accessories..."
                   value="${param.q}">
            <button class="btn btn-light" type="submit">Search</button>
        </form>

        <div class="ms-3 d-flex gap-2 align-items-center">
            <c:choose>
                <c:when test="${not empty sessionScope.user}">
                    <c:if test="${sessionScope.user.role != null && sessionScope.user.role.name == 'ADMIN'}">
                        <a class="btn btn-light btn-sm d-flex align-items-center gap-1 fw-bold me-2" href="${ctx}/admin" title="Trang quản trị" style="color: #4f46e5;">
                            <i class="bi bi-gear-fill"></i> Admin
                        </a>
                    </c:if>
                    <%-- User Avatar Icon --%>
                    <a class="d-flex align-items-center text-decoration-none" href="${ctx}/profile" title="Tài khoản: ${sessionScope.user.fullName}">
                        <div class="user-avatar">
                            <i class="bi bi-person-fill"></i>
                        </div>
                    </a>
                </c:when>
                <c:otherwise>
                    <a class="btn btn-outline-light" href="${ctx}/login">
                        <i class="bi bi-person"></i> Tài khoản
                    </a>
                </c:otherwise>
            </c:choose>
            <a class="btn btn-dark position-relative" href="${ctx}/cart">
                <i class="bi bi-cart3 me-1"></i> Cart
            </a>
        </div>
    </div>
</nav>

<main class="flex-grow-1">
    <div class="checkout-container">
        <h1 class="mb-4">Checkout</h1>

        <!-- Thông báo lỗi validation sản phẩm (ưu tiên hiển thị trước) -->
        <c:if test="${hasValidationErrors == true && not empty validationErrors}">
            <div class="alert alert-danger">
                <strong><i class="bi bi-exclamation-triangle-fill"></i>Cannot place order. Please check your cart:</strong>
                <ul class="mb-0 mt-2">
                    <c:forEach var="err" items="${validationErrors}">
                        <li><c:out value="${err}"/></li>
                    </c:forEach>
                </ul>
                <div class="mt-3">
                    <a href="${ctx}/cart?service=list" class="btn btn-outline-danger btn-sm">
                        <i class="bi bi-cart"></i> Back to cart.
                    </a>
                </div>
            </div>
            <!-- Clear session error if validation errors are present to avoid duplicate messages -->
            <c:remove var="error" scope="session"/>
        </c:if>

        <!-- Thông báo lỗi khác (chỉ hiển thị khi không có validation errors) -->
        <c:if test="${not empty error && hasValidationErrors != true}">
            <div class="alert alert-danger"><c:out value="${error}"/></div>
            <c:remove var="error" scope="session"/>
        </c:if>

        <form method="post" action="${ctx}/checkout" id="checkoutForm" onsubmit="return buildShippingAddressBeforeSubmit();">
            <div class="row">
                <div class="col-md-8">

                    <!-- Shipping Information -->
                    <div class="card p-4">
                        <h3 class="mb-3">Shipping information</h3>

                        <!-- Address Selection -->
                        <c:if test="${not empty addresses}">
                            <div class="mb-3">
                                <label class="form-label">Choose a saved address</label>
                                <select class="form-control" id="addressSelect" onchange="handleAddressSelect()">
                                    <option value="">-- Choose an address or add a new one --</option>
                                    <c:forEach var="addr" items="${addresses}">
                                        <option value="${addr.id}"
                                                data-name="${addr.receiverName}"
                                                data-phone="${addr.receiverPhone}"
                                                data-address="${addr.addressDetails}"
                                                ${addr.isDefault ? 'selected' : ''}>
                                            <c:out value="${addr.receiverName}"/> - <c:out value="${addr.receiverPhone}"/>
                                            <c:if test="${addr.isDefault}">(Default)</c:if>
                                        </option>
                                    </c:forEach>
                                    <option value="new">+ Add a new address</option>
                                </select>
                            </div>
                            <hr class="my-3">
                        </c:if>

                        <div class="mb-3">
                            <label class="form-label">Recipient name <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" id="receiverName" name="receiverName" required
                                   value="${param.receiverName}" placeholder="Enter full name">
                        </div>

                        <div class="mb-3">
                            <label class="form-label">Phone number <span class="text-danger">*</span></label>
                            <input type="tel" class="form-control" id="receiverPhone" name="receiverPhone" required
                                   value="${param.receiverPhone}" placeholder="Enter phone number">
                        </div>

                        <!-- Province/District/Ward + addressDetail -->
                        <c:set var="hasAddresses" value="${not empty addresses}" />
                        <div id="addressFormSection" style="${hasAddresses ? 'display:none;' : ''}">
                            <div class="row g-2 mb-3">
                                <div class="col-12 col-md-4">
                                    <label class="form-label">Province/City</label>
                                    <select class="form-control" id="provinceSelect" name="provinceName">
                                        <option value="">-- Select Province/City --</option>
                                    </select>
                                </div>
                                <div class="col-12 col-md-4">
                                    <label class="form-label">District</label>
                                    <select class="form-control" id="districtSelect" name="districtName" disabled>
                                        <option value="">-- Select District --</option>
                                    </select>
                                </div>
                                <div class="col-12 col-md-4">
                                    <label class="form-label">Ward/Commune</label>
                                    <select class="form-control" id="wardSelect" name="wardName" disabled>
                                        <option value="">-- Select Ward/Commune --</option>
                                    </select>
                                </div>
                            </div>

                            <div class="mb-3">
                                <label class="form-label">House number, street name <span class="text-danger">*</span></label>
                                <input type="text" class="form-control" id="addressDetail" name="addressDetail"
                                       placeholder="E.g., 12 Tran Duy Hung street">
                            </div>
                        </div>

                        <div id="selectedAddressDisplay" class="alert alert-secondary d-none">
                            <strong>Selected address:</strong>
                            <span id="selectedAddressText"></span>
                        </div>

                        <!-- Hidden field: Controller receives merged shippingAddress -->
                        <input type="hidden" name="shippingAddress" id="shippingAddressHidden">

                        <div class="mb-3">
                            <label class="form-label">Note</label>
                            <textarea class="form-control" name="note" rows="2"
                                      placeholder="Notes for your order"><c:out value="${param.note}"/></textarea>
                        </div>
                    </div>

                    <!-- Payment Method -->
                    <div class="card p-4">
                        <h3 class="mb-3">Payment method</h3>
                        <div class="mb-3">
                            <select class="form-control" name="paymentMethod" required>
                                <option value="">-- Select payment method --</option>
                                <option value="COD" ${param.paymentMethod == 'COD' ? 'selected' : ''}>COD (Pay on delivery)</option>
                                <option value="VNPAY" ${param.paymentMethod == 'VNPAY' ? 'selected' : ''}>VNPAY (Online payment)</option>
                            </select>
                        </div>
                    </div>
                </div>

                <div class="col-md-4">
                    <!-- Order Summary -->
                    <div class="card p-4" style="position: sticky; top: 20px;">
                        <h3 class="mb-3">Order summary</h3>

                        <c:if test="${not empty cartItems}">
                            <div class="mb-3" style="max-height: 300px; overflow-y: auto;">
                                <c:forEach var="item" items="${cartItems}">
                                    <div class="d-flex justify-content-between mb-2 pb-2" style="border-bottom: 1px solid #eee;">
                                        <div>
                                            <div style="font-weight: 600;"><c:out value="${item.productName}"/></div>
                                            <small class="text-muted">x<c:out value="${item.quantity}"/></small>
                                        </div>
                                        <div style="font-weight: 600;">
                                            <fmt:formatNumber value="${item.total}" type="number" groupingUsed="true"/>đ
                                        </div>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:if>

                        <div class="mb-2 d-flex justify-content-between">
                            <span>Subtotal:</span>
                            <strong>
                                <fmt:formatNumber value="${totalAmount != null ? totalAmount : 0}" type="number" groupingUsed="true"/>đ
                            </strong>
                        </div>
                        <div class="mb-2 d-flex justify-content-between">
                            <span>Shipping fee:</span>
                            <strong>
                                <fmt:formatNumber value="${shippingFee != null ? shippingFee : 30000}" type="number" groupingUsed="true"/>đ
                            </strong>
                        </div>
                        <div class="mb-3 pt-2 d-flex justify-content-between" style="border-top: 2px solid #667eea; font-size: 1.1rem;">
                            <strong>Total:</strong>
                            <strong style="color: #667eea;">
                                <fmt:formatNumber value="${finalAmount != null ? finalAmount : totalAmount + 30000}" type="number" groupingUsed="true"/>đ
                            </strong>
                        </div>

                        <c:choose>
                            <c:when test="${hasValidationErrors == true}">
                                <button type="button" 
                                        class="btn-checkout w-100" 
                                        id="placeOrderBtn"
                                        disabled
                                        title="Please check your cart and try again.">
                                    <i class="bi bi-x-circle"></i> Can not place order.
                                </button>
                            </c:when>
                            <c:otherwise>
                                <button type="submit" 
                                        class="btn-checkout w-100" 
                                        id="placeOrderBtn">
                                    Place order
                                </button>
                            </c:otherwise>
                        </c:choose>
                        <a href="${ctx}/cart?service=list" class="btn btn-outline-secondary w-100 mt-2">Back to cart</a>
                    </div>
                </div>
            </div>
        </form>
    </div>
</main>

<!-- FOOTER (sync with home/cart) -->
<footer class="bg-dark text-light mt-4 pt-4 pb-3">
    <div class="container">
        <div class="row small">
            <div class="col-md-4 mb-3">
                <h6 class="fw-bold">About ShopHub</h6>
                <a href="#" class="footer-link d-block mb-1">About us</a>
                <a href="#" class="footer-link d-block mb-1">Careers</a>
                <a href="#" class="footer-link d-block mb-1">Promotions</a>
            </div>
            <div class="col-md-4 mb-3">
                <h6 class="fw-bold">Customer support</h6>
                <a href="#" class="footer-link d-block mb-1">Shopping guide</a>
                <a href="#" class="footer-link d-block mb-1">Warranty policy</a>
                <a href="#" class="footer-link d-block mb-1">Return & refund policy</a>
            </div>
            <div class="col-md-4 mb-3">
                <h6 class="fw-bold">Contact</h6>
                <a href="#" class="footer-link d-block mb-1">Hotline: 1800 xxxx</a>
                <a href="#" class="footer-link d-block mb-1">Email: support@shophub.vn</a>
            </div>
        </div>

        <div class="text-center text-secondary mt-2 small">
            © 2025 ShopHub. All rights reserved.
        </div>
    </div>
</footer>

<script>
    // ====== ADDRESS API (provinces.open-api.vn) ======
    const API_BASE = "https://provinces.open-api.vn/api";
    const provinceSelect = document.getElementById("provinceSelect");
    const districtSelect = document.getElementById("districtSelect");
    const wardSelect = document.getElementById("wardSelect");
    const addressDetailInput = document.getElementById("addressDetail");
    const shippingAddressHidden = document.getElementById("shippingAddressHidden");
    const addressFormSection = document.getElementById("addressFormSection");
    const selectedAddressDisplay = document.getElementById("selectedAddressDisplay");
    const selectedAddressText = document.getElementById("selectedAddressText");

    function resetSelect(selectEl, placeholder, disabled) {
        if (!selectEl) return;
        selectEl.innerHTML = "";
        const opt = document.createElement("option");
        opt.value = "";
        opt.textContent = placeholder;
        selectEl.appendChild(opt);
        selectEl.disabled = !!disabled;
    }

    async function fetchJSON(url) {
        const res = await fetch(url);
        if (!res.ok) throw new Error("Fetch failed: " + res.status);
        return await res.json();
    }

    async function loadProvinces() {
        if (!provinceSelect) return;
        resetSelect(provinceSelect, "-- Select Province/City --", false);
        resetSelect(districtSelect, "-- Select District --", true);
        resetSelect(wardSelect, "-- Select Ward/Commune --", true);
        const provinces = await fetchJSON(API_BASE + "/?depth=1");
        provinces.forEach(p => {
            const opt = document.createElement("option");
            opt.value = p.code;
            opt.textContent = p.name;
            opt.dataset.name = p.name;
            provinceSelect.appendChild(opt);
        });
    }

    async function loadDistricts(provinceCode) {
        resetSelect(districtSelect, "-- Select District --", false);
        resetSelect(wardSelect, "-- Select Ward/Commune --", true);
        const province = await fetchJSON(API_BASE + "/p/" + encodeURIComponent(provinceCode) + "?depth=2");
        const districts = province.districts || [];
        districts.forEach(d => {
            const opt = document.createElement("option");
            opt.value = d.code;
            opt.textContent = d.name;
            opt.dataset.name = d.name;
            districtSelect.appendChild(opt);
        });
    }

    async function loadWards(districtCode) {
        resetSelect(wardSelect, "-- Select Ward/Commune --", false);
        const district = await fetchJSON(API_BASE + "/d/" + encodeURIComponent(districtCode) + "?depth=2");
        const wards = district.wards || [];
        wards.forEach(w => {
            const opt = document.createElement("option");
            opt.value = w.code;
            opt.textContent = w.name;
            opt.dataset.name = w.name;
            wardSelect.appendChild(opt);
        });
    }

    // Merge into one string before submit, put into shippingAddressHidden
    function buildShippingAddressBeforeSubmit() {
        const addressSelect = document.getElementById('addressSelect');
        const addressDetail = (addressDetailInput?.value || "").trim();

        // If user picked a saved address
        if (addressSelect && addressSelect.value && addressSelect.value !== 'new' && addressSelect.value !== '') {
            const selectedOption = addressSelect.options[addressSelect.selectedIndex];
            const address = selectedOption.getAttribute('data-address');
            if (address) {
                shippingAddressHidden.value = address;
                return true;
            }
        }

        // Otherwise use province/district/ward + addressDetail
        const pOpt = provinceSelect?.options[provinceSelect.selectedIndex];
        const dOpt = districtSelect?.options[districtSelect.selectedIndex];
        const wOpt = wardSelect?.options[wardSelect.selectedIndex];

        const provinceName = pOpt ? (pOpt.dataset.name || pOpt.text) : "";
        const districtName = dOpt ? (dOpt.dataset.name || dOpt.text) : "";
        const wardName = wOpt ? (wOpt.dataset.name || wOpt.text) : "";

        if (!addressDetail) {
            alert("Please enter house number and street name.");
            return false;
        }

        const parts = [addressDetail];
        if (wardName && !wardName.includes("-- Select")) parts.push(wardName);
        if (districtName && !districtName.includes("-- Select")) parts.push(districtName);
        if (provinceName && !provinceName.includes("-- Select")) parts.push(provinceName);

        shippingAddressHidden.value = parts.join(", ");
        return true;
    }

    // ====== Handle address selection ======
    function setAddressFormEnabled(enabled) {
        if (!addressFormSection) return;
        addressFormSection.style.display = enabled ? "block" : "none";
        const controls = addressFormSection.querySelectorAll("select, input");
        controls.forEach(el => { el.disabled = !enabled; });

        if (!selectedAddressDisplay) return;
        if (enabled) selectedAddressDisplay.classList.add("d-none");
        else selectedAddressDisplay.classList.remove("d-none");
    }

    function handleAddressSelect() {
        const addressSelect = document.getElementById('addressSelect');
        if (!addressSelect) return;
        const selectedOption = addressSelect.options[addressSelect.selectedIndex];
        const selectedValue = selectedOption.value;

        if (selectedValue === 'new' || selectedValue === '') {
            document.getElementById('receiverName').value = '';
            document.getElementById('receiverPhone').value = '';
            if (addressDetailInput) addressDetailInput.value = '';
            setAddressFormEnabled(true);
            return;
        }

        const name = selectedOption.getAttribute('data-name');
        const phone = selectedOption.getAttribute('data-phone');
        const address = selectedOption.getAttribute('data-address');

        if (name) document.getElementById('receiverName').value = name;
        if (phone) document.getElementById('receiverPhone').value = phone;

        // Optionally prefill addressDetail with first chunk of the saved address
        if (address && addressDetailInput) {
            const parts = address.split(',');
            if (parts.length > 0) addressDetailInput.value = parts[0].trim();
        }

        if (selectedAddressText) selectedAddressText.textContent = address || '';
        setAddressFormEnabled(false);
    }

    // Bind onchange if dropdown exists
    (function bindAddressSelect() {
        const addressSelect = document.getElementById('addressSelect');
        if (addressSelect) addressSelect.addEventListener('change', handleAddressSelect);
    })();

    // Province/District change handlers
    if (provinceSelect) {
        provinceSelect.addEventListener("change", async function () {
            const code = this.value;
            if (!code) {
                resetSelect(districtSelect, "-- Select District --", true);
                resetSelect(wardSelect, "-- Select Ward/Commune --", true);
                return;
            }
            try { await loadDistricts(code); }
            catch (e) {
                resetSelect(districtSelect, "-- Unable to load districts --", true);
                resetSelect(wardSelect, "-- Select Ward/Commune --", true);
            }
        });
    }

    if (districtSelect) {
        districtSelect.addEventListener("change", async function () {
            const code = this.value;
            if (!code) {
                resetSelect(wardSelect, "-- Select Ward/Commune --", true);
                return;
            }
            try { await loadWards(code); }
            catch (e) {
                resetSelect(wardSelect, "-- Unable to load wards --", true);
            }
        });
    }

    // Load provinces on page load
    window.addEventListener('DOMContentLoaded', function() {
        loadProvinces().catch(err => console.error("Failed to load provinces:", err));

        const addressSelect = document.getElementById('addressSelect');
        // If addresses exist: prefer "(Default)"
        if (addressSelect) {
            const options = addressSelect.options;
            for (let i = 0; i < options.length; i++) {
                if (options[i].text.includes('(Default)')) {
                    addressSelect.selectedIndex = i;
                    handleAddressSelect();
                    return;
                }
            }
            // Otherwise just sync UI for current selection
            handleAddressSelect();
        }
    });
</script>

<!-- Auto-hide alerts after a few seconds -->
<!-- <script>
    document.addEventListener('DOMContentLoaded', function() {
        // Auto-hide error alerts after 7 seconds (longer for errors)
        const errorAlerts = document.querySelectorAll('.alert.alert-danger');
        errorAlerts.forEach(function(alert) {
            setTimeout(function() {
                alert.style.transition = 'opacity 0.5s ease-out';
                alert.style.opacity = '0';
                setTimeout(function() {
                    alert.style.display = 'none';
                }, 500);
            }, 7000); // Hide after 7 seconds
        });

        // Auto-hide success alerts after 5 seconds
        const successAlerts = document.querySelectorAll('.alert.alert-success');
        successAlerts.forEach(function(alert) {
            setTimeout(function() {
                alert.style.transition = 'opacity 0.5s ease-out';
                alert.style.opacity = '0';
                setTimeout(function() {
                    alert.style.display = 'none';
                }, 500);
            }, 5000); // Hide after 5 seconds
        });
    });
</script> -->

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
