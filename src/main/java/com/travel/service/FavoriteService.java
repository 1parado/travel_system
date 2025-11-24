package com.travel.service;

import com.travel.entity.Favorite;

import java.util.List;

public interface FavoriteService {
    boolean toggle(Long userId, String type, Long targetId);
    List<Favorite> list(Long userId, String type);
}