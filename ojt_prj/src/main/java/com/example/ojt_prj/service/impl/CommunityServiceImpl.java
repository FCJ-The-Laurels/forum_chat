package com.example.ojt_prj.service.impl;

import com.example.ojt_prj.entity.Post;
import com.example.ojt_prj.entity.PostHistory;
import com.example.ojt_prj.entity.User;
import com.example.ojt_prj.entity.enums.UserRole;
import com.example.ojt_prj.repository.PostHistoryRepository;
import com.example.ojt_prj.repository.PostRepository;
import com.example.ojt_prj.repository.UserRepository;
import com.example.ojt_prj.service.CommunityService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommunityServiceImpl implements CommunityService {

    private final PostRepository postRepository;
    private final PostHistoryRepository postHistoryRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public Post createPost(Post post) {
        User user = userRepository.findById(post.getAuthor().getId())
            .orElseThrow(() -> new EntityNotFoundException("User not found"));

        if (!canAccessCommunity(user.getId())) {
            throw new IllegalStateException("User does not have permission to access community");
        }

        return postRepository.save(post);
    }

    @Override
    @Transactional
    public Post updatePost(Long postId, Post updatedPost, String changeReason) {
        Post existingPost = postRepository.findById(postId)
            .orElseThrow(() -> new EntityNotFoundException("Post not found"));

        // Create history record
        PostHistory history = new PostHistory();
        history.setPost(existingPost);
        history.setEditedBy(updatedPost.getAuthor());
        history.setPreviousContent(existingPost.getContent());
        history.setPreviousMediaUrls(existingPost.getMediaUrls());
        history.setPreviousPrivacyLevel(existingPost.getPrivacyLevel());
        history.setChangeReason(changeReason);
        postHistoryRepository.save(history);

        // Update post
        existingPost.setContent(updatedPost.getContent());
        existingPost.setMediaUrls(updatedPost.getMediaUrls());
        existingPost.setPrivacyLevel(updatedPost.getPrivacyLevel());

        return postRepository.save(existingPost);
    }

    @Override
    @Transactional
    public void deletePost(Long postId) {
        postRepository.deleteById(postId);
    }

    @Override
    public List<Post> getPostsByUser(Long userId) {
        return postRepository.findByAuthorId(userId);
    }

    @Override
    public List<PostHistory> getPostHistory(Long postId) {
        return postHistoryRepository.findByPostIdOrderByCreatedAtDesc(postId);
    }

    @Override
    public boolean canAccessCommunity(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new EntityNotFoundException("User not found"));
        return user.getRole() == UserRole.PREMIUM || user.getRole() == UserRole.VIP;
    }
}
