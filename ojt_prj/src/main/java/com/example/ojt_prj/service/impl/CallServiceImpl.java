package com.example.ojt_prj.service.impl;

import com.example.ojt_prj.document.Call;
import com.example.ojt_prj.entity.User;
import com.example.ojt_prj.entity.enums.UserRole;
import com.example.ojt_prj.repository.UserRepository;
import com.example.ojt_prj.repository.mongo.CallRepository;
import com.example.ojt_prj.service.CallService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CallServiceImpl implements CallService {

    private final CallRepository callRepository;
    private final UserRepository userRepository;

    @Override
    public Call initiateCall(String chatRoomId, String callerId, String receiverId, String callType) {
        if (!canMakeCall(callerId)) {
            throw new IllegalStateException("Only VIP users can make calls");
        }

        Call call = new Call();
        call.setChatRoomId(chatRoomId);
        call.setCallerId(callerId);
        call.setCallType(callType);
        call.setStatus(Call.CallStatus.INITIATING);
        call.setStartTime(LocalDateTime.now());

        // Initialize participants
        Map<String, Call.ParticipantStatus> participants = new HashMap<>();
        participants.put(callerId, new Call.ParticipantStatus(true, false, true, LocalDateTime.now(), null));
        participants.put(receiverId, new Call.ParticipantStatus(false, false, true, null, null));
        call.setParticipants(participants);

        // Initialize metadata
        Call.CallMetadata metadata = new Call.CallMetadata();
        metadata.setQuality("HD");
        metadata.setNetworkStats(new HashMap<>());
        metadata.setDeviceInfo(new HashMap<>());
        call.setMetadata(metadata);

        return callRepository.save(call);
    }

    @Override
    public Call updateCallStatus(String callId, Call.CallStatus status) {
        Call call = callRepository.findById(callId)
                .orElseThrow(() -> new EntityNotFoundException("Call not found"));

        call.setStatus(status);

        if (status == Call.CallStatus.ENDED) {
            call.setEndTime(LocalDateTime.now());
            long duration = java.time.Duration.between(call.getStartTime(), call.getEndTime()).getSeconds();
            call.setDuration(duration);

            // Update metadata
            call.getMetadata().setEndReason("Normal end");
        }

        return callRepository.save(call);
    }

    @Override
    public void endCall(String callId) {
        updateCallStatus(callId, Call.CallStatus.ENDED);
    }

    @Override
    public void toggleMicMute(String callId, String userId, boolean muted) {
        Call call = callRepository.findById(callId)
                .orElseThrow(() -> new EntityNotFoundException("Call not found"));

        Call.ParticipantStatus participantStatus = call.getParticipants().get(userId);
        if (participantStatus != null) {
            participantStatus.setMicMuted(muted);
            call.getParticipants().put(userId, participantStatus);
            callRepository.save(call);
        }
    }

    @Override
    public Call getActiveCall(String chatRoomId) {
        // Sử dụng phương thức mới với query tường minh
        return callRepository.findActiveByChatRoomId(chatRoomId)
                .orElse(null);
    }

    @Override
    public boolean canMakeCall(String userId) {
        User user = userRepository.findById(Long.parseLong(userId))
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        return user.getRole() == UserRole.VIP;
    }

    public void updateCallMetadata(String callId, String quality, Map<String, Object> networkStats) {
        Call call = callRepository.findById(callId)
                .orElseThrow(() -> new EntityNotFoundException("Call not found"));

        call.getMetadata().setQuality(quality);
        call.getMetadata().setNetworkStats(networkStats);

        callRepository.save(call);
    }
}
