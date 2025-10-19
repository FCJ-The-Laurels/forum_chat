package com.example.ojt_prj.domain.repository;

import com.example.ojt_prj.domain.entity.ChatRoom;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
// ✅ SỬA LỖI: Kiểu dữ liệu của ID trong Repository phải là String, khớp với Entity
public interface ChatRoomRepository extends MongoRepository<ChatRoom, String> {

    // Find all chat rooms where the user is either the VIP or the Coach
    List<ChatRoom> findByVipIdOrCoachId(String vipId, String coachId);

}