package com.travel.controller;

import com.travel.service.CarServiceService;
import com.travel.entity.CarService;
import com.travel.utils.Result;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/car")
public class CarController {
    private final CarServiceService carServiceService;
    public CarController(CarServiceService carServiceService) { this.carServiceService = carServiceService; }

    @GetMapping
    public Result<java.util.Map<String,Object>> list(@RequestParam(value = "page",required=false) Integer page,
                                                     @RequestParam(value = "size",required=false) Integer size) {
        int p = page == null || page <= 0 ? 1 : page;
        int s = size == null || size <= 0 ? 10 : size;
        var pg = carServiceService.list(p, s);
        return Result.ok(java.util.Map.of("items", pg.getRecords(), "total", pg.getTotal()));
    }

    @GetMapping("/{id}")
    public Result<CarService> detail(@PathVariable("id") Long id) {
        CarService c = carServiceService.getById(id);
        if (c == null) return Result.fail(404, "用车服务不存在");
        return Result.ok(c);
    }
}

