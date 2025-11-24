package com.travel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.entity.Flight;
import com.travel.mapper.FlightMapper;
import com.travel.service.FlightService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class FlightServiceImpl implements FlightService {
    private final FlightMapper flightMapper;

    public FlightServiceImpl(FlightMapper flightMapper) {
        this.flightMapper = flightMapper;
    }

    @Override
    public List<Flight> search(String from, String to, LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(23, 59, 59);
        return flightMapper.selectList(new LambdaQueryWrapper<Flight>()
                .eq(Flight::getDepartCity, from)
                .eq(Flight::getArriveCity, to)
                .between(Flight::getDepartTime, start, end)
        );
    }

    @Override
public Page<Flight> searchPaged(String from, String to, LocalDate date, int page, int size, String sort, boolean asc) {
    LocalDateTime start = date.atStartOfDay();
    LocalDateTime end = date.atTime(23, 59, 59);

    Page<Flight> p = new Page<>(page, size);

    LambdaQueryWrapper<Flight> qw = new LambdaQueryWrapper<>();
    qw.eq(Flight::getDepartCity, from)
      .eq(Flight::getArriveCity, to)
      .between(Flight::getDepartTime, start, end);

    if ("price".equalsIgnoreCase(sort)) {
        qw.orderBy(true, asc, Flight::getPrice);
    } else {
        qw.orderBy(true, asc, Flight::getDepartTime);
    }

    return flightMapper.selectPage(p, qw);
}


    @Override
    public Flight getById(Long id) {
        return flightMapper.selectById(id);
    }
}
