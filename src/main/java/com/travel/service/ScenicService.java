package com.travel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.entity.Scenic;
import com.travel.entity.ScenicTicket;

import java.util.List;

public interface ScenicService {
    Page<Scenic> list(int page, int size, String city);
    List<ScenicTicket> tickets(Long scenicId);
    List<Scenic> listByBounds(double minLat, double maxLat, double minLng, double maxLng);
}

