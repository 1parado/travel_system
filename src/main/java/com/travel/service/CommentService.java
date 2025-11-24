package com.travel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.entity.Comment;

public interface CommentService {
    Page<Comment> list(String type, Long targetId, int page, int size);
    Comment add(Long userId, String type, Long targetId, Integer rating, String content);
}