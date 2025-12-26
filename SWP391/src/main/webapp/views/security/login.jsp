<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Login - ShopHub</title>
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

            .login-container {
                background: rgba(255, 255, 255, 0.95);
                padding: 40px;
                border-radius: 16px;
                box-shadow: 0 15px 35px rgba(0, 0, 0, 0.2);
                width: 100%;
                max-width: 400px;
                transform: translateY(0);
                transition: transform 0.3s ease;
            }

            .login-container:hover {
                transform: translateY(-5px);
            }

            .login-header {
                text-align: center;
                margin-bottom: 30px;
            }

            .login-header h2 {
                color: #2d3748;
                font-size: 28px;
                font-weight: 700;
                margin-bottom: 10px;
            }

            .login-header p {
                color: #718096;
                font-size: 14px;
            }

            .form-group {
                margin-bottom: 20px;
                position: relative;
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
                transition: all 0.3s ease;
                outline: none;
            }

            .form-group input:focus {
                border-color: #667eea;
                box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
            }

            .login-btn {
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
                margin-top: 10px;
            }

            .login-btn:hover {
                transform: translateY(-2px);
                box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
            }

            .google-btn:hover > div {
                background-color: #f7fafc !important;
                border-color: #cbd5e0 !important;
                transform: translateY(-2px);
            }

            .login-btn:active {
                transform: translateY(0);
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
                display: flex;
                align-items: center;
                justify-content: center;
                gap: 8px;
            }

            .back-link {
                text-align: center;
                margin-top: 20px;
            }

            .back-link a {
                color: #667eea;
                text-decoration: none;
                font-size: 14px;
                font-weight: 500;
                transition: color 0.2s;
            }

            .back-link a:hover {
                color: #764ba2;
                text-decoration: underline;
            }

            .back-top-btn {
                position: fixed;
                top: 16px;
                left: 16px;
                padding: 8px 12px;
                border-radius: 999px;
                background: rgba(255, 255, 255, 0.95);
                color: #4a5568;
                text-decoration: none;
                font-size: 14px;
                font-weight: 600;
                border: 1px solid #e2e8f0;
                box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
                transition: all 0.2s ease;
            }

            .back-top-btn:hover {
                background: #ffffff;
                color: #4f46e5;
            }
        </style>
    </head>
    <body>
        <a href="${pageContext.request.contextPath}/home" class="back-top-btn">← Back Home</a>
        <div class="login-container">
            <div class="login-header">
                <h2>Welcome ShopHub</h2>
                <p>Please enter your details to sign in</p>
            </div>

            <!--hiển thị thông báo nếu có lỗi.-->

            <c:if test="${not empty error}">
                <div class="error-message">
                    <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" viewBox="0 0 16 16">
                    <path d="M8.982 1.566a1.13 1.13 0 0 0-1.96 0L.165 13.233c-.457.778.091 1.767.98 1.767h13.713c.889 0 1.438-.99.98-1.767L8.982 1.566zM8 5c.535 0 .954.462.9.995l-.35 3.507a.552.552 0 0 1-1.1 0L7.1 5.995A.905.905 0 0 1 8 5zm.002 6a1 1 0 1 1 0 2 1 1 0 0 1 0-2z"/>
                    </svg>
                    ${error}
                </div>
            </c:if>

            <!-- Thông báo login successful! -->

            <c:if test="${param.registered eq 'true'}">
                <div style="background-color: #f0fff4; color: #2f855a; padding: 12px; border-radius: 8px; border: 1px solid #9ae6b4; text-align: center; margin-bottom: 20px; font-size: 14px;">
                    Registration successful! Please sign in.
                </div>
            </c:if>

            <!--Enter Username or Email-->
            <form action="${pageContext.request.contextPath}/login" method="post">
                <div class="form-group">
                    <label for="username">Username or Email</label>
                    <input type="text" id="username" name="username" value="${username}" placeholder="Enter your username or email" required ${empty error ? 'autofocus' : ''}>
                </div>

                <!--    Enter Password       -->
                <div class="form-group">
                    <label for="password">Password</label>
                    <input type="password" id="password" name="password" placeholder="Enter your password" required ${not empty error ? 'autofocus' : ''}>
                    <div style="text-align: right; margin-top: 5px;">
                        <a href="${pageContext.request.contextPath}/forgot-password" style="font-size: 13px; color: #667eea; text-decoration: none;">Forgot Password?</a>
                    </div>
                </div>

                <!--Click button -->
                <button type="submit" class="login-btn">Sign In</button>
            </form>

<!--            <div style="margin-top: 15px; text-align: center;">
                <span style="color: #718096; font-size: 14px;">Or continue with</span>
            </div>


             Login google
            <a href="${pageContext.request.contextPath}/login-google" class="google-btn" style="text-decoration: none; display: block;">
                <div style="display: flex; align-items: center; justify-content: center; width: 100%; padding: 12px; border: 2px solid #e2e8f0; border-radius: 8px; margin-top: 15px; transition: all 0.3s ease; cursor: pointer; background: white;">
                    <img src="https://www.gstatic.com/firebasejs/ui/2.0.0/images/auth/google.svg" alt="Google" style="width: 20px; height: 20px; margin-right: 10px;">
                    <span style="color: #4a5568; font-weight: 600;">Google</span>
                </div>
            </a>-->

            <div class="back-link">
                Don't have an account? <a href="${pageContext.request.contextPath}/register">Sign Up</a>
            </div>


        </div>
    </body>
</html>
