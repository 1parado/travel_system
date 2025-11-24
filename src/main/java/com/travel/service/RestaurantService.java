package com.travel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.entity.Restaurant;

public interface RestaurantService {
    Page<Restaurant> listByCity(String city, int page, int size);
    Restaurant getById(Long id);
}