package com.travel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.entity.CarService;

public interface CarServiceService {
    Page<CarService> list(int page, int size);
    CarService getById(Long id);
}

