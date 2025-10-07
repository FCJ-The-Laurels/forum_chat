package com.example.ojt_prj.service;

import com.example.ojt_prj.document.Call;

public interface CallService {
    Call initiateCall(String conversationId, String initiatorId, String receiverId, String type);
    Call updateCallStatus(String callId, String status);
    void endCall(String callId);
    void toggleMicMute(String callId, String userId, boolean muted);
    Call getActiveCall(String conversationId);
    boolean canMakeCall(String userId);
}
