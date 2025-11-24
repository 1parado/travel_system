package com.travel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("restaurant")
public class Restaurant {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long merchantId;
    private String name;
    private String city;
    private String address;
    private String cuisine;
    private java.math.BigDecimal avgPrice;
    private String description;
    private Double latitude;
    private Double longitude;
    private java.time.LocalDateTime createdAt;
    private java.time.LocalDateTime updatedAt;
}