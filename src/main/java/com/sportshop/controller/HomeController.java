package com.sportshop.controller;

import com.sportshop.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class HomeController {

    @Autowired private ProductService productService;
    @Autowired private CategoryService categoryService;
    @Autowired private CartService cartService;

    @Autowired private BrandService brandService;
    @Autowired private PostService postService;

    @GetMapping("/")
    public String home(Model model, HttpSession session) {
        model.addAttribute("products", productService.findLatest());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("brands", brandService.getAllBrands());
        model.addAttribute("posts", postService.getLatestPosts());
        model.addAttribute("cartCount", cartService.getCartCount(session));
        return "user/home";
    }
    @GetMapping("/products")
    public String products(@RequestParam(required = false) Long categoryId,
                           @RequestParam(required = false) String keyword,
                           Model model, HttpSession session) {
        if (keyword != null && !keyword.isBlank()) {
            model.addAttribute("products", productService.search(keyword));
            model.addAttribute("keyword", keyword);
        } else if (categoryId != null) {
            model.addAttribute("products", productService.findByCategory(categoryId));
            model.addAttribute("selectedCategory", categoryId);
        } else {
            model.addAttribute("products", productService.findAll());
        }
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("cartCount", cartService.getCartCount(session));
        return "user/products";
    }

    @GetMapping("/products/{id}")
    public String detail(@PathVariable Long id, Model model, HttpSession session) {
        productService.findById(id).ifPresent(p -> model.addAttribute("product", p));
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("cartCount", cartService.getCartCount(session));
        return "user/product-detail";
    }

    @GetMapping("/login")
    public String login() { return "user/login"; }

    @GetMapping("/register")
    public String register() { return "user/register"; }
}
