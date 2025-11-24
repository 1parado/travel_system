package com.travel.service;

import com.travel.entity.CartItem;

import java.util.List;

public interface CartService {
    CartItem add(Long userId, String type, Long targetId, Integer quantity, String payload);
    List<CartItem> list(Long userId);
    void remove(Long userId, Long cartId);
    void clear(Long userId);
    java.util.List<com.travel.entity.OrderMain> checkout(Long userId);
}