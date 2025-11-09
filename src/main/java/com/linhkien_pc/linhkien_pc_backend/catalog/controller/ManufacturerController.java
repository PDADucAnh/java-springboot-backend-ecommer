package com.linhkien_pc.linhkien_pc_backend.catalog.controller;

import com.linhkien_pc.linhkien_pc_backend.catalog.entity.Manufacturer;
// Import Service và DTO
import com.linhkien_pc.linhkien_pc_backend.catalog.payload.ManufacturerDTO;
import com.linhkien_pc.linhkien_pc_backend.catalog.service.ManufacturerService;

import jakarta.validation.Valid; // Thêm Valid
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;



@RestController
@RequestMapping("/api/v1/manufacturers")
@RequiredArgsConstructor
public class ManufacturerController {

    // --- ĐÃ SỬA LỖI ---
    // Inject Service thay vì Repository
    private final ManufacturerService manufacturerService;

    /**
     * API CÔNG KHAI (Public): Lấy tất cả hãng sản xuất.
     */
    @GetMapping
    public ResponseEntity<List<Manufacturer>> getAllManufacturers() {
        // Gọi Service
        List<Manufacturer> manufacturers = manufacturerService.getAllManufacturers();
        return ResponseEntity.ok(manufacturers);
    }

    /**
     * API ADMIN: Tạo hãng sản xuất mới.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<Manufacturer> createManufacturer(@Valid @RequestBody ManufacturerDTO manufacturerDTO) {
        // Gọi Service (sử dụng DTO)
        Manufacturer savedManufacturer = manufacturerService.createManufacturer(manufacturerDTO);
        return ResponseEntity.status(201).body(savedManufacturer);
    }
}