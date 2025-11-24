package com.travel.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.travel.entity.Hotel;
import com.travel.entity.Scenic;
import com.travel.entity.Restaurant;
import com.travel.entity.OrderMain;
import com.travel.service.AssistantService;
import com.travel.service.HotelService;
import com.travel.service.ScenicService;
import com.travel.service.RestaurantService;
import com.travel.service.OrderService;
import com.travel.service.LlmService;
import com.travel.vo.ChatResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AssistantServiceImpl implements AssistantService {
    private final HotelService hotelService;
    private final ScenicService scenicService;
    private final RestaurantService restaurantService;
    private final OrderService orderService;
    private final LlmService llmService;

    public AssistantServiceImpl(HotelService hotelService, ScenicService scenicService, RestaurantService restaurantService, OrderService orderService, LlmService llmService) {
        this.hotelService = hotelService;
        this.scenicService = scenicService;
        this.restaurantService = restaurantService;
        this.orderService = orderService;
        this.llmService = llmService;
    }

    @Override
    public ChatResponse chat(String message, Long userId) {
        String m = message.trim();
        List<ChatResponse.Suggestion> sug = new ArrayList<>();
        ChatResponse r = new ChatResponse();

        boolean hasHotel = m.contains("酒店");
        boolean hasScenic = m.contains("景区") || m.contains("景点");
        boolean hasCar = m.contains("用车") || m.contains("租车");
        boolean hasRestaurant = m.contains("餐厅") || m.contains("美食");
        boolean nearby = m.contains("附近") || m.contains("周边");
        boolean map = m.contains("地图");
        boolean flight = m.contains("航班") || m.contains("机票");
        boolean order = m.contains("订单") || m.contains("支付") || m.contains("状态");

        String city = extractCity(m);
        String llmAnswer = llmService != null ? llmService.chat(buildPrompt(m, city)) : null;

        if (nearby || map) {
            sug.add(new ChatResponse.Suggestion("打开地图查看附近", "/map"));
            if (llmAnswer != null && !llmAnswer.isEmpty()) r.setAnswer(llmAnswer);
            else if (hasHotel) r.setAnswer("已为你准备附近酒店的查看入口");
            else if (hasScenic) r.setAnswer("已为你准备附近景点的查看入口");
            else r.setAnswer("你可以在地图页面查看附近的酒店与景区");
            r.setSuggestions(sug);
            return r;
        }

        if (hasHotel && city != null) {
            Page<Hotel> p = hotelService.listByCity(city, 1, 5);
            sug.add(new ChatResponse.Suggestion("更多酒店", "/hotel"));
            r.setAnswer(llmAnswer != null && !llmAnswer.isEmpty() ? llmAnswer : formatHotels(p.getRecords(), city));
            r.setSuggestions(sug);
            return r;
        }

        if (hasScenic && city != null) {
            var p = scenicService.list(1, 5, city);
            sug.add(new ChatResponse.Suggestion("更多景区", "/scenic"));
            r.setAnswer(llmAnswer != null && !llmAnswer.isEmpty() ? llmAnswer : formatScenic(p.getRecords(), city));
            r.setSuggestions(sug);
            return r;
        }

        if (hasRestaurant && city != null) {
            Page<Restaurant> p = restaurantService.listByCity(city, 1, 5);
            sug.add(new ChatResponse.Suggestion("查看餐厅列表", "/restaurant"));
            r.setAnswer(llmAnswer != null && !llmAnswer.isEmpty() ? llmAnswer : formatRestaurants(p.getRecords(), city));
            r.setSuggestions(sug);
            return r;
        }

        if (hasCar) {
            sug.add(new ChatResponse.Suggestion("查看用车服务", "/car"));
            r.setAnswer(llmAnswer != null && !llmAnswer.isEmpty() ? llmAnswer : "你可以在用车页面预约车型与天数");
            r.setSuggestions(sug);
            return r;
        }

        if (flight) {
            sug.add(new ChatResponse.Suggestion("搜索航班", "/flight"));
            r.setAnswer(llmAnswer != null && !llmAnswer.isEmpty() ? llmAnswer : "请输入出发地、目的地与日期进行航班查询");
            r.setSuggestions(sug);
            return r;
        }

        if (order && userId != null) {
            List<OrderMain> list = orderService.list(userId, null, null);
            r.setAnswer(llmAnswer != null && !llmAnswer.isEmpty() ? llmAnswer : formatOrders(list));
            r.setSuggestions(sug);
            return r;
        }

        sug.add(new ChatResponse.Suggestion("航班查询", "/flight"));
        sug.add(new ChatResponse.Suggestion("酒店预订", "/hotel"));
        sug.add(new ChatResponse.Suggestion("景区门票", "/scenic"));
        sug.add(new ChatResponse.Suggestion("用车预约", "/car"));
        sug.add(new ChatResponse.Suggestion("餐厅预订", "/restaurant"));
        sug.add(new ChatResponse.Suggestion("查看地图", "/map"));
        r.setAnswer(llmAnswer != null && !llmAnswer.isEmpty() ? llmAnswer : "我可以帮助你进行航班查询、酒店预订、景区门票、用车与餐厅预订。也可查看附近景点与酒店。");
        r.setSuggestions(sug);
        return r;
    }

    private String buildPrompt(String m, String city) {
        StringBuilder sb = new StringBuilder();
        sb.append("你是智能旅行客服，使用简洁中文回答，最多60字，给出明确建议或下一步操作。");
        sb.append("支持航班、酒店、景区、用车、餐厅、地图与订单相关问题。");
        if (city != null) sb.append("用户提到城市：").append(city).append("。");
        sb.append("用户问题：").append(m);
        return sb.toString();
    }

    private String extractCity(String m) {
        String[] cities = {"Shanghai","Beijing","Hangzhou","广州","深圳","成都","重庆","武汉","南京","杭州","北京","上海"};
        for (String c : cities) {
            if (m.contains(c)) return normalizeCity(c);
        }
        return null;
    }

    private String normalizeCity(String c) {
        if ("上海".equals(c)) return "Shanghai";
        if ("北京".equals(c)) return "Beijing";
        if ("杭州".equals(c)) return "Hangzhou";
        return c;
    }

    private String formatHotels(List<Hotel> hotels, String city) {
        if (hotels.isEmpty()) return city + "暂无酒店推荐";
        StringBuilder sb = new StringBuilder();
        sb.append(city).append("酒店推荐：");
        for (Hotel h : hotels) {
            sb.append(h.getName()).append(" · ").append(h.getCity()).append("；");
        }
        return sb.toString();
    }

    private String formatScenic(List<Scenic> list, String city) {
        if (list.isEmpty()) return city + "暂无景区推荐";
        StringBuilder sb = new StringBuilder();
        sb.append(city).append("景点推荐：");
        for (Scenic s : list) {
            sb.append(s.getName()).append("；");
        }
        return sb.toString();
    }

    private String formatRestaurants(List<Restaurant> list, String city) {
        if (list.isEmpty()) return city + "暂无餐厅推荐";
        StringBuilder sb = new StringBuilder();
        sb.append(city).append("餐厅推荐：");
        for (Restaurant r : list) {
            sb.append(r.getName()).append(" · ").append(r.getCuisine()).append("；");
        }
        return sb.toString();
    }

    private String formatOrders(List<OrderMain> list) {
        if (list == null || list.isEmpty()) return "你当前没有订单";
        long unpaid = list.stream().filter(o -> "UNPAID".equals(o.getStatus())).count();
        long paid = list.stream().filter(o -> "PAID".equals(o.getStatus())).count();
        return "你共有" + list.size() + "个订单，未支付" + unpaid + "个，已支付" + paid + "个";
    }
}