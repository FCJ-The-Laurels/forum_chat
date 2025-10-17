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
import java.util.UUID;

@Document(collection = "chat_rooms")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatRoom implements Persistable<UUID> {

    @Id
    private UUID id;

    @Field("vip_id")
    private String vipId;

    @Field("coach_id")
    private String coachId;

    @CreatedDate
    @Field("created_at")
    private LocalDateTime createdAt;

    @Transient // Báo cho Spring biết không lưu trường này vào DB
    private boolean isNew;

    @Override
    @Transient
    public boolean isNew() {
        // Spring sẽ gọi phương thức này thay vì kiểm tra id có null hay không
        return this.isNew || id == null;
    }
}
