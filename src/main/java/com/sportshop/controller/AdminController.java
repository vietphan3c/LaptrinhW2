package com.sportshop.controller;

import com.sportshop.model.*;
import com.sportshop.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.*;

@Controller
@RequestMapping("/admin")
public class AdminController {
    @Autowired private ProductService productService;
    @Autowired private CategoryService categoryService;
    @Autowired private OrderService orderService;

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("totalProducts", productService.findAll().size());
        model.addAttribute("totalOrders", orderService.findAll().size());
        model.addAttribute("totalCategories", categoryService.findAll().size());
        model.addAttribute("recentOrders", orderService.findAll().stream().limit(5).toList());
        return "admin/dashboard";
    }

    @GetMapping("/products")
    public String products(Model model) {
        model.addAttribute("products", productService.findAll());
        return "admin/products";
    }

    @GetMapping("/products/add")
    public String addForm(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "admin/product-form";
    }

    @PostMapping("/products/save")
    public String saveProduct(@RequestParam String name, @RequestParam String description,
                               @RequestParam BigDecimal price, @RequestParam Integer stock,
                               @RequestParam String brand, @RequestParam Long categoryId,
                               @RequestParam(required = false) String size,
                               @RequestParam(required = false) MultipartFile imageFile) throws IOException {
        String imagePath = "/images/default.png";
        if (imageFile != null && !imageFile.isEmpty()) {
            String filename = System.currentTimeMillis() + "_" + imageFile.getOriginalFilename();
            Path uploadPath = Paths.get("src/main/resources/static/images/uploads/");
            Files.createDirectories(uploadPath);
            Files.copy(imageFile.getInputStream(), uploadPath.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
            imagePath = "/images/uploads/" + filename;
        }
        productService.save(Product.builder().name(name).description(description).price(price)
            .stock(stock).brand(brand).image(imagePath).size(size)
            .category(categoryService.findById(categoryId).orElse(null)).build());
        return "redirect:/admin/products";
    }

    @GetMapping("/products/edit/{id}")
    public String editProduct(@PathVariable Long id, Model model) {
        productService.findById(id).ifPresent(p -> model.addAttribute("product", p));
        model.addAttribute("categories", categoryService.findAll());
        return "admin/product-form";
    }

    @PostMapping("/products/update/{id}")
    public String updateProduct(@PathVariable Long id, @RequestParam String name,
                                 @RequestParam String description, @RequestParam BigDecimal price,
                                 @RequestParam Integer stock, @RequestParam String brand,
                                 @RequestParam Long categoryId, @RequestParam(required = false) String size) {
        Product product = productService.findById(id).orElse(null);
        if (product != null) {
            product.setName(name);
            product.setDescription(description);
            product.setPrice(price);
            product.setStock(stock);
            product.setBrand(brand);
            product.setSize(size);
            product.setCategory(categoryService.findById(categoryId).orElse(null));
            productService.save(product);
        }
        return "redirect:/admin/products";
    }

    @PostMapping("/products/delete/{id}")
    public String deleteProduct(@PathVariable Long id) {
        productService.delete(id);
        return "redirect:/admin/products";
    }

    @GetMapping("/categories")
    public String categories(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "admin/categories";
    }

    @PostMapping("/categories/save")
    public String saveCategory(@RequestParam String name, @RequestParam String slug) {
        categoryService.save(Category.builder().name(name).slug(slug).build());
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/delete/{id}")
    public String deleteCategory(@PathVariable Long id) {
        categoryService.delete(id);
        return "redirect:/admin/categories";
    }

    @GetMapping("/orders")
    public String orders(Model model) {
        model.addAttribute("orders", orderService.findAll());
        return "admin/orders";
    }

    @PostMapping("/orders/status/{id}")
    public String updateStatus(@PathVariable Long id, @RequestParam Order.Status status) {
        orderService.updateStatus(id, status);
        return "redirect:/admin/orders";
    }
}
