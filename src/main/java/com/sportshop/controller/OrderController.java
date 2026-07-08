package com.sportshop.controller;

import com.sportshop.model.Order;
import com.sportshop.model.User;
import com.sportshop.service.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@RequestMapping("/order")
public class OrderController {
    @Autowired private OrderService orderService;
    @Autowired private CartService cartService;
    @Autowired private UserService userService;
    @Autowired private VNPayService vnPayService;

    @GetMapping("/checkout")
    public String checkout(Model model, HttpSession session, @AuthenticationPrincipal UserDetails ud,
                            @RequestParam(required = false) String error) {
        model.addAttribute("cart", cartService.getCart(session));
        model.addAttribute("total", cartService.getTotal(session));
        model.addAttribute("cartCount", cartService.getCartCount(session));
        userService.findByEmail(ud.getUsername()).ifPresent(u -> model.addAttribute("user", u));
        if ("payment_failed".equals(error)) {
            model.addAttribute("error", "Thanh toán không thành công hoặc đã bị huỷ. Vui lòng thử lại.");
        }
        return "user/checkout";
    }

    @PostMapping("/place")
    public String place(@RequestParam String address, @RequestParam String phone,
                        @RequestParam(required = false) String note,
                        @RequestParam(defaultValue = "COD") String paymentMethod,
                        HttpSession session, @AuthenticationPrincipal UserDetails ud,
                        HttpServletRequest request) {
        User user = userService.findByEmail(ud.getUsername()).orElseThrow();
        var cart = cartService.getCart(session);
        if (cart.isEmpty()) return "redirect:/cart";

        Order.PaymentMethod method = "VNPAY".equalsIgnoreCase(paymentMethod)
                ? Order.PaymentMethod.VNPAY
                : Order.PaymentMethod.COD;

        Order order = orderService.createOrder(user, cart, address, phone, note, method);

        if (method == Order.PaymentMethod.VNPAY) {
            // Chưa xoá giỏ hàng ở đây - chỉ xoá sau khi VNPay xác nhận thanh toán thành công ở /vnpay-return,
            // để nếu khách huỷ giữa chừng thì giỏ hàng vẫn còn nguyên để đặt lại.
            String paymentUrl = vnPayService.createPaymentUrl(order, request);
            return "redirect:" + paymentUrl;
        }

        cartService.clearCart(session);
        return "redirect:/order/history?success=true";
    }

    /**
     * VNPay redirect trình duyệt của khách về đây sau khi thanh toán xong (thành công hoặc thất bại).
     */
    @GetMapping("/vnpay-return")
    public String vnpayReturn(@RequestParam Map<String, String> allParams, HttpSession session) {
        boolean validSignature = vnPayService.validateSignature(allParams);
        String txnRef = allParams.get("vnp_TxnRef");
        String responseCode = allParams.get("vnp_ResponseCode");

        if (validSignature && txnRef != null) {
            Long orderId = Long.valueOf(txnRef);
            if ("00".equals(responseCode)) {
                orderService.markPaymentPaid(orderId);
                cartService.clearCart(session);
                return "redirect:/order/history?success=true";
            } else {
                orderService.markPaymentFailed(orderId);
            }
        }
        return "redirect:/order/checkout?error=payment_failed";
    }

    @GetMapping("/history")
    public String history(Model model, @AuthenticationPrincipal UserDetails ud, HttpSession session) {
        userService.findByEmail(ud.getUsername())
            .ifPresent(u -> model.addAttribute("orders", orderService.findByUser(u.getId())));
        model.addAttribute("cartCount", cartService.getCartCount(session));
        return "user/order-history";
    }
}