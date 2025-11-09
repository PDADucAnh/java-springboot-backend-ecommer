package com.linhkien_pc.linhkien_pc_backend.catalog.payload;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ManufacturerDTO {
    @NotBlank(message = "Tên hãng không được để trống")
    private String name;
    private String logoUrl;
}