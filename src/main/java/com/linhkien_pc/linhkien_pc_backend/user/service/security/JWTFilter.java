package com.linhkien_pc.linhkien_pc_backend.user.service.security;

import com.linhkien_pc.linhkien_pc_backend.user.entity.User;
import com.linhkien_pc.linhkien_pc_backend.user.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull; // <--- THÊM IMPORT NÀY
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JWTFilter extends OncePerRequestFilter {

    private final JWTUtil jwtUtil;
    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request, // <--- SỬA LỖI 1
            @NonNull HttpServletResponse response, // <--- SỬA LỖI 2
            @NonNull FilterChain filterChain) // <--- SỬA LỖI 3
            throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userEmail;

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        jwt = authHeader.substring(7); // Bỏ "Bearer "
        userEmail = jwtUtil.extractUsername(jwt);

        // Nếu email tồn tại và chưa được xác thực
        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            
            // Tải User từ Database
            User user = this.userRepository.findByEmail(userEmail)
                    .orElse(null); // (Nên dùng UserDetailsService)

            if (user != null && jwtUtil.validateToken(jwt, user)) {
                // Tạo đối tượng xác thực
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        user, // Principal (quan trọng: lưu cả đối tượng User)
                        null,
                        user.getAuthorities()
                );
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                
                // Đặt vào SecurityContext
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        filterChain.doFilter(request, response);
    }
}