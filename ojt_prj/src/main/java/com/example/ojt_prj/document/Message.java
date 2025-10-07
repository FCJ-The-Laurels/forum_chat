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

    private String messageType; // TEXT, IMAGE, FILE, VOICE, VIDEO

    private String content;

    private String fileUrl;

    private String fileName;

    private Long fileSize;

    private String mimeType;

    private List<String> readBy = new ArrayList<>();

    private boolean isDeleted = false;

    private MessageStatus status = MessageStatus.SENT;

    @CreatedDate
    private LocalDateTime createdAt;

    private LocalDateTime deletedAt;

    public enum MessageStatus {
        SENT,
        DELIVERED,
        READ,
        FAILED
    }
}
