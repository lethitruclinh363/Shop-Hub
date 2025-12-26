package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;
import org.apache.http.client.fluent.Form;
import org.apache.http.client.fluent.Request;
import service.UserService;

import java.io.IOException;

@WebServlet(name = "GoogleLoginController", urlPatterns = {"/login-google"})
public class GoogleLoginController extends HttpServlet {

    private UserService userService;

    // TODO: Replace with your actual Google Client ID and Secret
    private static final String CLIENT_ID = "YOUR_GOOGLE_CLIENT_ID";
    private static final String CLIENT_SECRET = "YOUR_GOOGLE_CLIENT_SECRET";
    // TODO: Update this URL to match your deployed environment
    private static final String REDIRECT_URI = "http://localhost:8080/web-1.0-SNAPSHOT/login-google";
    
    private static final String TOKEN_ENDPOINT = "https://oauth2.googleapis.com/token";
    private static final String USER_INFO_ENDPOINT = "https://www.googleapis.com/oauth2/v3/userinfo";

    @Override
    public void init() {
        userService = new UserService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        if (CLIENT_ID.startsWith("YOUR_") || CLIENT_SECRET.startsWith("YOUR_")) {
             request.setAttribute("error", "Google Login is not configured. Please update GoogleLoginController.java with your Client ID and Secret.");
             request.getRequestDispatcher("/views/security/login.jsp").forward(request, response);
             return;
        }

        String code = request.getParameter("code");
        
        // If no code, redirect to Google Auth
        if (code == null || code.isEmpty()) {
             String authUrl = "https://accounts.google.com/o/oauth2/v2/auth?client_id=" + CLIENT_ID
                     + "&redirect_uri=" + REDIRECT_URI
                     + "&response_type=code"
                     + "&scope=email%20profile%20openid"
                     + "&prompt=select_account";
             response.sendRedirect(authUrl);
             return;
        }

        try {
            // 1. Exchange code for access token
            String responseBody = Request.Post(TOKEN_ENDPOINT)
                    .bodyForm(Form.form()
                            .add("client_id", CLIENT_ID)
                            .add("client_secret", CLIENT_SECRET)
                            .add("code", code)
                            .add("grant_type", "authorization_code")
                            .add("redirect_uri", REDIRECT_URI)
                            .build())
                    .execute().returnContent().asString();

            JsonObject jsonResponse = new Gson().fromJson(responseBody, JsonObject.class);
            
            if (jsonResponse.has("error")) {
                throw new Exception(jsonResponse.get("error_description").getAsString());
            }

            String accessToken = jsonResponse.get("access_token").getAsString();

            // 2. Get User Info
            String userInfoBody = Request.Get(USER_INFO_ENDPOINT)
                    .addHeader("Authorization", "Bearer " + accessToken)
                    .execute().returnContent().asString();

            JsonObject userInfo = new Gson().fromJson(userInfoBody, JsonObject.class);
            String email = userInfo.get("email").getAsString();
            String name = userInfo.has("name") ? userInfo.get("name").getAsString() : email;
            String picture = userInfo.has("picture") ? userInfo.get("picture").getAsString() : "";

            // 3. Login or Create User
            User user = userService.loginWithGoogle(email, name, picture);
            
            // 4. Set Session
            HttpSession session = request.getSession();
            session.setAttribute("user", user);
            session.setAttribute("role", user.getRole().getName());

            // 5. Redirect
            response.sendRedirect(request.getContextPath() + "/home");

        } catch (Exception e) {
            e.printStackTrace();
            // Check if account is locked
            if ("Account is locked".equals(e.getMessage())) {
                request.setAttribute("error", "Account is locked");
            } else {
                request.setAttribute("error", "Google Login failed: " + e.getMessage());
            }
            request.getRequestDispatcher("/views/security/login.jsp").forward(request, response);
        }
    }
}
