package com.travel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.entity.Hotel;
import com.travel.entity.HotelRoom;

import java.util.List;

public interface HotelService {
    Page<Hotel> listByCity(String city, int page, int size);
    Hotel getById(Long id);
    List<HotelRoom> rooms(Long hotelId);
    List<Hotel> listByBounds(double minLat, double maxLat, double minLng, double maxLng);
}

