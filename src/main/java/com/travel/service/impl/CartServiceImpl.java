package com.travel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.travel.entity.CartItem;
import com.travel.entity.OrderMain;
import com.travel.mapper.CartItemMapper;
import com.travel.service.CartService;
import com.travel.service.OrderService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class CartServiceImpl implements CartService {
    private final CartItemMapper cartItemMapper;
    private final OrderService orderService;
    private final ObjectMapper objectMapper;

    public CartServiceImpl(CartItemMapper cartItemMapper, OrderService orderService, ObjectMapper objectMapper) {
        this.cartItemMapper = cartItemMapper;
        this.orderService = orderService;
        this.objectMapper = objectMapper;
    }

    @Override
    public CartItem add(Long userId, String type, Long targetId, Integer quantity, String payload) {
        CartItem ci = new CartItem();
        ci.setUserId(userId);
        ci.setTargetType(type);
        ci.setTargetId(targetId);
        ci.setQuantity(quantity == null ? 1 : quantity);
        ci.setPayload(payload);
        ci.setCreatedAt(LocalDateTime.now());
        ci.setUpdatedAt(LocalDateTime.now());
        cartItemMapper.insert(ci);
        return ci;
    }

    @Override
    public List<CartItem> list(Long userId) {
        return cartItemMapper.selectList(new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId).orderByDesc(CartItem::getCreatedAt));
    }

    @Override
    public void remove(Long userId, Long cartId) {
        CartItem ci = cartItemMapper.selectById(cartId);
        if (ci != null && ci.getUserId().equals(userId)) cartItemMapper.deleteById(cartId);
    }

    @Override
    public void clear(Long userId) {
        cartItemMapper.delete(new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId));
    }

    @Override
    public List<OrderMain> checkout(Long userId) {
        List<CartItem> items = list(userId);
        List<OrderMain> orders = new ArrayList<>();
        for (CartItem ci : items) {
            switch (ci.getTargetType()) {
                case "FLIGHT":
                    orders.add(orderService.createFlightOrder(userId, ci.getTargetId()));
                    break;
                case "HOTEL":
                    int nights = extractInt(ci.getPayload(), "nights", 1);
                    orders.add(orderService.createHotelOrder(userId, ci.getTargetId(), nights));
                    break;
                case "SCENIC":
                    int quantity = ci.getQuantity() == null ? 1 : ci.getQuantity();
                    orders.add(orderService.createScenicOrder(userId, ci.getTargetId(), quantity));
                    break;
                case "CAR":
                    int days = extractInt(ci.getPayload(), "days", 1);
                    orders.add(orderService.createCarOrder(userId, ci.getTargetId(), days));
                    break;
                case "RESTAURANT":
                    int people = extractInt(ci.getPayload(), "people", 2);
                    orders.add(orderService.createRestaurantOrder(userId, ci.getTargetId(), people));
                    break;
                default:
                    break;
            }
        }
        clear(userId);
        return orders;
    }

    private int extractInt(String payload, String key, int def) {
        try {
            if (payload == null || payload.isEmpty()) return def;
            var node = objectMapper.readTree(payload);
            var v = node.get(key);
            return v == null ? def : v.asInt(def);
        } catch (Exception e) { return def; }
    }
}