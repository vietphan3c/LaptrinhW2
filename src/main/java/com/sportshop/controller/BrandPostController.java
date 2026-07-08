package com.sportshop.controller;

import com.sportshop.model.Post;
import com.sportshop.service.BrandService;
import com.sportshop.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class BrandPostController {

    private final BrandService brandService;
    private final PostService postService;

    @GetMapping("/brands")
    public String listBrands(Model model) {
        // Chỉ hiển thị brand đang ACTIVE
        model.addAttribute("brands", brandService.getActiveBrands());
        return "user/brand-list";
    }

    @GetMapping("/posts")
    public String listPosts(@RequestParam(value = "category", required = false) String category,
                             @PageableDefault(size = 9) Pageable pageable,
                             Model model) {

        Page<Post> posts;
        if (category != null && !category.isBlank()) {
            posts = postService.getPostsByCategory(category, pageable);
            model.addAttribute("selectedCategory", category);
        } else {
            posts = postService.getPublishedPosts(pageable);
            model.addAttribute("selectedCategory", "Tất cả");
        }

        model.addAttribute("posts", posts);
        // Lấy danh mục thực tế từ các bài đã publish thay vì danh sách cứng có thể lệch dữ liệu thật
        model.addAttribute("categories", postService.getAllCategories());

        return "user/post-list";
    }

    @GetMapping("/posts/{id}")
    public String viewPost(@PathVariable Long id, Model model) {
        // Chỉ trả bài PUBLISHED và tự tăng view count - trước đây dùng chung hàm với admin nên
        // ai cũng xem được bài DRAFT/ARCHIVED chỉ bằng cách đổi id trên URL.
        model.addAttribute("post", postService.getPublicPostById(id));
        model.addAttribute("latestPosts", postService.getLatestPosts());
        return "user/post-detail";
    }
}