package com.travel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.entity.Hotel;
import com.travel.entity.HotelRoom;
import com.travel.mapper.HotelMapper;
import com.travel.mapper.HotelRoomMapper;
import com.travel.service.HotelService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HotelServiceImpl implements HotelService {
    private final HotelMapper hotelMapper;
    private final HotelRoomMapper roomMapper;

    public HotelServiceImpl(HotelMapper hotelMapper, HotelRoomMapper roomMapper) {
        this.hotelMapper = hotelMapper;
        this.roomMapper = roomMapper;
    }

    @Override
    public Page<Hotel> listByCity(String city, int page, int size) {
        Page<Hotel> p = new Page<>(page, size);
        LambdaQueryWrapper<Hotel> qw = new LambdaQueryWrapper<Hotel>().eq(Hotel::getCity, city);
        return hotelMapper.selectPage(p, qw);
    }

    @Override
    public Hotel getById(Long id) { return hotelMapper.selectById(id); }

    @Override
    public List<HotelRoom> rooms(Long hotelId) {
        return roomMapper.selectList(new LambdaQueryWrapper<HotelRoom>().eq(HotelRoom::getHotelId, hotelId));
    }

    @Override
    public List<Hotel> listByBounds(double minLat, double maxLat, double minLng, double maxLng) {
        return hotelMapper.selectList(new LambdaQueryWrapper<Hotel>()
                .between(Hotel::getLatitude, minLat, maxLat)
                .between(Hotel::getLongitude, minLng, maxLng));
    }
}

