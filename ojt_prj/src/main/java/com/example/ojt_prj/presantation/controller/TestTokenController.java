package com.example.ojt_prj.presantation.controller;

import com.example.ojt_prj.presantation.dto.TestTokenRequest;
import com.example.ojt_prj.presantation.dto.TestTokenResponse;
import com.example.ojt_prj.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
@RequiredArgsConstructor
@Profile("dev") // CỰC KỲ QUAN TRỌNG: Chỉ kích hoạt controller này ở môi trường 'dev'
public class TestTokenController {

    private final JwtTokenProvider tokenProvider;

    @PostMapping("/generate-token")
    public ResponseEntity<TestTokenResponse> generateToken(@RequestBody TestTokenRequest request) {
        String token = tokenProvider.createToken(request.getUserId(), request.getRoles());
        return ResponseEntity.ok(new TestTokenResponse(token));
    }
}