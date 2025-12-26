package utils;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;

public class EmailUtil {

    private static final String EMAIL_SENDER = "demogroup05@gmail.com";  // Email của admin
    private static final String EMAIL_PASSWORD = "bcyc eqjb lqcf vuse";   // App Password từ Google
    
    // SMTP Gmail configuration
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";
    
    // Website URL - Thay đổi URL này theo môi trường thực tế (development/production)
    private static final String WEBSITE_URL = "http://localhost:8080/webshop";
    private static final String LOGIN_URL = WEBSITE_URL + "/login";
    
    /**
     * Gửi email chứa thông tin đăng nhập (username, email, phone, password) cho user mới
     */
    public static void sendPasswordToUser(String toEmail, String fullName, String username, String phone, String password) {
        try {
            // Cấu hình properties cho SMTP
            Properties props = new Properties();
            props.put("mail.smtp.host", SMTP_HOST);
            props.put("mail.smtp.port", SMTP_PORT);
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.starttls.required", "true");
            props.put("mail.smtp.ssl.protocols", "TLSv1.2");
            
            // Tạo Session với Authenticator
            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(EMAIL_SENDER, EMAIL_PASSWORD);
                }
            });
            
            // Tạo message
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(EMAIL_SENDER));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("ShopHub Account Information");
            message.setContent(createEmailBody(fullName, username, toEmail, phone, password), "text/html; charset=UTF-8");
            
            // Gửi email
            Transport.send(message);
            
            System.out.println(">>> Email sent successfully to: " + toEmail);
            
        } catch (MessagingException e) {
            System.err.println(">>> Error sending email to " + toEmail + ": " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to send email: " + e.getMessage(), e);
        }
    }
    
    /**
     * Tạo nội dung email dạng HTML với thông tin user và password (đơn giản hóa)
     */
    private static String createEmailBody(String fullName, String username, String email, String phone, String password) {
        return "<!DOCTYPE html>" +
                "<html lang='en'>" +
                "<head>" +
                "    <meta charset='UTF-8'>" +
                "    <meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
                "    <style>" +
                "        body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; margin: 0; padding: 0; }" +
                "        .container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
                "        .header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 30px; text-align: center; border-radius: 10px 10px 0 0; }" +
                "        .header h1 { margin: 0; font-size: 24px; }" +
                "        .content { background: #ffffff; padding: 30px; border-radius: 0 0 10px 10px; border: 1px solid #e0e0e0; }" +
                "        .info-box { background: #f8f9fa; padding: 20px; border-radius: 8px; margin: 20px 0; border-left: 4px solid #667eea; }" +
                "        .info-row { margin: 10px 0; padding: 8px 0; border-bottom: 1px solid #e0e0e0; }" +
                "        .info-row:last-child { border-bottom: none; }" +
                "        .info-label { font-weight: bold; color: #667eea; display: inline-block; min-width: 140px; }" +
                "        .password-box { background: #fff3cd; border: 2px solid #ffc107; padding: 15px; border-radius: 8px; margin: 20px 0; text-align: center; }" +
                "        .password { font-size: 20px; font-weight: bold; color: #856404; font-family: 'Courier New', monospace; letter-spacing: 2px; }" +
                "        .button { display: inline-block; background: #667eea; color: white; padding: 12px 30px; text-decoration: none; border-radius: 5px; margin: 20px 0; font-weight: bold; }" +
                "        .footer { text-align: center; margin-top: 30px; padding-top: 20px; border-top: 1px solid #ddd; color: #666; font-size: 12px; }" +
                "    </style>" +
                "</head>" +
                "<body>" +
                "    <div class='container'>" +
                "        <div class='header'>" +
                "            <h1>Welcome to ShopHub!</h1>" +
                "        </div>" +
                "        <div class='content'>" +
                "            <p>Hello <strong>" + escapeHtml(fullName) + "</strong>,</p>" +
                "            <p>Your account has been successfully created. Below is your login information:</p>" +
                "            <div class='info-box'>" +
                "                <div class='info-row'>" +
                "                    <span class='info-label'>Full Name:</span>" +
                "                    <span>" + escapeHtml(fullName) + "</span>" +
                "                </div>" +
                "                <div class='info-row'>" +
                "                    <span class='info-label'>Username:</span>" +
                "                    <span><strong>" + escapeHtml(username) + "</strong></span>" +
                "                </div>" +
                "                <div class='info-row'>" +
                "                    <span class='info-label'>Email:</span>" +
                "                    <span>" + escapeHtml(email) + "</span>" +
                "                </div>" +
                "                <div class='info-row'>" +
                "                    <span class='info-label'>Phone:</span>" +
                "                    <span>" + escapeHtml(phone) + "</span>" +
                "                </div>" +
                "            </div>" +
                "            <div class='password-box'>" +
                "                <p style='margin: 0 0 10px 0; font-weight: bold; color: #856404;'>Temporary Password:</p>" +
                "                <div class='password'>" + escapeHtml(password) + "</div>" +
                "            </div>" +
                "            <div style='text-align: center; margin: 30px 0;'>" +
                "                <a href='" + LOGIN_URL + "' class='button'>Login Now</a>" +
                "                <p style='margin-top: 15px; color: #666; font-size: 14px;'>" +
                "                    Or visit: <a href='" + LOGIN_URL + "' style='color: #667eea; text-decoration: underline;'>" + LOGIN_URL + "</a>" +
                "                </p>" +
                "            </div>" +
                "            <p style='margin-top: 30px;'>Best regards,<br><strong>The ShopHub Team</strong></p>" +
                "        </div>" +
                "        <div class='footer'>" +
                "            <p>This is an automated email, please do not reply.</p>" +
                "            <p>&copy; 2025 ShopHub. All rights reserved.</p>" +
                "        </div>" +
                "    </div>" +
                "</body>" +
                "</html>";
    }
    
    /**
     * Escape HTML để tránh XSS
     */
    private static String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }
}
