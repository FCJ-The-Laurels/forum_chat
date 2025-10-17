package com.example.ojt_prj.presantation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SignalingMessage {
    private String type; // e.g., "offer", "answer", "ice-candidate"
    private Object payload; // The actual SDP or ICE candidate
}
