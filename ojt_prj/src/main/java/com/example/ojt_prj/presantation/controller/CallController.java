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
            @AuthenticationPrincipal UserPrincipal currentUser) {

        log.info("handleSignaling principal = {}, id = {}",
                currentUser,
                currentUser != null ? currentUser.getId() : null);

        if (currentUser == null || currentUser.getId() == null) {
            log.error("UserPrincipal hoặc id đang null, dừng gửi signal.");
            return;
        }

        Map<String, Object> outgoingMessage = new HashMap<>();
        outgoingMessage.put("type", message.getType());
        outgoingMessage.put("payload", message.getPayload());
        outgoingMessage.put("senderId", currentUser.getId());

        messagingTemplate.convertAndSend("/topic/call/" + roomId, outgoingMessage);
    }

}
