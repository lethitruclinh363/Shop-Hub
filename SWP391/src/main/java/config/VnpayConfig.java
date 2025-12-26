package config;

/**
 * VNPAY Configuration
 * Lưu các thông tin cấu hình VNPAY sandbox
 * 
 * HƯỚNG DẪN LẤY THÔNG TIN:
 * 1. Đăng ký tài khoản tại: https://sandbox.vnpayment.vn/
 * 2. Đăng nhập vào Merchant Portal
 * 3. Vào mục "Cấu hình" hoặc "Thông tin tài khoản"
 * 4. Lấy các thông tin sau:
 *    - vnp_TmnCode: Mã Terminal (ví dụ: "2QXUI4J4")
 *    - vnp_HashSecret: Secret Key để tạo checksum (ví dụ: "RAOCTRLMRBODHHDRSIVNCDTYHXGQYNNR")
 */
public class VnpayConfig {
    // Sandbox credentials - THAY BẰNG THÔNG TIN THẬT TỪ VNPAY
    public static final String vnp_TmnCode = "4YUP19I4"; 
    // vnp_TmnCode: Mã Terminal Code do VNPAY cấp, dùng để nhận diện merchant
    
    public static final String vnp_HashSecret = "MDUIFDCRAKLNBPOFIAFNEKFRNMFBYEPX"; 
    // vnp_HashSecret: Secret Key bí mật để tạo và verify checksum (HMAC SHA512)
    
    // URLs
    public static final String vnp_PayUrl = "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html";
    public static final String vnp_ReturnUrl = "http://localhost:8080/SWP391/vnpay/return"; // Thay bằng domain thật
    public static final String vnp_IpnUrl = "http://localhost:8080/SWP391/vnpay/ipn"; // Thay bằng domain thật
    
    // Version & Locale
    public static final String vnp_Version = "2.1.0";
    public static final String vnp_Command = "pay";
    public static final String vnp_CurrCode = "VND";
    public static final String vnp_Locale = "vn";
    public static final String vnp_OrderType = "other";
    
    // Expire time (15 phút)
    public static final int vnp_ExpireTime = 15; // minutes
}

