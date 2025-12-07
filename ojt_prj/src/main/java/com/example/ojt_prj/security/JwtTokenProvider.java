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
import java.util.ArrayList;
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
        // ✅ PARSE TOKEN KHÔNG VALIDATE SIGNATURE
        // API Gateway đã validate token rồi, backend chỉ cần parse để lấy user info
        try {
            // Parse token không validate signature (dùng parseClaimsJwt thay vì parseClaimsJws)
            Claims claims = Jwts.parser()
                    .build()
                    .parseClaimsJwt(token)  // parseClaimsJwt = parse không validate signature
                    .getBody();

            String userId = claims.getSubject();
            if (userId == null) {
                log.error("!!! GetAuthentication ERROR: User ID (sub) not found in JWT");
                return null;
            }

            // ✅ ĐỌC COGNITO GROUPS (groups = roles trong hệ thống)
            @SuppressWarnings("unchecked")
            List<String> cognitoGroups = Optional.ofNullable(
                    (List<String>) claims.get("cognito:groups", List.class)
            ).orElse(Collections.emptyList());

            // ✅ ĐỌC ROLES (nếu có, từ internal token)
            @SuppressWarnings("unchecked")
            List<String> roles = Optional.ofNullable(
                    (List<String>) claims.get("roles", List.class)
            ).orElse(Collections.emptyList());

            // ✅ KẾT HỢP CẢ HAI: Cognito groups và internal roles
            List<String> allRoles = new ArrayList<>();
            allRoles.addAll(cognitoGroups);  // Cognito groups = roles
            allRoles.addAll(roles);          // Internal roles (nếu có)

            // ✅ NORMALIZE VÀ VALIDATE ROLES
            // Chỉ chấp nhận 3 roles: admin, coach, customer
            List<GrantedAuthority> authorities = allRoles.stream()
                    .map(role -> {
                        // Normalize role (chỉ chấp nhận admin, coach, customer)
                        String validRole = Roles.normalizeRole(role);
                        
                        if (validRole == null) {
                            // Nếu role không hợp lệ, log warning và bỏ qua
                            log.warn("Invalid role '{}' for user {}. Only 'admin', 'coach', 'customer' are allowed.", 
                                    role, userId);
                            return null;
                        }
                        
                        return new SimpleGrantedAuthority(validRole);
                    })
                    .filter(authority -> authority != null) // Bỏ qua roles không hợp lệ
                    .distinct() // Loại bỏ duplicate
                    .collect(Collectors.toList());

            log.info("User {} has roles/groups: {} -> normalized to: {}", 
                    userId, allRoles, 
                    authorities.stream().map(GrantedAuthority::getAuthority).collect(Collectors.toList()));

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

    // ✅ DEPRECATED: Không cần validate token nữa
    // API Gateway đã validate rồi, backend chỉ cần parse để lấy user info
    // Method này giữ lại để tương thích, nhưng luôn return true
    @Deprecated
    public boolean validateToken(String token) {
        // Không validate nữa - API Gateway đã validate rồi
        // Chỉ kiểm tra format cơ bản
        if (token == null || token.trim().isEmpty()) {
            return false;
        }
        
        // Kiểm tra format JWT cơ bản (có 3 phần)
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            log.warn("Invalid JWT format: expected 3 parts, got {}", parts.length);
            return false;
        }
        
        return true;
    }
}