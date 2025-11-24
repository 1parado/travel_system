package com.travel.controller;

import com.travel.entity.Restaurant;
import com.travel.service.RestaurantService;
import com.travel.utils.Result;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/restaurant")
public class RestaurantController {
    private final RestaurantService restaurantService;
    public RestaurantController(RestaurantService restaurantService) { this.restaurantService = restaurantService; }

    @GetMapping
    public Result<java.util.Map<String,Object>> list(@RequestParam(value = "city", required = false) String city,
                                                     @RequestParam(value = "page", required = false) Integer page,
                                                     @RequestParam(value = "size", required = false) Integer size) {
        int p = page == null || page <= 0 ? 1 : page;
        int s = size == null || size <= 0 ? 10 : size;
        var pg = restaurantService.listByCity(city, p, s);
        return Result.ok(java.util.Map.of("items", pg.getRecords(), "total", pg.getTotal()));
    }

    @GetMapping("/{id}")
    public Result<Restaurant> detail(@PathVariable("id") Long id) {
        Restaurant r = restaurantService.getById(id);
        if (r == null) return Result.fail(404, "餐厅不存在");
        return Result.ok(r);
    }
}