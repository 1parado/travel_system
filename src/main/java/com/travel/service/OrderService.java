package com.travel.service;

import com.travel.entity.OrderMain;

import java.util.List;

public interface OrderService {
    OrderMain createFlightOrder(Long userId, Long flightId);
    OrderMain createHotelOrder(Long userId, Long roomId, Integer nights);
    OrderMain createScenicOrder(Long userId, Long ticketId, Integer quantity);
    OrderMain createCarOrder(Long userId, Long carId, Integer days);
    OrderMain createRestaurantOrder(Long userId, Long restaurantId, Integer people);
    OrderMain pay(Long orderId, Long userId);
    List<OrderMain> list(Long userId, String type, String status);
}
