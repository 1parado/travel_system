package com.travel.service;

import com.travel.entity.Flight;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.time.LocalDate;
import java.util.List;

public interface FlightService {
    List<Flight> search(String from, String to, LocalDate date);
    Page<Flight> searchPaged(String from, String to, LocalDate date, int page, int size, String sort, boolean asc);
    Flight getById(Long id);
}
