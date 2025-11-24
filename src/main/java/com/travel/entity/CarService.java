package com.travel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("car_service")
public class CarService {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long merchantId;
    private String carType;
    private Integer seats;
    private BigDecimal pricePerDay;
    private String description;
    private java.time.LocalDateTime createdAt;
    private java.time.LocalDateTime updatedAt;
}

