package com.linhkien_pc.linhkien_pc_backend.order.service;

import com.linhkien_pc.linhkien_pc_backend.catalog.entity.Product;
import com.linhkien_pc.linhkien_pc_backend.catalog.repository.ProductRepository;
import com.linhkien_pc.linhkien_pc_backend.common.exception.ResourceNotFoundException;
import com.linhkien_pc.linhkien_pc_backend.order.entity.CartItem;
import com.linhkien_pc.linhkien_pc_backend.order.entity.ShoppingCart;
import com.linhkien_pc.linhkien_pc_backend.order.repository.CartItemRepository; // <--- ĐÃ THÊM
import com.linhkien_pc.linhkien_pc_backend.order.repository.CartRepository;
import com.linhkien_pc.linhkien_pc_backend.user.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final CartItemRepository cartItemRepository; // <--- ĐÃ THÊM

    // Lấy giỏ hàng, nếu chưa có thì tạo mới
    @Transactional
    public ShoppingCart getOrCreateCart(User user) {
        return cartRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    ShoppingCart newCart = ShoppingCart.builder().user(user).build();
                    return cartRepository.save(newCart);
                });
    }

    // Thêm vào giỏ hàng
    @Transactional
    public ShoppingCart addToCart(User user, Long productId, int quantity) {
        ShoppingCart cart = getOrCreateCart(user);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        // Kiểm tra xem sản phẩm đã có trong giỏ hàng chưa
        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst();

        if (existingItem.isPresent()) {
            // Cập nhật số lượng
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + quantity);
            cartItemRepository.save(item); // Lưu lại thay đổi
        } else {
            // Thêm mới
            CartItem newItem = CartItem.builder()
                    .shoppingCart(cart)
                    .product(product)
                    .quantity(quantity)
                    .build();
            cart.getItems().add(cartItemRepository.save(newItem)); // <--- ĐÃ SỬA
        }

        return cart; // Trả về giỏ hàng (không cần save(cart) vì cartItemRepository đã save)
    }
    
    // (Triển khai thêm logic Xóa, Cập nhật số lượng...)
    
    @Transactional
    public void clearCart(User user) {
         ShoppingCart cart = getOrCreateCart(user);
         cartItemRepository.deleteAll(cart.getItems()); // Xóa tất cả item <--- ĐÃ SỬA
         cart.getItems().clear();
         cartRepository.save(cart);
    }
}