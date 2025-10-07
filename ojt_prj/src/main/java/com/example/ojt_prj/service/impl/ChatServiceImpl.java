package com.example.ojt_prj.service.impl;

import com.example.ojt_prj.document.Message;
import com.example.ojt_prj.entity.User;
import com.example.ojt_prj.entity.enums.UserRole;
import com.example.ojt_prj.repository.UserRepository;
import com.example.ojt_prj.repository.mongo.MessageRepository;
import com.example.ojt_prj.service.ChatService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    @Override
    public Message sendTextMessage(String conversationId, String senderId, String content) {
        if (!canAccessChat(senderId)) {
            throw new IllegalStateException("User does not have VIP access");
        }

        Message message = new Message();
        message.setConversationId(conversationId);
        message.setSenderId(senderId);
        message.setContent(content);
        message.setType("TEXT");
        message.setCreatedAt(LocalDateTime.now());

        return messageRepository.save(message);
    }

    @Override
    public Message sendMediaMessage(String conversationId, String senderId, MultipartFile file) {
        if (!canAccessChat(senderId)) {
            throw new IllegalStateException("User does not have VIP access");
        }

        // TODO: Implement file upload service
        String mediaUrl = uploadFile(file);

        Message message = new Message();
        message.setConversationId(conversationId);
        message.setSenderId(senderId);
        message.setMediaUrl(mediaUrl);
        message.setType("MEDIA");
        message.setCreatedAt(LocalDateTime.now());

        return messageRepository.save(message);
    }

    @Override
    public Message sendFileMessage(String conversationId, String senderId, MultipartFile file) {
        if (!canAccessChat(senderId)) {
            throw new IllegalStateException("User does not have VIP access");
        }

        // TODO: Implement file upload service
        String fileUrl = uploadFile(file);

        Message message = new Message();
        message.setConversationId(conversationId);
        message.setSenderId(senderId);
        message.setMediaUrl(fileUrl);
        message.setType("FILE");
        message.setCreatedAt(LocalDateTime.now());

        return messageRepository.save(message);
    }

    @Override
    public List<Message> getConversationMessages(String conversationId) {
        return messageRepository.findByConversationIdOrderByCreatedAtDesc(conversationId);
    }

    @Override
    public void markMessageAsRead(String messageId, String userId) {
        Message message = messageRepository.findById(messageId)
            .orElseThrow(() -> new EntityNotFoundException("Message not found"));

        if (message.getReadBy() == null || !message.getReadBy().contains(userId)) {
            message.getReadBy().add(userId);
            messageRepository.save(message);
        }
    }

    @Override
    public boolean canAccessChat(String userId) {
        User user = userRepository.findById(Long.parseLong(userId))
            .orElseThrow(() -> new EntityNotFoundException("User not found"));
        return user.getRole() == UserRole.VIP;
    }

    private String uploadFile(MultipartFile file) {
        // TODO: Implement actual file upload logic
        return "placeholder_url";
    }
}
