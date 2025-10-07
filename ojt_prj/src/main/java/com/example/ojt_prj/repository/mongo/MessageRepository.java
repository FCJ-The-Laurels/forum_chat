package com.example.ojt_prj.repository.mongo;

import com.example.ojt_prj.document.Message;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface MessageRepository extends MongoRepository<Message, String> {
    List<Message> findByConversationIdOrderByCreatedAtDesc(String conversationId);
    List<Message> findByConversationIdAndCreatedAtAfter(String conversationId, java.time.LocalDateTime after);
}
