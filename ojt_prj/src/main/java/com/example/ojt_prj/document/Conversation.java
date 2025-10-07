package com.example.ojt_prj.document;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "conversations")
@Getter
@Setter
public class Conversation {
    @Id
    private String id;

    private List<String> participants;

    private String type;

    private LocalDateTime lastMessageAt;

    private ConversationMetadata metadata;

    @Getter
    @Setter
    public static class ConversationMetadata {
        private boolean isActive;
        private int totalMessages;
    }
}
