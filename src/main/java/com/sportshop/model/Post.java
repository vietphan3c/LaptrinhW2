package com.sportshop.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "posts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    // URL thân thiện, vd /posts/khuyen-mai-thang-7, tự sinh từ title trong PostService
    @Column(unique = true, length = 300)
    private String slug;

    // Tóm tắt ngắn hiển thị ở danh sách, tách khỏi content để không phải cắt HTML thô
    @Column(length = 500)
    private String summary;

    @Lob
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    private String thumbnailUrl; // đường dẫn ảnh thumbnail

    private String category; // danh mục bài viết, vd: "Tin tức", "Khuyến mãi", "Hướng dẫn"

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private PostStatus status = PostStatus.DRAFT;

    private Long viewCount = 0L;

    private String author;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.status == null) this.status = PostStatus.DRAFT;
        if (this.viewCount == null) this.viewCount = 0L;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public enum PostStatus {
        DRAFT, PUBLISHED, ARCHIVED
    }
}