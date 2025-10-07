package com.example.ojt_prj.document;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "chat_rooms")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChatRoom {
    @Id
    private String id;

    private String name;

    private String type; // PRIVATE, GROUP

    private List<String> participants = new ArrayList<>();

    private String lastMessage;

    private LocalDateTime lastMessageTime;

    private String createdBy;

    private List<String> admins = new ArrayList<>();

    private String avatarUrl;

    private boolean isActive = true;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    @Getter
    @Setter
    public static class ChatRoomSettings {
        private boolean isNotificationEnabled = true;
        private boolean isMessageHistoryEnabled = true;
        private int messageRetentionDays = 30;
    }

    private ChatRoomSettings settings = new ChatRoomSettings();
}
