package com.example.ojt_prj.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;

@Document(collection = "chat_rooms")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatRoom implements Persistable<String> { // ✅ SỬA 1: Đổi UUID thành String

    @Id
    private String id; // Kiểu String là đúng rồi

    @Field("vip_id")
    private String vipId;

    @Field("coach_id")
    private String coachId;

    @CreatedDate
    @Field("created_at")
    private LocalDateTime createdAt;

    @Transient
    private boolean isNew;

    @Override
    @Transient
    public boolean isNew() {
        return this.isNew || id == null;
    }
}