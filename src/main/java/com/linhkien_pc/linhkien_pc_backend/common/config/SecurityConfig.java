package com.linhkien_pc.linhkien_pc_backend.common.config;

import com.linhkien_pc.linhkien_pc_backend.user.service.UserService;
import com.linhkien_pc.linhkien_pc_backend.user.service.security.JWTFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // Kích hoạt @PreAuthorize
@RequiredArgsConstructor
public class SecurityConfig {

    private final JWTFilter jwtFilter;
    private final UserService userService;

    // Bean Mã hóa Mật khẩu
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Bean Quản lý Xác thực
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // Cấu hình chuỗi lọc bảo mật
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 1. Vô hiệu hóa CSRF
            .csrf(csrf -> csrf.disable())
            
            // 2. Cấu hình CORS
            .cors(cors -> cors.configurationSource(request -> {
                var corsConfig = new org.springframework.web.cors.CorsConfiguration();
                corsConfig.setAllowedOrigins(List.of("*")); 
                corsConfig.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
                corsConfig.setAllowedHeaders(List.of("*"));
                return corsConfig;
            }))
            
            // 3. Phân quyền API (Authorization)
            .authorizeHttpRequests(authz -> authz
                // Các API Công khai (Public)
                .requestMatchers("/api/v1/auth/**").permitAll() // Đăng nhập, Đăng ký, Quên MK
                .requestMatchers(HttpMethod.GET, "/api/v1/products/**").permitAll() // Xem sản phẩm
                .requestMatchers(HttpMethod.GET, "/api/v1/categories/**").permitAll() // Xem danh mục
                .requestMatchers("/api/v1/orders/lookup").permitAll() // Tra cứu đơn hàng
                
                // --- SỬA LỖI 403 (Swagger) TẠI ĐÂY ---
                .requestMatchers(
                    "/swagger-ui.html",      // File HTML chính
                    "/swagger-ui/**",      // Các tài nguyên (js, css)
                    "/v3/api-docs/**",     // Dữ liệu JSON của API
                    "/api-docs/**"         // (Dự phòng)
                ).permitAll()
                // --- Kết thúc sửa lỗi ---

                // Các API Admin
                .requestMatchers("/api/v1/admin/**").hasAnyRole("ADMIN", "MANAGER", "MODERATOR")
                
                // Tất cả các API còn lại yêu cầu xác thực (Authenticated)
                .anyRequest().authenticated()
            )
            
            // 4. Quản lý phiên (STATELESS vì dùng JWT)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            // 5. Thêm JWT Filter
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
            
            // 6. Cấu hình UserDetailsService
            .userDetailsService(userService);

        return http.build();
    }
}