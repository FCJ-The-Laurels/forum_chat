package com.example.ojt_prj.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    // This comment is added to force a re-build.
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // ✅ SỬA LỖI: Đặt các đường dẫn công khai lên trước
                        .requestMatchers("/api/v1/auth/**").permitAll() // Cho phép truy cập API đăng nhập/đăng ký
                        .requestMatchers("/internal/api/**").permitAll()
                        .requestMatchers("/ws/**").permitAll()

                        // Yêu cầu xác thực cho các đường dẫn /api/v1/ còn lại
                        .requestMatchers("/api/v1/**").authenticated()

                        // Yêu cầu xác thực cho tất cả các request khác không khớp
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}