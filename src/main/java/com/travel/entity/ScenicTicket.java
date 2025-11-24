package com.travel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("scenic_ticket")
public class ScenicTicket {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long scenicId;
    private String ticketName;
    private BigDecimal price;
    private Integer stock;
    private java.time.LocalDateTime createdAt;
    private java.time.LocalDateTime updatedAt;
}

