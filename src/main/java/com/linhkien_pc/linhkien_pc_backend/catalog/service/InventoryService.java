package com.linhkien_pc.linhkien_pc_backend.catalog.service;

import com.linhkien_pc.linhkien_pc_backend.catalog.entity.Inventory;
import com.linhkien_pc.linhkien_pc_backend.catalog.entity.Product;
import com.linhkien_pc.linhkien_pc_backend.catalog.repository.InventoryRepository;
import com.linhkien_pc.linhkien_pc_backend.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor // Tự động tiêm (inject) InventoryRepository
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    // Lấy tồn kho của một sản phẩm
    public Inventory getInventoryByProduct(Product product) {
        return inventoryRepository.findByProduct(product)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory", "product_id", product.getId()));
    }

    // Hàm quan trọng: Kiểm tra và Trừ tồn kho
    // @Transactional đảm bảo rằng nếu có lỗi, giao dịch sẽ bị rollback
    @Transactional
    public void checkAndSubtractStock(Product product, int quantityToSubtract) {
        Inventory inventory = getInventoryByProduct(product);

        if (inventory.getStockQuantity() < quantityToSubtract) {
            throw new IllegalArgumentException("Không đủ số lượng tồn kho cho sản phẩm: " + product.getName());
        }

        inventory.setStockQuantity(inventory.getStockQuantity() - quantityToSubtract);
        inventoryRepository.save(inventory);
    }
    
    // Hoàn trả tồn kho (khi đơn hàng bị hủy)
    @Transactional
    public void addStock(Product product, int quantityToAdd) {
        Inventory inventory = getInventoryByProduct(product);
        inventory.setStockQuantity(inventory.getStockQuantity() + quantityToAdd);
        inventoryRepository.save(inventory);
    }
}