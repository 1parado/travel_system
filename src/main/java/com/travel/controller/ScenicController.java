package com.travel.controller;

import com.travel.service.ScenicService;
import com.travel.entity.Scenic;
import com.travel.entity.ScenicTicket;
import com.travel.utils.Result;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/scenic")
public class ScenicController {
    private final ScenicService scenicService;
    public ScenicController(ScenicService scenicService) { this.scenicService = scenicService; }

    @GetMapping
    public Result<java.util.Map<String,Object>> list(@RequestParam(value = "city",required=false) String city,
                                                     @RequestParam(value = "page",required=false) Integer page,
                                                     @RequestParam(value = "size",required=false) Integer size) {
        int p = page == null || page <= 0 ? 1 : page;
        int s = size == null || size <= 0 ? 10 : size;
        var pg = scenicService.list(p, s, city);
        return Result.ok(java.util.Map.of("items", pg.getRecords(), "total", pg.getTotal()));
    }

    @GetMapping("/{id}/tickets")
    public Result<java.util.List<ScenicTicket>> tickets(@PathVariable("id") Long id) {
        return Result.ok(scenicService.tickets(id));
    }
}

