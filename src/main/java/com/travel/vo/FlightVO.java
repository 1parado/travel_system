package com.travel.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class FlightVO {
    private Long id;
    private String flightNo;
    private String airline;
    private String departCity;
    private String arriveCity;
    private LocalDateTime departTime;
    private LocalDateTime arriveTime;
    private BigDecimal price;
}

