package com.linhkien_pc.linhkien_pc_backend.payment.service;

import com.linhkien_pc.linhkien_pc_backend.order.entity.Order;
import com.linhkien_pc.linhkien_pc_backend.order.repository.OrderRepository;
import com.linhkien_pc.linhkien_pc_backend.payment.entity.Payment;
import com.linhkien_pc.linhkien_pc_backend.payment.repository.PaymentRepository;
import com.linhkien_pc.linhkien_pc_backend.payment.service.adapter.PaymentGatewayAdapter;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final Map<String, PaymentGatewayAdapter> paymentAdapters; // Dùng Map thay List

    // Sửa Constructor
    public PaymentService(PaymentRepository paymentRepository, OrderRepository orderRepository, List<PaymentGatewayAdapter> adapters) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        // Chuyển List thành Map để dễ dàng truy cập bằng tên (VD: "VNPAY")
        this.paymentAdapters = adapters.stream()
                .collect(Collectors.toMap(PaymentGatewayAdapter::getPaymentMethodName, Function.identity()));
    }

    // 1. Tìm Adapter
    private PaymentGatewayAdapter findAdapter(String paymentMethod) {
        PaymentGatewayAdapter adapter = paymentAdapters.get(paymentMethod.toUpperCase());
        if (adapter == null) {
            throw new IllegalArgumentException("Phương thức thanh toán không được hỗ trợ: " + paymentMethod);
        }
        return adapter;
    }

    // 2. Tạo giao dịch thanh toán (Cập nhật: Thêm HttpServletRequest)
    @Transactional
    public String createPayment(Order order, String paymentMethod, HttpServletRequest request) throws Exception {
        Payment payment = Payment.builder()
                .order(order)
                .amount(order.getTotalAmount())
                .paymentMethod(paymentMethod)
                .paymentStatus("PENDING")
                .build();
        paymentRepository.save(payment);

        if ("COD".equalsIgnoreCase(paymentMethod)) {
            order.setOrderStatus("PROCESSING"); 
            orderRepository.save(order);
            return "/payment/cod/success";
        }

        PaymentGatewayAdapter adapter = findAdapter(paymentMethod);
        // Truyền request vào adapter
        return adapter.createPaymentUrl(order, request); 
    }

    // 3. Xử lý Callback
    @Transactional
    public void handlePaymentCallback(String paymentMethod, HttpServletRequest request) throws Exception {
        PaymentGatewayAdapter adapter = findAdapter(paymentMethod);
        
        Map<String, Object> callbackData = adapter.handlePaymentCallback(request);
        
        String orderCode = (String) callbackData.get("orderCode");
        String status = (String) callbackData.get("status");

        Order order = orderRepository.findByOrderCodeAndShippingAddressPhoneNumber(orderCode, null) // Bỏ qua phone
                 .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng: " + orderCode));
        Payment payment = paymentRepository.findByOrderId(order.getId())
                 .orElseThrow(() -> new RuntimeException("Không tìm thấy thanh toán cho đơn hàng: " + orderCode));

        if ("SUCCESS".equals(status)) {
            payment.setPaymentStatus("SUCCESS");
            payment.setPaidAt(java.time.ZonedDateTime.now());
            order.setOrderStatus("PROCESSING"); 
        } else {
            payment.setPaymentStatus("FAILED");
            order.setOrderStatus("PAYMENT_FAILED"); 
        }

        paymentRepository.save(payment);
        orderRepository.save(order);
    }
}