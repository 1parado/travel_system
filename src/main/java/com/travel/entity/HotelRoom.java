package com.travel.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("hotel_room")
public class HotelRoom {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long hotelId;
    private String roomType;
    private BigDecimal price;
    private Integer stock;
    private Integer breakfast;
    private java.time.LocalDateTime createdAt;
    private java.time.LocalDateTime updatedAt;
}

