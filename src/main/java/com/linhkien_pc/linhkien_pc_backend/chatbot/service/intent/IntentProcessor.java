package com.linhkien_pc.linhkien_pc_backend.chatbot.service.intent;

import com.linhkien_pc.linhkien_pc_backend.order.service.OrderService;
import com.linhkien_pc.linhkien_pc_backend.catalog.service.ProductService;
import com.linhkien_pc.linhkien_pc_backend.user.entity.User;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class IntentProcessor {

    // (Cảnh báo "never read" ở đây là BÌNH THƯỜNG - sẽ hết khi triển khai TODO)
    private final OrderService orderService;
    private final ProductService productService;

    // Xử lý ý định và trả về một phản hồi nghiệp vụ
    public String processIntent(User user, String intent, Map<String, String> parameters) {
        
        // --- SỬA LỖI 5: Chuyển sang Switch Expression ---
        return switch (intent.toUpperCase()) {
            case "CHECK_ORDER" -> {
                // (TODO: Lỗi 6 - Lấy orderCode từ parameters)
                // Order order = orderService.lookupOrder(orderCode, user.getPhoneNumber());
                // yield "Trạng thái đơn hàng của bạn là: " + order.getOrderStatus();
                yield "Logic kiểm tra đơn hàng đang được xây dựng.";
            }
            case "PRODUCT_INQUIRY" -> {
                // (TODO: Lỗi 7 - Lấy productName từ parameters)
                // Page<Product> products = productService.searchProducts(...)
                // yield "Chúng tôi tìm thấy 5 sản phẩm " + productName;
                yield "Logic tìm kiếm sản phẩm đang được xây dựng.";
            }
            case "ADD_TO_CART" -> {
                // (TODO: Lỗi 8 - Lấy productId từ parameters)
                // cartService.addToCart(user, productId, 1);
                yield "Đã thêm sản phẩm vào giỏ hàng (Logic đang xây dựng).";
            }
            default -> null; // Không phải ý định nghiệp vụ
        };
        // --- Kết thúc sửa lỗi ---
    }
}