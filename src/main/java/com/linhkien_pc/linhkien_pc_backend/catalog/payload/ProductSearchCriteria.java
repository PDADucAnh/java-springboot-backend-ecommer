package com.linhkien_pc.linhkien_pc_backend.catalog.payload;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductSearchCriteria {

    // Tiêu chí tìm kiếm chung
    private String keyword; // Tìm theo tên, mô tả...

    // Lọc theo danh mục (VD: cpu, ram)
    private String categorySlug;

    // Lọc theo hãng (VD: intel, asus)
    private List<String> manufacturers;

    // Lọc theo giá
    private BigDecimal minPrice;
    private BigDecimal maxPrice;

    // Lọc theo thuộc tính kỹ thuật (EAV)
    private List<AttributeFilter> attributes;

    // Lọc theo trạng thái
    private String status;
    
    // Dùng cho Sắp xếp
    private String sortBy = "createdAt"; // Mặc định sắp xếp theo ngày tạo
    private String sortOrder = "DESC"; // Mặc định mới nhất

    @Data
    public static class AttributeFilter {
        private String key; // Tên thuộc tính (VD: "Chipset")
        private String value; // Giá trị (VD: "Z790")
    }
}