<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Verify Reset OTP - ShopHub</title>
        <style>
            * {
                margin: 0;
                padding: 0;
                box-sizing: border-box;
                font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            }

            body {
                display: flex;
                justify-content: center;
                align-items: center;
                min-height: 100vh;
                background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            }

            .container {
                background: rgba(255, 255, 255, 0.95);
                padding: 40px;
                border-radius: 16px;
                box-shadow: 0 15px 35px rgba(0, 0, 0, 0.2);
                width: 100%;
                max-width: 400px;
            }

            .header {
                text-align: center;
                margin-bottom: 30px;
            }

            .header h2 {
                color: #2d3748;
                font-size: 28px;
                font-weight: 700;
                margin-bottom: 10px;
            }

            .header p {
                color: #718096;
                font-size: 14px;
            }

            .form-group {
                margin-bottom: 20px;
            }

            .form-group label {
                display: block;
                margin-bottom: 8px;
                color: #4a5568;
                font-weight: 500;
                font-size: 14px;
            }

            .form-group input {
                width: 100%;
                padding: 12px 16px;
                border: 2px solid #e2e8f0;
                border-radius: 8px;
                font-size: 16px;
                text-align: center;
                letter-spacing: 4px;
            }

            .btn {
                width: 100%;
                padding: 14px;
                background: linear-gradient(to right, #667eea, #764ba2);
                color: white;
                border: none;
                border-radius: 8px;
                font-size: 16px;
                font-weight: 600;
                cursor: pointer;
                transition: all 0.3s ease;
            }

            .btn:hover {
                transform: translateY(-2px);
                box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
            }

            .error-message {
                background-color: #fff5f5;
                color: #c53030;
                padding: 12px;
                border-radius: 8px;
                border: 1px solid #feb2b2;
                text-align: center;
                margin-bottom: 20px;
                font-size: 14px;
            }
            
            .resend-link {
                text-align: center;
                margin-top: 15px;
            }
            .resend-link a {
                color: #667eea;
                text-decoration: none;
                font-size: 14px;
            }
        </style>
    </head>
    <body>
        <div class="container">
            <div class="header">
                <h2>Security Verification</h2>
                <p>We've sent an OTP to your email.</p>
            </div>

            <c:if test="${not empty error}">
                <div class="error-message">
                    ${error}
                </div>
            </c:if>

            <form action="${pageContext.request.contextPath}/verify-reset-otp" method="post">
                <div class="form-group">
                    <label for="otp">Enter OTP Code</label>
                    <input type="text" id="otp" name="otp" placeholder="XXXXXX" maxlength="6" required autofocus>
                </div>

                <button type="submit" class="btn">Verify OTP</button>
            </form>
            
            <div class="resend-link">
                <a href="${pageContext.request.contextPath}/forgot-password">Back to Forgot Password</a>
            </div>
        </div>
    </body>
</html>
