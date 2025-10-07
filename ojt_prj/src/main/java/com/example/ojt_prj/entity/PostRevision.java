package com.example.ojt_prj.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "post_revisions")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PostRevision {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    private Post post;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "edited_by", nullable = false)
    private User editedBy;

    private String previousTitle;

    @Column(columnDefinition = "TEXT")
    private String previousContent;

    @ElementCollection
    @CollectionTable(
        name = "post_revision_images",
        joinColumns = @JoinColumn(name = "revision_id")
    )
    @Column(name = "image_url")
    private List<String> previousImageUrls;

    private String previousVisibility;

    @Column(columnDefinition = "TEXT")
    private String changeReason;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private String revisionHash; // Để kiểm tra tính toàn vẹn của revision
}
