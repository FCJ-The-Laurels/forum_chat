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

@Service
@RequiredArgsConstructor
public class CallServiceImpl implements CallService {

    private final CallRepository callRepository;
    private final UserRepository userRepository;

    @Override
    public Call initiateCall(String conversationId, String initiatorId, String receiverId, String type) {
        if (!canMakeCall(initiatorId)) {
            throw new IllegalStateException("User does not have VIP access for calls");
        }

        Call call = new Call();
        call.setConversationId(conversationId);
        call.setInitiatorId(initiatorId);
        call.setReceiverId(receiverId);
        call.setType(type); // "VOICE" or "VIDEO"
        call.setStatus("INITIATING");
        call.setStartTime(LocalDateTime.now());

        Call.CallMetadata metadata = new Call.CallMetadata();
        metadata.setDuration(0L);
        call.setMetadata(metadata);

        return callRepository.save(call);
    }

    @Override
    public Call updateCallStatus(String callId, String status) {
        Call call = callRepository.findById(callId)
                .orElseThrow(() -> new EntityNotFoundException("Call not found"));

        call.setStatus(status);

        if (status.equals("ENDED")) {
            call.setEndTime(LocalDateTime.now());
            // Calculate duration
            long duration = java.time.Duration.between(call.getStartTime(), call.getEndTime()).getSeconds();
            call.getMetadata().setDuration(duration);
        }

        return callRepository.save(call);
    }

    @Override
    public void endCall(String callId) {
        updateCallStatus(callId, "ENDED");
    }

    @Override
    public void toggleMicMute(String callId, String userId, boolean muted) {
        Call call = callRepository.findById(callId)
                .orElseThrow(() -> new EntityNotFoundException("Call not found"));

        // Update call metadata with mute status
        if (call.getMetadata().getQualityMetrics() == null) {
            call.getMetadata().setQualityMetrics(new java.util.HashMap<String, Object>());
        }
        ((java.util.Map<String, Object>) call.getMetadata().getQualityMetrics())
            .put("mic_muted_" + userId, muted);

        callRepository.save(call);
    }

    @Override
    public Call getActiveCall(String conversationId) {
        return callRepository.findByConversationIdAndStatusNot(conversationId, "ENDED")
                .orElse(null);
    }

    @Override
    public boolean canMakeCall(String userId) {
        User user = userRepository.findById(Long.parseLong(userId))
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        return user.getRole() == UserRole.VIP;
    }
}
