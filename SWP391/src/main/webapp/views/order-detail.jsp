<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<fmt:setLocale value="vi_VN"/>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Order Detail - ShopHub</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet"/>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    <style>
        body {
            background-color: #f5f5f5;
            font-family: 'Segoe UI', sans-serif;
            margin: 0;
            padding: 0;
        }
        body.in-iframe { background-color: transparent; }
        .container {
            max-width: 1000px;
            margin: 2rem auto;
            padding: 0 1rem;
        }
        body.in-iframe .container {
            margin: 0;
            padding: 1rem;
            max-width: 100%;
        }
        .card {
            border: none;
            border-radius: 12px;
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
            margin-bottom: 1.5rem;
            padding: 1.5rem;
        }
        body.in-iframe .card {
            margin-bottom: 1rem;
            padding: 1rem;
        }
        body.in-iframe h1 { display: none; }
        body.in-iframe .back-button { display: none; }

        .badge {
            padding: 0.25rem 0.75rem;
            border-radius: 999px;
            font-size: 0.8rem;
            font-weight: 600;
        }
        .badge.status-new { background: #eef2ff; color: #667eea; }
        .badge.status-processing { background: #fef3c7; color: #d97706; }
        .badge.status-shipping { background: #dbeafe; color: #2563eb; }
        .badge.status-delivered { background: #d1fae5; color: #059669; }
        .badge.status-completed { background: #d1fae5; color: #059669; }
        .badge.status-cancelled { background: #fee2e2; color: #dc2626; }
        .badge.status-pending-payment { background: #fef3c7; color: #d97706; }
        .badge.payment-paid { background: #d1fae5; color: #059669; }
        .badge.payment-unpaid { background: #fee2e2; color: #dc2626; }

        table { width: 100%; }
        th, td { padding: 0.75rem; border-bottom: 1px solid #eee; }
        th { background: #f9fafb; font-weight: 600; }

        .product-image {
            width: 60px;
            height: 60px;
            object-fit: cover;
            border-radius: 8px;
            border: 1px solid #e5e7eb;
            background: #f9fafb;
        }
        .product-info {
            display: flex;
            align-items: center;
            gap: 1rem;
        }
    </style>
</head>
<body>
<div class="container">
    <h1 class="mb-4 order-title">Order Details</h1>

    <c:if test="${not empty success}">
        <div class="alert alert-success"><c:out value="${success}"/></div>
    </c:if>
    <c:if test="${not empty error}">
<!--        <div class="alert alert-danger"><c:out value="${error}"/></div>-->
    </c:if>

    <c:if test="${empty order}">
        <div class="card">
            <p class="text-center text-muted">Order does not exist.</p>
        </div>
    </c:if>

    <c:if test="${not empty order}">
        <!-- Order Info -->
        <div class="card">
            <h5 class="mb-3"><i class="bi bi-info-circle me-2"></i>Order Information</h5>
            <div class="row">
                <div class="col-md-6 mb-3">
                    <small class="text-muted d-block">Order Code</small>
                    <div class="fw-bold"><c:out value="${order.orderCode}"/></div>
                </div>
                <div class="col-md-6 mb-3">
                    <small class="text-muted d-block">Status</small>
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
                <div class="col-md-6 mb-3">
                    <small class="text-muted d-block">Payment</small>
                    <div>
                        <c:choose>
                            <c:when test="${order.paymentStatus == 'PAID'}"><span class="badge payment-paid">Paid</span></c:when>
                            <c:otherwise><span class="badge payment-unpaid">Unpaid</span></c:otherwise>
                        </c:choose>
                    </div>
                </div>
                <div class="col-md-6 mb-3">
                    <small class="text-muted d-block">Created At</small>
                    <div><c:out value="${order.createdAt}"/></div>
                </div>
            </div>
        </div>

        <!-- Shipping Info -->
        <div class="card">
            <h5 class="mb-3"><i class="bi bi-truck me-2"></i>Shipping Information</h5>
            <div class="row">
                <div class="col-md-6 mb-3">
                    <small class="text-muted d-block">Recipient</small>
                    <div><strong><c:out value="${order.receiverName}"/></strong></div>
                </div>
                <div class="col-md-6 mb-3">
                    <small class="text-muted d-block">Phone Number</small>
                    <div><c:out value="${order.receiverPhone}"/></div>
                </div>
                <div class="col-12 mb-3">
                    <small class="text-muted d-block">Shipping Address</small>
                    <div><c:out value="${order.shippingAddress}"/></div>
                </div>
                <c:if test="${not empty order.note}">
                    <div class="col-12">
                        <small class="text-muted d-block">Note</small>
                        <div><c:out value="${order.note}"/></div>
                    </div>
                </c:if>
            </div>
        </div>

        <!-- Order Items -->
        <div class="card">
            <h5 class="mb-3"><i class="bi bi-box-seam me-2"></i>Items</h5>
            <c:if test="${empty items}">
                <p class="text-muted text-center">No items found.</p>
            </c:if>
            <c:if test="${not empty items}">
                <div class="table-responsive">
                    <table class="table table-hover">
                        <thead>
                        <tr>
                            <th>Product</th>
                            <th>Quantity</th>
                            <th>Unit Price</th>
                            <th>Subtotal</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="item" items="${items}">
                            <tr>
                                <td>
                                    <div class="product-info">
                                        <c:choose>
                                            <c:when test="${not empty productThumbnails[item.productId]}">
                                                <c:set var="imgUrl" value="${productThumbnails[item.productId]}"/>
                                                <c:if test="${fn:startsWith(imgUrl, '/')}">
                                                    <c:set var="imgUrl" value="${ctx}${imgUrl}"/>
                                                </c:if>
                                                <img src="${imgUrl}"
                                                     alt="${productNames[item.productId] != null ? productNames[item.productId] : 'Product'}"
                                                     class="product-image"
                                                     onerror="this.src='data:image/svg+xml,%3Csvg xmlns=\'http://www.w3.org/2000/svg\' width=\'60\' height=\'60\'%3E%3Crect fill=\'%23e2e8f0\' width=\'60\' height=\'60\'/%3E%3Ctext x=\'50%25\' y=\'50%25\' text-anchor=\'middle\' dy=\'.3em\' fill=\'%2394a3b8\' font-size=\'12\'%3ENo Image%3C/text%3E%3C/svg%3E';">
                                            </c:when>
                                            <c:otherwise>
                                                <div class="product-image" style="display:flex; align-items:center; justify-content:center; color:#94a3b8; font-size:0.75rem;">
                                                    <i class="bi bi-image"></i>
                                                </div>
                                            </c:otherwise>
                                        </c:choose>
                                        <div>
                                            <c:choose>
                                                <c:when test="${not empty productNames[item.productId]}">
                                                    <strong><c:out value="${productNames[item.productId]}"/></strong>
                                                </c:when>
                                                <c:otherwise>
                                                    Product #<c:out value="${item.productId}"/>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>
                                    </div>
                                </td>
                                <td><c:out value="${item.quantity}"/></td>
                                <td><fmt:formatNumber value="${item.unitPrice}" type="number" groupingUsed="true" maxFractionDigits="0"/>đ</td>
                                <td><strong><fmt:formatNumber value="${item.total}" type="number" groupingUsed="true" maxFractionDigits="0"/>đ</strong></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:if>
        </div>

        <!-- Payment Summary -->
        <div class="card">
            <h5 class="mb-3"><i class="bi bi-calculator me-2"></i>Payment Summary</h5>
            <div class="row">
                <div class="col-md-8 offset-md-4">
                    <div class="d-flex justify-content-between mb-2">
                        <span class="text-muted">Subtotal:</span>
                        <strong><fmt:formatNumber value="${order.totalAmount}" type="number" groupingUsed="true" maxFractionDigits="0"/>đ</strong>
                    </div>
                    <div class="d-flex justify-content-between mb-2">
                        <span class="text-muted">Discount:</span>
                        <strong>-<fmt:formatNumber value="${order.discountAmount != null ? order.discountAmount : 0}" type="number" groupingUsed="true" maxFractionDigits="0"/>đ</strong>
                    </div>
                    <div class="d-flex justify-content-between mb-2">
                        <span class="text-muted">Shipping Fee:</span>
                        <strong><fmt:formatNumber value="${order.shippingFee != null ? order.shippingFee : 0}" type="number" groupingUsed="true" maxFractionDigits="0"/>đ</strong>
                    </div>
                    <div class="d-flex justify-content-between pt-2 border-top" style="font-size: 1.1rem;">
                        <strong>Total:</strong>
                        <strong style="color: #667eea;"><fmt:formatNumber value="${order.finalAmount != null ? order.finalAmount : order.totalAmount}" type="number" groupingUsed="true" maxFractionDigits="0"/>đ</strong>
                    </div>
                    <div class="mt-2">
                        <small class="text-muted">Payment Method: </small>
                        <strong><c:out value="${order.paymentMethod}"/></strong>
                    </div>
                    <c:if test="${order.status == 6}">
                        <div class="mt-3 alert alert-warning">
                            This order is <strong>pending online payment</strong>. After the VNPAY transaction is completed and confirmed, the order status will be updated automatically.
                        </div>
                    </c:if>
                </div>
            </div>
        </div>

        <div class="text-center back-button">
            <a href="${ctx}/home" class="btn btn-outline-secondary">Back to Home</a>
        </div>
    </c:if>
</div>

<script>
    // Detect if page is loaded in an iframe
    if (window.self !== window.top) {
        document.body.classList.add('in-iframe');
    }
</script>

<!-- Auto-hide alerts after a few seconds -->
<script>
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
</script>

</body>
</html>
