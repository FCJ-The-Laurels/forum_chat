package com.example.ojt_prj.domain.repository;

import com.example.ojt_prj.domain.document.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MessageRepository extends MongoRepository<Message, String> {

    // ✅ SỬA LỖI: Kiểu dữ liệu của roomId phải là String
    Page<Message> findByRoomId(String roomId, Pageable pageable);

}
