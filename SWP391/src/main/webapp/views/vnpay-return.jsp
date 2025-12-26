<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="pageTitle" value="Payment Result - ShopHub" />
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>${pageTitle}</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet"/>
    <style>
        body { background-color: #f5f5f5; font-family: 'Segoe UI', sans-serif; }
        .result-container { max-width: 600px; margin: 3rem auto; padding: 0 1rem; }
        .result-card { border: none; border-radius: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.1); }
        .success-icon { color: #28a745; font-size: 4rem; }
        .error-icon { color: #dc3545; font-size: 4rem; }
    </style>
</head>
<body class="d-flex flex-column min-vh-100">
    <%@ include file="common/header.jsp" %>

    <main class="flex-grow-1">
    <div class="result-container">
        <div class="result-card p-5 text-center">
            <c:choose>
                <c:when test="${isSuccess}">
                    <div class="success-icon mb-3">✓</div>
                    <h2 class="text-success mb-3">Payment Successful!</h2>
                    <p class="text-muted mb-4">${message}</p>
                </c:when>
                <c:otherwise>
                    <div class="error-icon mb-3">✗</div>
                    <h2 class="text-danger mb-3">Payment Failed</h2>
                    <p class="text-muted mb-4">${message}</p>
                </c:otherwise>
            </c:choose>

            <div class="card bg-light p-3 mb-4 text-start">
                <small class="text-muted d-block mb-1">Order ID:</small>
                <strong>${txnRef}</strong>
            </div>

            <c:if test="${amount > 0}">
                <div class="card bg-light p-3 mb-4 text-start">
                    <small class="text-muted d-block mb-1">Amount:</small>
                    <strong><fmt:formatNumber value="${amount}" type="number" groupingUsed="true"/>đ</strong>
                </div>
            </c:if>

            <div class="d-flex gap-2 justify-content-center flex-wrap">
                <c:if test="${isSuccess}">
                    <a href="${ctx}/my-orders" class="btn btn-primary">View Orders</a>
                </c:if>
                <a href="${ctx}/home" class="btn btn-outline-secondary">Back to Home</a>
            </div>
        </div>
    </div>
    </main>

    <%@ include file="common/footer.jsp" %>
</body>
</html>
