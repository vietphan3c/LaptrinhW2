package com.sportshop.repository;

import com.sportshop.model.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    Optional<Post> findBySlug(String slug);

    boolean existsBySlug(String slug);

    Page<Post> findByStatusOrderByCreatedAtDesc(Post.PostStatus status, Pageable pageable);

    Page<Post> findByCategoryAndStatusOrderByCreatedAtDesc(String category, Post.PostStatus status, Pageable pageable);

    List<Post> findTop6ByStatusOrderByCreatedAtDesc(Post.PostStatus status); // dùng cho trang chủ

    @Query("SELECT p FROM Post p WHERE p.status = :status AND " +
           "(LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(p.summary) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Post> searchByKeyword(@Param("keyword") String keyword,
                                @Param("status") Post.PostStatus status,
                                Pageable pageable);

    List<String> findDistinctCategoryByStatus(Post.PostStatus status);
}