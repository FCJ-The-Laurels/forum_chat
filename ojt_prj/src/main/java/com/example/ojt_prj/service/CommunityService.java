package com.example.ojt_prj.service;

import com.example.ojt_prj.entity.Post;
import com.example.ojt_prj.entity.PostHistory;

import java.util.List;

public interface CommunityService {
    Post createPost(Post post);
    Post updatePost(Long postId, Post post, String changeReason);
    void deletePost(Long postId);
    List<Post> getPostsByUser(Long userId);
    List<PostHistory> getPostHistory(Long postId);
    boolean canAccessCommunity(Long userId);
}
