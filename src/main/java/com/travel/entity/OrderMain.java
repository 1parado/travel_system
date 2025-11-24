package com.travel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("order_main")
public class OrderMain {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String type;
    private String status;
    private BigDecimal totalPrice;
    private String detail;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

