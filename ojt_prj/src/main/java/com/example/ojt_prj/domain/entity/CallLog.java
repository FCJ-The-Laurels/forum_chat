package com.example.ojt_prj.domain.entity;

import com.example.ojt_prj.domain.enums.CallStatus;
import com.example.ojt_prj.domain.enums.CallType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.UUID;

@Document(collection = "call_logs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CallLog {

    @Id
    private String id;

    @DBRef
    @Field("room_id")
    private ChatRoom chatRoom;

    @Field("caller_id")
    private String callerId;

    @Field("receiver_id")
    private String receiverId;

    @Field("start_time")
    private LocalDateTime startTime;

    @Field("end_time")
    private LocalDateTime endTime;

    @Field("duration_in_seconds")
    private Integer durationInSeconds;

    @Field("call_type")
    private CallType callType;

    @Field("status")
    private CallStatus status;
}
