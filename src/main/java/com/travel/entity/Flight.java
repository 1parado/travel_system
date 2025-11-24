package com.travel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("flight")
public class Flight {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String flightNo;
    private String airline;
   
    private String departCity;
    private String arriveCity;
    private LocalDateTime departTime;
    private LocalDateTime arriveTime;
    private java.math.BigDecimal price;
    private Long merchantId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;  

}

