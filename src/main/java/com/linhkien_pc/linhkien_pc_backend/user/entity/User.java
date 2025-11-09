package com.linhkien_pc.linhkien_pc_backend.user.entity;

import com.linhkien_pc.linhkien_pc_backend.order.entity.Order; // <--- Import
import com.linhkien_pc.linhkien_pc_backend.order.entity.ShoppingCart; // <--- Import
import com.linhkien_pc.linhkien_pc_backend.review.entity.Review; // <--- Import
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.ZonedDateTime;
import java.util.Set;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.stream.Collectors;

@Data 
@Builder 
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "users") 
public class User implements UserDetails { 

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
     // Không bao giờ trả về mật khẩu trong API
    private String password; 

    private String fullName;
    private String phoneNumber;

    @ElementCollection(targetClass = Role.class, fetch = FetchType.EAGER)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    private Set<Role> roles;

     // Không trả về token trong API
    private String resetPasswordToken;
     // Không trả về ngày hết hạn
    private ZonedDateTime tokenExpiryDate;

    // --- SỬA LỖI 500 SWAGGER TẠI ĐÂY ---
    // Ngăn Swagger quét các mối quan hệ này (gây ra vòng lặp)

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    @JsonManagedReference // <--- THÊM VÀO ĐÂY
    private Set<Order> orders;

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    @JsonManagedReference // <--- THÊM VÀO ĐÂY
    private Set<Review> reviews;

    @OneToOne(mappedBy = "user", fetch = FetchType.LAZY)
    private ShoppingCart shoppingCart;
    
    // --- Kết thúc sửa lỗi ---

    private ZonedDateTime createdAt;
    private ZonedDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = ZonedDateTime.now();
        updatedAt = ZonedDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = ZonedDateTime.now();
    }

    // --- Triển khai các phương thức của UserDetails ---

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority(role.name()))
                .collect(Collectors.toList());
    }

    @Override
    public String getUsername() {
        return email; 
    }

    @Override
     // Bỏ qua các trường này khi serialize
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    
    public boolean isEnabled() {
        return true;
    }
}