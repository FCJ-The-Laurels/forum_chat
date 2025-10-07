package com.example.ojt_prj.repository.mongo;

import com.example.ojt_prj.document.Call;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface CallRepository extends MongoRepository<Call, String> {
    Optional<Call> findByConversationIdAndStatusNot(String conversationId, String status);
    Optional<Call> findByConversationIdAndStatus(String conversationId, String status);
}
