package com.sportshop.service;

import com.sportshop.dto.CartItem;
import com.sportshop.model.*;
import com.sportshop.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.*;

@Service
public class OrderService {
    @Autowired private OrderRepository orderRepository;

    public Order createOrder(User user, Map<Long, CartItem> cart, String address, String phone, String note) {
        Order order = Order.builder().user(user).shippingAddress(address).phone(phone).note(note).status(Order.Status.PENDING).build();
        List<OrderItem> items = new ArrayList<>();
        for (CartItem ci : cart.values()) {
            items.add(OrderItem.builder().order(order).product(ci.getProduct())
                .quantity(ci.getQuantity()).price(ci.getProduct().getPrice()).build());
        }
        order.setItems(items);
        order.setTotal(cart.values().stream()
            .map(i -> i.getProduct().getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add));
        return orderRepository.save(order);
    }

    public List<Order> findByUser(Long userId) { return orderRepository.findByUserIdOrderByCreatedAtDesc(userId); }
    public List<Order> findAll() { return orderRepository.findAll(); }
    public Optional<Order> findById(Long id) { return orderRepository.findById(id); }

    public Order updateStatus(Long id, Order.Status status) {
        Order order = orderRepository.findById(id).orElseThrow();
        order.setStatus(status);
        return orderRepository.save(order);
    }
}
