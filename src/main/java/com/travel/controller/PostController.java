package com.travel.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.dto.CreatePostRequest;
import com.travel.entity.Post;
import com.travel.service.PostService;
import com.travel.utils.Result;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/post")
public class PostController {
    private final PostService postService;
    public PostController(PostService postService) { this.postService = postService; }

    @GetMapping
    public Result<java.util.Map<String,Object>> list(@RequestParam(value="page",required=false) Integer page,
                                                     @RequestParam(value="size",required=false) Integer size,
                                                     @RequestParam(value="city",required=false) String city,
                                                     @RequestParam(value="tag",required=false) String tag) {
        int p = page == null || page <= 0 ? 1 : page;
        int s = size == null || size <= 0 ? 10 : size;
        Page<Post> pg = postService.list(p, s, city, tag);
        return Result.ok(java.util.Map.of("items", pg.getRecords(), "total", pg.getTotal()));
    }

    @GetMapping("/{id}")
    public Result<Post> detail(@PathVariable("id") Long id) { return Result.ok(postService.get(id)); }

    @PostMapping("/create")
    public Result<Post> create(@Valid @RequestBody CreatePostRequest req) {
        Long uid = currentUserId();
        Post p = postService.create(uid, req.getTitle(), req.getContent(), req.getImages(), req.getTags(), req.getCity());
        return Result.ok(p);
    }

    private Long currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Object details = auth.getDetails();
        if (details instanceof Long) return (Long) details;
        throw new IllegalStateException("认证信息缺失");
    }
}