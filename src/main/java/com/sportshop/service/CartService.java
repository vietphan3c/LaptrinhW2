package com.sportshop.service;

import com.sportshop.dto.CartItem;
import com.sportshop.model.Product;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.*;

@Service
public class CartService {
    private static final String CART_KEY = "cart";

    @SuppressWarnings("unchecked")
    public Map<Long, CartItem> getCart(HttpSession session) {
        Map<Long, CartItem> cart = (Map<Long, CartItem>) session.getAttribute(CART_KEY);
        if (cart == null) { cart = new LinkedHashMap<>(); session.setAttribute(CART_KEY, cart); }
        return cart;
    }

    public void addToCart(HttpSession session, Product product, int quantity) {
        Map<Long, CartItem> cart = getCart(session);
        if (cart.containsKey(product.getId())) cart.get(product.getId()).setQuantity(cart.get(product.getId()).getQuantity() + quantity);
        else cart.put(product.getId(), new CartItem(product, quantity));
    }

    public void updateQuantity(HttpSession session, Long productId, int quantity) {
        Map<Long, CartItem> cart = getCart(session);
        if (quantity <= 0) cart.remove(productId);
        else if (cart.containsKey(productId)) cart.get(productId).setQuantity(quantity);
    }

    public void removeItem(HttpSession session, Long productId) { getCart(session).remove(productId); }
    public void clearCart(HttpSession session) { session.removeAttribute(CART_KEY); }

    public BigDecimal getTotal(HttpSession session) {
        return getCart(session).values().stream()
            .map(i -> i.getProduct().getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int getCartCount(HttpSession session) {
        return getCart(session).values().stream().mapToInt(CartItem::getQuantity).sum();
    }
}
