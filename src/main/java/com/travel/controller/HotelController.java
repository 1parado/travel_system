package com.travel.controller;

import com.travel.service.HotelService;
import com.travel.entity.Hotel;
import com.travel.entity.HotelRoom;
import com.travel.utils.Result;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/hotel")
public class HotelController {
    private final HotelService hotelService;
    public HotelController(HotelService hotelService) { this.hotelService = hotelService; }


    @GetMapping  // 或 @GetMapping("") 如果需要指定空路径
    public Result<java.util.Map<String, Object>> list(@RequestParam("city") String city,
                                                      @RequestParam(value = "page", required = false) Integer page,
                                                      @RequestParam(value = "size", required = false) Integer size) {
        int p = (page == null || page <= 0) ? 1 : page;
        int s = (size == null || size <= 0) ? 10 : size;
        var pg = hotelService.listByCity(city, p, s);
        return Result.ok(Map.of("items", pg.getRecords(), "total", pg.getTotal()));  // 简化：import java.util.Map; 无需全路径
    }

    @GetMapping("/{id}")
    public Result<Hotel> detail(@PathVariable("id") Long id) {
        Hotel h = hotelService.getById(id);
        if (h == null) return Result.fail(404, "酒店不存在");
        return Result.ok(h);
    }

    @GetMapping("/{id}/rooms")
    public Result<java.util.List<HotelRoom>> rooms(@PathVariable("id") Long id) {
        return Result.ok(hotelService.rooms(id));
    }
}

