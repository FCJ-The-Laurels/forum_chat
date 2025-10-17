package com.example.ojt_prj.service;

import com.example.ojt_prj.domain.entity.ChatRoom;
import com.example.ojt_prj.domain.repository.ChatRoomRepository;
import com.example.ojt_prj.presantation.dto.CreateChatRoomRequest;
import com.example.ojt_prj.presantation.dto.ChatRoomResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChatRoomService {

    private final ChatRoomRepository chatRoomRepository;

    @Transactional
    public ChatRoomResponse createChatRoom(CreateChatRoomRequest request) {
        // 1. Xây dựng đối tượng ChatRoom từ request
        ChatRoom chatRoom = ChatRoom.builder()
                .vipId(request.getVipId())
                .coachId(request.getCoachId())
                .build();

        // 2. Gán một UUID ngẫu nhiên cho trường `id`
        chatRoom.setId(UUID.randomUUID());

        // 3. Đánh dấu đây là một thực thể mới để Spring Data Auditing hoạt động
        chatRoom.setNew(true);

        // 4. Lưu thực thể, lúc này @CreatedDate sẽ được tự động điền
        ChatRoom savedChatRoom = chatRoomRepository.save(chatRoom);

        // 5. Chuyển đổi sang DTO và trả về
        return toChatRoomResponse(savedChatRoom);
    }

    public List<ChatRoomResponse> findMyChatRooms(String userId) {
        List<ChatRoom> chatRooms = chatRoomRepository.findByVipIdOrCoachId(userId, userId);
        return chatRooms.stream()
                .map(this::toChatRoomResponse)
                .collect(Collectors.toList());
    }

    private ChatRoomResponse toChatRoomResponse(ChatRoom chatRoom) {
        return ChatRoomResponse.builder()
                .id(chatRoom.getId())
                .vipId(chatRoom.getVipId())
                .coachId(chatRoom.getCoachId())
                .createdAt(chatRoom.getCreatedAt())
                .build();
    }
}
