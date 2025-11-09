package com.linhkien_pc.linhkien_pc_backend.catalog.service;

import java.util.Objects;
import com.linhkien_pc.linhkien_pc_backend.catalog.entity.Manufacturer;
import com.linhkien_pc.linhkien_pc_backend.catalog.payload.ManufacturerDTO;
import com.linhkien_pc.linhkien_pc_backend.catalog.repository.ManufacturerRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ManufacturerService {

    private final ManufacturerRepository manufacturerRepository;
    private final ModelMapper modelMapper; // Dùng để chuyển DTO -> Entity

    /**
     * Lấy tất cả hãng sản xuất
     */
    public List<Manufacturer> getAllManufacturers() {
        return manufacturerRepository.findAll();
    }

    /**
     * Tạo hãng sản xuất mới (Logic được chuyển từ Controller vào đây)
     */
    @Transactional
    public Manufacturer createManufacturer(ManufacturerDTO manufacturerDTO) {
// Sửa lỗi: Thêm Objects.requireNonNull
        Manufacturer manufacturer = Objects.requireNonNull(
            modelMapper.map(manufacturerDTO, Manufacturer.class),
            "Không thể chuyển đổi ManufacturerDTO thành Entity."
        );
        // (Xử lý logic tạo slug cho URL ở đây nếu cần)
        // manufacturer.setSlug(Slugify.slugify(manufacturerDTO.getName()));

        return manufacturerRepository.save(manufacturer);
    }

    // (Thêm các logic Update/Delete ở đây...)
}