package com.linhkien_pc.linhkien_pc_backend.catalog.payload;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
// import java.util.List;
import java.util.Map;

@Data
public class ProductCreateRequestDTO {

    @NotBlank(message = "Tên sản phẩm không được để trống")
    private String name;

    @NotBlank(message = "Mô tả ngắn không được để trống")
    private String shortDescription;

    private String longDescription;

    @NotNull(message = "Giá gốc không được để trống")
    @DecimalMin(value = "0.0", message = "Giá phải lớn hơn 0")
    private BigDecimal originalPrice;

    // Giá khuyến mãi (có thể null nếu không giảm giá)
    private BigDecimal discountedPrice;

    @NotBlank(message = "SKU không được để trống")
    private String sku;

    @NotNull(message = "Số lượng tồn kho không được để trống")
    private Integer stockQuantity;

    // --- ID Liên kết ---
    @NotNull(message = "Category ID không được để trống")
    private Long categoryId;

    @NotNull(message = "Manufacturer ID không được để trống")
    private Long manufacturerId;

    // --- Dữ liệu cho Thuộc tính (EAV) ---
    // Key: Tên thuộc tính (VD: "Chipset")
    // Value: Giá trị (VD: "Z790")
    private Map<String, String> attributes;
    // (Có thể thêm List<String> imageUrls nếu cần)
}