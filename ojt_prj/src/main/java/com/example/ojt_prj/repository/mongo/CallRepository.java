package com.example.ojt_prj.repository.mongo;

import com.example.ojt_prj.document.Call;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CallRepository extends MongoRepository<Call, String> {
    @Query("{ 'chatRoomId': ?0, 'status': { $ne: ?1 } }")
    Optional<Call> findByChatRoomIdAndStatusNot(String chatRoomId, Call.CallStatus status);

    // Phương thức thay thế nếu cần
    @Query("{ 'chatRoomId': ?0, 'status': { $in: ['INITIATING', 'IN_PROGRESS'] } }")
    Optional<Call> findActiveByChatRoomId(String chatRoomId);
}
