<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
<title>My Orders - ShopHub</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet"/>
    <style>
        body { background-color: #f5f5f5; font-family: 'Segoe UI', sans-serif; }
        .container { max-width: 1200px; margin: 2rem auto; padding: 0 1rem; }
        .card { border: none; border-radius: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.1); margin-bottom: 1rem; }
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
        .badge.payment-paid { background: #d1fae5; color: #059669; }
        .badge.payment-unpaid { background: #fee2e2; color: #dc2626; }
    </style>
</head>
<body>
<div class="container">
    <h1 class="mb-4">My Orders</h1>

    <c:if test="${not empty success}">
        <div class="alert alert-success"><c:out value="${success}"/></div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-danger"><c:out value="${error}"/></div>
    </c:if>

    <!-- Filter -->
    <div class="card p-3 mb-3">
        <form method="get" action="${ctx}/my-orders" class="d-flex gap-2 flex-wrap">
            <select name="status" class="form-select" style="max-width: 200px;">
                <option value="">All statuses</option>
                <option value="1" ${param.status == '1' ? 'selected' : ''}>New</option>
                <option value="2" ${param.status == '2' ? 'selected' : ''}>Processing</option>
                <option value="3" ${param.status == '3' ? 'selected' : ''}>Shipping</option>
                <option value="4" ${param.status == '4' ? 'selected' : ''}>Delivered</option>
                <option value="5" ${param.status == '5' ? 'selected' : ''}>Completed</option>
                <option value="0" ${param.status == '0' ? 'selected' : ''}>Cancelled</option>
            </select>
            <button type="submit" class="btn btn-primary">Filter</button>
            <a href="${ctx}/my-orders" class="btn btn-outline-secondary">Reset</a>
        </form>
    </div>

    <!-- Orders List -->
    <c:if test="${empty orders}">
        <div class="card p-5 text-center">
            <p class="text-muted mb-0">You have no orders yet.</p>
            <a href="${ctx}/home" class="btn btn-primary mt-3">Continue shopping</a>
        </div>
    </c:if>

    <c:forEach var="order" items="${orders}">
        <div class="card p-4">
            <div class="d-flex justify-content-between align-items-start mb-3">
                <div>
                    <h5 class="mb-1">Order code: <strong><c:out value="${order.orderCode}"/></strong></h5>
                    <small class="text-muted">Created at: <c:out value="${order.createdAt}"/></small>
                </div>
                <div class="text-end">
                    <div class="mb-2">
                        <c:choose>
                            <c:when test="${order.status == 1}"><span class="badge status-new">New</span></c:when>
                            <c:when test="${order.status == 2}"><span class="badge status-processing">Processing</span></c:when>
                            <c:when test="${order.status == 3}"><span class="badge status-shipping">Shipping</span></c:when>
                            <c:when test="${order.status == 4}"><span class="badge status-delivered">Delivered</span></c:when>
                            <c:when test="${order.status == 5}"><span class="badge status-completed">Completed</span></c:when>
                            <c:otherwise><span class="badge status-cancelled">Cancelled</span></c:otherwise>
                        </c:choose>
                    </div>
                    <div>
                        <c:choose>
                            <c:when test="${order.paymentStatus == 'PAID'}"><span class="badge payment-paid">Paid</span></c:when>
                            <c:otherwise><span class="badge payment-unpaid">Unpaid</span></c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>
            <div class="row mb-3">
                <div class="col-md-6">
                    <small class="text-muted">Receiver:</small>
                    <div><c:out value="${order.receiverName}"/></div>
                </div>
                <div class="col-md-6">
                    <small class="text-muted">Address:</small>
                    <div><c:out value="${order.shippingAddress}"/></div>
                </div>
            </div>
            <div class="d-flex justify-content-between align-items-center">
                <div>
                    <strong>Total: <span style="color: #667eea; font-size: 1.1rem;"><c:out value="${order.finalAmount != null ? order.finalAmount : order.totalAmount}"/> VND</span></strong>
                </div>
                <a href="${ctx}/my-orders/view?id=${order.id}" class="btn btn-outline-primary">View details</a>
            </div>
        </div>
    </c:forEach>
</div>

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

