package com.sportshop.controller;

import com.sportshop.model.Brand;
import com.sportshop.model.Post;
import com.sportshop.service.BrandService;
import com.sportshop.service.PostService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminBrandPostController {

    private final BrandService brandService;
    private final PostService postService;

    // === Constructor Injection (AN TOÀN – KHÔNG DÙNG LOMBOK) ===
    public AdminBrandPostController(BrandService brandService, PostService postService) {
        this.brandService = brandService;
        this.postService = postService;
    }

    // ==================== BRAND ====================

    @GetMapping("/brands")
    public String listBrands(Model model) {
        model.addAttribute("brands", brandService.getAllBrands());
        return "admin/brand-list";
    }

    @GetMapping("/brands/add")
    public String showAddBrandForm(Model model) {
        model.addAttribute("brand", new Brand());
        model.addAttribute("statuses", Brand.BrandStatus.values());
        return "admin/brand-form";
    }

    @PostMapping("/brands/add")
    public String addBrand(
            @ModelAttribute Brand brand,
            @RequestParam(value = "logoFile", required = false) MultipartFile logoFile,
            RedirectAttributes redirectAttributes
    ) {
        try {
            brandService.saveBrand(brand, logoFile);
            redirectAttributes.addFlashAttribute("success", "Thêm brand thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/brands";
    }

    @GetMapping("/brands/edit/{id}")
    public String showEditBrandForm(@PathVariable Long id, Model model) {
        model.addAttribute("brand", brandService.getBrandById(id));
        model.addAttribute("statuses", Brand.BrandStatus.values());
        return "admin/brand-form";
    }

    @PostMapping("/brands/edit/{id}")
    public String editBrand(
            @PathVariable Long id,
            @ModelAttribute Brand brand,
            @RequestParam(value = "logoFile", required = false) MultipartFile logoFile,
            RedirectAttributes redirectAttributes
    ) {
        try {
            brand.setId(id);
            brandService.saveBrand(brand, logoFile);
            redirectAttributes.addFlashAttribute("success", "Cập nhật brand thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/brands";
    }

    // Đổi từ GET sang POST: xoá là thao tác có side-effect, không nên để GET
    // (tránh bot/prefetch/trình duyệt vô tình gọi và xoá nhầm dữ liệu).
    // Template cần đổi nút xoá từ <a href="..."> sang <form method="post">.
    @PostMapping("/brands/delete/{id}")
    public String deleteBrand(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            brandService.deleteBrand(id);
            redirectAttributes.addFlashAttribute("success", "Xóa brand thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/brands";
    }

    // ==================== POST ====================

    @GetMapping("/posts")
    public String listPosts(@PageableDefault(size = 20) Pageable pageable, Model model) {
        Page<Post> posts = postService.getAllPostsForAdmin(pageable);
        model.addAttribute("posts", posts);
        return "admin/post-list";
    }

    @GetMapping("/posts/add")
    public String showAddPostForm(Model model) {
        model.addAttribute("post", new Post());
        model.addAttribute("categories", List.of("Tin tức", "Khuyến mãi", "Hướng dẫn", "Sản phẩm mới"));
        model.addAttribute("statuses", Post.PostStatus.values());
        return "admin/post-form";
    }

    @PostMapping("/posts/add")
    public String addPost(
            @ModelAttribute Post post,
            @RequestParam(value = "thumbnailFile", required = false) MultipartFile thumbnailFile,
            RedirectAttributes redirectAttributes
    ) {
        try {
            postService.savePost(post, thumbnailFile);
            redirectAttributes.addFlashAttribute("success", "Thêm bài viết thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/posts";
    }

    @GetMapping("/posts/edit/{id}")
    public String showEditPostForm(@PathVariable Long id, Model model) {
        model.addAttribute("post", postService.getPostById(id));
        model.addAttribute("categories", List.of("Tin tức", "Khuyến mãi", "Hướng dẫn", "Sản phẩm mới"));
        model.addAttribute("statuses", Post.PostStatus.values());
        return "admin/post-form";
    }

    @PostMapping("/posts/edit/{id}")
    public String editPost(
            @PathVariable Long id,
            @ModelAttribute Post post,
            @RequestParam(value = "thumbnailFile", required = false) MultipartFile thumbnailFile,
            RedirectAttributes redirectAttributes
    ) {
        try {
            post.setId(id);
            postService.savePost(post, thumbnailFile);
            redirectAttributes.addFlashAttribute("success", "Cập nhật bài viết thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/posts";
    }

    @PostMapping("/posts/delete/{id}")
    public String deletePost(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            postService.deletePost(id);
            redirectAttributes.addFlashAttribute("success", "Xóa bài viết thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/posts";
    }
}