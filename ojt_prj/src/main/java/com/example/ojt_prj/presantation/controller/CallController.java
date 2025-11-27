package com.example.ojt_prj.presantation.controller;

import com.example.ojt_prj.presantation.dto.SignalingMessage;
import com.example.ojt_prj.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@Slf4j
public class CallController {

    private final SimpMessageSendingOperations messagingTemplate;

    @MessageMapping("/call.signal/{roomId}")
    public void handleSignaling(
            @DestinationVariable String roomId,
            @Payload SignalingMessage message,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {

        // Trường hợp không resolve được user từ WebSocket token
        if (currentUser == null) {
            log.warn("Signaling message received without authenticated user. roomId={}, message={}", roomId, message);
            return;
        }

        // Trường hợp message bị lỗi / thiếu type
        if (message == null || message.getType() == null) {
            log.warn("Invalid signaling message from user {} in room {}: {}", currentUser.getId(), roomId, message);
            return;
        }

        Map<String, Object> outgoingMessage = new HashMap<>();
        outgoingMessage.put("type", message.getType());

        Object payload = message.getPayload();
        if (payload != null) {
            outgoingMessage.put("payload", payload);
        }

        outgoingMessage.put("senderId", currentUser.getId());

        // TODO: bổ sung validate currentUser có thuộc roomId
        messagingTemplate.convertAndSend("/topic/call/" + roomId, outgoingMessage);
    }
}
