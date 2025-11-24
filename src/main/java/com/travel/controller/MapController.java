package com.travel.controller;

import com.travel.entity.Hotel;
import com.travel.entity.Scenic;
import com.travel.service.HotelService;
import com.travel.service.ScenicService;
import com.travel.utils.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/map")
public class MapController {
    private final HotelService hotelService;
    private final ScenicService scenicService;

    public MapController(HotelService hotelService, ScenicService scenicService) {
        this.hotelService = hotelService;
        this.scenicService = scenicService;
    }

    @GetMapping("/nearby")
    public Result<Map<String, Object>> nearby(
            @RequestParam("lat") double lat,
            @RequestParam("lng") double lng,
            @RequestParam(value = "radius", required = false) Double radius,
            @RequestParam(value = "type", required = false) String type
    ) {
        double r = radius == null || radius <= 0 ? 5000.0 : radius;
        double latDelta = r / 111000.0;
        double lngDelta = r / (111000.0 * Math.cos(Math.toRadians(lat)));
        double minLat = lat - latDelta;
        double maxLat = lat + latDelta;
        double minLng = lng - lngDelta;
        double maxLng = lng + lngDelta;

        boolean wantHotel = type == null || type.equalsIgnoreCase("ALL") || type.equalsIgnoreCase("HOTEL");
        boolean wantScenic = type == null || type.equalsIgnoreCase("ALL") || type.equalsIgnoreCase("SCENIC");

        List<Hotel> hotels = wantHotel ? hotelService.listByBounds(minLat, maxLat, minLng, maxLng) : java.util.List.of();
        List<Scenic> scenics = wantScenic ? scenicService.listByBounds(minLat, maxLat, minLng, maxLng) : java.util.List.of();

        return Result.ok(Map.of(
                "hotels", hotels,
                "scenic", scenics
        ));
    }
}