package com.travel.controller;

import com.travel.entity.CartItem;
import com.travel.entity.OrderMain;
import com.travel.service.CartService;
import com.travel.utils.Result;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    private final CartService cartService;
    public CartController(CartService cartService) { this.cartService = cartService; }

    @PostMapping("/add")
    public Result<CartItem> add(@RequestParam("type") String type,
                                @RequestParam("targetId") Long targetId,
                                @RequestParam(value="quantity", required=false) Integer quantity,
                                @RequestParam(value="payload", required=false) String payload) {
        return Result.ok(cartService.add(currentUserId(), type, targetId, quantity, payload));
    }

    @GetMapping
    public Result<List<CartItem>> list() { return Result.ok(cartService.list(currentUserId())); }

    @DeleteMapping("/{id}")
    public Result<String> remove(@PathVariable("id") Long id) { cartService.remove(currentUserId(), id); return Result.ok("OK"); }

    @PostMapping("/clear")
    public Result<String> clear() { cartService.clear(currentUserId()); return Result.ok("OK"); }

    @PostMapping("/checkout")
    public Result<List<OrderMain>> checkout() { return Result.ok(cartService.checkout(currentUserId())); }

    private Long currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Object details = auth.getDetails();
        if (details instanceof Long) return (Long) details;
        throw new IllegalStateException("认证信息缺失");
    }
}