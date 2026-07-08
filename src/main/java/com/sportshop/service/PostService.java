package com.sportshop.service;

import com.sportshop.model.Post;
import com.sportshop.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.text.Normalizer;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;

    // Lưu trong static/uploads để Spring Boot tự phục vụ qua URL /uploads/... (không cần cấu hình thêm)
    private static final String UPLOAD_DIR = "src/main/resources/static/uploads/posts/";
    private static final String PUBLIC_PATH = "/uploads/posts/";
    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/webp", "image/gif");
    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024; // 5MB

    // ===================== ADMIN (mọi trạng thái) =====================

    public Page<Post> getAllPostsForAdmin(Pageable pageable) {
        return postRepository.findAll(pageable);
    }

    public Post getPostById(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bài viết với id: " + id));
    }

    /**
     * Dùng chung cho cả thêm mới và cập nhật, giống pattern gốc của bạn.
     * - Nếu post.getId() == null: tạo mới, sinh slug, view count = 0.
     * - Nếu có id: load bản ghi cũ để giữ lại createdAt/viewCount, chỉ đổi slug khi title thay đổi,
     *   chỉ đổi thumbnail khi có file mới (không cần controller tự fetch lại thumbnail cũ như code gốc).
     */
    public Post savePost(Post post, MultipartFile thumbnailFile) throws IOException {
        if (post.getId() != null) {
            Post existing = getPostById(post.getId());
            post.setCreatedAt(existing.getCreatedAt());
            post.setViewCount(existing.getViewCount() != null ? existing.getViewCount() : 0L);
            post.setSlug((existing.getTitle().equals(post.getTitle()) && existing.getSlug() != null)
                    ? existing.getSlug()
                    : generateUniqueSlug(post.getTitle()));

            if (thumbnailFile == null || thumbnailFile.isEmpty()) {
                post.setThumbnailUrl(existing.getThumbnailUrl());
            } else {
                post.setThumbnailUrl(storeThumbnail(thumbnailFile));
                deleteFileQuietly(existing.getThumbnailUrl(), UPLOAD_DIR, PUBLIC_PATH);
            }
        } else {
            post.setSlug(generateUniqueSlug(post.getTitle()));
            post.setViewCount(0L);
            if (thumbnailFile != null && !thumbnailFile.isEmpty()) {
                post.setThumbnailUrl(storeThumbnail(thumbnailFile));
            }
        }
        if (post.getStatus() == null) {
            post.setStatus(Post.PostStatus.DRAFT);
        }
        return postRepository.save(post);
    }

    public void deletePost(Long id) {
        Post post = getPostById(id);
        deleteFileQuietly(post.getThumbnailUrl(), UPLOAD_DIR, PUBLIC_PATH);
        postRepository.delete(post);
    }

    // ===================== PUBLIC (chỉ bài PUBLISHED) =====================

    public Page<Post> getPublishedPosts(Pageable pageable) {
        return postRepository.findByStatusOrderByCreatedAtDesc(Post.PostStatus.PUBLISHED, pageable);
    }

    public Page<Post> getPostsByCategory(String category, Pageable pageable) {
        return postRepository.findByCategoryAndStatusOrderByCreatedAtDesc(category, Post.PostStatus.PUBLISHED, pageable);
    }

    public List<Post> getLatestPosts() {
        return postRepository.findTop6ByStatusOrderByCreatedAtDesc(Post.PostStatus.PUBLISHED);
    }

    public Page<Post> searchPosts(String keyword, Pageable pageable) {
        return postRepository.searchByKeyword(keyword, Post.PostStatus.PUBLISHED, pageable);
    }

    public List<String> getAllCategories() {
        return postRepository.findDistinctCategoryByStatus(Post.PostStatus.PUBLISHED);
    }

    /**
     * Xem chi tiết ngoài trang public - chỉ trả bài PUBLISHED (trước đây trang public gọi thẳng
     * getPostById() không lọc trạng thái, nghĩa là đổi id trên URL là xem được cả bài DRAFT/ARCHIVED).
     * Đồng thời tự tăng view count.
     */
    public Post getPublicPostById(Long id) {
        Post post = postRepository.findById(id)
                .filter(p -> p.getStatus() == Post.PostStatus.PUBLISHED)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bài viết với id: " + id));
        post.setViewCount(post.getViewCount() + 1);
        return postRepository.save(post);
    }

    // ===================== HELPERS (upload + slug) =====================

    private String storeThumbnail(MultipartFile file) throws IOException {
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new RuntimeException("Kích thước ảnh vượt quá 5MB");
        }
        if (file.getContentType() == null || !ALLOWED_TYPES.contains(file.getContentType())) {
            throw new RuntimeException("Chỉ chấp nhận ảnh JPEG, PNG, WEBP hoặc GIF");
        }

        String ext = "";
        String original = file.getOriginalFilename();
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf('.'));
        }
        String fileName = UUID.randomUUID() + ext;

        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        Files.copy(file.getInputStream(), uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
        return PUBLIC_PATH + fileName;
    }

    private void deleteFileQuietly(String publicUrl, String uploadDir, String publicPath) {
        if (publicUrl == null || publicUrl.isBlank()) return;
        try {
            String fileName = publicUrl.substring(publicUrl.lastIndexOf('/') + 1);
            Files.deleteIfExists(Paths.get(uploadDir).resolve(fileName));
        } catch (IOException ignored) {
            // Không làm fail thao tác chính chỉ vì không xoá được file cũ
        }
    }

    private static final Pattern NON_LATIN = Pattern.compile("[^\\w-]");
    private static final Pattern WHITESPACE = Pattern.compile("[\\s]+");

    private String generateUniqueSlug(String title) {
        String base = toSlug(title);
        String slug = base;
        int counter = 1;
        while (postRepository.existsBySlug(slug)) {
            slug = base + "-" + counter++;
        }
        return slug;
    }

    private String toSlug(String input) {
        String noWhitespace = WHITESPACE.matcher(input).replaceAll("-");
        String normalized = Normalizer.normalize(noWhitespace, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .replace('đ', 'd').replace('Đ', 'D');
        String slug = NON_LATIN.matcher(normalized).replaceAll("");
        return slug.toLowerCase().replaceAll("-+", "-").replaceAll("^-|-$", "");
    }
}