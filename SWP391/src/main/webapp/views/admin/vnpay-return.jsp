<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!doctype html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Admin • VNPAY Payment Result</title>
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
        .btn-primary{background:var(--primary);color:#fff;}
        .btn-primary:hover{background:#5568d3;transform:translateY(-1px);box-shadow:0 4px 6px rgba(102,126,234,0.3);}
        .btn-outline{background:transparent;color:var(--ink);border:1px solid var(--line);}
        .btn-outline:hover{background:#f9fafb;border-color:var(--primary);}
        .btn-muted{background:#f3f4f6;color:var(--ink);}
        .result-container{
            max-width:600px;
            margin:3rem auto;
            padding:0 1.25rem;
        }
        .result-card{
            background:var(--surface);
            border:1px solid var(--line);
            border-radius:var(--radius);
            padding:2rem;
            box-shadow:0 2px 8px rgba(0,0,0,0.05);
            text-align:center;
        }
        .success-icon{
            width:80px;
            height:80px;
            margin:0 auto 1.5rem;
            background:#d1fae5;
            border-radius:50%;
            display:flex;
            align-items:center;
            justify-content:center;
            font-size:3rem;
            color:var(--success);
        }
        .error-icon{
            width:80px;
            height:80px;
            margin:0 auto 1.5rem;
            background:#fee2e2;
            border-radius:50%;
            display:flex;
            align-items:center;
            justify-content:center;
            font-size:3rem;
            color:var(--danger);
        }
        .info-card{
            background:#f9fafb;
            border:1px solid var(--line);
            border-radius:8px;
            padding:1rem;
            margin:1rem 0;
            text-align:left;
        }
        .info-label{
            font-size:.85rem;
            color:var(--muted);
            margin-bottom:.25rem;
        }
        .info-value{
            font-weight:600;
            font-size:1rem;
        }
    </style>
</head>
<body>
    <header>
        <div class="header-wrap">
            <div class="brand">
                <span>ShopHub <span class="brand-accent">Admin</span></span>
            </div>
            <div style="display:flex;align-items:center;gap:.6rem;">
                <a href="${ctx}/admin/orders" class="btn btn-outline">← Back to Orders</a>
                <a href="${ctx}/" class="btn btn-outline">Go to Site</a>
            </div>
        </div>
    </header>

    <main>
        <div class="result-container">
            <div class="result-card">
                <c:choose>
                    <c:when test="${isSuccess}">
                        <div class="success-icon">✓</div>
                        <h1 style="font-size:1.75rem;font-weight:700;color:var(--success);margin-bottom:.75rem;">
                            Payment Successful!
                        </h1>
                        <p style="color:var(--muted);margin-bottom:1.5rem;font-size:1rem;">
                            ${message}
                        </p>
                    </c:when>
                    <c:otherwise>
                        <div class="error-icon">✗</div>
                        <h1 style="font-size:1.75rem;font-weight:700;color:var(--danger);margin-bottom:.75rem;">
                            Payment Failed
                        </h1>
                        <p style="color:var(--muted);margin-bottom:1.5rem;font-size:1rem;">
                            ${message}
                        </p>
                    </c:otherwise>
                </c:choose>

                <c:if test="${not empty txnRef}">
                    <div class="info-card">
                        <div class="info-label">Order Code:</div>
                        <div class="info-value">${txnRef}</div>
                    </div>
                </c:if>

                <c:if test="${amount > 0}">
                    <div class="info-card">
                        <div class="info-label">Amount:</div>
                        <div class="info-value">
                            <fmt:formatNumber value="${amount}" type="number" groupingUsed="true"/> VND
                        </div>
                    </div>
                </c:if>

                <c:if test="${not empty responseCode}">
                    <div class="info-card">
                        <div class="info-label">Response Code:</div>
                        <div class="info-value">${responseCode}</div>
                    </div>
                </c:if>

                <c:if test="${not empty orderId}">
                    <div style="margin-top:2rem;display:flex;gap:.75rem;justify-content:center;flex-wrap:wrap;">
                        <a href="${ctx}/admin/orders/view?id=${orderId}" class="btn btn-primary">
                            View Order Details
                        </a>
                        <a href="${ctx}/admin/orders" class="btn btn-outline">
                            Back to Orders List
                        </a>
                    </div>
                </c:if>
                <c:if test="${empty orderId}">
                    <div style="margin-top:2rem;display:flex;gap:.75rem;justify-content:center;flex-wrap:wrap;">
                        <a href="${ctx}/admin/orders" class="btn btn-primary">
                            Back to Orders List
                        </a>
                        <a href="${ctx}/" class="btn btn-outline">
                            Go to Site
                        </a>
                    </div>
                </c:if>
            </div>
        </div>
    </main>
</body>
</html>

