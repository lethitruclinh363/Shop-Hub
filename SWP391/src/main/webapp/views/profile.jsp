<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="cartCount" value="${sessionScope.cartCount != null ? sessionScope.cartCount : 0}" />
<!doctype html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <title>My Profile - ShopHub</title>
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet"/>
        <!-- Font Awesome -->
        <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.2/css/all.min.css" integrity="sha512-SnH5WK+bZxgPHs44uWIX+LLJAJ9/2PkPKZ5QiAj6Ta86w+fsb2TkcmfRyVX3pBnMFcV7oQPJkl9QevSCWr3W6A==" crossorigin="anonymous" referrerpolicy="no-referrer" />
        <!-- Bootstrap Icons -->
        <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
        <style>
            .brand-logo {
                font-size: 1.8rem;
                font-weight: 900;
                letter-spacing: -0.5px;
                color: #fff;
                text-shadow: 0px 2px 4px rgba(0,0,0,0.3);
                display: flex;
                align-items: center;
            }
            .footer-link {
                color: #9ca3af;
                text-decoration: none;
                font-size: 0.9rem;
            }
            .footer-link:hover {
                color: #e5e7eb;
            }
            body {
                background: #f8f9fa;
            }
            .card {
                border: none;
                box-shadow: 0 4px 6px -1px rgba(0,0,0,0.1);
                border-radius: 12px;
            }
            .form-control {
                border-radius: 8px;
            }
            .btn-primary {
                background: #667eea;
                border-color: #667eea;
            }
            .btn-primary:hover {
                background: #5a67d8;
                border-color: #5a67d8;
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

        <!-- Navbar (synced with customer pages) -->
        <nav class="navbar navbar-expand-lg navbar-dark bg-primary mb-4">
            <div class="container">
                <a class="navbar-brand brand-logo" href="${ctx}/home">ShopHub</a>
                <div class="d-flex gap-2 align-items-center">
                    <c:choose>
                        <c:when test="${not empty sessionScope.user}">
                            <c:if test="${sessionScope.user.role != null && sessionScope.user.role.name == 'ADMIN'}">
                                <a class="btn btn-light btn-sm d-flex align-items-center gap-1 fw-bold me-2" href="${ctx}/admin" title="Admin Dashboard" style="color: #4f46e5;">
                                    <i class="bi bi-gear-fill"></i> Admin
                                </a>
                            </c:if>
                            <%-- User Avatar Icon --%>
                            <a class="d-flex align-items-center text-decoration-none" href="${ctx}/profile" title="Account: ${sessionScope.user.fullName}">
                                <div class="user-avatar">
                                    <i class="bi bi-person-fill"></i>
                                </div>
                            </a>
                        </c:when>
                        <c:otherwise>
                            <a class="btn btn-outline-light" href="${ctx}/login">
                                <i class="bi bi-person"></i> Account
                            </a>
                        </c:otherwise>
                    </c:choose>
                    <a href="${ctx}/cart" class="btn btn-dark position-relative">
                        <i class="bi bi-cart3 me-1"></i> Cart
                        <span id="cartCountBadge-profile"
                              class="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger ${cartCount == 0 ? 'd-none' : ''}">
                            ${cartCount}
                        </span>
                    </a>
                    <a href="${ctx}/logout" class="btn btn-light btn-sm">Log out</a>
                </div>
            </div>
        </nav>

        <main class="flex-grow-1">
            <div class="container">
                <div class="row">
                    <!-- Left sidebar menu -->
                    <div class="col-md-3 mb-4">
                        <div class="card p-3">
                            <div class="d-flex align-items-center mb-3">
                                <div class="rounded-circle bg-primary text-white d-inline-flex align-items-center justify-content-center"
                                     style="width: 56px; height: 56px;">
                                    <i class="fa-solid fa-user" style="font-size: 1.8rem;"></i>
                                </div>
                                <div class="ms-3">
                                    <div class="fw-bold">
                                        <c:out value="${sessionScope.user.fullName}"/>
                                    </div>
                                    <small class="text-muted">
                                        <c:out value="${sessionScope.user.email}"/>
                                    </small>
                                </div>
                            </div>

                            <div class="list-group list-group-flush small">
                                <a href="#profile-section" class="list-group-item list-group-item-action active">
                                    <i class="bi bi-person-vcard me-2"></i> Personal Information
                                </a>
                                <a href="#addresses-section" class="list-group-item list-group-item-action">
                                    <i class="bi bi-geo-alt me-2"></i> Shipping Addresses
                                </a>
                                <a href="#orders-section" class="list-group-item list-group-item-action">
                                    <i class="bi bi-bag-check me-2"></i> My Orders
                                </a>
                                <a href="#security-section" class="list-group-item list-group-item-action">
                                    <i class="bi bi-shield-lock me-2"></i> Account Security
                                </a>
                            </div>

                        </div>
                    </div>

                    <!-- Main content on the right -->
                    <div class="col-md-9">
                        <h2 class="mb-3 fw-bold">My Account</h2>
                        <div class="mb-3">
                            <a href="${pageContext.request.contextPath}/home" class="btn btn-outline-secondary btn-sm">
                                <i class="bi bi-arrow-left"></i> Back to Home
                            </a>
                        </div>


                        <c:if test="${not empty sessionScope.successMessage}">
                            <div class="alert alert-success alert-dismissible fade show" role="alert">
                                ${sessionScope.successMessage}
                                <c:remove var="successMessage" scope="session"/>
                                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                            </div>
                        </c:if>
                        <c:if test="${not empty sessionScope.errorMessage}">
                            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                                ${sessionScope.errorMessage}
                                <c:remove var="errorMessage" scope="session"/>
                                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                            </div>
                        </c:if>

                        <!-- Personal Information -->
                        <div id="profile-section" class="card p-4 mb-4">
                            <h5 class="mb-3"><i class="bi bi-person-vcard me-2"></i>Personal Information</h5>
                            <form action="${pageContext.request.contextPath}/profile/update" method="post" id="profileUpdateForm" novalidate>
                                <div class="mb-3">
                                    <label class="form-label">Full Name</label>
                                    <input type="text" class="form-control" name="fullName" id="fullNameInput"
                                           value="${sessionScope.user.fullName}" required>
                                    <div class="invalid-feedback" id="fullNameError">
                                        Full name is invalid.
                                    </div>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label">Phone Number</label>
                                    <input type="text" class="form-control" name="phone" id="phoneInput"
                                           value="${sessionScope.user.phone}" required>
                                    <div class="invalid-feedback" id="phoneError">
                                        Phone number is invalid.
                                    </div>
                                </div>
                                <div class="text-end">
                                    <button type="submit" class="btn btn-primary">Save Changes</button>
                                </div>
                            </form>
                        </div>


                        <script>
                            document.getElementById('profileUpdateForm').addEventListener('submit', function (e) {
                                const fullNameInput = document.getElementById('fullNameInput');
                                const phoneInput = document.getElementById('phoneInput');
                                const fullName = fullNameInput.value.trim();
                                const phone = phoneInput.value.trim();
                                let isValid = true;

                                // Reset validation state
                                fullNameInput.classList.remove('is-invalid');
                                phoneInput.classList.remove('is-invalid');

                                // Validate Full Name
                                // Allow unicode letters, spaces, dots, apostrophes, hyphens
                                try {
                                    const nameRegex = /^[\p{L} .'-]+$/u;
                                    if (!fullName) {
                                        fullNameInput.classList.add('is-invalid');
                                        document.getElementById('fullNameError').textContent = 'Full name cannot be empty.';
                                        isValid = false;
                                    } else if (fullName.length > 50) {
                                        fullNameInput.classList.add('is-invalid');
                                        document.getElementById('fullNameError').textContent = 'Full name must not exceed 50 characters.';
                                        isValid = false;
                                    } else if (!nameRegex.test(fullName)) {
                                        fullNameInput.classList.add('is-invalid');
                                        document.getElementById('fullNameError').textContent = 'Full name cannot contain numbers or special characters.';
                                        isValid = false;
                                    }
                                } catch (error) {
                                    // Fallback for browsers not supporting unicode property escapes
                                    if (!fullName) {
                                        fullNameInput.classList.add('is-invalid');
                                        isValid = false;
                                    }
                                }

                                // Validate Phone
                                const phoneRegex = /^0[0-9]{9}$/;
                                if (!phone) {
                                    phoneInput.classList.add('is-invalid');
                                    document.getElementById('phoneError').textContent = 'Phone number cannot be empty.';
                                    isValid = false;
                                } else if (!phoneRegex.test(phone)) {
                                    phoneInput.classList.add('is-invalid');
                                    document.getElementById('phoneError').textContent = 'Phone number must be 10 digits and start with 0.';
                                    isValid = false;
                                }

                                if (!isValid) {
                                    e.preventDefault();
                                }
                            });
                        </script>


                        <!-- Shipping Addresses -->
                        <div id="addresses-section" class="card p-4 mb-4">
                            <h5 class="mb-3"><i class="bi bi-geo-alt me-2"></i>Shipping Addresses</h5>

                            <!-- Address List -->
                            <c:if test="${not empty addresses}">
                                <div class="mb-4">
                                    <c:forEach var="addr" items="${addresses}">
                                        <div class="border rounded-3 p-3 mb-3 bg-white">
                                            <div class="d-flex justify-content-between align-items-start">
                                                <div class="flex-grow-1">
                                                    <div class="d-flex align-items-center mb-2">
                                                        <strong><c:out value="${addr.receiverName}"/></strong>
                                                        <c:if test="${addr.isDefault}">
                                                            <span class="badge bg-primary ms-2">Default</span>
                                                        </c:if>
                                                    </div>
                                                    <div class="text-muted mb-1">
                                                        <i class="bi bi-telephone me-1"></i><c:out value="${addr.receiverPhone}"/>
                                                    </div>
                                                    <div class="text-muted">
                                                        <i class="bi bi-geo-alt me-1"></i><c:out value="${addr.addressDetails}"/>
                                                    </div>
                                                </div>
                                                <div class="d-flex gap-2">
                                                    <c:if test="${not addr.isDefault}">
                                                        <form method="post" action="${pageContext.request.contextPath}/profile/addresses/default" style="display: inline;">
                                                            <input type="hidden" name="addressId" value="${addr.id}">
                                                            <button type="submit" class="btn btn-sm btn-outline-primary">Set as Default</button>
                                                        </form>
                                                        <form method="post" action="${pageContext.request.contextPath}/profile/addresses/delete" style="display: inline;"
                                                              onsubmit="return confirm('Are you sure you want to delete this address?');">
                                                            <input type="hidden" name="addressId" value="${addr.id}">
                                                            <button type="submit" class="btn btn-sm btn-outline-danger">
                                                                <i class="bi bi-trash me-1"></i>Delete
                                                            </button>
                                                        </form>
                                                    </c:if>
                                                </div>
                                            </div>
                                        </div>
                                    </c:forEach>

                                </div>

                                <!-- Pagination for addresses -->
                                <c:if test="${totalAddressPages > 1}">
                                    <nav aria-label="Address pagination">
                                        <ul class="pagination justify-content-center mb-0">
                                            <li class="page-item ${addressPage == 1 ? 'disabled' : ''}">
                                                <c:url var="prevUrl" value="${request.contextPath}/profile">
                                                    <c:param name="addressPage" value="${addressPage - 1}"/>
                                                    <c:if test="${not empty param.status}">
                                                        <c:param name="status" value="${param.status}"/>
                                                    </c:if>
                                                    <c:if test="${not empty param.orderPage}">
                                                        <c:param name="orderPage" value="${param.orderPage}"/>
                                                    </c:if>
                                                </c:url>
                                                <a class="page-link" href="${prevUrl}#addresses-section">Previous</a>
                                            </li>
                                            <c:forEach var="i" begin="1" end="${totalAddressPages}">
                                                <li class="page-item ${addressPage == i ? 'active' : ''}">
                                                    <c:url var="pageUrl" value="${request.contextPath}/profile">
                                                        <c:param name="addressPage" value="${i}"/>
                                                        <c:if test="${not empty param.status}">
                                                            <c:param name="status" value="${param.status}"/>
                                                        </c:if>
                                                        <c:if test="${not empty param.orderPage}">
                                                            <c:param name="orderPage" value="${param.orderPage}"/>
                                                        </c:if>
                                                    </c:url>
                                                    <a class="page-link" href="${pageUrl}#addresses-section">${i}</a>
                                                </li>
                                            </c:forEach>
                                            <li class="page-item ${addressPage == totalAddressPages ? 'disabled' : ''}">
                                                <c:url var="nextUrl" value="${request.contextPath}/profile">
                                                    <c:param name="addressPage" value="${addressPage + 1}"/>
                                                    <c:if test="${not empty param.status}">
                                                        <c:param name="status" value="${param.status}"/>
                                                    </c:if>
                                                    <c:if test="${not empty param.orderPage}">
                                                        <c:param name="orderPage" value="${param.orderPage}"/>
                                                    </c:if>
                                                </c:url>
                                                <a class="page-link" href="${nextUrl}#addresses-section">Next</a>
                                            </li>
                                        </ul>
                                    </nav>
                                    <div class="text-center text-muted small mt-2">
                                        Page ${addressPage} / ${totalAddressPages} (Total: ${totalAddresses} addresses)
                                    </div>
                                </c:if>
                            </c:if>

                            <c:if test="${empty addresses}">
                                <p class="text-muted mb-4">You don't have any saved addresses yet. Please add a new one.</p>
                            </c:if>

                            <!-- Button to open add address modal -->
                            <div class="text-end">
                                <button type="button" class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#addAddressModal">
                                    <i class="bi bi-plus-circle me-1"></i>Add New Address
                                </button>
                            </div>
                        </div>

                        <!-- User orders list (integrated from my-orders.jsp) -->
                        <div id="orders-section" class="card p-4 mb-4">
                            <h5 class="mb-3"><i class="bi bi-bag-check me-2"></i>My Orders</h5>

                            <!-- Status filter -->
                            <div class="mb-3">
                                <form method="get" action="${pageContext.request.contextPath}/profile" class="row g-2 align-items-center">
                                    <div class="col-sm-6 col-md-4">
                                        <select name="status" class="form-select form-select-sm">
                                            <option value="">All statuses</option>
                                            <option value="1" ${param.status == '1' ? 'selected' : ''}>New</option>
                                            <option value="2" ${param.status == '2' ? 'selected' : ''}>Processing</option>
                                            <option value="3" ${param.status == '3' ? 'selected' : ''}>Shipping</option>
                                            <option value="4" ${param.status == '4' ? 'selected' : ''}>Delivered</option>
                                            <option value="5" ${param.status == '5' ? 'selected' : ''}>Completed</option>
                                            <option value="0" ${param.status == '0' ? 'selected' : ''}>Cancelled</option>
                                        </select>
                                    </div>
                                    <div class="col-auto">
                                        <button type="submit" class="btn btn-primary btn-sm">Filter</button>
                                    </div>
                                    <div class="col-auto">
                                        <a href="${pageContext.request.contextPath}/profile" class="btn btn-outline-secondary btn-sm">Reset</a>
                                    </div>
                                </form>
                            </div>

                            <!-- Orders list -->
                            <c:if test="${empty orders}">
                                <p class="text-muted mb-0">You don't have any orders yet.</p>
                            </c:if>

                            <c:forEach var="order" items="${orders}">
                                <div class="border rounded-3 p-3 mb-3 bg-white">
                                    <div class="d-flex justify-content-between align-items-start mb-2">
                                        <div>
                                            <div class="fw-semibold">Order code: <c:out value="${order.orderCode}"/></div>
                                            <small class="text-muted">Created at: <c:out value="${order.createdAt}"/></small>
                                        </div>
                                        <div class="text-end">
                                            <div class="mb-1">
                                                <c:choose>
                                                    <c:when test="${order.status == 1}"><span class="badge bg-primary-subtle text-primary">New</span></c:when>
                                                    <c:when test="${order.status == 2}"><span class="badge bg-warning-subtle text-warning">Processing</span></c:when>
                                                    <c:when test="${order.status == 3}"><span class="badge bg-info-subtle text-info">Shipping</span></c:when>
                                                    <c:when test="${order.status == 4}"><span class="badge bg-success-subtle text-success">Delivered</span></c:when>
                                                    <c:when test="${order.status == 5}"><span class="badge bg-success-subtle text-success">Completed</span></c:when>
                                                    <c:otherwise><span class="badge bg-danger-subtle text-danger">Cancelled</span></c:otherwise>
                                                </c:choose>
                                            </div>
                                            <div>
                                                <c:choose>
                                                    <c:when test="${order.paymentStatus == 'PAID'}"><span class="badge bg-success-subtle text-success">Paid</span></c:when>
                                                    <c:otherwise><span class="badge bg-danger-subtle text-danger">Unpaid</span></c:otherwise>
                                                </c:choose>
                                            </div>
                                        </div>
                                    </div>
                                    <div class="row mb-2">
                                        <div class="col-md-6">
                                            <small class="text-muted">Receiver:</small>
                                            <div><c:out value="${order.receiverName}"/></div>
                                        </div>
                                        <div class="col-md-6">
                                            <small class="text-muted">Shipping address:</small>
                                            <div><c:out value="${order.shippingAddress}"/></div>
                                        </div>
                                    </div>
                                    <div class="d-flex justify-content-between align-items-center">
                                        <div>
                                            <small class="text-muted">Total:</small>
                                            <div class="fw-bold text-primary">
                                                <c:out value="${order.finalAmount != null ? order.finalAmount : order.totalAmount}"/>đ
                                            </div>
                                        </div>
                                        <button type="button"
                                                class="btn btn-sm btn-outline-primary"
                                                data-order-url="${pageContext.request.contextPath}/my-orders/view?id=${order.id}"
                                                onclick="openOrderDetailModal(this)">
                                            View details
                                        </button>
                                    </div>
                                </div>
                            </c:forEach>

                            <!-- Pagination for orders -->
                            <c:if test="${totalOrderPages > 1}">
                                <nav aria-label="Order pagination" class="mt-3">
                                    <ul class="pagination justify-content-center mb-0">
                                        <li class="page-item ${orderPage == 1 ? 'disabled' : ''}">
                                            <c:url var="prevUrl" value="${request.contextPath}/profile">
                                                <c:param name="status" value="${param.status}"/>
                                                <c:param name="orderPage" value="${orderPage - 1}"/>
                                                <c:if test="${not empty param.addressPage}">
                                                    <c:param name="addressPage" value="${param.addressPage}"/>
                                                </c:if>
                                            </c:url>
                                            <a class="page-link" href="${prevUrl}#orders-section">Previous</a>
                                        </li>
                                        <c:forEach var="i" begin="1" end="${totalOrderPages}">
                                            <li class="page-item ${orderPage == i ? 'active' : ''}">
                                                <c:url var="pageUrl" value="${request.contextPath}/profile">
                                                    <c:param name="status" value="${param.status}"/>
                                                    <c:param name="orderPage" value="${i}"/>
                                                    <c:if test="${not empty param.addressPage}">
                                                        <c:param name="addressPage" value="${param.addressPage}"/>
                                                    </c:if>
                                                </c:url>
                                                <a class="page-link" href="${pageUrl}#orders-section">${i}</a>
                                            </li>
                                        </c:forEach>
                                        <li class="page-item ${orderPage == totalOrderPages ? 'disabled' : ''}">
                                            <c:url var="nextUrl" value="${request.contextPath}/profile">
                                                <c:param name="status" value="${param.status}"/>
                                                <c:param name="orderPage" value="${orderPage + 1}"/>
                                                <c:if test="${not empty param.addressPage}">
                                                    <c:param name="addressPage" value="${param.addressPage}"/>
                                                </c:if>
                                            </c:url>
                                            <a class="page-link" href="${nextUrl}#orders-section">Next</a>
                                        </li>
                                    </ul>
                                </nav>
                                <div class="text-center text-muted small mt-2">
                                    Page ${orderPage} / ${totalOrderPages} (Total: ${totalOrders} orders)
                                </div>
                            </c:if>
                        </div>

                        <!-- Account security -->
                        <div id="security-section" class="card p-4 mb-4">
                            <h5 class="mb-3"><i class="bi bi-shield-lock me-2"></i>Security Settings</h5>

                            <!-- Current email + change email -->
                            <div class="mb-4">
                                <label class="form-label fw-bold">Current Email</label>
                                <div class="input-group mb-2">
                                    <input type="text" class="form-control" value="${sessionScope.user.email}" disabled readonly>
                                </div>

                                <form action="${pageContext.request.contextPath}/profile/change-email" method="post" class="mt-2">
                                    <label class="form-label">Change Email (OTP verification required)</label>
                                    <div class="input-group">
                                        <input type="email" class="form-control" name="newEmail" placeholder="Enter new email" required>
                                        <button class="btn btn-outline-primary" type="submit">Send OTP & Update</button>
                                    </div>
                                </form>
                            </div>

                            <hr>

                            <!-- Change Password -->
                            <div class="mb-4">
                                <label class="form-label fw-bold">Change Password</label>
                                <form action="${pageContext.request.contextPath}/profile/change-password" method="post">
                                    <div class="mb-2">
                                        <label for="currentPassword" class="form-label small">Current Password</label>
                                        <input type="password" class="form-control" id="currentPassword" name="currentPassword" required>
                                    </div>
                                    <div class="mb-2">
                                        <label for="newPassword" class="form-label small">New Password (minimum 6 characters)</label>
                                        <input type="password" class="form-control" id="newPassword" name="newPassword" required minlength="6">
                                    </div>
                                    <div class="mb-3">
                                        <label for="confirmPassword" class="form-label small">Confirm New Password</label>
                                        <input type="password" class="form-control" id="confirmPassword" name="confirmPassword" required>
                                    </div>
                                    <button type="submit" class="btn btn-outline-danger">Change Password</button>
                                </form>
                            </div>
                        </div>

                    </div>
                </div>
            </div>
        </main>

        <!-- Modal for order details (embedded order-detail.jsp) -->
        <div class="modal fade" id="orderDetailModal" tabindex="-1" aria-hidden="true">
            <div class="modal-dialog modal-xl modal-dialog-centered">
                <div class="modal-content">
                    <div class="modal-header">
                        <h5 class="modal-title">Order Details</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <div class="modal-body p-0" style="overflow-y: auto; max-height: 75vh;">
                        <iframe id="orderDetailFrame"
                                src=""
                                style="border:0;width:100%;min-height:400px;display:block;"></iframe>
                    </div>
                </div>
            </div>
        </div>

        <!-- Modal to add a new address -->
        <div class="modal fade" id="addAddressModal" tabindex="-1" aria-labelledby="addAddressModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content">
                    <div class="modal-header">
                        <h5 class="modal-title" id="addAddressModalLabel">
                            <i class="bi bi-geo-alt me-2"></i>Add New Address
                        </h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>

                    <form method="post"
                          action="${pageContext.request.contextPath}/profile/addresses/add"
                          id="addAddressForm"
                          onsubmit="return buildAddressLineBeforeSubmit();">
                        <div class="modal-body">
                            <div class="mb-3">
                                <label class="form-label">Receiver Full Name <span class="text-danger">*</span></label>
                                <input type="text" class="form-control" name="receiverName" required
                                       placeholder="Enter receiver full name" id="modalReceiverName">
                            </div>

                            <div class="mb-3">
                                <label class="form-label">Phone Number <span class="text-danger">*</span></label>
                                <input type="tel" class="form-control" name="phone" required
                                       placeholder="Enter phone number" id="modalPhone">
                            </div>

                            <!-- Select Province/City - District - Ward -->
                            <div class="row g-2">
                                <div class="col-12 col-md-4 mb-2">
                                    <label class="form-label">Province/City <span class="text-danger">*</span></label>
                                    <select class="form-select" id="provinceSelect" required>
                                        <option value="">-- Select Province/City --</option>
                                    </select>
                                </div>

                                <div class="col-12 col-md-4 mb-2">
                                    <label class="form-label">District <span class="text-danger">*</span></label>
                                    <select class="form-select" id="districtSelect" required disabled>
                                        <option value="">-- Select District --</option>
                                    </select>
                                </div>

                                <div class="col-12 col-md-4 mb-2">
                                    <label class="form-label">Ward/Commune <span class="text-danger">*</span></label>
                                    <select class="form-select" id="wardSelect" required disabled>
                                        <option value="">-- Select Ward/Commune --</option>
                                    </select>
                                </div>
                            </div>

                            <div class="mb-3 mt-2">
                                <label class="form-label">Street Address / Notes <span class="text-danger">*</span></label>
                                <input type="text" class="form-control" id="streetInput" required
                                       placeholder="e.g., No. 12, Alley 34 Tran Duy Hung">
                            </div>

                            <!-- This is the field submitted to the controller (combined into a single string) -->
                            <input type="hidden" name="addressLine" id="modalAddressLine"/>

                            <!-- (Optional) if you want to store codes later -->
                            <input type="hidden" name="provinceCode" id="provinceCodeHidden"/>
                            <input type="hidden" name="districtCode" id="districtCodeHidden"/>
                            <input type="hidden" name="wardCode" id="wardCodeHidden"/>
                        </div>

                        <div class="modal-footer">
                            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                            <button type="submit" class="btn btn-primary">Add Address</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <!-- ========== FOOTER ========== -->
        <footer class="bg-dark text-light mt-4 pt-4 pb-3">
            <div class="container">
                <div class="row small">
                    <div class="col-md-4 mb-3">
                        <h6 class="fw-bold">About ShopHub</h6>
                        <a href="#" class="footer-link d-block mb-1">About Us</a>
                        <a href="#" class="footer-link d-block mb-1">Careers</a>
                        <a href="#" class="footer-link d-block mb-1">Promotions</a>
                    </div>
                    <div class="col-md-4 mb-3">
                        <h6 class="fw-bold">Customer Support</h6>
                        <a href="#" class="footer-link d-block mb-1">Shopping Guide</a>
                        <a href="#" class="footer-link d-block mb-1">Warranty Policy</a>
                        <a href="#" class="footer-link d-block mb-1">Return & Refund Policy</a>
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

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
        <script>
                              function openOrderDetailModal(button) {
                                  var url = button.getAttribute('data-order-url');
                                  var frame = document.getElementById('orderDetailFrame');
                                  frame.src = url;

                                  frame.onload = function () {
                                      try {
                                          var doc = frame.contentDocument || frame.contentWindow.document;
                                          if (doc && doc.body) {
                                              // Wait a bit for content to fully render
                                              setTimeout(function () {
                                                  var height = Math.max(
                                                          doc.body.scrollHeight,
                                                          doc.body.offsetHeight,
                                                          doc.documentElement.clientHeight,
                                                          doc.documentElement.scrollHeight,
                                                          doc.documentElement.offsetHeight
                                                          );
                                                  frame.style.height = height + 'px';
                                              }, 100);
                                          }
                                      } catch (e) {
                                          console.error('Error adjusting iframe height:', e);
                                      }
                                  };

                                  var modalEl = document.getElementById('orderDetailModal');
                                  var modal = new bootstrap.Modal(modalEl);
                                  modal.show();
                              }

                              // ====== ADDRESS API (provinces.open-api.vn) ======
                              const API_BASE = "https://provinces.open-api.vn/api";

                              // Get elements - make sure they exist in the modal
                              function getAddressElements() {
                                  return {
                                      provinceSelect: document.getElementById("provinceSelect"),
                                      districtSelect: document.getElementById("districtSelect"),
                                      wardSelect: document.getElementById("wardSelect"),
                                      streetInput: document.getElementById("streetInput"),
                                      provinceCodeHidden: document.getElementById("provinceCodeHidden"),
                                      districtCodeHidden: document.getElementById("districtCodeHidden"),
                                      wardCodeHidden: document.getElementById("wardCodeHidden")
                                  };
                              }

                              async function fetchJSON(url) {
                                  const res = await fetch(url);
                                  if (!res.ok)
                                      throw new Error("Fetch failed: " + res.status);
                                  return await res.json();
                              }

                              function resetSelect(selectEl, placeholder, disabled) {
                                  selectEl.innerHTML = "";
                                  const opt = document.createElement("option");
                                  opt.value = "";
                                  opt.textContent = placeholder;
                                  selectEl.appendChild(opt);
                                  selectEl.disabled = !!disabled;
                              }

                              async function loadProvinces() {
                                  const elements = getAddressElements();
                                  if (!elements.provinceSelect) {
                                      console.error("provinceSelect not found");
                                      return;
                                  }

                                  resetSelect(elements.provinceSelect, "-- Select Province/City --", false);
                                  if (elements.districtSelect) {
                                      resetSelect(elements.districtSelect, "-- Select District --", true);
                                  }
                                  if (elements.wardSelect) {
                                      resetSelect(elements.wardSelect, "-- Select Ward/Commune --", true);
                                  }

                                  // Use the same API endpoint as checkout to ensure consistency
                                  const provinces = await fetchJSON(API_BASE + "/?depth=1");
                                  provinces.forEach(p => {
                                      const opt = document.createElement("option");
                                      opt.value = p.code;
                                      opt.textContent = p.name;
                                      opt.dataset.name = p.name;
                                      elements.provinceSelect.appendChild(opt);
                                  });
                              }

                              async function loadDistricts(provinceCode) {
                                  const elements = getAddressElements();
                                  if (!elements.districtSelect) {
                                      console.error("districtSelect not found");
                                      return;
                                  }

                                  resetSelect(elements.districtSelect, "-- Select District --", false);
                                  if (elements.wardSelect) {
                                      resetSelect(elements.wardSelect, "-- Select Ward/Commune --", true);
                                  }

                                  // Use the same API endpoint as checkout
                                  const province = await fetchJSON(API_BASE + "/p/" + encodeURIComponent(provinceCode) + "?depth=2");
                                  const districts = province.districts || [];

                                  districts.forEach(d => {
                                      const opt = document.createElement("option");
                                      opt.value = d.code;
                                      opt.textContent = d.name;
                                      opt.dataset.name = d.name;
                                      elements.districtSelect.appendChild(opt);
                                  });
                              }

                              async function loadWards(districtCode) {
                                  const elements = getAddressElements();
                                  if (!elements.wardSelect) {
                                      console.error("wardSelect not found");
                                      return;
                                  }

                                  resetSelect(elements.wardSelect, "-- Select Ward/Commune --", false);

                                  // Use the same API endpoint as checkout
                                  const district = await fetchJSON(API_BASE + "/d/" + encodeURIComponent(districtCode) + "?depth=2");
                                  const wards = district.wards || [];

                                  wards.forEach(w => {
                                      const opt = document.createElement("option");
                                      opt.value = w.code;
                                      opt.textContent = w.name;
                                      opt.dataset.name = w.name;
                                      elements.wardSelect.appendChild(opt);
                                  });
                              }

                              // Combine into a single addressLine string before submit
                              function buildAddressLineBeforeSubmit() {
                                  try {
                                      const elements = getAddressElements();
                                      if (!elements.provinceSelect || !elements.districtSelect || !elements.wardSelect || !elements.streetInput) {
                                          alert("Please fill in all required address fields.");
                                          return false;
                                      }

                                      const pOpt = elements.provinceSelect.options[elements.provinceSelect.selectedIndex];
                                      const dOpt = elements.districtSelect.options[elements.districtSelect.selectedIndex];
                                      const wOpt = elements.wardSelect.options[elements.wardSelect.selectedIndex];

                                      const provinceName = pOpt ? (pOpt.dataset.name || pOpt.text) : "";
                                      const districtName = dOpt ? (dOpt.dataset.name || dOpt.text) : "";
                                      const wardName = wOpt ? (wOpt.dataset.name || wOpt.text) : "";
                                      const street = (elements.streetInput.value || "").trim();

                                      if (!street) {
                                          alert("Please enter house number and street.");
                                          return false;
                                      }

                                      // Save codes (optional)
                                      if (elements.provinceCodeHidden) {
                                          elements.provinceCodeHidden.value = elements.provinceSelect.value || "";
                                      }
                                      if (elements.districtCodeHidden) {
                                          elements.districtCodeHidden.value = elements.districtSelect.value || "";
                                      }
                                      if (elements.wardCodeHidden) {
                                          elements.wardCodeHidden.value = elements.wardSelect.value || "";
                                      }

                                      // Combine: "street, ward, district, province"
                                      const parts = [street, wardName, districtName, provinceName].filter(x => x && x.trim() && !x.includes("-- Select"));
                                      const addressLineInput = document.getElementById("modalAddressLine");
                                      if (addressLineInput) {
                                          addressLineInput.value = parts.join(", ");
                                      }

                                      return true;
                                  } catch (e) {
                                      console.error("Error building address line:", e);
                                      alert("An error occurred while processing the address. Please try again.");
                                      return false;
                                  }
                              }

                              // Event change - bind when the modal is opened
                              function bindAddressSelectEvents() {
                                  const elements = getAddressElements();

                                  if (elements.provinceSelect) {
                                      // Remove existing listener if any
                                      const newProvinceSelect = elements.provinceSelect.cloneNode(true);
                                      elements.provinceSelect.parentNode.replaceChild(newProvinceSelect, elements.provinceSelect);

                                      newProvinceSelect.addEventListener("change", async function () {
                                          const code = this.value;
                                          const elements = getAddressElements();
                                          if (!code) {
                                              if (elements.districtSelect) {
                                                  resetSelect(elements.districtSelect, "-- Select District --", true);
                                              }
                                              if (elements.wardSelect) {
                                                  resetSelect(elements.wardSelect, "-- Select Ward/Commune --", true);
                                              }
                                              return;
                                          }
                                          try {
                                              await loadDistricts(code);
                                          } catch (e) {
                                              console.error("Failed to load districts:", e);
                                              if (elements.districtSelect) {
                                                  resetSelect(elements.districtSelect, "-- Unable to load Districts --", true);
                                              }
                                              if (elements.wardSelect) {
                                                  resetSelect(elements.wardSelect, "-- Select Ward/Commune --", true);
                                              }
                                          }
                                      });
                                  }

                                  if (elements.districtSelect) {
                                      // Remove existing listener if any
                                      const newDistrictSelect = elements.districtSelect.cloneNode(true);
                                      elements.districtSelect.parentNode.replaceChild(newDistrictSelect, elements.districtSelect);

                                      newDistrictSelect.addEventListener("change", async function () {
                                          const code = this.value;
                                          const elements = getAddressElements();
                                          if (!code) {
                                              if (elements.wardSelect) {
                                                  resetSelect(elements.wardSelect, "-- Select Ward/Commune --", true);
                                              }
                                              return;
                                          }
                                          try {
                                              await loadWards(code);
                                          } catch (e) {
                                              console.error("Failed to load wards:", e);
                                              if (elements.wardSelect) {
                                                  resetSelect(elements.wardSelect, "-- Unable to load Wards/Communes --", true);
                                              }
                                          }
                                      });
                                  }
                              }

                              // Reset the form when closing the add address modal + load provinces when opening
                              var addAddressModal = document.getElementById('addAddressModal');
                              if (addAddressModal) {
                                  addAddressModal.addEventListener('show.bs.modal', async function () {
                                      // Bind events when modal opens (ensure elements are rendered)
                                      bindAddressSelectEvents();

                                      try {
                                          await loadProvinces();
                                      } catch (e) {
                                          console.error("Failed to load provinces:", e);
                                          // Show error message to user
                                          const elements = getAddressElements();
                                          if (elements.provinceSelect) {
                                              resetSelect(elements.provinceSelect, "-- Unable to load Provinces/Cities --", true);
                                          }
                                      }
                                  });

                                  addAddressModal.addEventListener('hidden.bs.modal', function () {
                                      const form = document.getElementById('addAddressForm');
                                      if (form)
                                          form.reset();
                                      const elements = getAddressElements();
                                      if (elements.districtSelect) {
                                          resetSelect(elements.districtSelect, "-- Select District --", true);
                                      }
                                      if (elements.wardSelect) {
                                          resetSelect(elements.wardSelect, "-- Select Ward/Commune --", true);
                                      }
                                  });
                              }
        </script>
    </body>
</html>
