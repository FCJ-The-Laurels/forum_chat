package com.example.ojt_prj.service;

import com.example.ojt_prj.document.Call;
import java.util.Map;

public interface CallService {
    Call initiateCall(String chatRoomId, String callerId, String receiverId, String callType);
    Call updateCallStatus(String callId, Call.CallStatus status);
    void endCall(String callId);
    void toggleMicMute(String callId, String userId, boolean muted);
    Call getActiveCall(String chatRoomId);
    boolean canMakeCall(String userId);
    void updateCallMetadata(String callId, String quality, Map<String, Object> networkStats);
}
