package com.example.ojt_prj.service;

import com.example.ojt_prj.document.Message;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ChatService {
    Message sendTextMessage(String conversationId, String senderId, String content);
    Message sendMediaMessage(String conversationId, String senderId, MultipartFile file);
    Message sendFileMessage(String conversationId, String senderId, MultipartFile file);
    List<Message> getConversationMessages(String conversationId);
    void markMessageAsRead(String messageId, String userId);
    boolean canAccessChat(String userId);
}
