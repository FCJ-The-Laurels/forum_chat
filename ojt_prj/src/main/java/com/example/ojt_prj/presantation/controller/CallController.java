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

import java.security.Principal;

@Controller
@RequiredArgsConstructor
@Slf4j
public class CallController {

    private final SimpMessageSendingOperations messagingTemplate;

    @MessageMapping("/call.signal/{roomId}")
    public void handleSignaling(
            @DestinationVariable String roomId,
            @Payload SignalingMessage message,
            Principal principal) {

        String senderId = null;
        if (principal != null) {
            // principal chính là Authentication bạn đã set ở StompChannelInterceptor
            senderId = principal.getName(); // UserPrincipal#getUsername() trả về id
        }

        Map<String, Object> outbound = new HashMap<>();
        outbound.put("senderId", senderId);
        outbound.put("type", message.getType());
        outbound.put("payload", message.getPayload());

        log.info("Forward signaling type={} from user={} room={}",
                message.getType(), senderId, roomId);

        messagingTemplate.convertAndSend("/topic/call/" + roomId, outbound);
    }
}

