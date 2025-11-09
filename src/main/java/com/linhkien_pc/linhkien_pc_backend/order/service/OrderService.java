package com.linhkien_pc.linhkien_pc_backend.order.service;

// (Các import khác của bạn)
import com.linhkien_pc.linhkien_pc_backend.catalog.service.InventoryService;
import com.linhkien_pc.linhkien_pc_backend.common.exception.ResourceNotFoundException;
import com.linhkien_pc.linhkien_pc_backend.order.entity.*;
import com.linhkien_pc.linhkien_pc_backend.order.payload.CheckoutRequestDTO;
import com.linhkien_pc.linhkien_pc_backend.order.repository.OrderRepository;
import com.linhkien_pc.linhkien_pc_backend.user.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

// Import quan trọng bị thiếu
import java.util.List; // <--- THÊM DÒNG NÀY
import com.linhkien_pc.linhkien_pc_backend.catalog.entity.Product; // <--- THÊM DÒNG NÀY
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final InventoryService inventoryService; 
    // (Inject PaymentService nếu cần)

    @Transactional 
    public Order placeOrder(User user, CheckoutRequestDTO checkoutDTO) {
        
        ShoppingCart cart = cartService.getOrCreateCart(user);
        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new IllegalStateException("Giỏ hàng trống!");
        }

        Order order = new Order();
        order.setUser(user);
        order.setOrderCode(UUID.randomUUID().toString().substring(0, 8).toUpperCase()); 
        order.setOrderStatus("PENDING"); 
        order.setShippingAddress(checkoutDTO.getShippingAddress()); 

        Set<OrderItem> orderItems = new HashSet<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();
            int quantity = cartItem.getQuantity();

            inventoryService.checkAndSubtractStock(product, quantity);

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .productName(product.getName()) 
                    .quantity(quantity)
                    .priceAtPurchase(product.getDiscountedPrice()) 
                    .build();
            
            orderItems.add(orderItem);
            totalAmount = totalAmount.add(orderItem.getPriceAtPurchase().multiply(new BigDecimal(quantity)));
        }

        order.setItems(orderItems);
        order.setTotalAmount(totalAmount);
        
        Order savedOrder = orderRepository.save(order);

        // paymentService.createPayment(savedOrder, checkoutDTO.getPaymentMethod());

        cartService.clearCart(user);

        return savedOrder;
    }

    // Lấy lịch sử đơn hàng
    // Đảm bảo kiểu trả về là List<Order> (chính xác như dòng 104)
    public List<Order> getOrderHistory(User user) {
        return orderRepository.findByUserId(user.getId());
    }

    // Tra cứu đơn hàng (cho khách)
    public Order lookupOrder(String orderCode, String phoneNumber) {
        return orderRepository.findByOrderCodeAndShippingAddressPhoneNumber(orderCode, phoneNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "code", orderCode));
    }
}