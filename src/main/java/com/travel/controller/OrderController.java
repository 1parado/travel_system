package com.travel.controller;

import com.travel.dto.CreateOrderRequest;
import com.travel.entity.OrderMain;
import com.travel.service.OrderService;
import com.travel.utils.Result;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/order")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/create")
    public Result<OrderMain> create(@Valid @RequestBody CreateOrderRequest req) {
        Long uid = currentUserId();
        OrderMain o;
        switch (req.getType()) {
            case "FLIGHT" -> o = orderService.createFlightOrder(uid, req.getFlightId());
            case "HOTEL" -> o = orderService.createHotelOrder(uid, req.getRoomId(), req.getNights());
            case "SCENIC" -> o = orderService.createScenicOrder(uid, req.getTicketId(), req.getQuantity());
            case "CAR" -> o = orderService.createCarOrder(uid, req.getCarId(), req.getDays());
            case "RESTAURANT" -> o = orderService.createRestaurantOrder(uid, req.getRestaurantId(), req.getPeople());
            default -> { return Result.fail(400, "不支持的订单类型"); }
        }
        return Result.ok(o);
    }

    @PostMapping("/{id}/pay")
    public Result<OrderMain> pay(@PathVariable("id") Long id) {
        Long uid = currentUserId();
        OrderMain o = orderService.pay(id, uid);
        return Result.ok(o);
    }

    @GetMapping("/list")
    public Result<List<OrderMain>> list(@RequestParam(value = "type",required = false) String type,
                                        @RequestParam(value = "status",required = false) String status) {
        Long uid = currentUserId();
        List<OrderMain> list = orderService.list(uid, type, status);
        return Result.ok(list);
    }

    private Long currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Object details = auth.getDetails();
        if (details instanceof Long) return (Long) details;
        throw new IllegalStateException("认证信息缺失");
    }
}
