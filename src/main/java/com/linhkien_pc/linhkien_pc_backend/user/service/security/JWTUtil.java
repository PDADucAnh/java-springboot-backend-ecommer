package com.linhkien_pc.linhkien_pc_backend.user.service.security;

import com.linhkien_pc.linhkien_pc_backend.user.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
// import io.jsonwebtoken.SignatureAlgorithm; // <-- KHÔNG CẦN NỮA
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey; // <-- THAY ĐỔI QUAN TRỌNG
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class JWTUtil {

    @Value("${jwt.secret.key}")
    private String secretKey;

    @Value("${jwt.expiration.time}")
    private long jwtExpirationTime;

    // Tạo Key an toàn (thay vì Key)
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes());
    }

    // Trích xuất email từ token
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // Trích xuất ngày hết hạn
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    // Hàm chung để trích xuất thông tin
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    // --- SỬA LỖI LỚN (Dòng 49) ---
    // Sử dụng cú pháp parser() mới, không dùng parserBuilder()
    private Claims extractAllClaims(String token) {
        return Jwts.parser() // Sửa từ parserBuilder()
                .verifyWith(getSigningKey()) // Sửa từ setSigningKey()
                .build()
                .parseSignedClaims(token) // Sửa từ parseClaimsJws()
                .getPayload(); // Sửa từ getBody()
    }

    // Kiểm tra token hết hạn
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    // Tạo token
    public String generateToken(User userDetails) {
        Map<String, Object> claims = new HashMap<>();
        // Thêm các thông tin tùy chỉnh vào payload
        claims.put("roles", userDetails.getRoles());
        claims.put("userId", userDetails.getId());
        
        return createToken(claims, userDetails.getEmail());
    }

    // --- SỬA TẤT CẢ CÁC CẢNH BÁO DEPRECATED (Dòng 69-74) ---
    private String createToken(Map<String, Object> claims, String subject) {
        Date now = new Date(System.currentTimeMillis());
        Date expirationDate = new Date(now.getTime() + jwtExpirationTime);

        // Sử dụng cú pháp builder hiện đại
        return Jwts.builder()
                .claims(claims) // Sửa từ setClaims()
                .subject(subject) // Sửa từ setSubject()
                .issuedAt(now) // Sửa từ setIssuedAt()
                .expiration(expirationDate) // Sửa từ setExpiration()
                .signWith(getSigningKey()) // Sửa từ signWith(key, alg)
                .compact();
    }

    // Validate token
    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }
}