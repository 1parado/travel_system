package com.travel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.entity.Restaurant;
import com.travel.mapper.RestaurantMapper;
import com.travel.service.RestaurantService;
import org.springframework.stereotype.Service;

@Service
public class RestaurantServiceImpl implements RestaurantService {
    private final RestaurantMapper restaurantMapper;

    public RestaurantServiceImpl(RestaurantMapper restaurantMapper) { this.restaurantMapper = restaurantMapper; }

    @Override
    public Page<Restaurant> listByCity(String city, int page, int size) {
        Page<Restaurant> p = new Page<>(page, size);
        LambdaQueryWrapper<Restaurant> qw = new LambdaQueryWrapper<Restaurant>();
        if (city != null && !city.isEmpty()) qw.eq(Restaurant::getCity, city);
        return restaurantMapper.selectPage(p, qw);
    }

    @Override
    public Restaurant getById(Long id) { return restaurantMapper.selectById(id); }
}