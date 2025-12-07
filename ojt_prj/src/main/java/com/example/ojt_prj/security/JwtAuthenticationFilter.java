package com.example.ojt_prj.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // ✅ CHỈ CHECK HEADER - KHÔNG PARSE TOKEN
        // API Gateway đã validate token rồi, backend chỉ cần check header có tồn tại
        String authHeader = request.getHeader("Authorization");
        
        if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
            // Header Authorization có tồn tại và đúng format
            // API Gateway đã validate token rồi, request này đã được authenticated
            // Không cần làm gì thêm, chỉ cần cho request đi tiếp
            logger.debug("Request authenticated by API Gateway - Authorization header present");
        } else {
            // Không có header Authorization
            // API Gateway đã block request này rồi, không đến được backend
            // Nhưng để an toàn, vẫn log warning
            logger.warn("Request without Authorization header reached backend (should not happen if API Gateway is configured correctly)");
        }

        filterChain.doFilter(request, response);
    }
}
