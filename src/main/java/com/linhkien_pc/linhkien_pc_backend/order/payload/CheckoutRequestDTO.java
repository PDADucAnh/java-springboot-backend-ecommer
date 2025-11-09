package com.linhkien_pc.linhkien_pc_backend.order.payload;

import com.linhkien_pc.linhkien_pc_backend.order.entity.ShippingAddress;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CheckoutRequestDTO {

    // Gửi thông tin địa chỉ mới (hoặc có thể gửi ID địa chỉ đã lưu)
    @NotNull
    @Valid // Đảm bảo các trường bên trong ShippingAddress cũng được validate
    private ShippingAddress shippingAddress;

    @NotBlank(message = "Phương thức thanh toán không được để trống")
    private String paymentMethod; // (VD: "COD", "VNPAY")
}