package com.example.ojt_prj.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException; // Vẫn cần import này
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class JwtTokenProvider {

    private static final Logger log = LoggerFactory.getLogger(JwtTokenProvider.class);

    private final SecretKey key;
    private final long expirationInMs;

    // Constructor giữ nguyên, cách đọc key đã đúng
    public JwtTokenProvider(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration-in-ms}") long expirationInMs
    ) {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.expirationInMs = expirationInMs;
    }

    public Authentication getAuthentication(String token) {
        // ✅ SỬA LẠI: Dùng cú pháp cũ Jwts.parser()
        try {
            Claims claims = Jwts.parser() // Sử dụng parser()
                    .setSigningKey(key) // Giữ nguyên
                    // .build() // Bỏ .build()
                    .parseClaimsJws(token) // Dùng parseClaimsJws()
                    .getBody();

            String userId = claims.getSubject();
            if (userId == null) {
                log.error("!!! GetAuthentication ERROR: User ID (sub) not found in JWT");
                return null;
            }

            // Xử lý roles an toàn
            List<String> roles = Optional.ofNullable(claims.get("roles", List.class)).orElse(Collections.emptyList());
            List<GrantedAuthority> authorities = roles.stream()
                    .map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toList());

            UserPrincipal principal = new UserPrincipal(userId, authorities);

            log.info("Successfully parsed token for user: {}", userId);
            return new UsernamePasswordAuthenticationToken(principal, token, authorities);

        } catch (SignatureException ex) {
            log.error("!!! GetAuthentication ERROR: Invalid JWT signature: {}", ex.getMessage());
        } catch (MalformedJwtException ex) {
            log.error("!!! GetAuthentication ERROR: Invalid JWT token: {}", ex.getMessage());
        } catch (ExpiredJwtException ex) {
            log.error("!!! GetAuthentication ERROR: Expired JWT token: {}", ex.getMessage());
        } catch (UnsupportedJwtException ex) {
            log.error("!!! GetAuthentication ERROR: Unsupported JWT token: {}", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            log.error("!!! GetAuthentication ERROR: JWT claims string is empty or invalid: {}", ex.getMessage());
        } catch (Exception e) { // Bắt các lỗi khác
            log.error("!!! GetAuthentication ERROR: Unexpected error parsing JWT: {}", e.getMessage(), e);
        }
        return null; // Trả về null nếu có bất kỳ lỗi nào
    }

    // CreateToken giữ nguyên
    public String createToken(String userId, List<String> roles) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expirationInMs);

        return Jwts.builder()
                .setSubject(userId)
                .claim("roles", roles)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(key)
                .compact();
    }

    // Sửa lại validateToken cho cú pháp cũ
    public boolean validateToken(String token) {
        try {
            // ✅ SỬA LẠI: Dùng cú pháp cũ Jwts.parser()
            Jwts.parser() // Sử dụng parser()
                    .setSigningKey(key) // Giữ nguyên
                    // .build() // Bỏ .build()
                    .parseClaimsJws(token); // Dùng parseClaimsJws()
            return true;
        } catch (SignatureException ex) {
            log.error("Invalid JWT signature");
        } catch (MalformedJwtException ex) {
            log.error("Invalid JWT token");
        } catch (ExpiredJwtException ex) {
            log.error("Expired JWT token");
        } catch (UnsupportedJwtException ex) {
            log.error("Unsupported JWT token");
        } catch (IllegalArgumentException ex) {
            log.error("JWT claims string is empty.");
        } catch (Exception e) { // Bắt lỗi chung phòng trường hợp khác
            log.error("Token validation failed unexpectedly: {}", e.getMessage());
        }
        return false;
    }
}