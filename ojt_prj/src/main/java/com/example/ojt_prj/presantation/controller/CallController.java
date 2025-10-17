package com.example.ojt_prj.presantation.controller;

import com.example.ojt_prj.presantation.dto.SignalingMessage;
import com.example.ojt_prj.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;

import java.util.Map;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class CallController {

    private final SimpMessageSendingOperations messagingTemplate;

    @MessageMapping("/call.signal/{roomId}")
    public void handleSignaling(
            @DestinationVariable UUID roomId,
            @Payload SignalingMessage message,
            @AuthenticationPrincipal UserPrincipal currentUser) {

        // TODO: Add validation to ensure the currentUser is part of the roomId

        // Create a new payload that includes the sender's ID
        Map<String, Object> outgoingMessage = Map.of(
                "type", message.getType(),
                "payload", message.getPayload(),
                "senderId", currentUser.getId()
        );

        // Forward the message to the topic for the specific room.
        // All clients subscribed to this topic will receive it.
        // The client-side application is responsible for ignoring messages from itself.
        messagingTemplate.convertAndSend("/topic/call/" + roomId, outgoingMessage);
    }
}
