package com.example.ojt_prj.service;

import com.example.ojt_prj.domain.document.Message;
import com.example.ojt_prj.domain.repository.MessageRepository;
import com.example.ojt_prj.presantation.dto.MessageResponse;
import com.example.ojt_prj.presantation.dto.SendMessageRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;

    @Transactional
    public Message saveMessage(String roomId, String senderId, SendMessageRequest request) {
        Message message = Message.builder()
                .roomId(roomId)
                .senderId(senderId)
                .type(request.getType())
                .content(request.getContent())
                .fileUrl(request.getFileUrl())
                .fileMetadata(request.getFileMetadata())
                .timestamp(LocalDateTime.now())
                .build();

        // ✅ SỬA LỖI: Tự tạo và gán một UUID ngẫu nhiên cho trường id
        message.setId(UUID.randomUUID().toString());

        // Bây giờ, lệnh save sẽ hoạt động
        return messageRepository.save(message);
    }

    @Transactional(readOnly = true)
    public Page<MessageResponse> getMessageHistory(String roomId, Pageable pageable) {
        Page<Message> messages = messageRepository.findByRoomId(roomId, pageable);
        return messages.map(this::toMessageResponse);
    }

    public MessageResponse toMessageResponse(Message message) {
        return MessageResponse.builder()
                .id(message.getId())
                .roomId(message.getRoomId())
                .senderId(message.getSenderId())
                .timestamp(message.getTimestamp())
                .type(message.getType())
                .content(message.getContent())
                .fileUrl(message.getFileUrl())
                .fileMetadata(message.getFileMetadata())
                .build();
    }
}
