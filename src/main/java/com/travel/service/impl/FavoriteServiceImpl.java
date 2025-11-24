package com.travel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.travel.entity.Favorite;
import com.travel.mapper.FavoriteMapper;
import com.travel.service.FavoriteService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FavoriteServiceImpl implements FavoriteService {
    private final FavoriteMapper favoriteMapper;
    public FavoriteServiceImpl(FavoriteMapper favoriteMapper) { this.favoriteMapper = favoriteMapper; }

    @Override
    public boolean toggle(Long userId, String type, Long targetId) {
        Favorite f = favoriteMapper.selectOne(new LambdaQueryWrapper<Favorite>().eq(Favorite::getUserId, userId).eq(Favorite::getTargetType, type).eq(Favorite::getTargetId, targetId));
        if (f != null) { favoriteMapper.deleteById(f.getId()); return false; }
        Favorite n = new Favorite();
        n.setUserId(userId);
        n.setTargetType(type);
        n.setTargetId(targetId);
        n.setCreatedAt(LocalDateTime.now());
        favoriteMapper.insert(n);
        return true;
    }

    @Override
    public List<Favorite> list(Long userId, String type) {
        LambdaQueryWrapper<Favorite> qw = new LambdaQueryWrapper<Favorite>().eq(Favorite::getUserId, userId);
        if (type != null && !type.isEmpty()) qw.eq(Favorite::getTargetType, type);
        return favoriteMapper.selectList(qw);
    }
}