package com.travel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.travel.entity.Flight;
import com.travel.entity.HotelRoom;
import com.travel.entity.ScenicTicket;
import com.travel.entity.CarService;
import com.travel.entity.Restaurant;
import com.travel.entity.OrderMain;
import com.travel.mapper.FlightMapper;
import com.travel.mapper.HotelRoomMapper;
import com.travel.mapper.ScenicTicketMapper;
import com.travel.mapper.CarServiceMapper;
import com.travel.mapper.RestaurantMapper;
import com.travel.mapper.OrderMainMapper;
import com.travel.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {
    private final OrderMainMapper orderMainMapper;
    private final FlightMapper flightMapper;
    private final ObjectMapper objectMapper;
    private final HotelRoomMapper roomMapper;
    private final ScenicTicketMapper ticketMapper;
    private final CarServiceMapper carMapper;
    private final RestaurantMapper restaurantMapper;

    public OrderServiceImpl(OrderMainMapper orderMainMapper, FlightMapper flightMapper, ObjectMapper objectMapper,
                            HotelRoomMapper roomMapper, ScenicTicketMapper ticketMapper, CarServiceMapper carMapper, RestaurantMapper restaurantMapper) {
        this.orderMainMapper = orderMainMapper;
        this.flightMapper = flightMapper;
        this.objectMapper = objectMapper;
        this.roomMapper = roomMapper;
        this.ticketMapper = ticketMapper;
        this.carMapper = carMapper;
        this.restaurantMapper = restaurantMapper;
    }

    @Override
    public OrderMain createFlightOrder(Long userId, Long flightId) {
        Flight f = flightMapper.selectById(flightId);
        if (f == null) throw new IllegalArgumentException("航班不存在");
        OrderMain o = new OrderMain();
        o.setUserId(userId);
        o.setType("FLIGHT");
        o.setStatus("UNPAID");
        o.setTotalPrice(f.getPrice());
        try {
            o.setDetail(objectMapper.writeValueAsString(new FlightSnapshot(f)));
        } catch (Exception e) {
            throw new IllegalStateException("订单快照生成失败");
        }
        o.setCreatedAt(LocalDateTime.now());
        o.setUpdatedAt(LocalDateTime.now());
        orderMainMapper.insert(o);
        return o;
    }

    @Override
    public OrderMain createHotelOrder(Long userId, Long roomId, Integer nights) {
        HotelRoom r = roomMapper.selectById(roomId);
        if (r == null) throw new IllegalArgumentException("房型不存在");
        if (nights == null || nights <= 0) throw new IllegalArgumentException("入住天数不合法");
        int updated = roomMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<HotelRoom>()
                .set(HotelRoom::getStock, r.getStock() - 1)
                .eq(HotelRoom::getId, roomId)
                .ge(HotelRoom::getStock, 1));
        if (updated == 0) throw new IllegalStateException("库存不足");
        OrderMain o = new OrderMain();
        o.setUserId(userId);
        o.setType("HOTEL");
        o.setStatus("UNPAID");
        o.setTotalPrice(r.getPrice().multiply(java.math.BigDecimal.valueOf(nights)));
        try { o.setDetail(objectMapper.writeValueAsString(new HotelSnapshot(r, nights))); } catch (Exception e) { throw new IllegalStateException("订单快照生成失败"); }
        o.setCreatedAt(java.time.LocalDateTime.now());
        o.setUpdatedAt(java.time.LocalDateTime.now());
        orderMainMapper.insert(o);
        return o;
    }

    @Override
    public OrderMain createScenicOrder(Long userId, Long ticketId, Integer quantity) {
        ScenicTicket t = ticketMapper.selectById(ticketId);
        if (t == null) throw new IllegalArgumentException("门票不存在");
        if (quantity == null || quantity <= 0) throw new IllegalArgumentException("数量不合法");
        int updated = ticketMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<ScenicTicket>()
                .set(ScenicTicket::getStock, t.getStock() - quantity)
                .eq(ScenicTicket::getId, ticketId)
                .ge(ScenicTicket::getStock, quantity));
        if (updated == 0) throw new IllegalStateException("库存不足");
        OrderMain o = new OrderMain();
        o.setUserId(userId);
        o.setType("SCENIC");
        o.setStatus("UNPAID");
        o.setTotalPrice(t.getPrice().multiply(java.math.BigDecimal.valueOf(quantity)));
        try { o.setDetail(objectMapper.writeValueAsString(new ScenicSnapshot(t, quantity))); } catch (Exception e) { throw new IllegalStateException("订单快照生成失败"); }
        o.setCreatedAt(java.time.LocalDateTime.now());
        o.setUpdatedAt(java.time.LocalDateTime.now());
        orderMainMapper.insert(o);
        return o;
    }

    @Override
    public OrderMain createCarOrder(Long userId, Long carId, Integer days) {
        CarService c = carMapper.selectById(carId);
        if (c == null) throw new IllegalArgumentException("车辆服务不存在");
        if (days == null || days <= 0) throw new IllegalArgumentException("天数不合法");
        OrderMain o = new OrderMain();
        o.setUserId(userId);
        o.setType("CAR");
        o.setStatus("UNPAID");
        o.setTotalPrice(c.getPricePerDay().multiply(java.math.BigDecimal.valueOf(days)));
        try { o.setDetail(objectMapper.writeValueAsString(new CarSnapshot(c, days))); } catch (Exception e) { throw new IllegalStateException("订单快照生成失败"); }
        o.setCreatedAt(java.time.LocalDateTime.now());
        o.setUpdatedAt(java.time.LocalDateTime.now());
        orderMainMapper.insert(o);
        return o;
    }

    @Override
    public OrderMain createRestaurantOrder(Long userId, Long restaurantId, Integer people) {
        Restaurant r = restaurantMapper.selectById(restaurantId);
        if (r == null) throw new IllegalArgumentException("餐厅不存在");
        if (people == null || people <= 0) throw new IllegalArgumentException("人数不合法");
        OrderMain o = new OrderMain();
        o.setUserId(userId);
        o.setType("RESTAURANT");
        o.setStatus("UNPAID");
        java.math.BigDecimal total = r.getAvgPrice().multiply(java.math.BigDecimal.valueOf(people));
        o.setTotalPrice(total);
        try { o.setDetail(objectMapper.writeValueAsString(new RestaurantSnapshot(r, people))); } catch (Exception e) { throw new IllegalStateException("订单快照生成失败"); }
        o.setCreatedAt(java.time.LocalDateTime.now());
        o.setUpdatedAt(java.time.LocalDateTime.now());
        orderMainMapper.insert(o);
        return o;
    }

    @Override
    public OrderMain pay(Long orderId, Long userId) {
        OrderMain o = orderMainMapper.selectById(orderId);
        if (o == null || !o.getUserId().equals(userId)) throw new IllegalArgumentException("订单不存在");
        if (!"UNPAID".equals(o.getStatus())) return o;
        o.setStatus("PAID");
        o.setUpdatedAt(LocalDateTime.now());
        orderMainMapper.updateById(o);
        return o;
    }

    @Override
    public List<OrderMain> list(Long userId, String type, String status) {
        LambdaQueryWrapper<OrderMain> qw = new LambdaQueryWrapper<OrderMain>().eq(OrderMain::getUserId, userId);
        if (type != null) qw.eq(OrderMain::getType, type);
        if (status != null) qw.eq(OrderMain::getStatus, status);
        return orderMainMapper.selectList(qw);
    }

    static class FlightSnapshot {
        public Long id;
        public String flightNo;
        public String airline;
        public String departCity;
        public String arriveCity;
        public java.time.LocalDateTime departTime;
        public java.time.LocalDateTime arriveTime;
        public java.math.BigDecimal price;

        public FlightSnapshot(Flight f) {
            this.id = f.getId();
            this.flightNo = f.getFlightNo();
            this.airline = f.getAirline();
            this.departCity = f.getDepartCity();
            this.arriveCity = f.getArriveCity();
            this.departTime = f.getDepartTime();
            this.arriveTime = f.getArriveTime();
            this.price = f.getPrice();
        }
    }

    static class HotelSnapshot {
        public Long id; public String roomType; public java.math.BigDecimal price; public Integer nights;
        public HotelSnapshot(HotelRoom r, Integer nights) { this.id = r.getId(); this.roomType = r.getRoomType(); this.price = r.getPrice(); this.nights = nights; }
    }

    static class ScenicSnapshot {
        public Long id; public String ticketName; public java.math.BigDecimal price; public Integer quantity;
        public ScenicSnapshot(ScenicTicket t, Integer quantity) { this.id = t.getId(); this.ticketName = t.getTicketName(); this.price = t.getPrice(); this.quantity = quantity; }
    }

    static class CarSnapshot {
        public Long id; public String carType; public java.math.BigDecimal pricePerDay; public Integer days;
        public CarSnapshot(CarService c, Integer days) { this.id = c.getId(); this.carType = c.getCarType(); this.pricePerDay = c.getPricePerDay(); this.days = days; }
    }

    static class RestaurantSnapshot {
        public Long id; public String name; public String city; public String address; public String cuisine; public java.math.BigDecimal avgPrice; public Integer people;
        public RestaurantSnapshot(Restaurant r, Integer people) { this.id = r.getId(); this.name = r.getName(); this.city = r.getCity(); this.address = r.getAddress(); this.cuisine = r.getCuisine(); this.avgPrice = r.getAvgPrice(); this.people = people; }
    }
}
