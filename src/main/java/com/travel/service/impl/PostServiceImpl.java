package com.travel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.entity.Post;
import com.travel.mapper.PostMapper;
import com.travel.service.PostService;
import org.springframework.stereotype.Service;

@Service
public class PostServiceImpl implements PostService {
    private final PostMapper postMapper;
    public PostServiceImpl(PostMapper postMapper) { this.postMapper = postMapper; }

    @Override
    public Page<Post> list(int page, int size, String city, String tag) {
        LambdaQueryWrapper<Post> qw = new LambdaQueryWrapper<>();
        if (city != null && !city.isEmpty()) qw.eq(Post::getCity, city);
        if (tag != null && !tag.isEmpty()) qw.like(Post::getTags, tag);
        qw.orderByDesc(Post::getCreatedAt);
        return postMapper.selectPage(new Page<>(page, size), qw);
    }

    @Override
    public Post create(Long userId, String title, String content, String images, String tags, String city) {
        Post p = new Post();
        p.setUserId(userId);
        p.setTitle(title);
        p.setContent(content);
        p.setImages(images);
        p.setTags(tags);
        p.setCity(city);
        p.setCreatedAt(java.time.LocalDateTime.now());
        p.setUpdatedAt(java.time.LocalDateTime.now());
        postMapper.insert(p);
        return p;
    }

    @Override
    public Post get(Long id) { return postMapper.selectById(id); }
}