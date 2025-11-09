package com.linhkien_pc.linhkien_pc_backend.catalog.service;

import com.linhkien_pc.linhkien_pc_backend.catalog.entity.Category;
import com.linhkien_pc.linhkien_pc_backend.catalog.payload.CategoryDTO;
import com.linhkien_pc.linhkien_pc_backend.catalog.repository.CategoryRepository;
import com.linhkien_pc.linhkien_pc_backend.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper; 
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects; // Import thêm Objects

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ModelMapper modelMapper; // Inject ModelMapper

    /**
     * Lấy tất cả danh mục
     */
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    /**
     * Tạo danh mục mới (Logic được chuyển từ Controller vào đây)
     */
    @Transactional
    public Category createCategory(CategoryDTO categoryDTO) {
        
        // --- SỬA LỖI CẢNH BÁO 2 (Dòng 45) ---
        // Chúng ta sử dụng Objects.requireNonNull để đảm bảo với trình biên dịch
        // rằng 'category' sẽ không bao giờ null sau khi map.
        Category category = Objects.requireNonNull(
            modelMapper.map(categoryDTO, Category.class),
            "Không thể chuyển đổi CategoryDTO thành Entity."
        );

        // (Xử lý logic slug hóa tên ở đây nếu cần)
        // category.setSlug(Slugify.slugify(categoryDTO.getName()));

        // --- SỬA LỖI CẢNH BÁO 1 (Dòng 40) ---
        // 1. Lấy parentId ra một biến riêng
        Long parentId = categoryDTO.getParentId();

        // 2. Kiểm tra biến đó
        if (parentId != null) {
            Category parent = categoryRepository.findById(parentId)
                    // 3. Sử dụng biến 'parentId' trong thông báo lỗi
                    .orElseThrow(() -> new ResourceNotFoundException("Parent Category", "id", parentId));
            category.setParent(parent);
        }

        // Bây giờ việc lưu 'category' đã an toàn
        return categoryRepository.save(category);
    }
    
    // (Thêm các logic Update/Delete ở đây...)
}