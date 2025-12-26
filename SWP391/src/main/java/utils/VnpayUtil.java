package utils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import config.VnpayConfig;

/**
 * VNPAY Utility class
 * Xử lý build payment URL, hash, get IP
 */
public class VnpayUtil {
    
    /**
     * Build payment URL cho VNPAY
     */
    public static String buildPaymentUrl(String orderId, String orderCode, long amount, 
                                       String orderInfo, String ipAddr, String returnUrl) {
        try {
            // Tạo vnp_TxnRef (unique trong ngày) - dùng orderCode hoặc orderId
            String vnp_TxnRef = orderCode != null ? orderCode : "ORD" + orderId;
            
            // Tạo vnp_CreateDate (yyyyMMddHHmmss GMT+7)
            Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("GMT+7"));
            SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");
            formatter.setTimeZone(TimeZone.getTimeZone("GMT+7"));
            String vnp_CreateDate = formatter.format(cal.getTime());
            
            // Tạo vnp_ExpireDate (vnp_CreateDate + 15 phút)
            cal.add(Calendar.MINUTE, VnpayConfig.vnp_ExpireTime);
            String vnp_ExpireDate = formatter.format(cal.getTime());
            
            // Tạo vnp_Amount (VND * 100)
            long vnp_Amount = amount * 100;
            
            // Chuẩn hóa orderInfo (không dấu, không ký tự đặc biệt)
            String normalizedOrderInfo = normalizeOrderInfo(orderInfo);
            
            // Build params map
            Map<String, String> vnp_Params = new HashMap<>();
            vnp_Params.put("vnp_Version", VnpayConfig.vnp_Version);
            vnp_Params.put("vnp_Command", VnpayConfig.vnp_Command);
            vnp_Params.put("vnp_TmnCode", VnpayConfig.vnp_TmnCode);
            vnp_Params.put("vnp_Amount", String.valueOf(vnp_Amount));
            vnp_Params.put("vnp_CreateDate", vnp_CreateDate);
            vnp_Params.put("vnp_CurrCode", VnpayConfig.vnp_CurrCode);
            vnp_Params.put("vnp_IpAddr", ipAddr);
            vnp_Params.put("vnp_Locale", VnpayConfig.vnp_Locale);
            vnp_Params.put("vnp_OrderInfo", normalizedOrderInfo);
            vnp_Params.put("vnp_OrderType", VnpayConfig.vnp_OrderType);
            vnp_Params.put("vnp_ReturnUrl", returnUrl);
            vnp_Params.put("vnp_ExpireDate", vnp_ExpireDate);
            vnp_Params.put("vnp_TxnRef", vnp_TxnRef);
            
            // Sort params theo tên tăng dần
            List<String> fieldNames = new ArrayList<>(vnp_Params.keySet());
            Collections.sort(fieldNames);
            
            // Build hashData để tính checksum (theo format VNPAY: fieldName không encode, fieldValue encode US_ASCII)
            StringBuilder hashData = new StringBuilder();
            for (int i = 0; i < fieldNames.size(); i++) {
                String fieldName = fieldNames.get(i);
                String fieldValue = vnp_Params.get(fieldName);
                if (fieldValue == null || fieldValue.isEmpty()) {
                    continue;
                }
                if (hashData.length() > 0) {
                    hashData.append('&');
                }
                // fieldName giữ nguyên, fieldValue encode US_ASCII (theo tài liệu VNPAY)
                hashData.append(fieldName);
                hashData.append('=');
                hashData.append(URLEncoder.encode(fieldValue, StandardCharsets.US_ASCII.toString()));
            }
            
            // Tạo vnp_SecureHash bằng HMACSHA512 (hash trên data với fieldValue encode US_ASCII)
            String vnp_SecureHash = hmacSHA512(VnpayConfig.vnp_HashSecret, hashData.toString());
            
            // Build query string đã encode UTF_8 cho URL (khác với hashData)
            StringBuilder encodedQueryString = new StringBuilder();
            for (int i = 0; i < fieldNames.size(); i++) {
                String fieldName = fieldNames.get(i);
                String fieldValue = vnp_Params.get(fieldName);
                if (fieldValue == null || fieldValue.isEmpty()) {
                    continue;
                }
                if (encodedQueryString.length() > 0) {
                    encodedQueryString.append('&');
                }
                // Encode cả fieldName và fieldValue với UTF_8 cho URL
                encodedQueryString.append(URLEncoder.encode(fieldName, StandardCharsets.UTF_8.toString()));
                encodedQueryString.append('=');
                encodedQueryString.append(URLEncoder.encode(fieldValue, StandardCharsets.UTF_8.toString()));
            }
            
            // Build final URL với query string đã encode UTF_8
            return VnpayConfig.vnp_PayUrl + "?" + encodedQueryString.toString() + "&vnp_SecureHash=" + 
                   URLEncoder.encode(vnp_SecureHash, StandardCharsets.UTF_8.toString());
            
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * HMAC SHA512
     */
    public static String hmacSHA512(String key, String data) {
        try {
            Mac hmac512 = Mac.getInstance("HmacSHA512");
            SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA512");
            hmac512.init(secretKey);
            byte[] hash = hmac512.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Convert bytes to hex string
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder result = new StringBuilder();
        for (byte b : bytes) {
            result.append(String.format("%02x", b));
        }
        return result.toString();
    }
    
    /**
     * Get client IP address
     */
    public static String getIpAddr(jakarta.servlet.http.HttpServletRequest request) {
        String ipAddress = request.getHeader("X-Forwarded-For");
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("Proxy-Client-IP");
        }
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getRemoteAddr();
        }
        
        // Nếu có nhiều IP, lấy IP đầu tiên
        if (ipAddress != null && ipAddress.contains(",")) {
            ipAddress = ipAddress.split(",")[0].trim();
        }
        
        return ipAddress;
    }
    
