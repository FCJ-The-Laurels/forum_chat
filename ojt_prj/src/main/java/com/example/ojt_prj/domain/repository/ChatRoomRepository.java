package com.example.ojt_prj.domain.repository;

import com.example.ojt_prj.domain.entity.ChatRoom;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ChatRoomRepository extends MongoRepository<ChatRoom, UUID> {

    // Find all chat rooms where the user is either the VIP or the Coach
    List<ChatRoom> findByVipIdOrCoachId(String vipId, String coachId);

}
