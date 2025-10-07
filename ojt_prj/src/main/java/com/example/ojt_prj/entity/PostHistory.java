package com.example.ojt_prj.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "post_histories")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
public class PostHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "post_id", nullable = false)
    private Post post;

    @ManyToOne
    @JoinColumn(name = "edited_by", nullable = false)
    private User editedBy;

    @Column(columnDefinition = "TEXT")
    private String previousContent;

    @Column(columnDefinition = "text[]")
    private String[] previousMediaUrls;

    private String previousPrivacyLevel;

    @CreatedDate
    private LocalDateTime createdAt;

    @Column(columnDefinition = "TEXT")
    private String changeReason;
}
