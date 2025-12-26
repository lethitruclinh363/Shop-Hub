package utils;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;
import java.util.Random;

public class EmailUtils {

    // TODO: Cấu hình email của bạn tại đây
    // Với Gmail, bạn cần bật 2-Step Verification và tạo App Password
    private static final String HOST_NAME = "smtp.gmail.com";
    private static final int TLS_PORT = 587; // Port for TLS/STARTTLS
    private static final String APP_EMAIL = "linhlttce181262@fpt.edu.vn"; 
    private static final String APP_PASSWORD = "zsgxqwwoxaovdkxr"; 

    public static void sendEmail(String toAddress, String subject, String messageContent) throws MessagingException {
        // 1. Setup properties
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", HOST_NAME);
        props.put("mail.smtp.port", String.valueOf(TLS_PORT));
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");
        props.put("mail.smtp.ssl.protocols", "TLSv1.2");
        
        // 2. Get Session
        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(APP_EMAIL, APP_PASSWORD);
            }
        });

        // 3. Create Message
        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(APP_EMAIL));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toAddress));
        message.setSubject(subject);
        message.setText(messageContent);
        
        // 4. Send
        Transport.send(message);
    }
    
    public static String generateOTP() {
        Random random = new Random();
        int otp = 100000 + random.nextInt(900000); // 6 digits
        return String.valueOf(otp);
    }
    
    // Generate random password (8 chars)
    public static String generateRandomPassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%";
        StringBuilder sb = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < 8; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
