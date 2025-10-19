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
import org.springframework.security.core.annotation.AuthenticationPrincipal; // ✅ THÊM IMPORT NÀY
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
            @DestinationVariable String roomId,
            @Payload SendMessageRequest sendMessageRequest,
            @AuthenticationPrincipal UserPrincipal currentUser) { // ✅ THÊM THAM SỐ NÀY

        // Kiểm tra xem currentUser có null không (phòng trường hợp xác thực thất bại nhưng vẫn vào được)
        if (currentUser == null) {
            log.error("!!! [ERROR] Unauthorized message received for room: {}. No authenticated user found.", roomId);
            // Có thể gửi một tin nhắn lỗi lại cho người gửi hoặc chỉ log và bỏ qua
            return;
        }

        // Lấy ID người gửi thật từ principal đã được xác thực
        String senderId = currentUser.getId();

        // Log 1: Ghi lại thông tin đầy đủ hơn, bao gồm cả người gửi
        log.info("--- [START] Processing message from user '{}' for room: {}", senderId, roomId);
        log.info("--> Received Payload: {}", sendMessageRequest);

        try {
            // ✅ BỎ DUMMY USER ID và SỬ DỤNG SENDER ID THẬT
            // Log 2: Ghi lại trước khi gọi service để lưu tin nhắn
            log.info("--> Attempting to save message to database for sender: {}...", senderId);
            Message savedMessage = messageService.saveMessage(roomId, senderId, sendMessageRequest);

            // Log 3: Ghi lại ID của tin nhắn nếu lưu thành công
            log.info("--> SUCCESS: Message saved with ID: {}", savedMessage.getId());

            MessageResponse messageResponse = messageService.toMessageResponse(savedMessage);

            // Log 4: Ghi lại trước khi phát tin nhắn đi
            log.info("--> Broadcasting message to topic: /topic/room/{}", roomId);
            messagingTemplate.convertAndSend("/topic/room/" + roomId, messageResponse);

            log.info("--- [END] Successfully processed message for room: {}", roomId);

        } catch (Exception e) {
            // Log 5: Ghi lại lỗi với đầy đủ context
            log.error("!!! [ERROR] Failed to process message from user '{}' for room: {}. Reason:", senderId, roomId, e);
        }
    }
}