package com.example.ojt_prj.presantation.dto;

import lombok.Data;

import java.util.List;

@Data
public class TestTokenRequest {
    private String userId;
    private List<String> roles;
}