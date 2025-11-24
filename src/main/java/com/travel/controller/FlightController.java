package com.travel.controller;

import com.travel.dto.FlightQueryRequest;
import com.travel.entity.Flight;
import com.travel.service.FlightService;
import com.travel.utils.Result;
import com.travel.vo.FlightVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/flight")
public class FlightController {
    private final FlightService flightService;

    public FlightController(FlightService flightService) {
        this.flightService = flightService;
    }

    @GetMapping
    public Result<java.util.Map<String, Object>> list(@Valid FlightQueryRequest req) {
        int page = req.getPage() == null || req.getPage() <= 0 ? 1 : req.getPage();
        int size = req.getSize() == null || req.getSize() <= 0 ? 10 : req.getSize();
        String sort = (req.getSort() == null ? "departTime" : req.getSort());
        boolean asc = !"desc".equalsIgnoreCase(req.getOrder());

        var p = flightService.searchPaged(req.getFrom(), req.getTo(), LocalDate.parse(req.getDate()), page, size, sort, asc);
        List<FlightVO> items = p.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return Result.ok(java.util.Map.of("items", items, "total", p.getTotal()));
    }

    @GetMapping("/{id}")
    public Result<FlightVO> detail(@PathVariable("id") Long id) {
        Flight f = flightService.getById(id);
        if (f == null) return Result.fail(404, "航班不存在");
        return Result.ok(toVO(f));
    }


    private FlightVO toVO(Flight f) {
        FlightVO vo = new FlightVO();
        vo.setId(f.getId());
        vo.setFlightNo(f.getFlightNo());
        vo.setAirline(f.getAirline());
        vo.setDepartCity(f.getDepartCity());
        vo.setArriveCity(f.getArriveCity());
        vo.setDepartTime(f.getDepartTime());
        vo.setArriveTime(f.getArriveTime());
        vo.setPrice(f.getPrice());
        return vo;
    }
}
