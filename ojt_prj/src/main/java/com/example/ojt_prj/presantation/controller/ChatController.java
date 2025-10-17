package com.example.ojt_prj.presantation.controller;

import com.example.ojt_prj.domain.document.Message;
import com.example.ojt_prj.presantation.dto.MessageResponse;
import com.example.ojt_prj.presantation.dto.SendMessageRequest;
import com.example.ojt_prj.security.UserPrincipal;
import com.example.ojt_prj.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;

import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class ChatController {

    private final MessageService messageService;
    private final SimpMessageSendingOperations messagingTemplate;
    private static final Logger log = LoggerFactory.getLogger(ChatController.class);
    @MessageMapping("/chat.sendMessage/{roomId}")
    public void sendMessage(
            @DestinationVariable UUID roomId,
            @Payload SendMessageRequest sendMessageRequest) {

        // Log 1: Ghi lại ngay khi phương thức được gọi để xác nhận tin nhắn đã đến đúng nơi
        log.info("--- [START] Processing message for room: {}", roomId);
        log.info("--> Received Payload: {}", sendMessageRequest);

        // Sử dụng try-catch để bắt bất kỳ lỗi nào xảy ra trong quá trình xử lý
        try {
            String dummyUserId = "00000000-0000-0000-0000-000000000000";

            // Log 2: Ghi lại trước khi gọi service để lưu tin nhắn
            log.info("--> Attempting to save message to database...");
            Message savedMessage = messageService.saveMessage(roomId, dummyUserId, sendMessageRequest);

            // Log 3: Ghi lại ID của tin nhắn nếu lưu thành công
            log.info("--> SUCCESS: Message saved with ID: {}", savedMessage.getId());

            MessageResponse messageResponse = messageService.toMessageResponse(savedMessage);

            // Log 4: Ghi lại trước khi phát tin nhắn đi
            log.info("--> Broadcasting message to topic: /topic/room/{}", roomId);
            messagingTemplate.convertAndSend("/topic/room/" + roomId, messageResponse);

            log.info("--- [END] Successfully processed message for room: {}", roomId);

        } catch (Exception e) {
            // Log 5: Nếu có bất kỳ lỗi nào, ghi lại toàn bộ lỗi và stack trace
            // Đây là phần quan trọng nhất để tìm ra nguyên nhân
            log.error("!!! [ERROR] Failed to process message for room: {}. Reason:", roomId, e);
        }
    }
}

