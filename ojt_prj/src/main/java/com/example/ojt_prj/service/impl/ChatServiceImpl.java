package com.example.ojt_prj.service.impl;

import com.example.ojt_prj.document.Message;
import com.example.ojt_prj.entity.User;
import com.example.ojt_prj.entity.enums.UserRole;
import com.example.ojt_prj.repository.UserRepository;
import com.example.ojt_prj.repository.mongo.MessageRepository;
import com.example.ojt_prj.service.ChatService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final CloudStorageService cloudStorageService;
    private final WebSocketService webSocketService;

    @Override
    public Message sendTextMessage(String chatRoomId, String senderId, String content) {
        validateVipAccess(senderId);

        Message message = new Message();
        message.setChatRoomId(chatRoomId);
        message.setSenderId(senderId);
        message.setContent(content);
        message.setMessageType(Message.MessageType.TEXT);
        message.setCreatedAt(LocalDateTime.now());

        Message savedMessage = messageRepository.save(message);
        notifyNewMessage(savedMessage);
        return savedMessage;
    }

    @Override
    public Message sendFileMessage(String chatRoomId, String senderId, MultipartFile file) {
        validateVipAccess(senderId);
        validateFile(file);

        String fileUrl = cloudStorageService.uploadFile(file);

        Message message = new Message();
        message.setChatRoomId(chatRoomId);
        message.setSenderId(senderId);
        message.setMessageType(Message.MessageType.FILE);
        message.setFileUrl(fileUrl);
        message.setFileName(file.getOriginalFilename());
        message.setFileSize(file.getSize());
        message.setMimeType(file.getContentType());
        message.setCreatedAt(LocalDateTime.now());

        Message savedMessage = messageRepository.save(message);
        notifyNewMessage(savedMessage);
        return savedMessage;
    }

    @Override
    public Page<Message> getChatMessages(String chatRoomId, Pageable pageable) {
        return messageRepository.findByChatRoomIdAndIsDeletedFalseOrderByCreatedAtDesc(chatRoomId, pageable);
    }

    @Override
    public Message editMessage(String messageId, String userId, String newContent) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new EntityNotFoundException("Message not found"));

        if (!message.getSenderId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cannot edit other's message");
        }

        message.setContent(newContent);
        message.setIsEdited(true);
        message.setUpdatedAt(LocalDateTime.now());

        Message updatedMessage = messageRepository.save(message);
        notifyMessageUpdated(updatedMessage);
        return updatedMessage;
    }

    @Override
    public void deleteMessage(String messageId, String userId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new EntityNotFoundException("Message not found"));

        if (!message.getSenderId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cannot delete other's message");
        }

        message.setIsDeleted(true);
        message.setDeletedAt(LocalDateTime.now());

        Message deletedMessage = messageRepository.save(message);
        notifyMessageDeleted(deletedMessage);
    }

    @Override
    public Message replyToMessage(String chatRoomId, String senderId, String content, String replyToMessageId) {
        validateVipAccess(senderId);

        // Verify original message exists
        messageRepository.findById(replyToMessageId)
                .orElseThrow(() -> new EntityNotFoundException("Original message not found"));

        Message message = new Message();
        message.setChatRoomId(chatRoomId);
        message.setSenderId(senderId);
        message.setContent(content);
        message.setMessageType(Message.MessageType.TEXT);
        message.setReplyToMessageId(replyToMessageId);
        message.setCreatedAt(LocalDateTime.now());

        Message savedMessage = messageRepository.save(message);
        notifyNewMessage(savedMessage);
        return savedMessage;
    }

    @Override
    public Message forwardMessage(String chatRoomId, String senderId, String messageId) {
        validateVipAccess(senderId);

        Message originalMessage = messageRepository.findById(messageId)
                .orElseThrow(() -> new EntityNotFoundException("Message not found"));

        Message forwardedMessage = new Message();
        forwardedMessage.setChatRoomId(chatRoomId);
        forwardedMessage.setSenderId(senderId);
        forwardedMessage.setContent(originalMessage.getContent());
        forwardedMessage.setMessageType(originalMessage.getMessageType());
        forwardedMessage.setForwardedFromMessageId(messageId);
        forwardedMessage.setCreatedAt(LocalDateTime.now());

        Message savedMessage = messageRepository.save(forwardedMessage);
        notifyNewMessage(savedMessage);
        return savedMessage;
    }

    @Override
    public Message togglePinMessage(String messageId, String userId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new EntityNotFoundException("Message not found"));

        message.setPinned(!message.isPinned());

        Message updatedMessage = messageRepository.save(message);
        notifyMessagePinned(updatedMessage);
        return updatedMessage;
    }

    @Override
    public void markMessageAsRead(String messageId, String userId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new EntityNotFoundException("Message not found"));

        if (!message.getReadBy().contains(userId)) {
            message.getReadBy().add(userId);
            message.setStatus(Message.MessageStatus.READ);
            message.setReadAt(LocalDateTime.now());

            Message updatedMessage = messageRepository.save(message);
            notifyMessageRead(updatedMessage);
        }
    }

    private void validateVipAccess(String userId) {
        User user = userRepository.findById(Long.parseLong(userId))
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        if (user.getRole() != UserRole.VIP && user.getRole() != UserRole.COACH) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only VIP users and coaches can chat");
        }
    }

    private void validateFile(MultipartFile file) {
        if (file.getSize() > Message.MAX_FILE_SIZE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File size exceeds maximum limit");
        }

        if (!Arrays.asList(Message.ALLOWED_FILE_TYPES).contains(file.getContentType())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File type not allowed");
        }
    }

    private void notifyNewMessage(Message message) {
        webSocketService.notifyNewMessage(message);
    }

    private void notifyMessageUpdated(Message message) {
        webSocketService.notifyMessageUpdated(message);
    }

    private void notifyMessageDeleted(Message message) {
        webSocketService.notifyMessageDeleted(message);
    }

    private void notifyMessageRead(Message message) {
        webSocketService.notifyMessageRead(message);
    }

    private void notifyMessagePinned(Message message) {
        webSocketService.notifyMessagePinned(message);
    }
}
