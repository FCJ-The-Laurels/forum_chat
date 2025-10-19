package com.example.ojt_prj.presantation.dto;

import com.example.ojt_prj.domain.document.component.FileMetadata;
import com.example.ojt_prj.domain.enums.MessageType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageResponse {
    private String id;
    private String roomId; // ✅ SỬA LỖI: Đổi UUID thành String
    private String senderId;
    private LocalDateTime timestamp;
    private MessageType type;
    private String content;
    private String fileUrl;
    private FileMetadata fileMetadata;
}
