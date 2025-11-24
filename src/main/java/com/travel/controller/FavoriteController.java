package com.travel.controller;

import com.travel.entity.Favorite;
import com.travel.service.FavoriteService;
import com.travel.utils.Result;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favorite")
public class FavoriteController {
    private final FavoriteService favoriteService;
    public FavoriteController(FavoriteService favoriteService) { this.favoriteService = favoriteService; }

    @PostMapping("/toggle")
    public Result<Boolean> toggle(@RequestParam("type") String type, @RequestParam("targetId") Long targetId) {
        boolean added = favoriteService.toggle(currentUserId(), type, targetId);
        return Result.ok(added);
    }

    @GetMapping
    public Result<List<Favorite>> list(@RequestParam(value="type", required=false) String type) {
        return Result.ok(favoriteService.list(currentUserId(), type));
    }

    private Long currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Object details = auth.getDetails();
        if (details instanceof Long) return (Long) details;
        throw new IllegalStateException("认证信息缺失");
    }
}