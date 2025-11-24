package com.travel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.entity.Post;

public interface PostService {
    Page<Post> list(int page, int size, String city, String tag);
    Post create(Long userId, String title, String content, String images, String tags, String city);
    Post get(Long id);
}