package com.travel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.entity.Comment;
import com.travel.mapper.CommentMapper;
import com.travel.service.CommentService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class CommentServiceImpl implements CommentService {
    private final CommentMapper commentMapper;

    public CommentServiceImpl(CommentMapper commentMapper) { this.commentMapper = commentMapper; }

    @Override
    public Page<Comment> list(String type, Long targetId, int page, int size) {
        Page<Comment> p = new Page<>(page, size);
        LambdaQueryWrapper<Comment> qw = new LambdaQueryWrapper<Comment>()
                .eq(Comment::getTargetType, type)
                .eq(Comment::getTargetId, targetId)
                .orderByDesc(Comment::getCreatedAt);
        return commentMapper.selectPage(p, qw);
    }

    @Override
    public Comment add(Long userId, String type, Long targetId, Integer rating, String content) {
        Comment c = new Comment();
        c.setUserId(userId);
        c.setTargetType(type);
        c.setTargetId(targetId);
        c.setRating(rating);
        c.setContent(content);
        c.setCreatedAt(LocalDateTime.now());
        c.setUpdatedAt(LocalDateTime.now());
        commentMapper.insert(c);
        return c;
    }
}