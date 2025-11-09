package com.linhkien_pc.linhkien_pc_backend.payment.service.adapter;

import com.linhkien_pc.linhkien_pc_backend.order.entity.Order;
import jakarta.servlet.http.HttpServletRequest; 
import java.util.Map;

public interface PaymentGatewayAdapter {

    String getPaymentMethodName();

    /**
     * Cập nhật: Thêm HttpServletRequest để lấy IP
     */
    String createPaymentUrl(Order order, HttpServletRequest request) throws Exception;

    Map<String, Object> handlePaymentCallback(HttpServletRequest request) throws Exception;
}