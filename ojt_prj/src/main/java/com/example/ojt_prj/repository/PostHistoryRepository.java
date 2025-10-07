package com.example.ojt_prj.repository;

import com.example.ojt_prj.entity.PostHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PostHistoryRepository extends JpaRepository<PostHistory, Long> {
    List<PostHistory> findByPostIdOrderByCreatedAtDesc(Long postId);
}
