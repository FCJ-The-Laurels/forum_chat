package com.example.ojt_prj.document;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Document(collection = "calls")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Call {
    @Id
    private String id;

    private String chatRoomId;

    private String callerId;

    private String callType; // VOICE, VIDEO

    private CallStatus status;

    private Map<String, ParticipantStatus> participants = new HashMap<>();

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Long duration; // in seconds

    @CreatedDate
    private LocalDateTime createdAt;

    private CallMetadata metadata = new CallMetadata();

    public enum CallStatus {
        INITIATING,
        RINGING,
        IN_PROGRESS,
        ENDED,
        MISSED,
        REJECTED
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ParticipantStatus {
        private boolean isConnected = false;
        private boolean isMicMuted = false;
        private boolean isVideoEnabled = true;
        private LocalDateTime joinedAt;
        private LocalDateTime leftAt;
    }

    @Getter
    @Setter
    public static class CallMetadata {
        private String quality;
        private Map<String, Object> networkStats;
        private String endReason;
        private Map<String, Object> deviceInfo;
    }
}
