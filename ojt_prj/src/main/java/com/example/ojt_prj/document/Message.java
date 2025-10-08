package com.example.ojt_prj.document;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "messages")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Message {
    @Id
    private String id;

    private String chatRoomId;
    private String senderId;
    private MessageType messageType;
    private String content;
    private String fileUrl;
    private String fileName;
    private Long fileSize;
    private String mimeType;

    private List<String> readBy = new ArrayList<>();
    private boolean isPinned = false;
    private boolean isDeleted = false;
    private boolean isEdited = false;
    private String replyToMessageId;
    private String forwardedFromMessageId;

    private MessageStatus status = MessageStatus.SENT;

    @CreatedDate
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deliveredAt;
    private LocalDateTime readAt;
    private LocalDateTime deletedAt;

    public enum MessageType {
        TEXT,
        IMAGE,
        FILE,
        VOICE,
        VIDEO
    }

    public enum MessageStatus {
        SENT,
        DELIVERED,
        READ,
        FAILED
    }

    // File restrictions
    public static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
    public static final String[] ALLOWED_FILE_TYPES = {
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    };
}
