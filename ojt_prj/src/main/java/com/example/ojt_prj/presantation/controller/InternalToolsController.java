package com.example.ojt_prj.presantation.controller; // Đảm bảo đúng package

import com.example.ojt_prj.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/internal/api/v1")
@RequiredArgsConstructor
public class InternalToolsController {

    private final JwtTokenProvider tokenProvider;

    // API để tạo token cho một userId cụ thể
    // Ví dụ: GET http://localhost:8080/internal/api/v1/gentoken/user-vip-123
    @GetMapping("/gentoken/{userId}")
    public ResponseEntity<Map<String, String>> generateTokenForUser(@PathVariable String userId) {
        // Tạo token cho userId được cung cấp, với danh sách quyền (roles) rỗng
        String token = tokenProvider.createToken(userId, Collections.emptyList());

        // Trả về token dưới dạng JSON: {"token": "xxxxx.yyyyy.zzzzz"}
        Map<String, String> response = Collections.singletonMap("token", token);

        return ResponseEntity.ok(response);
    }
}