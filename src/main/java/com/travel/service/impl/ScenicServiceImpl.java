package com.travel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.entity.Scenic;
import com.travel.entity.ScenicTicket;
import com.travel.mapper.ScenicMapper;
import com.travel.mapper.ScenicTicketMapper;
import com.travel.service.ScenicService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ScenicServiceImpl implements ScenicService {
    private final ScenicMapper scenicMapper;
    private final ScenicTicketMapper ticketMapper;

    public ScenicServiceImpl(ScenicMapper scenicMapper, ScenicTicketMapper ticketMapper) {
        this.scenicMapper = scenicMapper;
        this.ticketMapper = ticketMapper;
    }

    @Override
    public Page<Scenic> list(int page, int size, String city) {
        Page<Scenic> p = new Page<>(page, size);
        LambdaQueryWrapper<Scenic> qw = new LambdaQueryWrapper<>();
        if (city != null && !city.isEmpty()) qw.eq(Scenic::getCity, city);
        return scenicMapper.selectPage(p, qw);
    }

    @Override
    public List<ScenicTicket> tickets(Long scenicId) {
        return ticketMapper.selectList(new LambdaQueryWrapper<ScenicTicket>().eq(ScenicTicket::getScenicId, scenicId));
    }

    @Override
    public List<Scenic> listByBounds(double minLat, double maxLat, double minLng, double maxLng) {
        return scenicMapper.selectList(new LambdaQueryWrapper<Scenic>()
                .between(Scenic::getLatitude, minLat, maxLat)
                .between(Scenic::getLongitude, minLng, maxLng));
    }
}

