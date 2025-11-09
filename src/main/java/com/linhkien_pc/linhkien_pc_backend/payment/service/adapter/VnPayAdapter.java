package com.linhkien_pc.linhkien_pc_backend.payment.service.adapter;

import com.linhkien_pc.linhkien_pc_backend.order.entity.Order;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

@Component
public class VnPayAdapter implements PaymentGatewayAdapter {

    @Value("${payment.vnpay.tmnCode}")
    private String vnpTmnCode;
    
    @Value("${payment.vnpay.hashSecret}")
    private String vnpHashSecret;
    
    @Value("${payment.vnpay.url}")
    private String vnpUrl;

    @Value("${payment.vnpay.returnUrl}")
    private String vnpReturnUrl; // URL Frontend nhận kết quả
    
    @Override
    public String getPaymentMethodName() {
        return "VNPAY";
    }

    @Override
    public String createPaymentUrl(Order order, HttpServletRequest request) throws Exception {
        
        // VNPAY yêu cầu đơn vị tiền tệ là đồng (VNĐ * 100)
        long amount = order.getTotalAmount().longValue() * 100;
        
        Map<String, String> vnp_Params = new HashMap<>();
        vnp_Params.put("vnp_Version", "2.1.0");
        vnp_Params.put("vnp_Command", "pay");
        vnp_Params.put("vnp_TmnCode", vnpTmnCode);
        vnp_Params.put("vnp_Amount", String.valueOf(amount));
        vnp_Params.put("vnp_CurrCode", "VND");
        vnp_Params.put("vnp_TxnRef", order.getOrderCode()); // Mã đơn hàng
        vnp_Params.put("vnp_OrderInfo", "Thanh toan don hang " + order.getOrderCode());
        vnp_Params.put("vnp_OrderType", "other");
        vnp_Params.put("vnp_Locale", "vn");
        vnp_Params.put("vnp_ReturnUrl", vnpReturnUrl);
        
        // Lấy IP từ helper
        vnp_Params.put("vnp_IpAddr", VnPayConfig.getIpAddress(request));

        // Lấy thời gian tạo
        Calendar cld = Calendar.getInstance(TimeZone.getTimeZone("Etc/GMT+7"));
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");
        String vnp_CreateDate = formatter.format(cld.getTime());
        vnp_Params.put("vnp_CreateDate", vnp_CreateDate);
        
        // Thời gian hết hạn
        cld.add(Calendar.MINUTE, 15); // Hết hạn sau 15 phút
        String vnp_ExpireDate = formatter.format(cld.getTime());
        vnp_Params.put("vnp_ExpireDate", vnp_ExpireDate);

        // Sắp xếp và tạo chuỗi hash
        String hashData = VnPayConfig.hashAllFields(vnp_Params);
        
        // Tạo chữ ký
        String vnp_SecureHash = VnPayConfig.hmacSHA512(vnpHashSecret, hashData);

        // Xây dựng URL
        StringBuilder queryUrl = new StringBuilder();
        for (Map.Entry<String, String> entry : vnp_Params.entrySet()) {
            queryUrl.append(URLEncoder.encode(entry.getKey(), StandardCharsets.US_ASCII));
            queryUrl.append('=');
            queryUrl.append(URLEncoder.encode(entry.getValue(), StandardCharsets.US_ASCII));
            queryUrl.append('&');
        }
        
        queryUrl.append("vnp_SecureHash=");
        queryUrl.append(vnp_SecureHash);

        return vnpUrl + "?" + queryUrl.toString();
    }

    @Override
    public Map<String, Object> handlePaymentCallback(HttpServletRequest request) throws Exception {
        Map<String, String> fields = new HashMap<>();
        for (Enumeration<String> params = request.getParameterNames(); params.hasMoreElements();) {
            String fieldName = params.nextElement();
            String fieldValue = request.getParameter(fieldName);
            if ((fieldValue != null) && (fieldValue.length() > 0)) {
                fields.put(fieldName, fieldValue);
            }
        }

        String vnp_SecureHash = request.getParameter("vnp_SecureHash");
        
        // Xóa hash và hashType khỏi map để kiểm tra chữ ký
        fields.remove("vnp_SecureHash");
        fields.remove("vnp_SecureHashType");

        // Sắp xếp và tạo chuỗi hash
        String hashData = VnPayConfig.hashAllFields(fields);
        
        // Tạo lại chữ ký
        String secureHashCheck = VnPayConfig.hmacSHA512(vnpHashSecret, hashData);

        String orderCode = request.getParameter("vnp_TxnRef");
        String responseCode = request.getParameter("vnp_ResponseCode");

        // 1. Kiểm tra chữ ký
        if (secureHashCheck.equals(vnp_SecureHash)) {
            // 2. Kiểm tra mã phản hồi
            if ("00".equals(responseCode)) {
                // Thành công
                return Map.of("status", "SUCCESS", "orderCode", orderCode);
            } else {
                // Thất bại (VD: Hủy, Lỗi)
                return Map.of("status", "FAILED", "orderCode", orderCode);
            }
        } else {
            // Chữ ký không hợp lệ
            throw new SecurityException("Chữ ký VNPAY không hợp lệ!");
        }
    }
}