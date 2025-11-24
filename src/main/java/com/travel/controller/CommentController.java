package com.travel.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.dto.CreateCommentRequest;
import com.travel.entity.Comment;
import com.travel.service.CommentService;
import com.travel.utils.Result;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/comment")
public class CommentController {
    private final CommentService commentService;
    public CommentController(CommentService commentService) { this.commentService = commentService; }

    @GetMapping("/list")
    public Result<Map<String, Object>> list(@RequestParam("type") String type,
                                            @RequestParam("targetId") Long targetId,
                                            @RequestParam(value = "page", required = false) Integer page,
                                            @RequestParam(value = "size", required = false) Integer size) {
        int p = page == null || page <= 0 ? 1 : page;
        int s = size == null || size <= 0 ? 10 : size;
        Page<Comment> pg = commentService.list(type, targetId, p, s);
        return Result.ok(Map.of("items", pg.getRecords(), "total", pg.getTotal()));
    }

    @PostMapping("/create")
    public Result<Comment> create(@Valid @RequestBody CreateCommentRequest req) {
        Long uid = currentUserId();
        Comment c = commentService.add(uid, req.getType(), req.getTargetId(), req.getRating(), req.getContent());
        return Result.ok(c);
    }

    private Long currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Object details = auth.getDetails();
        if (details instanceof Long) return (Long) details;
        throw new IllegalStateException("认证信息缺失");
    }
}