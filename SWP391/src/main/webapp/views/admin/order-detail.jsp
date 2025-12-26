<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Admin • Order Detail</title>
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
        .btn-primary{background:var(--primary);color:#fff;}
        .btn-danger{background:var(--danger);color:#fff;}
        .btn-outline{background:transparent;color:var(--ink);border:1px solid var(--line);}
        .btn-muted{background:#f3f4f6;color:var(--ink);}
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
        .badge{
            display:inline-flex;
            align-items:center;
            padding:.25rem .75rem;
            border-radius:999px;
            font-size:.8rem;
            font-weight:600;
        }
        .badge.status-new{background:#eef2ff;color:#667eea;}
        .badge.status-processing{background:#fef3c7;color:#d97706;}
        .badge.status-shipping{background:#dbeafe;color:#2563eb;}
        .badge.status-delivered{background:#d1fae5;color:#059669;}
        .badge.status-completed{background:#d1fae5;color:#059669;}
        .badge.status-cancelled{background:#fee2e2;color:#dc2626;}
        .badge.status-pending-payment{background:#fef3c7;color:#d97706;}
        .badge.payment-paid{background:#d1fae5;color:#059669;}
        .badge.payment-unpaid{background:#fee2e2;color:#dc2626;}
        .alert{padding:.75rem 1rem;border-radius:8px;margin-bottom:1rem;}
        .alert-success{background:#dcfce7;color:#065f46;border:1px solid #86efac;}
        .alert-error{background:#fee2e2;color:#991b1b;border:1px solid #fca5a5;}
        table{width:100%;border-collapse:collapse;}
        th,td{padding:.75rem;text-align:left;border-bottom:1px solid var(--line);}
        th{background:#f9fafb;font-weight:600;font-size:.85rem;text-transform:uppercase;color:var(--muted);}

        @media (max-width: 900px){
            .shell{flex-direction:column;}
            .sidebar{position:static;width:100%;min-width:0;height:auto;}
        }
    </style>
</head>
<body>
<header>
    <div class="header-wrap">
        <c:set var="currentUser" value="${sessionScope.user}" />
        <c:set var="isStaff" value="${currentUser != null && currentUser.role != null && currentUser.role.name == 'STAFF'}" />
        <div class="brand">
            <button id="sidebarToggle" type="button" class="btn btn-muted" style="padding:.35rem .6rem; border-radius:999px;">☰</button>
            <span>ShopHub <span class="brand-accent">${isStaff ? 'Staff' : 'Admin'}</span></span>
        </div>
        <div style="display:flex;align-items:center;gap:.6rem;">
            <span style="color:var(--muted);font-weight:600;">Hello, ${isStaff ? 'Staff' : 'Admin'}</span>
            <a href="${pageContext.request.contextPath}/admin/orders" class="btn btn-outline">← Back to Orders</a>
            <a href="${pageContext.request.contextPath}/" class="btn btn-outline">Go to Site</a>
            <a href="${pageContext.request.contextPath}/logout" class="btn btn-muted">Logout</a>
        </div>
    </div>
</header>

<div class="shell">
    <!-- Sidebar -->
    <jsp:include page="common/sidebar.jsp">
        <jsp:param name="activeMenu" value="orders"/>
    </jsp:include>

    <!-- Main -->
    <main class="main">
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:1rem;gap:.75rem;">
            <h1 style="font-size:1.6rem;font-weight:800;margin:0;">Order Detail</h1>
            <a href="${pageContext.request.contextPath}/admin/orders" class="btn btn-muted">← Back to Orders</a>
        </div>

        <c:if test="${not empty success}">
            <div class="alert alert-success"><c:out value="${success}"/></div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alert alert-error"><c:out value="${error}"/></div>
        </c:if>

        <c:if test="${empty order}">
            <div class="card">
                <p style="text-align:center;color:var(--muted);">Order not found</p>
            </div>
        </c:if>

        <c:if test="${not empty order}">
            <!-- Order Info -->
            <div class="card">
                <h2 style="font-size:1.2rem;font-weight:700;margin-bottom:1rem;">Order Information</h2>
                <div style="display:grid;grid-template-columns:repeat(auto-fit, minmax(250px, 1fr));gap:1rem;">
                    <div>
                        <strong style="color:var(--muted);font-size:.85rem;">Order Code:</strong>
                        <div style="font-weight:600;font-size:1.1rem;"><c:out value="${order.orderCode}"/></div>
                    </div>
                    <div>
                        <strong style="color:var(--muted);font-size:.85rem;">Status:</strong>
                        <div>
                            <c:choose>
                                <c:when test="${order.status == 1}"><span class="badge status-new">New</span></c:when>
                                <c:when test="${order.status == 2}"><span class="badge status-processing">Processing</span></c:when>
                                <c:when test="${order.status == 3}"><span class="badge status-shipping">Shipping</span></c:when>
                                <c:when test="${order.status == 4}"><span class="badge status-delivered">Delivered</span></c:when>
                                <c:when test="${order.status == 5}"><span class="badge status-completed">Completed</span></c:when>
                                <c:when test="${order.status == 6}"><span class="badge status-pending-payment">Pending Payment</span></c:when>
                                <c:otherwise><span class="badge status-cancelled">Cancelled</span></c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                    <div>
                        <strong style="color:var(--muted);font-size:.85rem;">Payment Status:</strong>
                        <div>
                            <c:choose>
                                <c:when test="${order.paymentStatus == 'PAID'}"><span class="badge payment-paid">Paid</span></c:when>
                                <c:otherwise><span class="badge payment-unpaid">Unpaid</span></c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                    <div>
                        <strong style="color:var(--muted);font-size:.85rem;">Created At:</strong>
                        <div><c:out value="${order.createdAt}"/></div>
                    </div>
                </div>
            </div>

            <!-- Customer & Shipping Info -->
            <div class="card">
                <h2 style="font-size:1.2rem;font-weight:700;margin-bottom:1rem;">Customer & Shipping Information</h2>
                <div style="display:grid;grid-template-columns:repeat(auto-fit, minmax(250px, 1fr));gap:1rem;">
                    <div>
                        <strong style="color:var(--muted);font-size:.85rem;">Customer ID:</strong>
                        <div><c:out value="${order.customerId}"/></div>
                    </div>
                    <div>
                        <strong style="color:var(--muted);font-size:.85rem;">Receiver Name:</strong>
                        <div><c:out value="${order.receiverName}"/></div>
                    </div>
                    <div>
                        <strong style="color:var(--muted);font-size:.85rem;">Receiver Phone:</strong>
                        <div><c:out value="${order.receiverPhone}"/></div>
                    </div>
                    <div>
                        <strong style="color:var(--muted);font-size:.85rem;">Shipping Address:</strong>
                        <div><c:out value="${order.shippingAddress}"/></div>
                    </div>
                    <c:if test="${not empty order.note}">
                        <div style="grid-column:1/-1;">
                            <strong style="color:var(--muted);font-size:.85rem;">Note:</strong>
                            <div><c:out value="${order.note}"/></div>
                        </div>
                    </c:if>
                </div>
            </div>

            <!-- Order Items -->
            <div class="card">
                <h2 style="font-size:1.2rem;font-weight:700;margin-bottom:1rem;">Order Items</h2>
                <c:if test="${empty items}">
                    <p style="text-align:center;color:var(--muted);">No items found</p>
                </c:if>
                <c:if test="${not empty items}">
                    <table>
                        <thead>
                        <tr>
                            <th>Product ID</th>
                            <th>Product Name</th>
                            <th>Quantity</th>
                            <th>Unit Price</th>
                            <th>Total</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="item" items="${items}">
                            <tr>
                                <td>#<c:out value="${item.productId}"/></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty productNames[item.productId]}">
                                            <c:out value="${productNames[item.productId]}"/>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="text-muted fst-italic">Unknown</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td><c:out value="${item.quantity}"/></td>
                                <td><c:out value="${item.unitPrice}"/> VND</td>
                                <td><strong><c:out value="${item.total}"/> VND</strong></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </c:if>
            </div>

            <!-- Payment Summary -->
            <div class="card">
                <h2 style="font-size:1.2rem;font-weight:700;margin-bottom:1rem;">Payment Summary</h2>
                <div style="display:flex;flex-direction:column;gap:.5rem;max-width:400px;margin-left:auto;">
                    <div style="display:flex;justify-content:space-between;">
                        <span style="color:var(--muted);">Total Amount:</span>
                        <strong><c:out value="${order.totalAmount}"/> VND</strong>
                    </div>
                    <div style="display:flex;justify-content:space-between;">
                        <span style="color:var(--muted);">Discount:</span>
                        <strong>-<c:out value="${order.discountAmount != null ? order.discountAmount : 0}"/> VND</strong>
                    </div>
                    <div style="display:flex;justify-content:space-between;">
                        <span style="color:var(--muted);">Shipping Fee:</span>
                        <strong><c:out value="${order.shippingFee != null ? order.shippingFee : 0}"/> VND</strong>
                    </div>
                    <div style="display:flex;justify-content:space-between;padding-top:.5rem;border-top:2px solid var(--line);font-size:1.1rem;">
                        <span style="font-weight:700;">Final Amount:</span>
                        <strong style="color:var(--primary);"><c:out value="${order.finalAmount != null ? order.finalAmount : order.totalAmount}"/> VND</strong>
                    </div>
                    <div style="display:flex;justify-content:space-between;margin-top:.5rem;">
                        <span style="color:var(--muted);">Payment Method:</span>
                        <strong><c:out value="${order.paymentMethod}"/></strong>
                    </div>
                </div>
                
                <!-- VNPAY Payment Link -->
                <c:if test="${order.paymentMethod == 'VNPAY' && order.paymentStatus == 'UNPAID'}">
                    <div style="margin-top:1.5rem;padding:1rem;background:#f0f9ff;border:1px solid #bae6fd;border-radius:8px;">
                        <div style="display:flex;align-items:center;justify-content:space-between;gap:1rem;flex-wrap:wrap;">
                            <div>
                                <strong style="color:#0369a1;display:block;margin-bottom:.5rem;">VNPAY Payment Required</strong>
                                <p style="color:#075985;font-size:.9rem;margin:0;">This order requires VNPAY payment. Click the button below to proceed with payment.</p>
                            </div>
                            <c:choose>
                                <c:when test="${not empty sessionScope.vnpayPaymentUrl}">
                                    <a href="${sessionScope.vnpayPaymentUrl}" target="_blank" class="btn btn-primary" style="white-space:nowrap;">
                                        💳 Pay with VNPAY
                                    </a>
                                    <c:remove var="vnpayPaymentUrl" scope="session"/>
                                </c:when>
                                <c:when test="${not empty vnpayPaymentUrl}">
                                    <a href="${vnpayPaymentUrl}" target="_blank" class="btn btn-primary" style="white-space:nowrap;">
                                        💳 Pay with VNPAY
                                    </a>
                                </c:when>
                                <c:otherwise>
                                    <button onclick="generateVnpayUrl(${order.id})" class="btn btn-primary" style="white-space:nowrap;">
                                        💳 Generate VNPAY Payment Link
                                    </button>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </c:if>
            </div>

            <!-- Actions -->
            <c:if test="${order.status != 0 && order.status != 5 && order.status != 6}">
                <div class="card">
                    <h2 style="font-size:1.2rem;font-weight:700;margin-bottom:1rem;">Actions</h2>
                    <form method="post" action="${pageContext.request.contextPath}/admin/orders" style="display:flex;gap:.5rem;flex-wrap:wrap;">
                        <input type="hidden" name="id" value="${order.id}">

                        <!-- Chuyển trạng thái (giữ nguyên dùng update-status) -->
                        <input type="hidden" name="action" value="update-status">
                        <c:if test="${order.status == 1}">
                            <c:choose>
                                <c:when test="${order.paymentMethod == 'VNPAY' && order.paymentStatus == 'UNPAID'}">
                                    <button type="button" class="btn btn-primary" disabled 
                                            title="Cannot process VNPAY order that is not paid. Please wait for payment confirmation.">
                                        Mark as Processing (Payment Required)
                                    </button>
                                </c:when>
                                <c:otherwise>
                                    <button type="submit" name="status" value="2" class="btn btn-primary">Mark as Processing</button>
                                </c:otherwise>
                            </c:choose>
                        </c:if>
                        <c:if test="${order.status == 2}">
                            <button type="submit" name="status" value="3" class="btn btn-primary">Mark as Shipping</button>
                        </c:if>
                        <c:if test="${order.status == 3}">
                            <button type="submit" name="status" value="4" class="btn btn-primary">Mark as Delivered</button>
                        </c:if>
                        <c:if test="${order.status == 4}">
                            <button type="submit" name="status" value="5" class="btn btn-primary">Mark as Completed</button>
                        </c:if>
                    </form>

                    <!-- Hủy đơn: dùng action=cancel để chạy đúng logic restore stock trong OrderController -->
                    <c:if test="${order.status == 1 || order.status == 2}">
                        <form method="post" action="${pageContext.request.contextPath}/admin/orders" style="margin-top:.75rem;">
                            <input type="hidden" name="action" value="cancel">
                            <input type="hidden" name="id" value="${order.id}">
                            <button type="submit"
                                    class="btn btn-danger"
                                    onclick="return confirm('Are you sure you want to cancel this order? This will restore stock for all items.')">
                                Cancel Order
                            </button>
                        </form>
                    </c:if>
                </div>
            </c:if>
            <c:if test="${order.status == 6}">
                <div class="card">
                    <div class="alert" style="background:#fef3c7;color:#92400e;border:1px solid #fde68a;">
                        <strong>Pending Payment:</strong> This order is waiting for VNPAY payment confirmation. The order will be automatically updated when payment is completed.
                    </div>
                </div>
            </c:if>
        </c:if>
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

    // Generate VNPAY payment URL (reload page to regenerate)
    function generateVnpayUrl(orderId) {
        if (confirm('Generate VNPAY payment URL for this order?')) {
            window.location.reload();
        }
    }

    // Auto-hide success/error alerts after 5 seconds
    document.addEventListener('DOMContentLoaded', function() {
        const successAlert = document.querySelector('.alert.alert-success');
        const errorAlert = document.querySelector('.alert.alert-error');
        
        if (successAlert) {
            setTimeout(() => {
                successAlert.style.transition = 'opacity 0.5s ease-out';
                successAlert.style.opacity = '0';
                setTimeout(() => {
                    successAlert.style.display = 'none';
                }, 500);
            }, 5000); // Hide after 5 seconds
        }
        
        if (errorAlert) {
            setTimeout(() => {
                errorAlert.style.transition = 'opacity 0.5s ease-out';
                errorAlert.style.opacity = '0';
                setTimeout(() => {
                    errorAlert.style.display = 'none';
                }, 500);
            }, 7000); // Hide error after 7 seconds (longer for errors)
        }
    });
</script>
</body>
</html>
