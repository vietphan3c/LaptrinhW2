package com.sportshop.controller;

import com.sportshop.model.User;
import com.sportshop.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/order")
public class OrderController {
    @Autowired private OrderService orderService;
    @Autowired private CartService cartService;
    @Autowired private UserService userService;

    @GetMapping("/checkout")
    public String checkout(Model model, HttpSession session, @AuthenticationPrincipal UserDetails ud) {
        model.addAttribute("cart", cartService.getCart(session));
        model.addAttribute("total", cartService.getTotal(session));
        model.addAttribute("cartCount", cartService.getCartCount(session));
        userService.findByEmail(ud.getUsername()).ifPresent(u -> model.addAttribute("user", u));
        return "user/checkout";
    }

    @PostMapping("/place")
    public String place(@RequestParam String address, @RequestParam String phone,
                        @RequestParam(required = false) String note,
                        HttpSession session, @AuthenticationPrincipal UserDetails ud) {
        User user = userService.findByEmail(ud.getUsername()).orElseThrow();
        var cart = cartService.getCart(session);
        if (cart.isEmpty()) return "redirect:/cart";
        orderService.createOrder(user, cart, address, phone, note);
        cartService.clearCart(session);
        return "redirect:/order/history?success=true";
    }

    @GetMapping("/history")
    public String history(Model model, @AuthenticationPrincipal UserDetails ud, HttpSession session) {
        userService.findByEmail(ud.getUsername())
            .ifPresent(u -> model.addAttribute("orders", orderService.findByUser(u.getId())));
        model.addAttribute("cartCount", cartService.getCartCount(session));
        return "user/order-history";
    }
}
