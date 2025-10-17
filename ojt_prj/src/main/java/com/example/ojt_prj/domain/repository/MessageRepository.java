package com.example.ojt_prj.domain.repository;

import com.example.ojt_prj.domain.document.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface MessageRepository extends MongoRepository<Message, String> {

    // Find messages for a specific room with pagination
    Page<Message> findByRoomId(UUID roomId, Pageable pageable);

}
