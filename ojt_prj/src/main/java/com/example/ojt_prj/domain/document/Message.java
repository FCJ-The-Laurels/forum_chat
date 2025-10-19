package com.example.ojt_prj.domain.document;

import com.example.ojt_prj.domain.document.component.FileMetadata;
import com.example.ojt_prj.domain.enums.MessageType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.UUID;

@Document(collection = "messages")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Message {

    @Id
    private String id;

    @Field(name = "room_id")
    private String roomId; // Corresponds to the ID in the PostgreSQL chat_rooms table

    @Field(name = "sender_id")
    private String senderId;

    @CreatedDate
    @Field(name = "timestamp")
    private LocalDateTime timestamp;

    @Field(name = "type")
    private MessageType type;

    @Field(name = "content")
    private String content; // For TEXT messages

    @Field(name = "file_url")
    private String fileUrl; // For IMAGE, VOICE, FILE messages

    @Field(name = "file_metadata")
    private FileMetadata fileMetadata; // For IMAGE, VOICE, FILE messages
}