    /**
     * Normalize order info (remove diacritics, special chars)
     */
    private static String normalizeOrderInfo(String orderInfo) {
        if (orderInfo == null) {
            return "";
        }
        
        // Loại bỏ dấu tiếng Việt (tối giản)
        String normalized = orderInfo
                .replaceAll("[àáạảãâầấậẩẫăằắặẳẵ]", "a")
                .replaceAll("[èéẹẻẽêềếệểễ]", "e")
                .replaceAll("[ìíịỉĩ]", "i")
                .replaceAll("[òóọỏõôồốộổỗơờớợởỡ]", "o")
                .replaceAll("[ùúụủũưừứựửữ]", "u")
                .replaceAll("[ỳýỵỷỹ]", "y")
                .replaceAll("[đ]", "d")
                .replaceAll("[ÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴ]", "A")
                .replaceAll("[ÈÉẸẺẼÊỀẾỆỂỄ]", "E")
                .replaceAll("[ÌÍỊỈĨ]", "I")
                .replaceAll("[ÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠ]", "O")
                .replaceAll("[ÙÚỤỦŨƯỪỨỰỬỮ]", "U")
                .replaceAll("[ỲÝỴỶỸ]", "Y")
                .replaceAll("[Đ]", "D");
        
        // Loại bỏ ký tự đặc biệt, chỉ giữ chữ, số, khoảng trắng
        normalized = normalized.replaceAll("[^a-zA-Z0-9\\s]", "");
        
        // Giới hạn độ dài
        if (normalized.length() > 255) {
            normalized = normalized.substring(0, 255);
        }
        
        return normalized.trim();
    }
    
    /**
     * Verify checksum từ VNPAY return
     */
    public static boolean verifyChecksum(Map<String, String> params, String vnp_SecureHash) {
        try {
            // Loại bỏ vnp_SecureHash khỏi params
            Map<String, String> paramsForHash = new HashMap<>(params);
            paramsForHash.remove("vnp_SecureHash");
            
            // Sort và build hash/query string (theo mẫu VNPAY)
            List<String> fieldNames = new ArrayList<>(paramsForHash.keySet());
            Collections.sort(fieldNames);
            
            StringBuilder hashData = new StringBuilder();
            for (int i = 0; i < fieldNames.size(); i++) {
                String fieldName = fieldNames.get(i);
                String fieldValue = paramsForHash.get(fieldName);
                if (fieldValue == null || fieldValue.isEmpty()) {
                    continue;
                }
                // VNPAY mẫu: fieldName giữ nguyên, fieldValue URLEncode US_ASCII
                hashData.append(fieldName);
                hashData.append('=');
                hashData.append(URLEncoder.encode(fieldValue, StandardCharsets.US_ASCII.toString()));
                if (i < fieldNames.size() - 1) {
                    hashData.append('&');
                }
            }
            
            String calculatedHash = hmacSHA512(VnpayConfig.vnp_HashSecret, hashData.toString());
            
            return calculatedHash != null && calculatedHash.equalsIgnoreCase(vnp_SecureHash);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}

