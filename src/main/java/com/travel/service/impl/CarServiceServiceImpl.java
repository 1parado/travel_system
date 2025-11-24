package com.travel.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.entity.CarService;
import com.travel.mapper.CarServiceMapper;
import com.travel.service.CarServiceService;
import org.springframework.stereotype.Service;

@Service
public class CarServiceServiceImpl implements CarServiceService {
    private final CarServiceMapper carMapper;
    public CarServiceServiceImpl(CarServiceMapper carMapper) { this.carMapper = carMapper; }
    @Override
    public Page<CarService> list(int page, int size) {
        return carMapper.selectPage(new Page<>(page, size), null);
    }

    @Override
    public CarService getById(Long id) {
        return carMapper.selectById(id);
    }
}

