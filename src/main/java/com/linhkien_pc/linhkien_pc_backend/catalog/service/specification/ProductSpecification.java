package com.linhkien_pc.linhkien_pc_backend.catalog.service.specification;

import com.linhkien_pc.linhkien_pc_backend.catalog.entity.*;
import com.linhkien_pc.linhkien_pc_backend.catalog.payload.ProductSearchCriteria;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Component
public class ProductSpecification {

    public Specification<Product> filterByCriteria(ProductSearchCriteria criteria) {
        // Root<Product> root: Đại diện cho bảng 'products'
        // CriteriaQuery<?> query: Câu truy vấn
        // CriteriaBuilder cb: Công cụ để xây dựng các điều kiện (Predicate)
        return (Root<Product> root, CriteriaQuery<?> query, CriteriaBuilder cb) -> {
            
            List<Predicate> predicates = new ArrayList<>();

            // 1. Lọc theo Keyword (tên sản phẩm)
            if (StringUtils.hasText(criteria.getKeyword())) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + criteria.getKeyword().toLowerCase() + "%"));
            }

            // 2. Lọc theo Khoảng giá
            if (criteria.getMinPrice() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("discountedPrice"), criteria.getMinPrice()));
            }
            if (criteria.getMaxPrice() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("discountedPrice"), criteria.getMaxPrice()));
            }

            // 3. Lọc theo Hãng (Manufacturer)
            if (criteria.getManufacturers() != null && !criteria.getManufacturers().isEmpty()) {
                Join<Product, Manufacturer> manufacturerJoin = root.join("manufacturer");
                predicates.add(manufacturerJoin.get("slug").in(criteria.getManufacturers()));
            }

            // 4. Lọc theo Danh mục (Category)
            if (StringUtils.hasText(criteria.getCategorySlug())) {
                Join<Product, Category> categoryJoin = root.join("category");
                predicates.add(cb.equal(categoryJoin.get("slug"), criteria.getCategorySlug()));
            }

            // 5. Lọc theo Thuộc tính Kỹ thuật (EAV - Phần phức tạp nhất)
            if (criteria.getAttributes() != null && !criteria.getAttributes().isEmpty()) {
                for (ProductSearchCriteria.AttributeFilter filter : criteria.getAttributes()) {
                    // Subquery để kiểm tra sự tồn tại của thuộc tính
                    Subquery<Long> subquery = query.subquery(Long.class);
                    Root<ProductAttributeValue> attrValueRoot = subquery.from(ProductAttributeValue.class);
                    Join<ProductAttributeValue, ProductAttribute> attrJoin = attrValueRoot.join("attribute");
                    
                    subquery.select(attrValueRoot.get("id"))
                        .where(
                            cb.equal(attrValueRoot.get("product"), root.get("id")), // Liên kết với sản phẩm chính
                            cb.equal(attrJoin.get("name"), filter.getKey()), // Tên thuộc tính (VD: "Chipset")
                            cb.equal(attrValueRoot.get("value"), filter.getValue()) // Giá trị (VD: "Z790")
                        );
                    
                    // Thêm điều kiện EXISTS
                    predicates.add(cb.exists(subquery));
                }
            }
            
            // Kết hợp tất cả điều kiện bằng mệnh đề AND
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}